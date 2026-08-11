package com.hr.documents;

public class HrExportService {
    public DocumentContent export(ExportRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("request is required");
        }

        DocumentExporter exporter;
        if (!request.isWatermark() && !request.isEncrypt() && !request.isCompress()) {
            exporter = new PlainExport();
        } else if (request.isWatermark() && !request.isEncrypt() && !request.isCompress()) {
            exporter = new WatermarkedExport();
        } else if (!request.isWatermark() && request.isEncrypt() && !request.isCompress()) {
            exporter = new EncryptedExport();
        } else if (!request.isWatermark() && !request.isEncrypt() && request.isCompress()) {
            exporter = new CompressedExport();
        } else if (request.isWatermark() && request.isEncrypt() && !request.isCompress()) {
            exporter = new WatermarkedEncryptedExport();
        } else if (request.isWatermark() && !request.isEncrypt() && request.isCompress()) {
            exporter = new WatermarkedCompressedExport();
        } else if (!request.isWatermark() && request.isEncrypt() && request.isCompress()) {
            exporter = new EncryptedCompressedExport();
        } else if (request.isWatermark() && request.isEncrypt() && request.isCompress()) {
            exporter = new WatermarkedEncryptedCompressedExport();
        } else {
            exporter = new DocumentExporter(
                    request.isWatermark(), request.isEncrypt(), request.isCompress());
        }

        return exporter.export(request);
    }

    public DocumentContent exportWithFlags(ExportRequest request) {
        DocumentExporter exporter = new DocumentExporter(
                request.isWatermark(), request.isEncrypt(), request.isCompress());
        return exporter.export(request);
    }
}
