package com.photoandvideoeditor.picker;

import android.app.Activity;
import android.os.Build;

import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

public class PermissionsUtils {
    public static boolean checkReadStoragePermission(Activity activity) {
        boolean z = true;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU){
            if (ContextCompat.checkSelfPermission(activity, "android.permission.READ_MEDIA_IMAGES") != 0 ||ContextCompat.checkSelfPermission(activity, "android.permission.READ_MEDIA_AUDIO") != 0 ) {
                z = false;
            }
        }else {
            if (ContextCompat.checkSelfPermission(activity, "android.permission.READ_EXTERNAL_STORAGE") != 0) {
                z = false;
            }
        }


        if (!z) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ActivityCompat.requestPermissions(activity, PermissionsConstant.PERMISSIONS_READ_MEDIA_IMAGES, 2);
              ActivityCompat.requestPermissions(activity, PermissionsConstant.PERMISSIONS_READ_MEDIA_AUDIO, 2);
             //   ActivityCompat.requestPermissions(activity, PermissionsConstant.PERMISSIONS_READ_MEDIA_VIDEO, 2);
            }else {
                ActivityCompat.requestPermissions(activity, PermissionsConstant.PERMISSIONS_EXTERNAL_READ, 2);
            }
        }

        return z;
    }

    public static boolean checkWriteStoragePermission(Fragment fragment) {
        boolean z = true;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            z=ContextCompat.checkSelfPermission(fragment.getContext(), "android.permission.READ_MEDIA_IMAGES") == 0 || ContextCompat.checkSelfPermission(fragment.getContext(), "android.permission.READ_MEDIA_AUDIO") == 0;
        }else {
            z=ContextCompat.checkSelfPermission(fragment.getContext(), "android.permission.WRITE_EXTERNAL_STORAGE") == 0;
        }

        if (!z) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                fragment.requestPermissions(PermissionsConstant.PERMISSIONS_READ_MEDIA_IMAGES, 3);
//               fragment.requestPermissions(PermissionsConstant.PERMISSIONS_READ_MEDIA_AUDIO, 3);
//               fragment.requestPermissions(PermissionsConstant.PERMISSIONS_READ_MEDIA_VIDEO, 3);
            }else {
                fragment.requestPermissions(PermissionsConstant.PERMISSIONS_EXTERNAL_WRITE, 3);
            }
        }
        return z;
    }

    public static boolean checkCameraPermission(Fragment fragment) {
        boolean z = ContextCompat.checkSelfPermission(fragment.getContext(), "android.permission.CAMERA") == 0;
        if (!z) {
            fragment.requestPermissions(PermissionsConstant.PERMISSIONS_CAMERA, 1);
        }
        return z;
    }

    public static boolean checkCameraPermission(Activity activity) {

        boolean z = ContextCompat.checkSelfPermission(activity.getApplicationContext(), "android.permission.CAMERA") == 0;
        if (!z) {
            ActivityCompat.requestPermissions(activity, PermissionsConstant.PERMISSIONS_CAMERA, 1);
        }
        return z;
    }

    public static boolean checkWriteStoragePermission(Activity activity) {
        boolean z = true;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            z=ContextCompat.checkSelfPermission(activity.getApplicationContext(), "android.permission.READ_MEDIA_IMAGES") == 0 || ContextCompat.checkSelfPermission(activity.getApplicationContext(), "android.permission.READ_MEDIA_AUDIO") == 0;
        }else {
            z=ContextCompat.checkSelfPermission(activity.getApplicationContext(), "android.permission.WRITE_EXTERNAL_STORAGE") == 0;
        }

//        boolean z = ContextCompat.checkSelfPermission(activity.activity(), "android.permission.WRITE_EXTERNAL_STORAGE") == 0;


        if (!z) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ActivityCompat.requestPermissions(activity,PermissionsConstant.PERMISSIONS_READ_MEDIA_IMAGES, 3);
                ActivityCompat.requestPermissions(activity,PermissionsConstant.PERMISSIONS_READ_MEDIA_AUDIO, 3);
                //ActivityCompat.requestPermissions(activity,PermissionsConstant.PERMISSIONS_READ_MEDIA_VIDEO, 3);
            }else {
                ActivityCompat.requestPermissions(activity, PermissionsConstant.PERMISSIONS_EXTERNAL_WRITE, 3);
            }
        }
        return z;
    }
}
