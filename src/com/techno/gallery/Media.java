package com.techno.gallery;

import android.net.Uri;

/** One picture or video. */
public class Media {
    public long id;
    public boolean video;
    public Uri uri;
    public String bucketId = "";
    public String bucketName = "";
    public String path;
    public String mime;
    public String name;
    public long taken;
    public long size;
    public long duration;
    public int width;
    public int height;
    public int orientation;

    /** True for JPEG XL pictures (decoded in software; Android cannot decode them). */
    public boolean isJxl() {
        if (mime != null && mime.toLowerCase().contains("jxl")) return true;
        String n = name != null ? name : path;
        return n != null && n.toLowerCase().endsWith(".jxl");
    }
}
