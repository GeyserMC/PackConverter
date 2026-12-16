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

import org.geysermc.pack.converter.util.JsonMappings;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Maps Java Edition translation keys to the keys Bedrock Edition uses for the same content.
 *
 * <p>The mapping in {@code mappings/languages.json} is generated from the English language
 * files of both editions. Item, block, entity, effect and enchantment keys are matched by
 * their English value; when multiple Bedrock keys share that value, the key whose path most
 * closely resembles the Java identifier is preferred. Some Java keys map to multiple Bedrock
 * keys because Bedrock keeps both legacy and flattened variants of the same name.</p>
 */
final class LanguageKeyMapper {
    private static final Map<String, List<String>> MAPPINGS = loadMappings();
    private static final Set<String> MAPPED_TARGETS = collectTargets();

    private LanguageKeyMapper() {
    }

    /**
     * Returns the Bedrock keys for the given Java key, or {@code null} if the key is not
     * part of the generated mapping.
     */
    static @Nullable List<String> map(String javaKey) {
        return MAPPINGS.get(javaKey);
    }

    /**
     * Checks if the given key is the target of a mapping. Such keys should not be guessed
     * as fallback targets for unrelated Java keys.
     */
    static boolean isMappedTarget(String key) {
        return MAPPED_TARGETS.contains(key);
    }

    private static Map<String, List<String>> loadMappings() {
        Map<String, List<String>> mappings = new HashMap<>();
        for (Map.Entry<String, List<String>> entry : JsonMappings.getMapping("languages").entrySet()) {
            mappings.put(entry.getKey(), entry.getValue());
        }
        return Map.copyOf(mappings);
    }

    private static Set<String> collectTargets() {
        Set<String> targets = new HashSet<>();
        MAPPINGS.values().forEach(targets::addAll);
        return Set.copyOf(targets);
    }
}
