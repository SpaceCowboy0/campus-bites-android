package com.campusbites.app.adapter;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.campusbites.app.R;
import com.campusbites.app.data.CartItem;
import com.campusbites.app.util.CategoryStyle;
import com.campusbites.app.util.Format;

import java.util.ArrayList;
import java.util.List;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.Holder> {

    public interface Listener {
        void onQuantityChange(CartItem item, int newQuantity);

        void onRemove(CartItem item);
    }

    private final List<CartItem> items = new ArrayList<>();
    private final Listener listener;

    public CartAdapter(Listener listener) {
        this.listener = listener;
    }

    @SuppressLint("NotifyDataSetChanged")
    public void submit(List<CartItem> data) {
        items.clear();
        items.addAll(data);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_cart, parent, false);
        return new Holder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder h, int position) {
        CartItem item = items.get(position);
        Context ctx = h.itemView.getContext();
        h.name.setText(item.name);
        h.unitPrice.setText(ctx.getString(R.string.unit_price, Format.price(item.unitPrice)));
        h.quantity.setText(String.valueOf(item.quantity));
        h.lineTotal.setText(Format.price(item.lineTotal()));
        h.icon.setImageResource(CategoryStyle.icon(item.category));
        h.iconBg.setBackgroundTintList(ColorStateList.valueOf(
                ContextCompat.getColor(ctx, CategoryStyle.color(item.category))));
        h.minus.setOnClickListener(v -> listener.onQuantityChange(item, item.quantity - 1));
        h.plus.setOnClickListener(v -> listener.onQuantityChange(item, item.quantity + 1));
        h.remove.setOnClickListener(v -> listener.onRemove(item));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        final TextView name;
        final TextView unitPrice;
        final TextView quantity;
        final TextView lineTotal;
        final ImageView icon;
        final View iconBg;
        final View minus;
        final View plus;
        final View remove;

        Holder(@NonNull View v) {
            super(v);
            name = v.findViewById(R.id.cart_item_name);
            unitPrice = v.findViewById(R.id.cart_item_unit_price);
            quantity = v.findViewById(R.id.cart_item_quantity);
            lineTotal = v.findViewById(R.id.cart_item_total);
            icon = v.findViewById(R.id.item_icon);
            iconBg = v.findViewById(R.id.icon_bg);
            minus = v.findViewById(R.id.btn_minus);
            plus = v.findViewById(R.id.btn_plus);
            remove = v.findViewById(R.id.btn_remove);
        }
    }
}
