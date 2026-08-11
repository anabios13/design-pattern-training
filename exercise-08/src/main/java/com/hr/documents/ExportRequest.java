package com.hr.documents;

public class ExportRequest {
    private final String employeeId;
    private final String documentTitle;
    private final String bodyText;
    private final boolean watermark;
    private final boolean encrypt;
    private final boolean compress;

    public ExportRequest(
            String employeeId,
            String documentTitle,
            String bodyText,
            boolean watermark,
            boolean encrypt,
            boolean compress
    ) {
        if (employeeId == null || employeeId.isBlank()) {
            throw new IllegalArgumentException("employeeId is required");
        }
        if (documentTitle == null || documentTitle.isBlank()) {
            throw new IllegalArgumentException("documentTitle is required");
        }
        if (bodyText == null) {
            throw new IllegalArgumentException("bodyText is required");
        }
        this.employeeId = employeeId;
        this.documentTitle = documentTitle;
        this.bodyText = bodyText;
        this.watermark = watermark;
        this.encrypt = encrypt;
        this.compress = compress;
    }

    public String getEmployeeId() {
        return employeeId;
    }

    public String getDocumentTitle() {
        return documentTitle;
    }

    public String getBodyText() {
        return bodyText;
    }

    public boolean isWatermark() {
        return watermark;
    }

    public boolean isEncrypt() {
        return encrypt;
    }

    public boolean isCompress() {
        return compress;
    }
}
