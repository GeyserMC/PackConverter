# Java to Bedrock language key mapping

`languages.json` maps Java Edition translation keys (`item.minecraft.*`, `block.minecraft.*`,
`entity.minecraft.*`, `effect.minecraft.*`, `enchantment.minecraft.*` and
`jukebox_song.minecraft.*`) to the translation keys Bedrock Edition uses for the same
content. It is generated, not hand-maintained; regenerate it with
[`converter/scripts/generate_language_mappings.py`](../../../../scripts/generate_language_mappings.py).

## Sources

| Edition | File | Version / revision |
| --- | --- | --- |
| Java | `assets/minecraft/lang/en_us.json` from [misode/mcmeta](https://github.com/misode/mcmeta) (`assets` branch) | `26.4.1-rc-3`, commit `55ae98ef470b2b98a1c878cbbdbfe2c48d001a54` |
| Bedrock | `resource_pack/texts/en_US.lang` from [Mojang/bedrock-samples](https://github.com/Mojang/bedrock-samples) | commit `8f675ac1018d3c170a8cc1027421275c7867ad2b` |

The source URLs are pinned to those revisions in the generator; pass `--java` and
`--bedrock` to use local copies instead.

## Matching rules

- Only the five namespace groups above and `jukebox_song.minecraft.*` are considered.
- The English values must be identical. Candidate Bedrock keys must use the matching
  namespace: `item` for items, `tile` (or `item` for block items) for blocks, `entity` for
  entities, `effect`/`potion` for effects, and `enchantment` for enchantments.
- `item.minecraft.*potion*.effect.*` and `item.minecraft.tipped_arrow.effect.*` keys only
  consider `potion.*` and `tipped_arrow.effect.*` targets. Effect display names only
  consider `effect.*` and the bare `potion.<effect>` keys (not `.name`, `.splash.name`,
  `.linger.name` or tooltip keys).
- If several candidates share the English value, the preferred namespace is used first,
  then the highest-scoring key. The score is `0.55 * token Jaccard + 0.45 * sequence
  similarity` over normalized key tokens, with a small penalty for state/variant tokens
  such as `double`, `flowing`, `unlit`, `powered`, `default`, `splash` or `linger`.
  Trailing digits are ignored while scoring/aliasing, so `leaves2` matches `leaves`.
- A Java key also maps to every other candidate with the same normalized token multiset
  (for example the `item`/`tile` twins of doors and signs, or `tile.leaves.*` and
  `tile.leaves2.*` for leaves).
- Targets are deduplicated and sorted. A single target is stored as a string, multiple
  targets as an array. Only keys that exist in the Bedrock language file are emitted.

## Explicit overrides

The generator contains these explicit rules in addition to value matching:

- `block.minecraft.comparator` -> `item.comparator.name`
- `block.minecraft.repeater` -> `item.repeater.name`
- `item.minecraft.sign` -> `tile.standing_sign.name`
- Potion word order: `item.minecraft.splash_potion.effect.{awkward,mundane,thick}` and
  `item.minecraft.lingering_potion.effect.{awkward,mundane,thick}` map to the corresponding
  `potion.<effect>.{splash,linger}.name` keys; `item.minecraft.tipped_arrow.effect.empty`
  -> `tipped_arrow.effect.empty`.
- Signs: each wood type maps to the Bedrock item and standing sign keys; wall signs map
  to the Bedrock wall sign keys (oak and dark oak use the legacy `sign`/`darkoak` names).
  Wall hanging sign keys are deliberately left unmapped because Bedrock has no
  wall-specific hanging sign name.
- Banners: `block.minecraft.<color>_banner` maps to both `item.banner.<bedrockColor>.name`
  and `tile.standing_banner.<bedrockColor>.name` (`light_blue` -> `lightBlue`,
  `light_gray` -> `silver`).
- `item.minecraft.resin_clump` and `item.minecraft.pitcher_plant` -> their `tile.*` keys.
- `entity.minecraft.villager`, `entity.minecraft.villager.none` and
  `entity.minecraft.zombie_villager` also map to the Bedrock `*_v2` entity keys.
- `jukebox_song.minecraft.<id>` -> `item.record_<id>.desc`.

## Regenerate

From the repository root:

```bash
python3 converter/scripts/generate_language_mappings.py
```

The generator writes `converter/src/main/resources/mappings/languages.json`. It uses only
the Python standard library and prints the number of keys and targets written.

## Notes

- Keys that are no longer present in the pinned Java language file are not mapped. In
  particular, `item.minecraft.music_disc_lava_chicken.desc` and
  `item.minecraft.music_disc_tears.desc` were removed from Java; their descriptions are
  now `jukebox_song.*` keys.
- Some legacy keys are still present in the Java file but differ from the canonical
  Bedrock values, for example `item.minecraft.scute` and
  `item.minecraft.pottery_shard_*`. They are intentionally left unchanged so they cannot
  override the canonical key when both appear in a full language file.
- Keys without a Bedrock counterpart are left unchanged. New vanilla keys are not guessed;
  update the generator and regenerate the mapping when the game language files change.
