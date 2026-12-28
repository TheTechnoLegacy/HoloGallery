package com.techno.gallery.jxl;

import com.traneptora.jxlatte.JXLDecoder;
import com.traneptora.jxlatte.JXLImage;
import com.traneptora.jxlatte.JXLOptions;
import com.traneptora.jxlatte.io.PNGWriter;

import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.zip.Deflater;

/**
 * Entry point of jxl.dex, the optional JPEG XL decoder add-on. It lives in its own dex file
 * (Java 8 bytecode, needs Android 8.0+) that the app loads on demand, so the main app can
 * still run on old Android versions.
 */
public final class JxlBridge {
    private JxlBridge() {}

    /** Decodes a .jxl stream to an 8-bit sRGB PNG. */
    public static byte[] toPng(InputStream in) throws Exception {
        JXLDecoder decoder = new JXLDecoder(new BufferedInputStream(in), new JXLOptions());
        JXLImage image = decoder.decode();
        PNGWriter writer = new PNGWriter(image, 8, Deflater.BEST_SPEED, false, JXLOptions.PEAK_DETECT_AUTO);
        ByteArrayOutputStream out = new ByteArrayOutputStream(1 << 20);
        writer.write(out);
        return out.toByteArray();
    }
}
