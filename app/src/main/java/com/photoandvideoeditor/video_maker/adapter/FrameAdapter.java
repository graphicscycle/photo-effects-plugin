package com.photoandvideoeditor.video_maker.adapter;

import android.graphics.Bitmap;
import android.graphics.Bitmap.CompressFormat;
import android.graphics.BitmapFactory;
import android.view.LayoutInflater;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.ImageView.ScaleType;
import android.widget.RelativeLayout;

import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.RequestManager;
import com.photoandvideoeditor.MyApplication;
import com.photoandvideoeditor.R;
import com.photoandvideoeditor.video_maker.activity.VideoThemeActivity;
import com.photoandvideoeditor.video_maker.interfaces.OnItemClickListner;
import com.photoandvideoeditor.video_maker.theme.util.FileUtils;
import com.photoandvideoeditor.video_maker.theme.util.ScalingUtilities;
import com.photoandvideoeditor.video_maker.theme.util.Utils;

import java.io.FileOutputStream;

public class FrameAdapter extends RecyclerView.Adapter<FrameAdapter.Holder> {
    VideoThemeActivity activity;
    private MyApplication application;
    private OnItemClickListner<Object> clickListner;
    private int[] drawable = new int[]{ -1,R.drawable.f_1,
            R.drawable.f_2, R.drawable.f_3, R.drawable.f_4, R.drawable.f_5,
            R.drawable.f_6, R.drawable.f_7, R.drawable.f_8, R.drawable.f_9,
            R.drawable.f_10,R.drawable.f_11, R.drawable.f_12, R.drawable.f_13,
            R.drawable.f_14, R.drawable.f_15,R.drawable.f_16, R.drawable.f_17,
            R.drawable.f_18, R.drawable.f_19,R.drawable.f_20, R.drawable.f_41,
            R.drawable.f_42,R.drawable.f_43,R.drawable.f_44,R.drawable.f_45,
            R.drawable.f_46,R.drawable.f_47,R.drawable.f_48,R.drawable.f_49,
            R.drawable.f_50,R.drawable.f_51,R.drawable.f_52,R.drawable.f_53,
            R.drawable.f_54,R.drawable.f_54,R.drawable.f_55,R.drawable.f_56,
            R.drawable.f_57,R.drawable.f_58,R.drawable.f_59,R.drawable.f_60};



    private int[] drawable_thumb = new int[]{ R.drawable.none,R.drawable.f_1,
            R.drawable.f_2, R.drawable.f_3, R.drawable.f_4, R.drawable.f_5,
            R.drawable.f_6, R.drawable.f_7, R.drawable.f_8, R.drawable.f_9,
            R.drawable.f_10,R.drawable.f_11, R.drawable.f_12, R.drawable.f_13,
            R.drawable.f_14, R.drawable.f_15,R.drawable.f_16, R.drawable.f_17,
            R.drawable.f_18, R.drawable.f_19,R.drawable.f_20,R.drawable.f_41,
            R.drawable.f_42,R.drawable.f_43,R.drawable.f_44,R.drawable.f_45,
            R.drawable.f_46,R.drawable.f_47,R.drawable.f_48,R.drawable.f_49,
            R.drawable.f_50,R.drawable.f_51,R.drawable.f_52,R.drawable.f_53,
            R.drawable.f_54,R.drawable.f_54,R.drawable.f_55,R.drawable.f_56,
            R.drawable.f_57,R.drawable.f_58,R.drawable.f_59,R.drawable.f_60};
    private RequestManager glide;
    private LayoutInflater inflater;
    int lastPos = 0;

    int position = 0;
    public class Holder extends RecyclerView.ViewHolder {
        ImageView cbSelect;
        private View clickableView;
        private ImageView ivThumb;

        public Holder(View v) {
            super(v);
            this.cbSelect = (ImageView) v.findViewById(R.id.cbSelect);
            this.ivThumb = (ImageView) v.findViewById(R.id.ivThumb);
            this.clickableView = v.findViewById(R.id.clickableView);
        }
    }

    public FrameAdapter(VideoThemeActivity activity) {
        this.activity = activity;
        this.application = MyApplication.getInstance();
        this.inflater = LayoutInflater.from(activity);
        this.glide = Glide.with(activity);
    }

    public void setOnItemClickListner(OnItemClickListner<Object> clickListner) {
        this.clickListner = clickListner;
    }

    public int getItemCount() {
        return this.drawable.length;
    }

    public int getItem(int pos) {
        return this.drawable[pos];
    }

    public int getItem1(int pos) {
        return this.drawable_thumb[pos];
    }

    public void onBindViewHolder(final Holder holder, final int pos) {
        final int themes = getItem(pos);
        final int themes1 = getItem1(pos);
        holder.ivThumb.setScaleType(ScaleType.FIT_XY);
        Glide.with(this.application).load(Integer.valueOf(themes1)).into(holder.ivThumb);


        holder.cbSelect.setVisibility(View.GONE);
        if (position == pos){
            holder.cbSelect.setVisibility(View.VISIBLE);
        }

        holder.clickableView.setOnClickListener(new OnClickListener() {
            public void onClick(View v) {
                if (themes != activity.getFrame()) {
                    position = pos;
                    activity.setFrame(themes);
                    if(themes==-1)
                    {
                    }
                    if (themes != -1) {
                        notifyItemChanged(lastPos);
                        notifyItemChanged(pos);
                        lastPos = pos;
                        Utils.framePostion = pos;
                        FileUtils.deleteFile(FileUtils.frameFile);
                        try {
                            Bitmap bm = ScalingUtilities.scaleCenterCrop(BitmapFactory
                                            .decodeResource(activity.getResources(), themes),
                                    MyApplication.VIDEO_WIDTH, MyApplication.VIDEO_HEIGHT);
                            FileOutputStream outStream = new FileOutputStream(FileUtils.frameFile);
                            bm.compress(CompressFormat.PNG, 100, outStream);
                            outStream.flush();
                            outStream.close();
                            bm.recycle();
                            System.gc();
                        } catch (Exception e) {
                        }
                    }
                    else
                    {
                        notifyItemChanged(lastPos);
                        notifyItemChanged(pos);
                        lastPos = pos;
                        Utils.framePostion = pos;
                    }
                }
            }
        });
    }

    public Holder onCreateViewHolder(ViewGroup parent, int pos) {
        View item = this.inflater.inflate(R.layout.frame_items, parent, false);
        RelativeLayout.LayoutParams params = new RelativeLayout.LayoutParams((activity.getResources()
                .getDisplayMetrics().widthPixels* 200 / 1080 ),
                (activity.getResources()
                        .getDisplayMetrics().widthPixels * 200 / 1080));
        params.setMargins(10,10,10,10);

        item.setLayoutParams(params);
        return new Holder(item);
    }
}
