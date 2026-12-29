package com.campusbites.app;

import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.campusbites.app.data.DatabaseHelper;
import com.campusbites.app.data.FoodItem;
import com.campusbites.app.data.Review;
import com.campusbites.app.util.CategoryStyle;
import com.campusbites.app.util.Format;
import com.campusbites.app.util.Prefs;
import com.campusbites.app.util.TimeUtils;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.List;

public class ItemDetailsActivity extends AppCompatActivity {

    private static final String EXTRA_ITEM_ID = "item_id";
    private static final int MAX_QUANTITY = 20;

    private DatabaseHelper db;
    private long itemId;
    private FoodItem item;
    private int quantity = 1;

    private TextView quantityText;
    private MaterialButton addButton;
    private RatingBar ratingBar;
    private TextView ratingText;
    private LinearLayout reviewsContainer;
    private TextView noReviews;

    public static Intent intent(Context context, long itemId) {
        return new Intent(context, ItemDetailsActivity.class).putExtra(EXTRA_ITEM_ID, itemId);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_item_details);

        db = DatabaseHelper.getInstance(this);
        itemId = getIntent().getLongExtra(EXTRA_ITEM_ID, -1);
        item = db.getFoodItem(itemId);
        if (item == null) {
            finish();
            return;
        }

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setTitle(item.name);
        toolbar.setNavigationOnClickListener(v -> finish());

        int color = ContextCompat.getColor(this, CategoryStyle.color(item.category));
        View header = findViewById(R.id.details_header);
        header.setBackgroundColor(color);
        ImageView icon = findViewById(R.id.details_icon);
        icon.setImageResource(CategoryStyle.icon(item.category));

        TextView name = findViewById(R.id.details_name);
        TextView category = findViewById(R.id.details_category);
        TextView price = findViewById(R.id.details_price);
        TextView calories = findViewById(R.id.details_calories);
        TextView description = findViewById(R.id.details_description);
        name.setText(item.name);
        category.setText(item.category);
        category.setBackgroundTintList(ColorStateList.valueOf(color));
        price.setText(Format.price(item.price));
        calories.setText(getString(R.string.calories_format, item.calories));
        description.setText(item.description);

        quantityText = findViewById(R.id.quantity_text);
        addButton = findViewById(R.id.btn_add_to_cart);
        findViewById(R.id.btn_decrease).setOnClickListener(v -> changeQuantity(-1));
        findViewById(R.id.btn_increase).setOnClickListener(v -> changeQuantity(1));
        addButton.setOnClickListener(v -> addToCart());
        updateQuantity();

        ratingBar = findViewById(R.id.details_rating_bar);
        ratingText = findViewById(R.id.details_rating_text);
        reviewsContainer = findViewById(R.id.reviews_container);
        noReviews = findViewById(R.id.no_reviews);
        findViewById(R.id.btn_write_review).setOnClickListener(v -> showReviewDialog());
        loadReviews();
    }

    private void changeQuantity(int delta) {
        quantity = Math.max(1, Math.min(MAX_QUANTITY, quantity + delta));
        updateQuantity();
    }

    private void updateQuantity() {
        quantityText.setText(String.valueOf(quantity));
        addButton.setText(getString(R.string.add_to_cart_total, Format.price(item.price * quantity)));
    }

    private void addToCart() {
        db.addToCart(item.id, quantity);
        Snackbar.make(findViewById(R.id.details_root),
                        getString(R.string.added_quantity_to_cart, quantity, item.name), Snackbar.LENGTH_LONG)
                .setAction(R.string.view_cart, v -> {
                    Intent intent = new Intent(this, MainActivity.class)
                            .putExtra(MainActivity.EXTRA_OPEN_TAB, MainActivity.TAB_CART)
                            .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                    startActivity(intent);
                    finish();
                })
                .show();
        quantity = 1;
        updateQuantity();
    }

    private void loadReviews() {
        item = db.getFoodItem(itemId);
        ratingBar.setRating((float) item.avgRating);
        if (item.reviewCount == 0) {
            ratingText.setText(R.string.no_ratings_yet);
        } else {
            ratingText.setText(getResources().getQuantityString(R.plurals.rating_summary,
                    item.reviewCount, item.avgRating, item.reviewCount));
        }

        reviewsContainer.removeAllViews();
        List<Review> reviews = db.getReviews(itemId);
        noReviews.setVisibility(reviews.isEmpty() ? View.VISIBLE : View.GONE);
        LayoutInflater inflater = LayoutInflater.from(this);
        for (Review r : reviews) {
            View row = inflater.inflate(R.layout.item_review, reviewsContainer, false);
            ((TextView) row.findViewById(R.id.review_name)).setText(r.reviewer);
            ((TextView) row.findViewById(R.id.review_date)).setText(TimeUtils.displayShortDate(r.createdAt));
            ((RatingBar) row.findViewById(R.id.review_rating)).setRating(r.rating);
            TextView comment = row.findViewById(R.id.review_comment);
            if (r.comment == null || r.comment.trim().isEmpty()) {
                comment.setVisibility(View.GONE);
            } else {
                comment.setText(r.comment);
            }
            reviewsContainer.addView(row);
        }
    }

    private void showReviewDialog() {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_review, null);
        RatingBar rating = view.findViewById(R.id.dialog_rating);
        TextInputLayout nameLayout = view.findViewById(R.id.dialog_name_layout);
        TextInputEditText nameInput = view.findViewById(R.id.dialog_name);
        TextInputEditText commentInput = view.findViewById(R.id.dialog_comment);
        nameInput.setText(Prefs.studentName(this));

        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle(getString(R.string.review_dialog_title, item.name))
                .setView(view)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.submit, null)
                .create();

        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(b -> {
            String name = nameInput.getText() == null ? "" : nameInput.getText().toString().trim();
            String comment = commentInput.getText() == null ? "" : commentInput.getText().toString().trim();
            if (rating.getRating() < 1) {
                Toast.makeText(this, R.string.error_rating, Toast.LENGTH_SHORT).show();
                return;
            }
            if (name.isEmpty()) {
                nameLayout.setError(getString(R.string.error_required));
                return;
            }
            db.addReview(itemId, name, rating.getRating(), comment);
            Prefs.saveName(this, name);
            dialog.dismiss();
            loadReviews();
            Snackbar.make(findViewById(R.id.details_root), R.string.review_thanks, Snackbar.LENGTH_SHORT).show();
        }));
        dialog.show();
    }
}
