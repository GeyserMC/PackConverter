#!/usr/bin/env python3
"""Generate the Java-to-Bedrock translation key mapping used by PackConverter.

The mapping is generated from the English language files of both editions. The
sources are pinned to the exact revisions used for the checked-in mapping; pass
--java and --bedrock to read local copies instead of downloading them.

Run from the repository root:

    python3 converter/scripts/generate_language_mappings.py

The default output is converter/src/main/resources/mappings/languages.json.
"""

from __future__ import annotations

import argparse
import collections
import difflib
import json
import re
import sys
import urllib.request
from pathlib import Path

JAVA_VERSION = "26.4.1-rc-3"
JAVA_SOURCE = (
    "https://raw.githubusercontent.com/misode/mcmeta/"
    "55ae98ef470b2b98a1c878cbbdbfe2c48d001a54/assets/minecraft/lang/en_us.json"
)
BEDROCK_SOURCE = (
    "https://raw.githubusercontent.com/Mojang/bedrock-samples/"
    "8f675ac1018d3c170a8cc1027421275c7867ad2b/resource_pack/texts/en_US.lang"
)
DEFAULT_OUTPUT = (
    Path(__file__).resolve().parents[1]
    / "src"
    / "main"
    / "resources"
    / "mappings"
    / "languages.json"
)

CATEGORIES = (
    # (Java prefix, target prefixes, preferred target prefixes, alias prefixes)
    ("item.minecraft.", ("item.", "potion.", "tipped_arrow.effect."), ("item.",), ("item.", "potion.", "tipped_arrow.effect.")),
    ("block.minecraft.", ("tile.", "item."), ("tile.",), ("tile.", "item.")),
    ("entity.minecraft.", ("entity.",), ("entity.",), ("entity.",)),
    ("effect.minecraft.", ("effect.", "potion."), ("effect.", "potion."), ("effect.", "potion.")),
    ("enchantment.minecraft.", ("enchantment.",), ("enchantment.",), ("enchantment.",)),
)

# Tokens that usually denote a state or legacy variant rather than the base entry.
VARIANT_TOKENS = {
    "double", "flowing", "unlit", "powered", "unpowered", "default", "intact",
    "chipped", "damaged", "extended", "splash", "linger", "empty", "wall",
    "standing", "inactive", "active", "lit",
}

# Qualifiers that make a Bedrock key a variant rather than the entry itself.
NAMESPACE_PREFIXES = ("item.", "tile.", "entity.", "effect.", "enchantment.")
ALL_PREFIXES = NAMESPACE_PREFIXES + ("potion.", "tipped_arrow.effect.")

BEDROCK_COLORS = {
    "white": "white",
    "orange": "orange",
    "magenta": "magenta",
    "light_blue": "lightBlue",
    "yellow": "yellow",
    "lime": "lime",
    "pink": "pink",
    "gray": "gray",
    "light_gray": "silver",
    "cyan": "cyan",
    "purple": "purple",
    "blue": "blue",
    "brown": "brown",
    "green": "green",
    "red": "red",
    "black": "black",
}

SIGN_WOODS = (
    "oak", "spruce", "birch", "jungle", "acacia", "dark_oak", "mangrove",
    "cherry", "bamboo", "crimson", "warped", "pale_oak", "poplar",
)


def split_camel(value: str) -> str:
    return re.sub(r"([a-z0-9])([A-Z])", r"\1_\2", value)


def key_tokens(key: str, strip_all: bool = False) -> list[str]:
    prefixes = ALL_PREFIXES if strip_all else NAMESPACE_PREFIXES
    for prefix in prefixes:
        if key.startswith(prefix):
            key = key[len(prefix):]
            break
    if key.endswith(".name"):
        key = key[:-5]

    tokens = []
    for segment in key.split("."):
        tokens += split_camel(segment).lower().split("_")
    return [token for token in tokens if token]


def normalized(tokens: list[str]) -> list[str]:
    return [re.sub(r"\d+$", "", token) for token in tokens]


def token_identity(key: str) -> tuple[str, ...]:
    return tuple(sorted(normalized(key_tokens(key, strip_all=True))))


def similarity(java_id: str, bedrock_key: str) -> float:
    java_tokens = normalized(java_id.split("_"))
    bedrock_tokens = normalized(key_tokens(bedrock_key))
    java_set = set(java_tokens)
    bedrock_set = set(bedrock_tokens)
    jaccard = len(java_set & bedrock_set) / len(java_set | bedrock_set) if java_set | bedrock_set else 0
    sequence = difflib.SequenceMatcher(None, "_".join(java_tokens), "_".join(bedrock_tokens)).ratio()
    return 0.55 * jaccard + 0.45 * sequence


