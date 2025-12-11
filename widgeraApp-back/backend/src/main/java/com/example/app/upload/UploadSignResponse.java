package com.example.app.upload;

public class UploadSignResponse {
    private final String uploadUrl;
    private final String finalUrl;
    private final boolean duplicate;

    public UploadSignResponse(String uploadUrl, String finalUrl, boolean duplicate) {
        this.uploadUrl = uploadUrl;
        this.finalUrl = finalUrl;
        this.duplicate = duplicate;
    }

    public String getUploadUrl() {
        return uploadUrl;
    }

    public String getFinalUrl() {
        return finalUrl;
    }

    public boolean isDuplicate() {
        return duplicate;
    }
}

