/*
 * Copyright (c) 2019-2023 GeyserMC. http://geysermc.org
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

package org.geysermc.pack.converter;

import org.apache.commons.io.file.PathUtils;
import org.geysermc.pack.bedrock.resource.BedrockResourcePack;
import org.geysermc.pack.converter.pipeline.ConverterPipeline;
import org.geysermc.pack.converter.util.DefaultLogListener;
import org.geysermc.pack.converter.util.LogListener;
import org.geysermc.pack.converter.util.NioDirectoryFileTreeReader;
import org.geysermc.pack.converter.util.VanillaPackProvider;
import org.geysermc.pack.converter.util.ZipUtils;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import team.unnamed.creative.ResourcePack;
import team.unnamed.creative.serialize.minecraft.MinecraftResourcePackReader;

import javax.imageio.ImageIO;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.stream.Stream;

/**
 * Handles the conversion of a resource pack.
 */
public final class PackConverter {
    private Path input;
    private Path output;
    private String packName;

    private Path vanillaPackPath = Paths.get("vanilla-pack.zip");
    private String vanillaPackVersion;

    private String textureSubdirectory;

    private boolean compressed;
    private boolean enforcePackCheck = false;

    private BiConsumer<ResourcePack, BedrockResourcePack> postProcessor;

    private final List<ConverterPipeline<?, ?>> converters = new ArrayList<>();

    private Path tmpDir;

    private PackageHandler packageHandler = PackageHandler.ZIP;
    private LogListener logListener = new DefaultLogListener();

    /**
     * Gets the subdirectory used for textures in the converted
     * resource pack.
     * <p>
     * This option is only necessary for non-vanilla resource packs.
     *
     * @return the texture subdirectory
     */
    @Nullable
    public String textureSubdirectory() {
        return this.textureSubdirectory;
    }

    /**
     * Sets the input (Java Edition) pack location.
     *
     * @param input the input pack location
     * @return this instance
     */
    public PackConverter input(@NotNull Path input) {
        return this.input(input, true);
    }

    /**
     * Sets the input (Java Edition) pack location.
     * <p>
     * Set {@code compressed} to {@code true} if the input pack is
     * compressed, {@code false} otherwise.
     *
     * @param input the input pack location
     * @param compressed whether the input pack is compressed
     * @return this instance
     */
    public PackConverter input(@NotNull Path input, boolean compressed) {
        this.input = input;
        this.compressed = compressed;
        return this;
    }

    /**
     * Sets the output (Bedrock Edition) pack location.
     *
     * @param output the output pack location
     * @return this instance
     */
    public PackConverter output(@NotNull Path output) {
        this.output = output;
        return this;
    }

    /**
     * Sets the output (Bedrock Edition) pack name.
     *
     * @param packName the output pack name
     * @return this instance
     */
    public PackConverter packName(@Nullable String packName) {
        this.packName = packName;
        return this;
    }

    /**
     * Gets the output (Bedrock Edition) pack name.
     *
     * @return the pack name
     */
    public @NotNull String packName() {
        if (packName == null || packName.isBlank()) return input.getFileName().toString().replaceFirst("[.][^.]+$", "");

        return packName;
    }

    /**
     * Sets the path where the vanilla pack is downloaded to
     *
     * @param vanillaPackPath the vanilla pack location
     * @return this instance
     */
    public PackConverter vanillaPackPath(@NotNull Path vanillaPackPath) {
        this.vanillaPackPath = vanillaPackPath;
        return this;
    }

    /**
     * Gets the Minecraft version the vanilla pack is downloaded from.
     *
     * @return the vanilla pack version
     */
    public @NotNull String vanillaPackVersion() {
        if (vanillaPackVersion == null || vanillaPackVersion.isBlank()) return VanillaPackProvider.DEFAULT_VERSION;

        return vanillaPackVersion;
    }

    /**
     * Sets the Minecraft version the vanilla pack is downloaded from.
     *
     * @param vanillaPackVersion the Minecraft version to use
     * @return this instance
     */
    public PackConverter vanillaPackVersion(@Nullable String vanillaPackVersion) {
        this.vanillaPackVersion = vanillaPackVersion;
        return this;
    }

    /**
     * Sets the texture subdirectory.
     * <p>
     * This option is only necessary for non-vanilla resource packs.
     *
     * @param textureSubdirectory the texture subdirectory
     * @return this instance
     */
    public PackConverter textureSubdirectory(@NotNull String textureSubdirectory) {
        this.textureSubdirectory = textureSubdirectory;
        return this;
    }

    /**
     * Sets if PackConverter should enforce a check for `pack.mcmeta` in the input.
     *
     * @param enforcePackCheck whether the check should be done
     * @return this instance
     */
    public PackConverter enforcePackCheck(boolean enforcePackCheck) {
        this.enforcePackCheck = enforcePackCheck;
        return this;
    }

