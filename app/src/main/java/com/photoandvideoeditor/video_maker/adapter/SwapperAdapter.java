package com.photoandvideoeditor.video_maker.adapter;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.util.DisplayMetrics;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.core.content.ContextCompat;

import com.bumptech.glide.Glide;
import com.photoandvideoeditor.R;
import com.photoandvideoeditor.video_maker.activity.SwapImageActivity;
import com.photoandvideoeditor.video_maker.util.KSUtil;

import java.io.File;
import java.util.ArrayList;

public class SwapperAdapter extends AbsBaseGridAdapter {
    
    Context context;
    int width;
    View grid;

    public SwapperAdapter(Context context, ArrayList<String> pathList, int columnCount) {
        super(context, pathList, columnCount);
        this.context = context;
        DisplayMetrics displayMetrics = context.getResources()
                .getDisplayMetrics();
        int screenWidth = displayMetrics.widthPixels; // width of the device
        width = screenWidth / 2;

    }

    @Override
    public int getCount() {
        return KSUtil.videoPathList.size();
    }

    @Override
    public String getItem(int position) {
        return KSUtil.videoPathList.get(position);
    }
    @Override
    public View getView(final int position, View convertView, ViewGroup parent) {


        LayoutInflater inflater = (LayoutInflater) context
                .getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        grid = new View(context);
        if (convertView == null) {
            grid = inflater.inflate(R.layout.rearrange_item_grid, null);

        } else {
            grid = convertView;
        }

        grid = inflater.inflate(R.layout.rearrange_item_grid, null);


        ImageView imageView = (ImageView) grid
                .findViewById(R.id.item_img);


        ImageView delete = (ImageView) grid
                .findViewById(R.id.delete);
        delete.setOnClickListener(v -> {
            confirmDeleteDialogShow(position);
        });

        ImageView edit = (ImageView) grid
                .findViewById(R.id.edit);
        edit.setOnClickListener(v -> ((SwapImageActivity)context).editorIntent(position,getItem(position)));


        Glide.with(context).load(getItem(position))
                .into(imageView);
        return grid;
    }

    public void confirmDeleteDialogShow(int position) {
        AlertDialog dialog;
        String title = "Warning";
        String message = "Are you sure to delete this item?";

        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle(title);
        builder.setMessage(message);

        builder.setPositiveButton("Delete", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
//                new File(videoFiles.get(position)).delete();
                delete(position);
            }
        });

        builder.setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
            }
        });

        builder.setCancelable(false);
        dialog = builder.create();
        dialog.setOnShowListener(dialogInterface -> {
            Button deleteButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            Button cancelButton = dialog.getButton(AlertDialog.BUTTON_NEGATIVE);
            deleteButton.setTextColor(ContextCompat.getColor(context, R.color.red));
            cancelButton.setTextColor(ContextCompat.getColor(context, R.color.black));
        });
        dialog.show();
    }

    public void delete(int position) {

        File file = new File(KSUtil.videoPathList.get(position));
        if (file.exists()){
            file.delete();
        }
        KSUtil.videoPathList.remove(position);
        notifyDataSetChanged();
        Toast.makeText(context, "Delete Successfully!!!", Toast.LENGTH_SHORT).show();
    }


    public void refreshlist() {
        notifyDataSetChanged();
    }

}