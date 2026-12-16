/*
 * Copyright (c) 2019-2025 GeyserMC. http://geysermc.org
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

import org.geysermc.pack.bedrock.resource.BedrockResourcePack;
import org.geysermc.pack.converter.pipeline.AssetCombiner;
import org.geysermc.pack.converter.pipeline.AssetConverter;
import org.geysermc.pack.converter.pipeline.CombineContext;
import org.geysermc.pack.converter.pipeline.ConversionContext;
import team.unnamed.creative.lang.Language;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

public class LangConverter implements AssetConverter<Language, BedrockLanguage>, AssetCombiner<BedrockLanguage> {
    public static final LangConverter INSTANCE = new LangConverter();

    private static final Pattern POSITIONAL_STRING_REPLACEMENT = Pattern.compile("%([0-9]+)\\$s");

    @Override
    public BedrockLanguage convert(Language language, ConversionContext context) throws Exception {
        Map<String, String> translations = language.translations();
        Map<String, String> strings = new LinkedHashMap<>();

        // Sort the keys so that keys which map to the same Bedrock key are resolved consistently.
        List<String> javaKeys = new ArrayList<>(translations.keySet());
        Collections.sort(javaKeys);

        for (String javaKey : javaKeys) {
            String value = convertValue(translations.get(javaKey));

            List<String> bedrockKeys = LanguageKeyMapper.map(javaKey);
            if (bedrockKeys == null) {
                bedrockKeys = fallbackKeys(javaKey);
            }

            for (String bedrockKey : bedrockKeys) {
                strings.putIfAbsent(bedrockKey, value);
            }
        }

        String languageKey = language.key().value();

        // Convert the language key to the Bedrock equivalent
        if (languageKey.equals("no_no")) {
            languageKey = "nb_no";
        }

        return new BedrockLanguage(languageKey, strings);
    }

    private static String convertValue(String value) {
        // Replace %d with %s
        value = value.replace("%d", "%s");

        // Replace `%x$s` with `%x`
        return POSITIONAL_STRING_REPLACEMENT.matcher(value).replaceAll("%$1");
    }

    /**
     * Returns the Bedrock key to use for a Java key that is not covered by the generated
     * mapping. Vanilla item, block and entity keys added after the mapping was generated
     * are converted to their simplest Bedrock equivalent. Everything else is left alone.
     */
    private static List<String> fallbackKeys(String javaKey) {
        String javaId;
        String bedrockPrefix;

        if (javaKey.startsWith("item.minecraft.")) {
            javaId = javaKey.substring("item.minecraft.".length());
            bedrockPrefix = "item.";
        } else if (javaKey.startsWith("block.minecraft.")) {
            javaId = javaKey.substring("block.minecraft.".length());
            bedrockPrefix = "tile.";
        } else if (javaKey.startsWith("entity.minecraft.")) {
            javaId = javaKey.substring("entity.minecraft.".length());
            bedrockPrefix = "entity.";
        } else {
            return List.of(javaKey);
        }

        // Keys with additional path elements (e.g. tooltips or potion effects) need an
        // explicit mapping and are not handled by the fallback.
        if (javaId.isEmpty() || javaId.indexOf('.') >= 0) {
            return List.of(javaKey);
        }

        String bedrockKey = bedrockPrefix + javaId + ".name";
        if (LanguageKeyMapper.isMappedTarget(bedrockKey)) {
            // Do not let an unmapped or legacy Java key override content that is already
            // mapped from its canonical Java key.
            return List.of(javaKey);
        }

        return List.of(bedrockKey);
    }

    @Override
    public void include(BedrockResourcePack pack, List<BedrockLanguage> languages, CombineContext context) {
        Map<String, Map<String, String>> merged = new HashMap<>();

        for (BedrockLanguage language : languages) {
            Map<String, String> mergedLanguage = merged.computeIfAbsent(language.language(), name -> new HashMap<>());
            for (Map.Entry<String, String> entry : language.strings().entrySet()) {
                if (mergedLanguage.containsKey(entry.getKey())) {
                    context.warn("Conflicting language string " + entry.getKey() + "!");
                    continue;
                }
                mergedLanguage.put(entry.getKey(), entry.getValue());
            }
        }

        merged.forEach(pack::addLanguage);
    }
}