    /**
     * Adds a converter to the converter list.
     *
     * @param converter the converter to add
     * @return this instance
     */
    public PackConverter converter(@NotNull ConverterPipeline<?, ?> converter) {
        this.converters.add(converter);
        return this;
    }

    /**
     * Adds a list of converters to the converter list.
     *
     * @param converters the converters to add
     * @return this instance
     */
    public PackConverter converters(@NotNull List<? extends ConverterPipeline<?, ?>> converters) {
        this.converters.addAll(converters);
        return this;
    }

    /**
     * Sets the log listener for displaying conversion information.
     *
     * @param logListener the log listener
     * @return this instance
     */
    public PackConverter logListener(@NotNull LogListener logListener) {
        this.logListener = logListener;
        return this;
    }

    /**
     * Sets the handler used to package the resource pack. By default,
     * the resource pack is zipped, but this can be changed to a different
     * handler through this method.
     *
     * @param packageHandler the package handler
     * @return this instance
     */
    public PackConverter packageHandler(@NotNull PackageHandler packageHandler) {
        this.packageHandler = packageHandler;
        return this;
    }

    /**
     * Sets the post processor for the converted resource pack.
     * <p>
     * This is called after the pack conversion is complete, but
     * before the pack is packaged.
     *
     * @param postProcessor the post processor
     * @return this instance
     */
    public PackConverter postProcessor(@NotNull BiConsumer<ResourcePack, BedrockResourcePack> postProcessor) {
        this.postProcessor = postProcessor;
        return this;
    }

    /**
     * Convert all resources in the pack using the converters
     *
     * @return this instance
     * @throws IOException if an I/O error occurs
     */
    public PackConverter convert() throws IOException {
        if (this.input == null) {
            throw new NullPointerException("Input cannot be null");
        }

        if (this.output == null) {
            throw new NullPointerException("Output cannot be null");
        }

        if (this.vanillaPackPath == null) {
            throw new NullPointerException("Vanilla Pack Path cannot be null");
        }

        if (this.converters.isEmpty()) {
            throw new IllegalStateException("No converters have been added");
        }

        // Load any image plugins
        ImageIO.scanForPlugins();

        // Need to download the client jar, then use the
        // client jar to get the vanilla models and textures, so we can
        // ensure all parent models exist to convert them to Bedrock.
        VanillaPackProvider.create(this.vanillaPackPath, vanillaPackVersion(), this.logListener);

        ZipUtils.openFileSystem(this.input, this.compressed, input -> {
            if (this.enforcePackCheck && !Files.exists(input.resolve("pack.mcmeta"))) {
                logListener.error("Invalid Java Edition resource pack. No pack.mcmeta found.");
                return;
            }

            this.tmpDir = this.output.toAbsolutePath().getParent().resolve(this.output.getFileName() + "_mcpack/");

            ResourcePack javaResourcePack = this.compressed ? MinecraftResourcePackReader.minecraft().readFromZipFile(this.input) : MinecraftResourcePackReader.minecraft().read(NioDirectoryFileTreeReader.read(this.input));
            ResourcePack vanillaResourcePack = MinecraftResourcePackReader.minecraft().readFromZipFile(vanillaPackPath);
            BedrockResourcePack bedrockResourcePack = new BedrockResourcePack(this.tmpDir);

            int errors = converters.stream()
                    .mapToInt(converter -> converter.convert(javaResourcePack, Optional.of(vanillaResourcePack),
                            bedrockResourcePack, packName(), textureSubdirectory, logListener))
                    .sum();

            if (this.postProcessor != null) {
                this.postProcessor.accept(javaResourcePack, bedrockResourcePack);
            }

            bedrockResourcePack.export();

            if (errors > 0) {
                this.logListener.warn("Pack conversion completed with " + errors + " errors!");
            } else {
                this.logListener.info("Pack conversion completed successfully!");
            }
        });

        return this;
    }

    /**
     * Convert the temporary folder into the output zip
     *
     * @return this instance
     * @throws IOException if an I/O error occurs
     */
    public PackConverter pack() throws IOException {
        if (tmpDir == null || !Files.exists(this.tmpDir)) return this;

        this.logListener.info("Packaging pack...");

        this.packageHandler.pack(this, this.tmpDir, this.output, this.logListener);
        this.logListener.info("Packaged pack! Cleaning up...");

        this.cleanup();

        this.logListener.info("Pack converted.");

        return this;
    }

    /**
     * Remove the temporary folder generated by the converter.
     * <p>
     * Silently fails.
     */
    private void cleanup() {
        // Delete files in parallel first, deleting one at a time is slow on Windows
        try (Stream<Path> walk = Files.walk(tmpDir)) {
            walk.filter(Files::isRegularFile).toList().parallelStream().forEach(file -> {
                try {
                    Files.deleteIfExists(file);
                } catch (IOException ignored) {
                }
            });
        } catch (IOException ignored) {
        }

        try {
            PathUtils.delete(tmpDir);
        } catch (IOException ignored) {
        }
    }
}
