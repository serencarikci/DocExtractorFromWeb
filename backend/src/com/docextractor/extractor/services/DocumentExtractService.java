package com.docextractor.extractor.services;

import com.docextractor.management.Admin;
import com.docextractor.management.SystemConfig;
import com.docextractor.management.log.AppLog;
import com.docextractor.model.Doc;
import com.docextractor.util.Handler;
import com.docextractor.util.ServiceException;
import com.docextractor.util.StringUtils;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.InputStream;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.List;

public class DocumentExtractService {

    private final SystemConfig config;
    private final Handler handler = new Handler();

    public DocumentExtractService(SystemConfig config) {
        this.config = config;
    }

    public List<Doc> extract(String resourceType, String resourceId, String targetFolder) throws Exception {
        if (StringUtils.isNullOrEmpty(resourceType) || StringUtils.isNullOrEmpty(resourceId)) {
            throw new ServiceException(-3, "resource_type and resource_id are required");
        }

        String provider = config.getSourceProvider();
        List<Doc> discovered;
        if ("mock".equalsIgnoreCase(provider)) {
            discovered = MockCrmSource.discover(resourceType, resourceId);
        } else if ("zendesk_sell".equalsIgnoreCase(provider)) {
            throw new ServiceException(-3, "zendesk_sell provider is configured but not enabled in this demo build");
        } else {
            throw new ServiceException(-3, "unsupported source_provider: " + provider);
        }

        File root = new File(Admin.getContextPathValue() + File.separator + config.getDocumentsRoot() + File.separator
                + sanitize(resourceType) + File.separator + sanitize(resourceId) + File.separator
                + sanitize(targetFolder));

        if (!root.exists() && !root.mkdirs()) {
            throw new ServiceException(-1, "unable to create documents folder");
        }

        List<Doc> result = new ArrayList<Doc>();
        for (Doc doc : discovered) {
            try {
                byte[] content = MockCrmSource.loadContent(doc.getName());
                if (content.length > config.getMaxFileSizeBytes()) {
                    doc.setStatus("FAILED");
                    doc.setErrorMessage("file too large");
                    AppLog.error("Document too large id={} name={} size={}", doc.getId(), doc.getName(),
                            Long.valueOf(content.length));
                    result.add(doc);
                    continue;
                }

                String safeName = sanitize(doc.getName());
                File target = new File(root, safeName);
                InputStream in = new ByteArrayInputStream(content);
                try {
                    handler.writeStreamToFile(in, target);
                } finally {
                    in.close();
                }

                doc.setSize(content.length);
                doc.setLocalPath(target.getAbsolutePath());
                doc.setChecksumSha256(sha256(content));
                doc.setDownloadUrl(null);
                doc.setStatus("COMPLETED");
                AppLog.debug("Document stored id={} path={}", doc.getId(), target.getAbsolutePath());
                result.add(doc);
            } catch (Exception ex) {
                doc.setStatus("FAILED");
                doc.setErrorMessage(ex.getMessage());
                AppLog.error("Document extract failed id=" + doc.getId(), ex);
                result.add(doc);
            }
        }
        return result;
    }

    public List<String> listLocalFiles() {
        File root = new File(Admin.getContextPathValue() + File.separator + config.getDocumentsRoot());
        List<String> files = new ArrayList<String>();
        collectFiles(root, files);
        return files;
    }

    private void collectFiles(File dir, List<String> files) {
        if (dir == null || !dir.exists()) {
            return;
        }
        File[] children = dir.listFiles();
        if (children == null) {
            return;
        }
        for (int i = 0; i < children.length; i++) {
            File child = children[i];
            if (child.isDirectory()) {
                collectFiles(child, files);
            } else {
                files.add(child.getAbsolutePath());
            }
        }
    }

    private static String sanitize(String value) {
        if (StringUtils.isNullOrEmpty(value)) {
            return "unnamed";
        }
        String cleaned = value.replace('\\', '/');
        int slash = cleaned.lastIndexOf('/');
        if (slash >= 0) {
            cleaned = cleaned.substring(slash + 1);
        }
        cleaned = cleaned.replaceAll("[^a-zA-Z0-9._\\- ]", "_");
        if (cleaned.contains("..") || cleaned.trim().isEmpty()) {
            return "unnamed";
        }
        return cleaned.trim();
    }

    private static String sha256(byte[] data) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] hash = digest.digest(data);
        StringBuilder sb = new StringBuilder(hash.length * 2);
        for (int i = 0; i < hash.length; i++) {
            String hex = Integer.toHexString(hash[i] & 0xff);
            if (hex.length() == 1) {
                sb.append('0');
            }
            sb.append(hex);
        }
        return sb.toString();
    }
}
