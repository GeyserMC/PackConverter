/*
 * Copyright (c) 2026 GeyserMC. http://geysermc.org
 *
 *  Permission is hereby granted, free of charge, to any person obtaining a copy
 *  of this software and associated documentation files (the "Software"), to deal
 *  in the Software without restriction, including without limitation the rights
 *  to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 *  copies of the Software, and to permit persons to whom the Software is
 *  furnished to do so, subject to the following conditions:
 *
 *  The above copyright notice and this permission notice shall be included in
 *  all copies or substantial portions of the Software.
 *
 *  THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 *  IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 *  FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 *  AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 *  LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 *  OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN
 *  THE SOFTWARE.
 *
 *  @author GeyserMC
 *  @link https://github.com/GeyserMC/PackConverter
 *
 */

package org.geysermc.pack.converter.type.lang;

import net.kyori.adventure.key.Key;
import org.geysermc.pack.converter.pipeline.ConversionContext;
import org.geysermc.pack.converter.util.DefaultLogListener;
import org.junit.jupiter.api.Test;
import team.unnamed.creative.lang.Language;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LangConverterTest {
    @Test
    void convertsItemAndBlockNames() throws Exception {
        Map<String, String> translations = new LinkedHashMap<>();
        translations.put("item.minecraft.rabbit_hide", "Rabbit Hide");
        translations.put("block.minecraft.campfire", "Campfire");

        BedrockLanguage language = convert("en_us", translations);

        assertEquals("en_us", language.language());
        assertEquals(Map.of(
                "item.rabbit_hide.name", "Rabbit Hide",
                "tile.campfire.name", "Campfire"
        ), language.strings());
    }

    @Test
    void convertsItemKeyVariants() throws Exception {
        Map<String, String> translations = new LinkedHashMap<>();
        translations.put("item.minecraft.black_dye", "Black Dye");
        translations.put("item.minecraft.golden_apple", "Golden Apple");
        translations.put("item.minecraft.enchanted_golden_apple", "Enchanted Golden Apple");
        translations.put("item.minecraft.oak_boat", "Oak Boat");
        translations.put("item.minecraft.cooked_beef", "Steak");
        translations.put("item.minecraft.black_bundle", "Black Bundle");
        translations.put("item.minecraft.music_disc_5", "Music Disc");
        translations.put("item.minecraft.music_disc_5.desc", "Samuel Åberg - 5");
        translations.put("item.minecraft.cow_spawn_egg", "Cow Spawn Egg");
        translations.put("item.minecraft.evoker_spawn_egg", "Evoker Spawn Egg");
        translations.put("item.minecraft.firework_star.blue", "Blue");
        translations.put("item.minecraft.tipped_arrow.effect.awkward", "Tipped Arrow");
        translations.put("item.minecraft.tipped_arrow.effect.swiftness", "Arrow of Swiftness");
        translations.put("item.minecraft.potion.effect.fire_resistance", "Potion of Fire Resistance");
        translations.put("item.minecraft.splash_potion.effect.fire_resistance", "Splash Potion of Fire Resistance");
        translations.put("item.minecraft.lingering_potion.effect.water", "Lingering Water Bottle");
        translations.put("item.minecraft.splash_potion.effect.awkward", "Awkward Splash Potion");
        translations.put("item.minecraft.lingering_potion.effect.mundane", "Mundane Lingering Potion");
        translations.put("item.minecraft.tipped_arrow.effect.empty", "Uncraftable Tipped Arrow");
        translations.put("item.minecraft.sign", "Sign");
        translations.put("item.minecraft.angler_pottery_sherd", "Angler Pottery Sherd");
        translations.put("item.minecraft.resin_clump", "Resin Clump");

        Map<String, String> expected = new LinkedHashMap<>();
        expected.put("item.dye.black_new.name", "Black Dye");
        expected.put("item.golden_apple.name", "Golden Apple");
        expected.put("item.appleEnchanted.name", "Enchanted Golden Apple");
        expected.put("item.boat.oak.name", "Oak Boat");
        expected.put("item.cooked_beef.name", "Steak");
        expected.put("item.black_bundle", "Black Bundle");
        expected.put("item.record.name", "Music Disc");
        expected.put("item.record_5.desc", "Samuel Åberg - 5");
        expected.put("item.spawn_egg.entity.cow.name", "Cow Spawn Egg");
        expected.put("item.spawn_egg.entity.evocation_illager.name", "Evoker Spawn Egg");
        expected.put("item.fireworksCharge.blue", "Blue");
        expected.put("tipped_arrow.effect.awkward", "Tipped Arrow");
        expected.put("tipped_arrow.effect.moveSpeed", "Arrow of Swiftness");
        expected.put("potion.fireResistance.name", "Potion of Fire Resistance");
        expected.put("potion.fireResistance.splash.name", "Splash Potion of Fire Resistance");
        expected.put("potion.emptyPotion.linger.name", "Lingering Water Bottle");
        expected.put("potion.awkward.splash.name", "Awkward Splash Potion");
        expected.put("potion.mundane.linger.name", "Mundane Lingering Potion");
        expected.put("tipped_arrow.effect.empty", "Uncraftable Tipped Arrow");
        expected.put("tile.standing_sign.name", "Sign");
        expected.put("item.angler_pottery_sherd.name", "Angler Pottery Sherd");
        expected.put("tile.resin_clump.name", "Resin Clump");

        assertEquals(expected, convert("en_us", translations).strings());
    }

    @Test
    void convertsBlockKeyVariants() throws Exception {
        Map<String, String> translations = new LinkedHashMap<>();
        translations.put("block.minecraft.white_wool", "White Wool");
        translations.put("block.minecraft.light_gray_wool", "Light Gray Wool");
        translations.put("block.minecraft.oak_planks", "Oak Planks");
        translations.put("block.minecraft.dark_oak_log", "Dark Oak Log");
        translations.put("block.minecraft.grass_block", "Grass Block");
        translations.put("block.minecraft.short_grass", "Short Grass");
        translations.put("block.minecraft.white_bed", "White Bed");
        translations.put("block.minecraft.cobblestone_slab", "Cobblestone Slab");
        translations.put("block.minecraft.anvil", "Anvil");
        translations.put("block.minecraft.comparator", "Redstone Comparator");
        translations.put("block.minecraft.repeater", "Redstone Repeater");
        translations.put("block.minecraft.banner.border.black", "Black Bordure");
        translations.put("block.minecraft.oak_sign", "Oak Sign");
        translations.put("block.minecraft.crimson_wall_sign", "Crimson Wall Sign");
        translations.put("block.minecraft.oak_wall_sign", "Oak Wall Sign");
        translations.put("block.minecraft.black_glazed_terracotta", "Black Glazed Terracotta");
        translations.put("block.minecraft.acacia_leaves", "Acacia Leaves");
        translations.put("block.minecraft.black_banner", "Black Banner");
        translations.put("block.minecraft.white_banner", "White Banner");

        Map<String, String> expected = new LinkedHashMap<>();
        expected.put("tile.wool.white.name", "White Wool");
        expected.put("tile.wool.silver.name", "Light Gray Wool");
        expected.put("tile.planks.oak.name", "Oak Planks");
        expected.put("tile.log.big_oak.name", "Dark Oak Log");
        expected.put("tile.grass.name", "Grass Block");
        expected.put("tile.tallgrass.grass.name", "Short Grass");
        expected.put("item.bed.white.name", "White Bed");
        expected.put("tile.stone_slab.cobble.name", "Cobblestone Slab");
        expected.put("tile.anvil.name", "Anvil");
        expected.put("item.comparator.name", "Redstone Comparator");
        expected.put("item.repeater.name", "Redstone Repeater");
        expected.put("item.banner.border.black", "Black Bordure");
        expected.put("item.sign.name", "Oak Sign");
        expected.put("tile.standing_sign.name", "Oak Sign");
        expected.put("tile.crimson_wall_sign.name", "Crimson Wall Sign");
        expected.put("tile.wall_sign.name", "Oak Wall Sign");
        expected.put("tile.glazedTerracotta.black.name", "Black Glazed Terracotta");
        expected.put("tile.glazedTerracottaBlack.name", "Black Glazed Terracotta");
        expected.put("tile.leaves.acacia.name", "Acacia Leaves");
        expected.put("tile.leaves2.acacia.name", "Acacia Leaves");
        expected.put("item.banner.black.name", "Black Banner");
        expected.put("tile.standing_banner.black.name", "Black Banner");
        expected.put("item.banner.white.name", "White Banner");
        expected.put("tile.standing_banner.white.name", "White Banner");

        assertEquals(expected, convert("en_us", translations).strings());
    }

    @Test
    void convertsEntityEffectAndEnchantmentNames() throws Exception {
        Map<String, String> translations = new LinkedHashMap<>();
        translations.put("entity.minecraft.zombified_piglin", "Zombified Piglin");
        translations.put("entity.minecraft.villager", "Villager");
        translations.put("effect.minecraft.speed", "Speed");
        translations.put("effect.minecraft.freezing", "Freezing");
        translations.put("enchantment.minecraft.sharpness", "Sharpness");
        translations.put("enchantment.minecraft.aqua_affinity", "Aqua Affinity");

        Map<String, String> expected = new LinkedHashMap<>();
        expected.put("entity.zombie_pigman.name", "Zombified Piglin");
        expected.put("entity.villager.name", "Villager");
        expected.put("entity.villager_v2.name", "Villager");
        expected.put("potion.moveSpeed", "Speed");
        expected.put("effect.freezing", "Freezing");
        expected.put("potion.freezing", "Freezing");
        expected.put("enchantment.damage.all", "Sharpness");
        expected.put("enchantment.waterWorker", "Aqua Affinity");

        assertEquals(expected, convert("en_us", translations).strings());
    }

    @Test
    void collapsesJavaKeysThatShareABedrockTarget() throws Exception {
        Map<String, String> translations = new LinkedHashMap<>();
        translations.put("item.minecraft.brewing_stand", "Brewing Stand");
        translations.put("block.minecraft.brewing_stand", "Brewing Stand");
        translations.put("item.minecraft.music_disc_11", "Music Disc");
        translations.put("item.minecraft.music_disc_13", "Music Disc");

        assertEquals(Map.of(
                "item.brewing_stand.name", "Brewing Stand",
                "item.record.name", "Music Disc"
        ), convert("en_us", translations).strings());
    }

    @Test
    void leavesUnmappedAndNonVanillaKeysAlone() throws Exception {
        Map<String, String> translations = new LinkedHashMap<>();
        translations.put("item.examplemod.ruby", "Ruby");
        translations.put("block.examplemod.ore", "Ruby Ore");
        translations.put("subtitles.entity.zombie.ambient", "Zombie groans");
        translations.put("gui.done", "Done");
        translations.put("block.minecraft.bed.no_sleep", "You can sleep only at night or during thunderstorms");
        translations.put("item.minecraft.debug_stick.empty", "%s has no properties");
        translations.put("item.minecraft.new_item", "New Item");
        translations.put("block.minecraft.new_block", "New Block");
        translations.put("entity.minecraft.new_entity", "New Entity");
        translations.put("block.minecraft.redstone_wire", "Redstone Wire");
        translations.put("item.minecraft.new_item.extra", "Not a content key");
        // tile.grass.name is already the target of block.minecraft.grass_block, so the
        // legacy block.minecraft.grass key must not override it.
        translations.put("block.minecraft.grass", "Grass");
        // These descriptions were moved to jukebox_song.minecraft.* keys.
        translations.put("item.minecraft.music_disc_lava_chicken.desc", "Hyper Potions - Lava Chicken");
        translations.put("item.minecraft.music_disc_tears.desc", "Amos Roddy - Tears");

        BedrockLanguage language = convert("en_us", translations);

        assertEquals(translations, language.strings());
    }

    @Test
    void convertsJukeboxSongDescriptions() throws Exception {
        List<String> songs = List.of(
                "11", "13", "5", "blocks", "bounce", "cat", "chirp", "creator",
                "creator_music_box", "far", "flurry", "lava_chicken", "mall",
                "mellohi", "otherside", "pigstep", "precipice", "relic", "stal",
                "strad", "tears", "wait", "ward"
        );

        Map<String, String> translations = new LinkedHashMap<>();
        Map<String, String> expected = new LinkedHashMap<>();
        for (String song : songs) {
            String description = "Description for " + song;
            translations.put("jukebox_song.minecraft." + song, description);
            expected.put("item.record_" + song + ".desc", description);
        }

        assertEquals(expected, convert("en_us", translations).strings());
    }

    @Test
    void convertsLanguageKeysAndFormattingPlaceholders() throws Exception {
        Map<String, String> translations = new LinkedHashMap<>();
        translations.put("item.minecraft.rabbit_hide", "Rabbits: %d, %1$s of %2$d");
        translations.put("gui.example", "100%% complete: %s");

        BedrockLanguage language = convert("no_no", translations);

        assertEquals("nb_no", language.language());
        assertEquals(Map.of(
                "item.rabbit_hide.name", "Rabbits: %s, %1 of %2$d",
                "gui.example", "100%% complete: %s"
        ), language.strings());
    }

    @Test
    void doesNotModifyTheInputTranslations() throws Exception {
        Map<String, String> translations = new LinkedHashMap<>();
        translations.put("item.minecraft.rabbit_hide", "Rabbits: %d");
        Map<String, String> original = Map.copyOf(translations);

        convert("en_us", translations);

        assertEquals(original, translations);
    }

    private static BedrockLanguage convert(String languageKey, Map<String, String> translations) throws Exception {
        Language language = Language.language(Key.key("minecraft", languageKey), translations);
        return LangConverter.INSTANCE.convert(language, new ConversionContext("test", new DefaultLogListener()));
    }
}
