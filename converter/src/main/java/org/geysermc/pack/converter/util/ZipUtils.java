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

package org.geysermc.pack.converter.util;

import org.geysermc.pack.converter.PackConverter;

import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * Adjusted ZipUtils class to better suit the usage
 * From https://stackoverflow.com/a/15970455/5299903
 */
public class ZipUtils {
    private static final int ZIP_BATCH_SIZE = 64;

    private final List <String> fileList = new ArrayList<>();
    private final PackConverter packConverter;
    private final File sourceFolder;

    public ZipUtils(PackConverter packConverter, File sourceFolder) {
        this.packConverter = packConverter;
        this.sourceFolder = sourceFolder;
    }

    public void zipIt(LogListener listener, String zipFile) {
        listener.debug("Output to zip " + zipFile);

        // Opening files is the slow part (especially on Windows), so read them in parallel and write sequentially.
        // Batched so only a few files are held in memory at once.
        try (ZipOutputStream zos = new ZipOutputStream(new BufferedOutputStream(new FileOutputStream(zipFile), 1 << 16))) {
            for (int start = 0; start < this.fileList.size(); start += ZIP_BATCH_SIZE) {
                List<String> batch = this.fileList.subList(start, Math.min(start + ZIP_BATCH_SIZE, this.fileList.size()));
                List<byte[]> contents = batch.parallelStream().map(file -> {
                    try {
                        return Files.readAllBytes(sourceFolder.toPath().resolve(file));
                    } catch (IOException e) {
                        throw new UncheckedIOException(e);
                    }
                }).toList();

                for (int i = 0; i < batch.size(); i++) {
                    listener.debug("File added " + batch.get(i));
                    zos.putNextEntry(new ZipEntry(batch.get(i)));
                    zos.write(contents.get(i));
                    zos.closeEntry();
                }
            }
            listener.debug("Folder successfully compressed");
        } catch (IOException | UncheckedIOException ex) {
            ex.printStackTrace();
        }
    }

    public void generateFileList() {
        generateFileList(sourceFolder);
    }

    public void generateFileList(File node) {
        // Add file only
        if (node.isFile()) {
            fileList.add(generateZipEntry(node.getAbsolutePath()));
        }

        if (node.isDirectory()) {
            String[] subNote = node.list();
            for (String filename : subNote) {
                generateFileList(new File(node, filename));
            }
        }
    }

    private String generateZipEntry(String file) {
        return file.substring(sourceFolder.getAbsolutePath().length() + 1).replace(File.separatorChar, '/');
    }

    public static void openFileSystem(Path input, boolean compressed, PathConsumer inputConsumer) throws IOException {
        if (compressed) {
            try (FileSystem compressedFileSystem = FileSystems.newFileSystem(input, Collections.emptyMap())) {
                inputConsumer.accept(compressedFileSystem.getPath("/"));
            }
        } else {
            inputConsumer.accept(input);
        }
    }

    public interface PathConsumer {

        void accept(Path path) throws IOException;
    }
}
