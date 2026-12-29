package com.campusbites.app.adapter;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.campusbites.app.R;
import com.campusbites.app.data.FoodItem;
import com.campusbites.app.util.CategoryStyle;
import com.campusbites.app.util.Format;

import java.util.ArrayList;
import java.util.List;

public class FoodAdapter extends RecyclerView.Adapter<FoodAdapter.Holder> {

    public interface Listener {
        void onItemClick(FoodItem item);

        void onAddClick(FoodItem item);
    }

    private final List<FoodItem> items = new ArrayList<>();
    private final Listener listener;

    public FoodAdapter(Listener listener) {
        this.listener = listener;
    }

    @SuppressLint("NotifyDataSetChanged")
    public void submit(List<FoodItem> data) {
        items.clear();
        items.addAll(data);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_food, parent, false);
        return new Holder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder h, int position) {
        FoodItem item = items.get(position);
        Context ctx = h.itemView.getContext();
        int color = ContextCompat.getColor(ctx, CategoryStyle.color(item.category));

        h.name.setText(item.name);
        h.category.setText(item.category);
        h.category.setTextColor(color);
        h.description.setText(item.description);
        h.price.setText(Format.price(item.price));
        h.icon.setImageResource(CategoryStyle.icon(item.category));
        h.iconBg.setBackgroundTintList(ColorStateList.valueOf(color));
        if (item.reviewCount == 0) {
            h.rating.setText(R.string.no_ratings_yet);
        } else {
            h.rating.setText(ctx.getString(R.string.rating_short, item.avgRating, item.reviewCount));
        }
        h.itemView.setOnClickListener(v -> listener.onItemClick(item));
        h.add.setOnClickListener(v -> listener.onAddClick(item));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        final TextView name;
        final TextView category;
        final TextView description;
        final TextView price;
        final TextView rating;
        final ImageView icon;
        final View iconBg;
        final Button add;

        Holder(@NonNull View v) {
            super(v);
            name = v.findViewById(R.id.item_name);
            category = v.findViewById(R.id.item_category);
            description = v.findViewById(R.id.item_description);
            price = v.findViewById(R.id.item_price);
            rating = v.findViewById(R.id.item_rating);
            icon = v.findViewById(R.id.item_icon);
            iconBg = v.findViewById(R.id.icon_bg);
            add = v.findViewById(R.id.btn_add);
        }
    }
}
