package com.docextractor.util;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

public class Handler {

    public InputStream readFile(String path) throws IOException {
        return new FileInputStream(path);
    }

    public void writeStreamToFile(InputStream input, File target) throws IOException {
        File parent = target.getParentFile();
        if (parent != null && !parent.exists() && !parent.mkdirs()) {
            throw new IOException("Unable to create directory: " + parent.getAbsolutePath());
        }
        OutputStream output = null;
        try {
            output = new FileOutputStream(target);
            byte[] buffer = new byte[8192];
            int read;
            while ((read = input.read(buffer)) != -1) {
                output.write(buffer, 0, read);
            }
            output.flush();
        } finally {
            if (output != null) {
                output.close();
            }
        }
    }

    public void copyClasspathResource(String resourceName, File target) throws IOException {
        InputStream input = Thread.currentThread().getContextClassLoader().getResourceAsStream(resourceName);
        if (input == null) {
            throw new IOException("Classpath resource not found: " + resourceName);
        }
        try {
            writeStreamToFile(input, target);
        } finally {
            input.close();
        }
    }
}
