package com.campusbites.app.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.campusbites.app.R;

import java.util.List;

public class CarouselAdapter extends RecyclerView.Adapter<CarouselAdapter.Holder> {

    public static class Slide {
        final int image;
        final int title;
        final int subtitle;

        public Slide(int image, int title, int subtitle) {
            this.image = image;
            this.title = title;
            this.subtitle = subtitle;
        }
    }

    private final List<Slide> slides;

    public CarouselAdapter(List<Slide> slides) {
        this.slides = slides;
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_carousel, parent, false);
        return new Holder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        Slide slide = slides.get(position);
        holder.image.setImageResource(slide.image);
        holder.title.setText(slide.title);
        holder.subtitle.setText(slide.subtitle);
        holder.image.setContentDescription(holder.itemView.getContext().getString(slide.title));
    }

    @Override
    public int getItemCount() {
        return slides.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        final ImageView image;
        final TextView title;
        final TextView subtitle;

        Holder(@NonNull View itemView) {
            super(itemView);
            image = itemView.findViewById(R.id.slide_image);
            title = itemView.findViewById(R.id.slide_title);
            subtitle = itemView.findViewById(R.id.slide_subtitle);
        }
    }
}