def score(java_id: str, bedrock_key: str) -> float:
    bedrock_tokens = normalized(key_tokens(bedrock_key))
    extra = set(bedrock_tokens) - set(normalized(java_id.split("_")))
    penalty = 0.04 * len(extra & VARIANT_TOKENS)
    return similarity(java_id, bedrock_key) - penalty


def valid_effect_target(key: str) -> bool:
    # Effect display names live under potion.<effect>; the .name/.splash.name/
    # .linger.name keys are the potion item names, not the effect names.
    if not key.startswith("potion."):
        return True
    rest = key[len("potion."):]
    if rest.startswith("empty"):
        return False
    return not rest.endswith((
        ".name", ".splash.name", ".linger.name", ".tooltip", ".extended",
        ".extended.splash.name", ".extended.linger.name",
    ))


def load_java(path: str | None) -> dict[str, str]:
    text = Path(path).read_text(encoding="utf-8") if path else urllib.request.urlopen(JAVA_SOURCE).read().decode("utf-8")
    return json.loads(text)


def load_bedrock(path: str | None) -> dict[str, str]:
    text = Path(path).read_text(encoding="utf-8") if path else urllib.request.urlopen(BEDROCK_SOURCE).read().decode("utf-8")
    values = {}
    for line in text.splitlines():
        if "=" in line:
            key, value = line.split("=", 1)
            values[key] = value
    return values


