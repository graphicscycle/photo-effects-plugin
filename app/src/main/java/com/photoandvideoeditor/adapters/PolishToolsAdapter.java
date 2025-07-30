package com.photoandvideoeditor.adapters;

import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.photoandvideoeditor.R;
import com.photoandvideoeditor.module.Module;

import java.util.ArrayList;
import java.util.List;

public class PolishToolsAdapter extends RecyclerView.Adapter<PolishToolsAdapter.ViewHolder> {

    public OnQuShotItemSelected onQuShotItemSelected;
    public List<ModuleModel> toolModelArrayList = new ArrayList<>();
    public int selectedIndex = -1;
    private Boolean clickFlag = false;
    private Handler handler = new Handler(Looper.getMainLooper());

    public PolishToolsAdapter(OnQuShotItemSelected onItemSelected) {
        this.onQuShotItemSelected = onItemSelected;
        this.toolModelArrayList.add(new ModuleModel("Crop", R.drawable.ic_crop, Module.CROP));
        this.toolModelArrayList.add(new ModuleModel("Filter", R.drawable.ic_filter, Module.FILTER));
        this.toolModelArrayList.add(new ModuleModel("Blur", R.drawable.ic_blur, Module.BLURE));
        this.toolModelArrayList.add(new ModuleModel("Mirror", R.drawable.ic_mirror, Module.MIRROR));
        this.toolModelArrayList.add(new ModuleModel("SQ/BG", R.drawable.ic_splash_square, Module.SQ_BG));
        this.toolModelArrayList.add(new ModuleModel("Draw", R.drawable.ic_paint, Module.DRAW));
        this.toolModelArrayList.add(new ModuleModel("Frame", R.drawable.ic_frame, Module.BACKGROUND));
        this.toolModelArrayList.add(new ModuleModel("Adjust", R.drawable.ic_set, Module.ADJUST));
        this.toolModelArrayList.add(new ModuleModel("HSL", R.drawable.ic_hsl, Module.HSL));
        this.toolModelArrayList.add(new ModuleModel("Effect", R.drawable.ic_effect, Module.EFFECT));
        this.toolModelArrayList.add(new ModuleModel("BG Remover", R.drawable.ic_background, Module.DRIP));
        this.toolModelArrayList.add(new ModuleModel("Ratio", R.drawable.ic_ratio, Module.RATIO));
        this.toolModelArrayList.add(new ModuleModel("Text", R.drawable.ic_text, Module.TEXT));
        this.toolModelArrayList.add(new ModuleModel("Sticker", R.drawable.ic_sticker, Module.STICKER));
    }

    @NonNull
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
        return new ViewHolder(LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.item_editing_tool, viewGroup, false));
    }

    public void onBindViewHolder(@NonNull ViewHolder viewHolder, int i) {
        ModuleModel toolModel = this.toolModelArrayList.get(i);
        viewHolder.text_view_tool_name.setText(toolModel.toolName);
        viewHolder.image_view_tool_icon.setImageResource(toolModel.toolIcon);

        if (toolModel.toolType.equals(Module.DRIP)) {
            viewHolder.text_view_tool_name.setTextSize(10);
        } else {
            viewHolder.text_view_tool_name.setTextSize(11);
        }
        if (this.selectedIndex == i) {
            viewHolder.text_view_tool_name.setTextColor(ContextCompat.getColor(viewHolder.itemView.getContext(), R.color.icon_active_color));
            viewHolder.image_view_tool_icon.setColorFilter(ContextCompat.getColor(viewHolder.itemView.getContext(), R.color.icon_text_color));

        } else {
            viewHolder.text_view_tool_name.setTextColor(ContextCompat.getColor(viewHolder.itemView.getContext(), R.color.icon_text_inactive_color));
            viewHolder.image_view_tool_icon.setColorFilter(ContextCompat.getColor(viewHolder.itemView.getContext(), R.color.icon_inactive_color));
        }
    }

    public int getItemCount() {
        return this.toolModelArrayList.size();
    }

    public interface OnQuShotItemSelected {
        void onQuShotToolSelected(Module module);
    }

    class ModuleModel {
        public int toolIcon;
        public String toolName;
        public Module toolType;

        ModuleModel(String str, int i, Module toolType) {
            this.toolName = str;
            this.toolIcon = i;
            this.toolType = toolType;
        }
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        ImageView image_view_tool_icon;
        TextView text_view_tool_name;
        RelativeLayout relative_layout_wrapper_tool;

        ViewHolder(View view) {
            super(view);
            this.image_view_tool_icon = view.findViewById(R.id.image_view_tool_icon);
            this.text_view_tool_name = view.findViewById(R.id.text_view_tool_name);
            this.relative_layout_wrapper_tool = view.findViewById(R.id.relative_layout_wrapper_tool);
            this.relative_layout_wrapper_tool.setOnClickListener(view1 -> {
                if (clickFlag) return;
                clickFlag = true;
                handler.postDelayed(() -> clickFlag = false, 1_000);

                PolishToolsAdapter.this.selectedIndex = ViewHolder.this.getLayoutPosition();
                PolishToolsAdapter.this.onQuShotItemSelected.onQuShotToolSelected((PolishToolsAdapter.this.toolModelArrayList.get(ViewHolder.this.getLayoutPosition())).toolType);
                PolishToolsAdapter.this.notifyDataSetChanged();
            });
        }
    }
}
