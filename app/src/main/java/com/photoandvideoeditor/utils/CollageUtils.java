package com.photoandvideoeditor.utils;

import com.photoandvideoeditor.layer.slant.SlantLayoutHelper;
import com.photoandvideoeditor.layer.straight.StraightLayoutHelper;
import com.photoandvideoeditor.polish.grid.PolishLayout;

import java.util.ArrayList;
import java.util.List;

public class CollageUtils {

    private CollageUtils() {}

    public static List<PolishLayout> getCollageLayouts(int i) {
        ArrayList arrayList = new ArrayList();
        arrayList.addAll(SlantLayoutHelper.getAllThemeLayout(i));
        arrayList.addAll(StraightLayoutHelper.getAllThemeLayout(i));
        return arrayList;
    }
}
