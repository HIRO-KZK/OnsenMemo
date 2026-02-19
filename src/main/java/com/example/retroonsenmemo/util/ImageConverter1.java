package com.example.retroonsenmemo.util;

import java.io.File;
import java.io.IOException;

public class ImageConverter1 {

    public static String convertHeicToJpeg(File heicFile) throws IOException, InterruptedException {
        String jpegPath = heicFile.getAbsolutePath().replace(".heic", ".jpg");

        ProcessBuilder pb = new ProcessBuilder("magick", heicFile.getAbsolutePath(), jpegPath);
        Process process = pb.start();
        int exitCode = process.waitFor();

        if (exitCode == 0) {
            return jpegPath;
        } else {
            throw new IOException("HEIC変換に失敗しました（exit code: " + exitCode + "）");
        }
    }
}