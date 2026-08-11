package com.hr.documents;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Objects;

public final class DocumentContent {
    private final byte[] bytes;

    public DocumentContent(byte[] bytes) {
        if (bytes == null) {
            throw new IllegalArgumentException("bytes are required");
        }
        this.bytes = Arrays.copyOf(bytes, bytes.length);
    }

    public static DocumentContent ofText(String text) {
        if (text == null) {
            throw new IllegalArgumentException("text is required");
        }
        return new DocumentContent(text.getBytes(StandardCharsets.UTF_8));
    }

    public byte[] getBytes() {
        return Arrays.copyOf(bytes, bytes.length);
    }

    public String asUtf8() {
        return new String(bytes, StandardCharsets.UTF_8);
    }

    public DocumentContent appendMarker(String marker) {
        return ofText(asUtf8() + marker);
    }

    public DocumentContent prependMarker(String marker) {
        return ofText(marker + asUtf8());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof DocumentContent that)) {
            return false;
        }
        return Arrays.equals(bytes, that.bytes);
    }

    @Override
    public int hashCode() {
        return Arrays.hashCode(bytes);
    }

    @Override
    public String toString() {
        return "DocumentContent{" + asUtf8() + "}";
    }
}
