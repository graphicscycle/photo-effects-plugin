package com.photoandvideoeditor.fragment;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RadioGroup;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.DialogFragment;

import com.photoandvideoeditor.R;

import org.wysaid.nativePort.CGENativeLibrary;

public class HSlFragment extends DialogFragment {
    private static final String TAG = "HSlFragment";
    private Bitmap bitmap;
    //public HSLSaveListener ratioSaveListener;
    public ImageView image_view_ratio;
    private float progressHue = 1f;
    private float progressSaturation = 1f;
    private float progressLightness = 1f;
    private SeekBar seekbarIntensityHue;
    private SeekBar seekbarIntensitySaturation;
    private SeekBar seekbarIntensityLightness;
    private RadioGroup colorselection;
    private Bitmap tempbitmap, tempbitmap2;
    public OnFilterSavePhoto onFilterSavePhoto;

    public interface OnFilterSavePhoto {
        void onSaveFilter(Bitmap bitmap);
    }

    public void setOnFilterSavePhoto(OnFilterSavePhoto onFilterSavePhoto2) {
        this.onFilterSavePhoto = onFilterSavePhoto2;
    }

    public void setBitmap(Bitmap bitmap) {
        this.bitmap = bitmap;
    }

    public static HSlFragment show(@NonNull AppCompatActivity appCompatActivity, OnFilterSavePhoto onFilterSavePhoto2, Bitmap mBitmap) {
        HSlFragment ratioFragment = new HSlFragment();
        ratioFragment.setBitmap(mBitmap);
        ratioFragment.setOnFilterSavePhoto(onFilterSavePhoto2);
        ratioFragment.show(appCompatActivity.getSupportFragmentManager(), TAG);
        return ratioFragment;
    }

    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        setRetainInstance(true);
    }

   /* public void setRatioSaveListener(HSLSaveListener iRatioSaveListener) {
        this.ratioSaveListener = iRatioSaveListener;
    }*/

    @SuppressLint("WrongConstant")
    @Nullable
    public View onCreateView(LayoutInflater layoutInflater, @Nullable ViewGroup viewGroup, @Nullable Bundle bundle) {
        View inflate = layoutInflater.inflate(R.layout.fragment_hsl, viewGroup, false);
        ViewCompat.setOnApplyWindowInsetsListener(inflate.findViewById(R.id.hsl_root), (v, insets) -> {
            Insets bars = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars()
                            | WindowInsetsCompat.Type.displayCutout()
            );
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return WindowInsetsCompat.CONSUMED;
        });

        this.seekbarIntensityHue = inflate.findViewById(R.id.seekBarHue);
        this.seekbarIntensitySaturation = inflate.findViewById(R.id.seekBarSat);
        this.seekbarIntensityLightness = inflate.findViewById(R.id.seekBarLight);
        colorselection = inflate.findViewById(R.id.colorselection);
        TextView valueHue = inflate.findViewById(R.id.tv_hue_value);
        TextView valueSat = inflate.findViewById(R.id.tv_sat_value);
        TextView valueLight = inflate.findViewById(R.id.tv_light_value);

        this.image_view_ratio = inflate.findViewById(R.id.imageViewRatio);
        this.image_view_ratio.setImageBitmap(this.bitmap);

        inflate.findViewById(R.id.imageViewCloseRatio).setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                HSlFragment.this.dismiss();
            }
        });
        inflate.findViewById(R.id.imageViewSaveRatio).setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                HSlFragment.this.onFilterSavePhoto.onSaveFilter(((BitmapDrawable) HSlFragment.this.image_view_ratio.getDrawable()).getBitmap());
                HSlFragment.this.dismiss();
                //new SaveRatioView().execute(getBitmapFromView(HSlFragment.this.image_view_ratio));
            }
        });

        seekbarIntensityHue.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {
                    @SuppressLint("SetTextI18n")
                    @Override
                    public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                        progressHue = progress - 100;
                        valueHue.setText(""+(int) progressHue);
                        changeColorShade();
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar seekBar) {
                    }

                    @Override
                    public void onStopTrackingTouch(SeekBar seekBar) {
                    }
                }
        );
        seekbarIntensitySaturation.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {
                    @SuppressLint("SetTextI18n")
                    @Override
                    public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                        progressSaturation = progress - 100;
                        valueSat.setText(""+(int) progressSaturation);
                        changeColorShade();
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar seekBar) {
                    }

                    @Override
                    public void onStopTrackingTouch(SeekBar seekBar) {
                    }
                }
        );
        seekbarIntensityLightness.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {
                    @SuppressLint("SetTextI18n")
                    @Override
                    public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                        progressLightness = progress - 100;
                        valueLight.setText(""+(int) progressLightness);
                        changeColorShade();
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar seekBar) {
                    }

                    @Override
                    public void onStopTrackingTouch(SeekBar seekBar) {
                    }
                }
        );
        colorselection.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup radioGroup, int i) {
                tempbitmap = null;
            }
        });

        return inflate;
    }

    private void changeColorShade() {
        String ruleString = "";
        if (colorselection.getCheckedRadioButtonId() == R.id.red) {
            ruleString = "@selcolor red(" + progressHue / 100 + "," + progressSaturation / 100 + "," + progressLightness / 100 + "," + progressLightness / 100 + ")";

        } else if (colorselection.getCheckedRadioButtonId() == R.id.green) {
            ruleString = "@selcolor green(" + progressHue / 100 + "," + progressSaturation / 100 + "," + progressLightness / 100 + "," + progressLightness / 100 + ")";

        } else if (colorselection.getCheckedRadioButtonId() == R.id.blue) {
            ruleString = "@selcolor blue(" + progressHue / 100 + "," + progressSaturation / 100 + "," + progressLightness / 100 + "," + progressLightness / 100 + ")";

        } else if (colorselection.getCheckedRadioButtonId() == R.id.mergenta) {
            ruleString = "@selcolor magenta(" + progressHue / 100 + "," + progressSaturation / 100 + "," + progressLightness / 100 + "," + progressLightness / 100 + ")";

        } else if (colorselection.getCheckedRadioButtonId() == R.id.yellow) {
            ruleString = "@selcolor yellow(" + progressHue / 100 + "," + progressSaturation / 100 + "," + progressLightness / 100 + "," + progressLightness / 100 + ")";

        } else if (colorselection.getCheckedRadioButtonId() == R.id.cyan) {
            ruleString = "@selcolor cyan(" + progressHue / 100 + "," + progressSaturation / 100 + "," + progressLightness / 100 + "," + progressLightness / 100 + ")";

        } else if (colorselection.getCheckedRadioButtonId() == R.id.white) {
            ruleString = "@selcolor white(" + progressHue / 100 + "," + progressSaturation / 100 + "," + progressLightness / 100 + "," + progressLightness / 100 + ")";

        }
//      String ruleString = "@adjust hsl "+progressHue+" "+progressSaturation+" "+progressLightness;


        if (tempbitmap == null) {
            tempbitmap = getBitmapFromView(HSlFragment.this.image_view_ratio);

        }
//                if(tempbitmap2!=null)
//                    tempbitmap2.recycle();

        tempbitmap2 = CGENativeLibrary.filterImage_MultipleEffects(tempbitmap, ruleString, progressHue / 200);
        image_view_ratio.setImageBitmap(tempbitmap2);
    }

    public void onActivityCreated(Bundle bundle) {
        super.onActivityCreated(bundle);
        getDialog().getWindow().getAttributes().windowAnimations = R.style.DialogAnimation;
    }

    public void onStart() {
        super.onStart();
        Dialog dialog = getDialog();
        if (dialog != null) {
            dialog.getWindow().setLayout(-1, -1);
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(-16777216));
        }
    }

    public void onStop() {
        super.onStop();
    }

    public void onDestroyView() {
        super.onDestroyView();
        this.bitmap = null;
    }


    public Bitmap getBitmapFromView(View view) {
        Bitmap bitmap = Bitmap.createBitmap(view.getWidth(), view.getHeight(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        view.draw(canvas);
        return bitmap;
    }
}
