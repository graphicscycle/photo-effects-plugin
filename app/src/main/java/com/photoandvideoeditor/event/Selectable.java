package com.photoandvideoeditor.event;

import com.photoandvideoeditor.entity.Photo;

public interface Selectable {

    int getSelectedItemCount();

    boolean isSelected(Photo photo);

}
