package com.example.droneforge.utils;

import android.content.Context;
import android.os.Environment;

import com.example.droneforge.model.Build;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

public class FileHelper {

    private final Context context;

    public FileHelper(Context context) {
        this.context = context.getApplicationContext();
    }

    public File writeInternalReport(String fileName, String report) throws IOException {
        try (FileOutputStream outputStream =
                     context.openFileOutput(fileName, Context.MODE_PRIVATE)) {
            outputStream.write(report.getBytes(StandardCharsets.UTF_8));
            outputStream.flush();
        }
        return new File(context.getFilesDir(), fileName);
    }

    public String readInternalReport(String fileName) throws IOException {
        StringBuilder report = new StringBuilder();
        try (FileInputStream inputStream = context.openFileInput(fileName);
             InputStreamReader reader = new InputStreamReader(inputStream, StandardCharsets.UTF_8)) {
            char[] buffer = new char[1024];
            int readCount;
            while ((readCount = reader.read(buffer)) != -1) {
                report.append(buffer, 0, readCount);
            }
        }
        return report.toString();
    }

    public File saveExternalCopy(String fileName, String report) throws IOException {
        File externalDirectory = context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS);
        if (externalDirectory == null) {
            throw new IOException("Внешняя app-specific папка недоступна на этом устройстве.");
        }
        if (!externalDirectory.exists() && !externalDirectory.mkdirs()) {
            throw new IOException("Не удалось создать папку для внешнего отчёта.");
        }
        if (!externalDirectory.isDirectory()) {
            throw new IOException("Путь для внешнего отчёта не является папкой.");
        }

        File reportFile = new File(externalDirectory, fileName);
        try (FileOutputStream outputStream = new FileOutputStream(reportFile)) {
            outputStream.write(report.getBytes(StandardCharsets.UTF_8));
            outputStream.flush();
        }
        return reportFile;
    }
}
