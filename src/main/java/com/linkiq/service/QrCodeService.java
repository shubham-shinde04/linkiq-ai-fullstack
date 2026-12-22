package com.linkiq.service;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.client.j2se.MatrixToImageConfig;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.util.Map;

@Service
public class QrCodeService {

    public byte[] generatePngQr(String content, int size, String fgHex, String bgHex) throws Exception {
        int clampedSize = Math.max(150, Math.min(800, size));
        int onColor = parseHexColor(fgHex, 0xFF0F172A);
        int offColor = parseHexColor(bgHex, 0xFFFFFFFF);

        Map<EncodeHintType, Object> hints = Map.of(
            EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.H,
            EncodeHintType.MARGIN, 1
        );

        QRCodeWriter writer = new QRCodeWriter();
        BitMatrix matrix = writer.encode(content, BarcodeFormat.QR_CODE, clampedSize, clampedSize, hints);
        MatrixToImageConfig config = new MatrixToImageConfig(onColor, offColor);

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        MatrixToImageWriter.writeToStream(matrix, "PNG", out, config);
        return out.toByteArray();
    }

    private int parseHexColor(String hex, int fallback) {
        if (hex == null || hex.isBlank()) return fallback;
        String clean = hex.startsWith("#") ? hex.substring(1) : hex;
        if (clean.length() != 6) return fallback;
        try {
            return (int) Long.parseLong("FF" + clean, 16);
        } catch (NumberFormatException e) {
            return fallback;
        }
    }
}
