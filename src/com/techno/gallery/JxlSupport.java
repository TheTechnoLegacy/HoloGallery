package com.techno.gallery;

import android.content.Context;
import android.content.pm.PackageManager;

import dalvik.system.DexClassLoader;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

/**
 * JPEG XL support. The decoder (jxlatte, MIT license) is shipped as assets/jxl.dex and loaded
 * on demand; it needs Android 8.0+, older versions simply cannot open .jxl files.
 */
final class JxlSupport {
    private JxlSupport() {}

    private static Method toPng;

    static boolean available() {
        return android.os.Build.VERSION.SDK_INT >= 26;
    }

    private static synchronized Method bridge(Context ctx) throws Exception {
        if (toPng != null) return toPng;
        int version = 0;
        try {
            version = ctx.getPackageManager().getPackageInfo(ctx.getPackageName(), 0).versionCode;
        } catch (PackageManager.NameNotFoundException ignored) {}
        File dir = ctx.getDir("jxl", Context.MODE_PRIVATE);
        File dex = new File(dir, "jxl_" + version + ".dex");
        if (!dex.exists()) {
            File[] old = dir.listFiles();
            if (old != null) for (File f : old) if (f.isFile()) f.delete();
            InputStream in = ctx.getAssets().open("jxl.dex");
            try {
                OutputStream out = new FileOutputStream(dex);
                try {
                    byte[] buf = new byte[64 * 1024];
                    int n;
                    while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
                } finally {
                    out.close();
                }
            } finally {
                in.close();
            }
            dex.setReadOnly(); // required by newer Android versions for dynamically loaded code
        }
        File opt = new File(dir, "opt");
        opt.mkdirs();
        DexClassLoader cl = new DexClassLoader(dex.getAbsolutePath(), opt.getAbsolutePath(), null,
                ctx.getClassLoader());
        toPng = cl.loadClass("com.techno.gallery.jxl.JxlBridge").getMethod("toPng", InputStream.class);
        return toPng;
    }

    /** Decodes a .jxl stream to an 8-bit sRGB PNG, which BitmapFactory can then read. */
    static byte[] toPng(Context ctx, InputStream in) throws Exception {
        try {
            return (byte[]) bridge(ctx).invoke(null, in);
        } catch (InvocationTargetException e) {
            Throwable c = e.getCause();
            throw c instanceof Exception ? (Exception) c : new Exception(c);
        }
    }
}