def generate(java: dict[str, str], bedrock: dict[str, str]) -> dict[str, str | list[str]]:
    results: dict[str, list[str]] = {}

    for category, target_prefixes, preferred_prefixes, alias_prefixes in CATEGORIES:
        for java_key, java_value in java.items():
            if not java_key.startswith(category):
                continue
            java_id = java_key[len(category):]

            # Potion and tipped arrow keys need their special target prefixes;
            # other item keys only match item keys to avoid tooltip collisions.
            allowed = target_prefixes
            if category == "item.minecraft." and not re.match(
                    r"^(potion|splash_potion|lingering_potion|tipped_arrow)\.effect\.", java_id):
                allowed = ("item.",)

            candidates = [
                key for key, value in bedrock.items()
                if value == java_value
                and any(key.startswith(prefix) for prefix in allowed)
                and (category != "effect.minecraft." or valid_effect_target(key))
            ]
            if not candidates:
                continue

            preferred = preferred_prefixes
            if category == "item.minecraft.":
                if java_id.startswith("tipped_arrow.effect."):
                    preferred = ("tipped_arrow.effect.", "potion.", "item.")
                elif re.match(r"^(potion|splash_potion|lingering_potion)\.effect\.", java_id):
                    preferred = ("potion.", "item.")

            usable = [key for key in candidates if any(key.startswith(prefix) for prefix in preferred)]
            if not usable:
                usable = candidates

            best = max(usable, key=lambda key: (score(java_id, key), key))
            best_identity = token_identity(best)

            aliases = {
                key for key in candidates
                if token_identity(key) == best_identity
                and any(key.startswith(prefix) for prefix in alias_prefixes)
            }
            aliases.add(best)
            results[java_key] = sorted(aliases)

    # ---- Explicit fixes for keys whose English wording differs between editions.

    manual = {
        "block.minecraft.comparator": ["item.comparator.name"],
        "block.minecraft.repeater": ["item.repeater.name"],
        "item.minecraft.sign": ["tile.standing_sign.name"],
        "item.minecraft.splash_potion.effect.awkward": ["potion.awkward.splash.name"],
        "item.minecraft.splash_potion.effect.mundane": ["potion.mundane.splash.name"],
        "item.minecraft.splash_potion.effect.thick": ["potion.thick.splash.name"],
        "item.minecraft.lingering_potion.effect.awkward": ["potion.awkward.linger.name"],
        "item.minecraft.lingering_potion.effect.mundane": ["potion.mundane.linger.name"],
        "item.minecraft.lingering_potion.effect.thick": ["potion.thick.linger.name"],
        "item.minecraft.tipped_arrow.effect.empty": ["tipped_arrow.effect.empty"],
    }
    for java_key, targets in manual.items():
        if java_key in java:
            results[java_key] = [target for target in targets if target in bedrock]

    # Signs. Bedrock keeps separate item and standing/wall sign keys.
    standing_specials = {
        "oak": ["item.sign.name", "tile.standing_sign.name"],
        "dark_oak": ["item.darkoak_sign.name", "tile.darkoak_standing_sign.name"],
    }
    wall_specials = {
        "oak": ["tile.wall_sign.name"],
        "dark_oak": ["tile.darkoak_wall_sign.name"],
    }
    for wood in SIGN_WOODS:
        sign_targets = {
            f"block.minecraft.{wood}_sign": standing_specials.get(
                wood, [f"item.{wood}_sign.name", f"tile.{wood}_standing_sign.name"]),
            f"block.minecraft.{wood}_wall_sign": wall_specials.get(
                wood, [f"tile.{wood}_wall_sign.name", f"item.{wood}_wall_sign.name"]),
            f"block.minecraft.{wood}_hanging_sign": [
                f"item.{wood}_hanging_sign.name", f"tile.{wood}_hanging_sign.name"],
        }
        for java_key, targets in sign_targets.items():
            if java_key in java:
                targets = [target for target in targets if target in bedrock]
                if targets:
                    results[java_key] = sorted(targets)

    # Bedrock has no wall-specific hanging sign name; leaving these Java keys
    # alone prevents them from overriding the regular hanging sign name.
    for wood in SIGN_WOODS:
        results.pop(f"block.minecraft.{wood}_wall_hanging_sign", None)

    # Banners are block items with separate item and block display keys.
    for java_color, bedrock_color in BEDROCK_COLORS.items():
        java_key = f"block.minecraft.{java_color}_banner"
        if java_key not in java:
            continue
        targets = [
            target for target in (
                f"item.banner.{bedrock_color}.name",
                f"tile.standing_banner.{bedrock_color}.name",
            ) if target in bedrock
        ]
        if targets:
            results[java_key] = sorted(targets)

    # Bedrock exposes these block items only through their tile key.
    for java_key, target in {
        "item.minecraft.resin_clump": "tile.resin_clump.name",
        "item.minecraft.pitcher_plant": "tile.pitcher_plant.name",
    }.items():
        if java_key in java and target in bedrock and java_key not in results:
            results[java_key] = [target]

    # Bedrock's villager entities have both a legacy and a current key.
    for java_key, targets in {
        "entity.minecraft.villager": ["entity.villager.name", "entity.villager_v2.name"],
        "entity.minecraft.villager.none": ["entity.villager.name", "entity.villager_v2.name"],
        "entity.minecraft.zombie_villager": ["entity.zombie_villager.name", "entity.zombie_villager_v2.name"],
    }.items():
        if java_key in java and all(target in bedrock for target in targets):
            results[java_key] = sorted(targets)

    # Jukebox song descriptions are the descriptions Bedrock stores on the item.
    for java_key in java:
        if java_key.startswith("jukebox_song.minecraft."):
            song = java_key[len("jukebox_song.minecraft."):]
            target = f"item.record_{song}.desc"
            if target in bedrock:
                results[java_key] = [target]

    # Drop anything that is empty or points at a Bedrock key that does not exist.
    for java_key in list(results):
        results[java_key] = [target for target in results[java_key] if target in bedrock]
        if not results[java_key]:
            del results[java_key]

    output: dict[str, str | list[str]] = {}
    for java_key in sorted(results):
        targets = sorted(set(results[java_key]))
        output[java_key] = targets[0] if len(targets) == 1 else targets
    return output


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--java", help=f"local Java en_us.json (default: {JAVA_SOURCE})")
    parser.add_argument("--bedrock", help=f"local Bedrock en_US.lang (default: {BEDROCK_SOURCE})")
    parser.add_argument("--output", type=Path, default=DEFAULT_OUTPUT)
    args = parser.parse_args()

    java = load_java(args.java)
    bedrock = load_bedrock(args.bedrock)
    if not java or not bedrock:
        print("Both language files must contain entries", file=sys.stderr)
        return 1

    mapping = generate(java, bedrock)
    args.output.parent.mkdir(parents=True, exist_ok=True)
    with args.output.open("w", encoding="utf-8") as file:
        json.dump(mapping, file, indent=4, ensure_ascii=False)
        file.write("\n")

    targets = sum(len(value) if isinstance(value, list) else 1 for value in mapping.values())
    print(f"Wrote {len(mapping)} Java keys ({targets} Bedrock targets) to {args.output}")
    print(f"Sources: Java {JAVA_VERSION} ({JAVA_SOURCE})")
    print(f"         Bedrock ({BEDROCK_SOURCE})")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
