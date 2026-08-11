package com.hr.documents;

public class DocumentExporter {
    private final boolean watermark;
    private final boolean encrypt;
    private final boolean compress;

    public DocumentExporter(boolean watermark, boolean encrypt, boolean compress) {
        this.watermark = watermark;
        this.encrypt = encrypt;
        this.compress = compress;
    }

    public DocumentContent export(ExportRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("request is required");
        }
        DocumentContent content = DocumentContent.ofText(
                request.getDocumentTitle() + "\n" + request.getBodyText());

        if (watermark) {
            content = applyWatermark(content, request.getEmployeeId());
        }
        if (encrypt) {
            content = applyEncryption(content);
        }
        if (compress) {
            content = applyCompression(content);
        }
        return content;
    }

    protected DocumentContent applyWatermark(DocumentContent content, String employeeId) {
        return content.appendMarker("[WM:" + employeeId + "]");
    }

    protected DocumentContent applyEncryption(DocumentContent content) {
        return content.prependMarker("[ENC]").appendMarker("[/ENC]");
    }

    protected DocumentContent applyCompression(DocumentContent content) {
        return content.prependMarker("[ZIP]").appendMarker("[/ZIP]");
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
