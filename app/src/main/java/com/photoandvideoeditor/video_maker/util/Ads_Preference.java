package com.photoandvideoeditor.video_maker.util;

import android.content.Context;
import android.content.SharedPreferences;

public class Ads_Preference {

    Context context;
    SharedPreferences sharedPreferences;
    SharedPreferences.Editor editor;
    String ADMOB_ADS_CLICK_COUNT = "ads_click_counrter";

    public Ads_Preference(Context context) {
        this.context = context;
        sharedPreferences = this.context.getSharedPreferences("PhotoEditor_Ads_Pref", Context.MODE_PRIVATE);
        editor = sharedPreferences.edit();
    }

    public String getADMOB_ADS_CLICK_COUNT(){
        return sharedPreferences.getString(ADMOB_ADS_CLICK_COUNT,"");
    }
    public void setADMOB_ADS_CLICK_COUNT(String admob_ads_click_count){
        this.editor.putString(ADMOB_ADS_CLICK_COUNT,admob_ads_click_count).commit();
    }
}
