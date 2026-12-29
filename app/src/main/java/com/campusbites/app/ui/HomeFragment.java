package com.campusbites.app.ui;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import com.campusbites.app.MainActivity;
import com.campusbites.app.R;
import com.campusbites.app.adapter.CarouselAdapter;

import java.util.Arrays;
import java.util.List;

public class HomeFragment extends Fragment {

    private static final long SLIDE_INTERVAL_MS = 3500;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private ViewPager2 carousel;
    private LinearLayout dots;

    private final Runnable autoSlide = new Runnable() {
        @Override
        public void run() {
            if (carousel == null) {
                return;
            }
            RecyclerView.Adapter<?> adapter = carousel.getAdapter();
            if (adapter != null && adapter.getItemCount() > 1) {
                carousel.setCurrentItem((carousel.getCurrentItem() + 1) % adapter.getItemCount(), true);
            }
            scheduleNextSlide();
        }
    };

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        carousel = view.findViewById(R.id.carousel);
        dots = view.findViewById(R.id.carousel_dots);

        List<CarouselAdapter.Slide> slides = Arrays.asList(
                new CarouselAdapter.Slide(R.drawable.slide_meals, R.string.slide1_title, R.string.slide1_text),
                new CarouselAdapter.Slide(R.drawable.slide_drinks, R.string.slide2_title, R.string.slide2_text),
                new CarouselAdapter.Slide(R.drawable.slide_tables, R.string.slide3_title, R.string.slide3_text));
        carousel.setAdapter(new CarouselAdapter(slides));
        buildDots(slides.size());
        carousel.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                selectDot(position);
            }
        });

        MainActivity activity = (MainActivity) requireActivity();
        view.findViewById(R.id.card_menu).setOnClickListener(v -> activity.openTab(R.id.nav_menu));
        view.findViewById(R.id.card_cart).setOnClickListener(v -> activity.openTab(R.id.nav_cart));
        view.findViewById(R.id.card_reserve).setOnClickListener(v -> activity.openTab(R.id.nav_reserve));
        view.findViewById(R.id.card_contact).setOnClickListener(v -> activity.openTab(R.id.nav_contact));
    }

    @Override
    public void onResume() {
        super.onResume();
        requireActivity().setTitle(R.string.app_name);
        scheduleNextSlide();
    }

    @Override
    public void onPause() {
        super.onPause();
        handler.removeCallbacks(autoSlide);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        handler.removeCallbacks(autoSlide);
        carousel = null;
        dots = null;
    }

    private void scheduleNextSlide() {
        handler.removeCallbacks(autoSlide);
        handler.postDelayed(autoSlide, SLIDE_INTERVAL_MS);
    }

    private void buildDots(int count) {
        int size = getResources().getDimensionPixelSize(R.dimen.dot_size);
        int margin = getResources().getDimensionPixelSize(R.dimen.dot_margin);
        for (int i = 0; i < count; i++) {
            View dot = new View(requireContext());
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(size, size);
            lp.setMargins(margin, 0, margin, 0);
            dot.setBackgroundResource(R.drawable.dot_selector);
            dots.addView(dot, lp);
        }
        selectDot(0);
    }

    private void selectDot(int position) {
        if (dots == null) {
            return;
        }
        for (int i = 0; i < dots.getChildCount(); i++) {
            dots.getChildAt(i).setSelected(i == position);
        }
    }
}
