package com.photoandvideoeditor.utils;

import android.content.Context;
import android.net.Uri;

public class FilePathUtil {

    private FilePathUtil() {
    }

    public static String getPath(Context context, Uri uri) {
        if (uri == null) {
            return null;
        }
        return FileUtils.getPath(context, uri);
    }
}
