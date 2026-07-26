package com.ibra.util;

import java.io.*;
import java.nio.file.*;

public class ToolExtractor {

    private static final Path TOOL_DIR =
            Paths.get(System.getProperty("java.io.tmpdir"),
                    "youtube-downloader-tools");


    public static String getYtDlp() throws IOException {
        extract("tools/yt-dlp.exe");
        return TOOL_DIR.resolve("yt-dlp.exe").toString();
    }


    public static String getFfmpegDir() throws IOException {
        extract("tools/ffmpeg.exe");
        extract("tools/ffprobe.exe");

        return TOOL_DIR.toString();
    }


    private static void extract(String resource)
            throws IOException {


        if (!Files.exists(TOOL_DIR)) {
            Files.createDirectories(TOOL_DIR);
        }


        String filename =
                Paths.get(resource)
                        .getFileName()
                        .toString();


        Path destination =
                TOOL_DIR.resolve(filename);


        if (Files.exists(destination)) {
            return;
        }


        try(InputStream input =
                    ToolExtractor.class
                            .getClassLoader()
                            .getResourceAsStream(resource)) {


            if(input == null) {
                throw new FileNotFoundException(
                        "Impossible de trouver : "
                                + resource
                );
            }


            Files.copy(
                    input,
                    destination,
                    StandardCopyOption.REPLACE_EXISTING
            );

        }
    }
}