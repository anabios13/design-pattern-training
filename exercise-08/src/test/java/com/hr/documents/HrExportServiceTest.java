package com.hr.documents;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HrExportServiceTest {

    private HrExportService service;

    @BeforeEach
    void setUp() {
        service = new HrExportService();
    }

    @Test
    void plainExportHasNoMarkers() {
        DocumentContent content = service.export(new ExportRequest(
                "E-100", "Offer Letter", "Welcome aboard", false, false, false));

        String text = content.asUtf8();
        assertEquals("Offer Letter\nWelcome aboard", text);
        assertFalse(text.contains("[WM"));
        assertFalse(text.contains("[ENC]"));
        assertFalse(text.contains("[ZIP]"));
    }

    @Test
    void watermarkAlone() {
        DocumentContent content = service.export(new ExportRequest(
                "E-100", "Offer Letter", "Welcome aboard", true, false, false));

        assertEquals("Offer Letter\nWelcome aboard[WM:E-100]", content.asUtf8());
    }

    @Test
    void encryptAlone() {
        DocumentContent content = service.export(new ExportRequest(
                "E-100", "Contract", "Terms", false, true, false));

        assertEquals("[ENC]Contract\nTerms[/ENC]", content.asUtf8());
    }

    @Test
    void compressAlone() {
        DocumentContent content = service.export(new ExportRequest(
                "E-100", "Contract", "Terms", false, false, true));

        assertEquals("[ZIP]Contract\nTerms[/ZIP]", content.asUtf8());
    }

    @Test
    void watermarkAndEncrypt() {
        DocumentContent content = service.export(new ExportRequest(
                "E-77", "Offer", "Body", true, true, false));

        assertEquals("[ENC]Offer\nBody[WM:E-77][/ENC]", content.asUtf8());
    }

    @Test
    void watermarkAndCompress() {
        DocumentContent content = service.export(new ExportRequest(
                "E-77", "Offer", "Body", true, false, true));

        assertEquals("[ZIP]Offer\nBody[WM:E-77][/ZIP]", content.asUtf8());
    }

    @Test
    void encryptAndCompress() {
        DocumentContent content = service.export(new ExportRequest(
                "E-77", "Offer", "Body", false, true, true));

        assertEquals("[ZIP][ENC]Offer\nBody[/ENC][/ZIP]", content.asUtf8());
    }

    @Test
    void allOptionsCombined() {
        DocumentContent content = service.export(new ExportRequest(
                "E-9", "Offer", "Body", true, true, true));

        assertEquals("[ZIP][ENC]Offer\nBody[WM:E-9][/ENC][/ZIP]", content.asUtf8());
    }

    @Test
    void flagBasedExportMatchesSubclassSelection() {
        ExportRequest request = new ExportRequest("E-5", "Title", "Text", true, true, true);
        DocumentContent viaSubclasses = service.export(request);
        DocumentContent viaFlags = service.exportWithFlags(request);
        assertEquals(viaSubclasses, viaFlags);
    }

    @Test
    void subclassesExistForCommonCombinations() {
        assertTrue(new PlainExport().export(baseRequest(false, false, false))
                .asUtf8().equals("Title\nText"));
        assertTrue(new WatermarkedExport().export(baseRequest(true, false, false))
                .asUtf8().contains("[WM:E-1]"));
        assertTrue(new EncryptedExport().export(baseRequest(false, true, false))
                .asUtf8().startsWith("[ENC]"));
        assertTrue(new CompressedExport().export(baseRequest(false, false, true))
                .asUtf8().startsWith("[ZIP]"));
        assertTrue(new WatermarkedEncryptedCompressedExport()
                .export(baseRequest(true, true, true))
                .asUtf8()
                .equals("[ZIP][ENC]Title\nText[WM:E-1][/ENC][/ZIP]"));
    }

    private static ExportRequest baseRequest(boolean wm, boolean enc, boolean zip) {
        return new ExportRequest("E-1", "Title", "Text", wm, enc, zip);
    }
}
