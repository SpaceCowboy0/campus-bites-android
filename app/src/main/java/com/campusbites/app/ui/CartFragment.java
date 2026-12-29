package com.campusbites.app.ui;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.campusbites.app.MainActivity;
import com.campusbites.app.R;
import com.campusbites.app.adapter.CartAdapter;
import com.campusbites.app.data.CartItem;
import com.campusbites.app.data.DatabaseHelper;
import com.campusbites.app.notify.NotificationHelper;
import com.campusbites.app.util.Format;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;

import java.util.List;

public class CartFragment extends Fragment implements CartAdapter.Listener {

    private static final long ORDER_READY_DELAY_MS = 30_000;

    private DatabaseHelper db;
    private CartAdapter adapter;
    private RecyclerView list;
    private View emptyView;
    private View summaryCard;
    private TextView countText;
    private TextView totalText;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_cart, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        db = DatabaseHelper.getInstance(requireContext());
        list = view.findViewById(R.id.cart_list);
        emptyView = view.findViewById(R.id.empty_cart);
        summaryCard = view.findViewById(R.id.summary_card);
        countText = view.findViewById(R.id.cart_count);
        totalText = view.findViewById(R.id.cart_total);

        list.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new CartAdapter(this);
        list.setAdapter(adapter);

        view.findViewById(R.id.btn_browse).setOnClickListener(v ->
                ((MainActivity) requireActivity()).openTab(R.id.nav_menu));
        view.findViewById(R.id.btn_place_order).setOnClickListener(v -> confirmOrder());
    }

    @Override
    public void onResume() {
        super.onResume();
        requireActivity().setTitle(R.string.title_cart);
        load();
    }

    private void load() {
        List<CartItem> items = db.getCartItems();
        adapter.submit(items);
        boolean empty = items.isEmpty();
        list.setVisibility(empty ? View.GONE : View.VISIBLE);
        summaryCard.setVisibility(empty ? View.GONE : View.VISIBLE);
        emptyView.setVisibility(empty ? View.VISIBLE : View.GONE);
        int count = db.getCartCount();
        countText.setText(getResources().getQuantityString(R.plurals.cart_items, count, count));
        totalText.setText(Format.price(db.getCartTotal()));
        ((MainActivity) requireActivity()).refreshCartBadge();
    }

    @Override
    public void onQuantityChange(CartItem item, int newQuantity) {
        db.setCartQuantity(item.itemId, newQuantity);
        load();
    }

    @Override
    public void onRemove(CartItem item) {
        db.removeFromCart(item.itemId);
        load();
    }

    private void confirmOrder() {
        String total = Format.price(db.getCartTotal());
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.confirm_order_title)
                .setMessage(getString(R.string.confirm_order_message, total))
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.place_order, (d, w) -> placeOrder())
                .show();
    }

    private void placeOrder() {
        long orderId = db.placeOrder();
        if (orderId < 0) {
            return;
        }
        Context app = requireContext().getApplicationContext();
        int notificationId = NotificationHelper.ORDER_BASE_ID + (int) orderId;
        NotificationHelper.show(app, NotificationHelper.CHANNEL_ORDERS, notificationId,
                getString(R.string.order_received_title, orderId),
                getString(R.string.order_received_text));
        NotificationHelper.schedule(app, "order_" + orderId, NotificationHelper.CHANNEL_ORDERS,
                notificationId,
                getString(R.string.order_ready_title, orderId),
                getString(R.string.order_ready_text),
                ORDER_READY_DELAY_MS, orderId);

        load();
        MainActivity activity = (MainActivity) requireActivity();
        Snackbar.make(requireView(), getString(R.string.order_placed, orderId), Snackbar.LENGTH_LONG)
                .setAnchorView(activity.getBottomNav())
                .show();
    }
}
