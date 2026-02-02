package com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.ingest.resources;

public enum AttachmentMimeTypeResource {
    // Images
    IMAGE_PNG("IMAGE_PNG"), // PNG
    ANIMATED_PNG("ANIMATED_PNG"), // Animated PNG
    IMAGE_BMP("IMAGE_BMP"), // BMP
    IMAGE_GIF("IMAGE_GIF"), // GIF
    IMAGE_X_ICON("IMAGE_X_ICON"), // ICON
    IMAGE_JPEG("IMAGE_JPEG"), // JPEG
    IMAGE_SVG("IMAGE_SVG"), // SVG
    IMAGE_TIFF("IMAGE_TIFF"), // TIFF
    IMAGE_WEBP("IMAGE_WEBP"), // WEBP
    // Documents
    APPLICATION_OCTET_STREAM("APPLICATION_OCTET_STREAM"), // PDF
    APPLICATION_MS_WORD("APPLICATION_MS_WORD"), // Word
    TEXT_PLAIN("TEXT_PLAIN"), // TXT
    APPLICATION_OPENXML_WORD("APPLICATION_OPENXML_WORD"), // Open XML Text
    APPLICATION_OPENXML_SHEET("APPLICATION_OPENXML_SHEET"), // Open XML Spreadsheet
    APPLICATION_EXCEL("APPLICATION_EXCEL"); // Excel

    private String value;

    AttachmentMimeTypeResource(String value) {
        this.value = value;
    }

    @Override
    public String toString() {
        return String.valueOf(value);
    }

    public static AttachmentMimeTypeResource fromValue(String text) {
        for (AttachmentMimeTypeResource b : AttachmentMimeTypeResource.values()) {
            if (String.valueOf(b.value).equals(text)) {
                return b;
            }
        }
        return null;
    }
}
