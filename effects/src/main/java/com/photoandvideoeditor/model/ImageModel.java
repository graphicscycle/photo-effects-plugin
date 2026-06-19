package com.photoandvideoeditor.model;

import androidx.annotation.NonNull;

public class ImageModel implements Comparable<ImageModel> {

    int id;
    String name;
    String pathFile;
    String pathFolder;

    public ImageModel(String str, String str2, String str3) {
        this.name = str;
        this.pathFile = str2;
        this.pathFolder = str3;
    }

    public ImageModel() {
    }

    public String getPathFile() {
        return this.pathFile;
    }

    public void setPathFile(String str) {
        this.pathFile = str;
    }

    public String getName() {
        return this.name;
    }

    public void setName(String str) {
        this.name = str;
    }

    public String getPathFolder() {
        return this.pathFolder;
    }

    public void setPathFolder(String str) {
        this.pathFolder = str;
    }

    public int getId() {
        return this.id;
    }

    public void setId(int i) {
        this.id = i;
    }

    public int compareTo(@NonNull ImageModel imageModel) {
        return this.pathFolder.compareTo(imageModel.getPathFolder());
    }
}
