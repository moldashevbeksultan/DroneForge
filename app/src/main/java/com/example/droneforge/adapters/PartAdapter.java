package com.example.droneforge.adapters;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.PopupMenu;
import androidx.recyclerview.widget.RecyclerView;

import com.example.droneforge.R;
import com.example.droneforge.databinding.ItemPartCardBinding;
import com.example.droneforge.model.Part;
import com.example.droneforge.utils.LanguageManager;

import java.util.ArrayList;
import java.util.List;

public class PartAdapter extends RecyclerView.Adapter<PartAdapter.PartViewHolder> {

    public interface PartActionListener {
        void onPartClick(Part part);

        void onPartLongClick(View anchor, Part part);

        void onPartDetails(Part part);
    }

    private final Context context;
    private final PartActionListener listener;
    private final List<Part> parts = new ArrayList<>();

    public PartAdapter(Context context, PartActionListener listener) {
        this.context = context;
        this.listener = listener;
    }

    @NonNull
    @Override
    public PartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemPartCardBinding binding = ItemPartCardBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new PartViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull PartViewHolder holder, int position) {
        Part part = parts.get(position);
        holder.binding.imagePart.setImageResource(getIconForCategory(part.getCategory()));
        holder.binding.textPartName.setText(part.getName());
        holder.binding.textPartPriceWeight.setText(LanguageManager.getString(context,
                R.string.price_weight_format, part.getPrice(), part.getWeightG()));

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                listener.onPartClick(part);
            }
        });
        holder.itemView.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View view) {
                listener.onPartLongClick(view, part);
                return true;
            }
        });
        holder.binding.buttonPartMenu.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showPopupMenu(view, part);
            }
        });

        Animation cardAnimation = AnimationUtils.loadAnimation(context, R.anim.anim_card_appear);
        holder.itemView.startAnimation(cardAnimation);
    }

    private void showPopupMenu(View anchor, final Part part) {
        PopupMenu popupMenu = new PopupMenu(context, anchor);
        popupMenu.getMenuInflater().inflate(R.menu.menu_part_popup, popupMenu.getMenu());
        popupMenu.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
            @Override
            public boolean onMenuItemClick(MenuItem item) {
                if (item.getItemId() == R.id.action_part_details) {
                    listener.onPartDetails(part);
                    return true;
                }
                if (item.getItemId() == R.id.action_copy_part_name) {
                    ClipboardManager clipboard = (ClipboardManager)
                            context.getSystemService(Context.CLIPBOARD_SERVICE);
                    if (clipboard == null) {
                        Toast.makeText(context, R.string.clipboard_unavailable, Toast.LENGTH_SHORT).show();
                        return true;
                    }
                    ClipData clip = ClipData.newPlainText("part_name", part.getName());
                    clipboard.setPrimaryClip(clip);
                    Toast.makeText(context, R.string.part_name_copied, Toast.LENGTH_SHORT).show();
                    return true;
                }
                return false;
            }
        });
        popupMenu.show();
    }

    public void setParts(List<Part> newParts) {
        int previousSize = parts.size();
        parts.clear();
        if (previousSize > 0) {
            notifyItemRangeRemoved(0, previousSize);
        }
        if (newParts.isEmpty()) {
            return;
        }
        parts.addAll(newParts);
        notifyItemRangeInserted(0, newParts.size());
    }

    public static int getIconForCategory(String category) {
        if ("frame".equals(category)) {
            return R.drawable.ic_part_frame;
        }
        if ("motor".equals(category)) {
            return R.drawable.ic_part_motor;
        }
        if ("prop".equals(category)) {
            return R.drawable.ic_part_prop;
        }
        if ("battery".equals(category)) {
            return R.drawable.ic_part_battery;
        }
        if ("fc".equals(category)) {
            return R.drawable.ic_part_fc;
        }
        if ("camera".equals(category)) {
            return R.drawable.ic_part_camera;
        }
        return R.drawable.ic_drone_logo;
    }

    public static String getCategoryLabel(Context context, String category) {
        if ("frame".equals(category)) {
            return context.getString(R.string.category_frame);
        }
        if ("motor".equals(category)) {
            return context.getString(R.string.category_motor);
        }
        if ("prop".equals(category)) {
            return context.getString(R.string.category_prop);
        }
        if ("battery".equals(category)) {
            return context.getString(R.string.category_battery);
        }
        if ("fc".equals(category)) {
            return context.getString(R.string.category_fc);
        }
        if ("camera".equals(category)) {
            return context.getString(R.string.category_camera);
        }
        return context.getString(R.string.category_unknown);
    }

    @Override
    public int getItemCount() {
        return parts.size();
    }

    static class PartViewHolder extends RecyclerView.ViewHolder {
        private final ItemPartCardBinding binding;

        PartViewHolder(ItemPartCardBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
