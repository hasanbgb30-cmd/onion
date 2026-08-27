package com.shimuappstudio.tubetask.models;

import android.net.Uri;

public class ScreenshotUpload {
    private Uri uri;
    private String base64;
    private String label;

    public ScreenshotUpload(String label) {
        this.label = label;
    }

    public Uri getUri() { return uri; }
    public void setUri(Uri uri) { this.uri = uri; }

    public String getBase64() { return base64; }
    public void setBase64(String base64) { this.base64 = base64; }

    public String getLabel() { return label; }
    public void setLabel(String label) { this.label = label; }
}