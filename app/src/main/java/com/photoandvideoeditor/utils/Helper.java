package com.photoandvideoeditor.utils;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.preference.PreferenceManager;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

//import static com.lilac.imp.pro.Polish.getContext;

public class Helper {
    private Context context;
    private static final FirebaseDatabase database = FirebaseDatabase.getInstance();
    public static final DatabaseReference mainRef = database.getReference();
    public static final DatabaseReference generalRef = mainRef.child("general");

    public static final List<Integer> viewLockedArtList = new ArrayList(Arrays.asList(6, 9, 10, 11, 12, 13, 14, 15));
    public static final List<Integer> viewLockedColorList = new ArrayList(Arrays.asList(51, 52, 53, 54, 55, 56, 57, 58, 59, 60, 61, 62, 63, 64, 65, 66, 67, 68, 69, 70, 71, 72, 73, 74, 75, 76, 77, 78, 79, 80, 81, 82, 83, 84, 85, 86, 87, 88, 89, 90, 91, 92, 93, 94, 95, 96, 97, 98, 99, 100));
    public static final List<Integer> viewLockedDripBackgroundList = new ArrayList(Arrays.asList(10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 25, 26, 27, 28, 29, 31, 32, 35, 39, 47, 48, 49, 50, 54, 55, 56, 57, 58, 59));
    public static final List<Integer> viewLockedDripStyleList = new ArrayList(Arrays.asList(10, 11, 12, 13, 14, 15, 16, 17, 18, 19));
    public static final List<Integer> viewLockedFilterList = new ArrayList(Arrays.asList(19, 20, 21, 22, 23, 24, 25, 26, 27, 28, 29, 30, 31, 32, 33, 40, 41, 42, 43, 44, 45, 46, 59, 60, 61, 62, 63, 64, 74, 75, 76, 77, 78, 79, 80, 81, 82, 83, 84, 85, 86, 87, 88, 89, 90, 91, 92, 93, 101, 102, 103, 104, 105, 106, 107, 108, 109, 117, 118, 119, 120, 121, 122, 123, 124, 125, 126, 127, 128,  133, 134, 135, 136, 137, 138, 139, 140, 141, 142, 143, 144, 145, 146, 147, 148, 149, 150, 151, 152, 153, 154, 155, 156, 157, 158, 174, 175, 176, 177, 178, 179, 180, 181, 182, 183));
    public static final List<Integer> viewLockedGradientList = new ArrayList(Arrays.asList(25, 26, 27, 28, 29, 30, 35, 36, 37, 38, 39, 40, 46, 47, 48, 49, 50, 51, 52, 53, 54, 55, 56, 57, 58, 59, 60, 61, 62, 63, 64, 65));
    public static final List<Integer> viewLockedMagicList = new ArrayList(Arrays.asList(10, 11, 12, 13, 14, 15, 16, 17, 18));
    public static final List<Integer> viewLockedOverlayList = new ArrayList(Arrays.asList(11, 12, 16, 17, 18, 23, 26, 32, 33, 34, 35, 36, 38, 41, 42, 43, 44, 45, 46, 47, 56, 57, 58, 59, 60, 61, 62, 63, 64, 65, 66, 67, 68, 69, 74, 75, 76, 77, 78, 79, 80, 81, 82, 83, 84, 85, 86, 87, 88));
    public static final List<Integer> viewLockedPixLabList = new ArrayList(Arrays.asList(19, 20, 21, 22, 23, 24, 25, 26, 27, 28, 29, 30, 31, 32, 33, 40, 41, 42, 43, 44, 45, 46, 59, 60, 61, 62, 63, 64, 74, 75, 76, 77, 78, 79, 80, 81, 82, 83, 84, 85, 86, 87, 88, 89));
    public static final List<Integer> viewLockedShapeList = new ArrayList(Arrays.asList(5, 9, 10, 13, 14, 16, 17, 18, 19, 21, 22, 25, 28, 29, 30, 32, 33, 34, 37, 38, 39, 40, 41, 42, 43, 44));
    public static final List<Integer> viewLockedStickerList = new ArrayList(Arrays.asList(5, 7, 10, 11, 12, 16, 17, 18, 19, 20, 25, 26, 27, 33, 34, 35, 44, 45, 46, 55, 57, 60, 64, 66, 67, 68, 77, 78, 79, 86, 87, 88, 90, 91, 92, 93, 94, 95, 96, 97, 98, 105, 106, 107, 108, 109, 110, 117, 118, 119, 120, 121, 133, 134, 135, 146, 147, 148, 157, 158, 159, 160, 161, 162, 170, 171, 172, 173, 174, 175, 181, 182, 183, 184, 185));
    public static final List<Integer> viewLockedWingList = new ArrayList(Arrays.asList(9, 10, 16, 17, 18, 19, 21, 22, 25, 26, 28, 29, 35, 36, 37, 38, 39, 40, 41, 42, 43));

    public static String typeAds = "Admob";

    private static Helper helper;
    public static void initInstance(Context context){
        if(helper==null)helper=new Helper(context);
    }

    public static void clean(){
        helper=null;
    }

    private Helper(Context context) {
        this.context=context;
    }

    private SharedPreferences getSharedPreferences() {
        return PreferenceManager.getDefaultSharedPreferences(context);
    }

    public static boolean isPremium(){
        if(helper!=null) {
            return helper.getSharedPreferences().getBoolean("State", false);
        }else return true;
    }
    public static void setPremiumState(boolean type){
        if(helper!=null) {
            helper.getSharedPreferences().edit().putBoolean("State", type).apply();
        }
    }
}
