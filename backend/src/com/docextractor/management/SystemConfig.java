package com.docextractor.management;

public class SystemConfig {

    private long httpConnectTimeout = 10000L;
    private long httpReadTimeout = 30000L;
    private String containerName = "weblogic";
    private String documentsRoot = "Documents";
    private long maxFileSizeBytes = 52428800L;
    private String sourceProvider = "mock";
    private String storageProvider = "local";
    private boolean mockEnabled = true;
    private String zendeskSellBaseUrl = "https://api.example.invalid";
    private String zendeskSellApiToken = "";
    private String googleDriveCredentialsPath = "";
    private String googleDriveRootFolderId = "";
    private String defaultResourceType = "contact";
    private String defaultResourceId = "10002";
    private String defaultTargetFolder = "demo-contact-10002";
    private boolean logRequest = true;

    public long getHttpConnectTimeout() {
        return httpConnectTimeout;
    }

    public long getHttpReadTimeout() {
        return httpReadTimeout;
    }

    public String getContainerName() {
        return containerName;
    }

    public String getDocumentsRoot() {
        return documentsRoot;
    }

    public long getMaxFileSizeBytes() {
        return maxFileSizeBytes;
    }

    public String getSourceProvider() {
        return sourceProvider;
    }

    public String getStorageProvider() {
        return storageProvider;
    }

    public boolean isMockEnabled() {
        return mockEnabled;
    }

    public String getZendeskSellBaseUrl() {
        return zendeskSellBaseUrl;
    }

    public String getZendeskSellApiToken() {
        return zendeskSellApiToken;
    }

    public String getGoogleDriveCredentialsPath() {
        return googleDriveCredentialsPath;
    }

    public String getGoogleDriveRootFolderId() {
        return googleDriveRootFolderId;
    }

    public String getDefaultResourceType() {
        return defaultResourceType;
    }

    public String getDefaultResourceId() {
        return defaultResourceId;
    }

    public String getDefaultTargetFolder() {
        return defaultTargetFolder;
    }

    public boolean isLogRequest() {
        return logRequest;
    }
}
