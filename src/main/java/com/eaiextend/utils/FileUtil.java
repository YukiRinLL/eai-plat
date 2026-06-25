package com.eaiextend.utils;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Base64;

/**
 * 文件工具类
 */
public class FileUtil {

    public static byte[] readFileBytes(String filePath) throws IOException {
        return Files.readAllBytes(Paths.get(filePath));
    }

    public static String readFileContent(String filePath) throws IOException {
        return new String(readFileBytes(filePath));
    }

    public static void writeFile(String filePath, byte[] content) throws IOException {
        Path path = Paths.get(filePath);
        Files.write(path, content);
    }

    public static void writeFile(String filePath, String content) throws IOException {
        writeFile(filePath, content.getBytes());
    }

    public static String fileToBase64(String filePath) throws IOException {
        byte[] fileBytes = readFileBytes(filePath);
        return Base64.getEncoder().encodeToString(fileBytes);
    }

    public static void base64ToFile(String base64Content, String filePath) throws IOException {
        byte[] fileBytes = Base64.getDecoder().decode(base64Content);
        writeFile(filePath, fileBytes);
    }

    public static boolean deleteFile(String filePath) {
        return new File(filePath).delete();
    }

    public static boolean exists(String filePath) {
        return Files.exists(Paths.get(filePath));
    }

    public static long getFileSize(String filePath) throws IOException {
        return Files.size(Paths.get(filePath));
    }
}