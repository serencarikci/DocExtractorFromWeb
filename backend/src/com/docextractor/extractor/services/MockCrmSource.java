package com.docextractor.extractor.services;

import com.docextractor.model.Doc;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public final class MockCrmSource {

    private MockCrmSource() {
    }

    public static List<Doc> discover(String resourceType, String resourceId) {
        List<Doc> docs = new ArrayList<Doc>();
        if (!"contact".equalsIgnoreCase(resourceType)) {
            return docs;
        }

        docs.add(meta("doc-1", resourceType, resourceId, "sample-contract.pdf", "application/pdf"));
        docs.add(meta("doc-2", resourceType, resourceId, "customer-notes.txt", "text/plain"));
        docs.add(meta("doc-3", resourceType, resourceId, "account-summary.csv", "text/csv"));
        docs.add(meta("doc-4", resourceType, resourceId, "profile.json", "application/json"));
        docs.add(meta("doc-5", resourceType, resourceId, "sample-image.png", "image/png"));
        return docs;
    }

    public static byte[] loadContent(String filename) throws Exception {
        String resource = "sample-files/" + filename;
        InputStream in = Thread.currentThread().getContextClassLoader().getResourceAsStream(resource);
        if (in == null) {
            return ("demo-content-for-" + filename).getBytes("UTF-8");
        }
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[4096];
            int read;
            while ((read = in.read(buffer)) != -1) {
                out.write(buffer, 0, read);
            }
            return out.toByteArray();
        } finally {
            in.close();
        }
    }

    private static Doc meta(String id, String resourceType, String resourceId, String name, String contentType) {
        Doc doc = new Doc();
        doc.setId(id);
        doc.setResourceType(resourceType);
        doc.setResourceId(resourceId);
        doc.setCreatorId("creator-1");
        doc.setName(name);
        doc.setContentType(contentType);
        doc.setSize(0L);
        doc.setDownloadUrl("mock://download/" + id);
        doc.setCreatedAt("2024-01-15T10:15:30Z");
        doc.setUpdatedAt("2024-01-15T10:15:30Z");
        return doc;
    }
}
