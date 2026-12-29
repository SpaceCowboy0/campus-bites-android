package com.campusbites.app;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.View;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.campusbites.app.data.DatabaseHelper;
import com.campusbites.app.notify.NotificationHelper;
import com.campusbites.app.ui.CartFragment;
import com.campusbites.app.ui.ContactFragment;
import com.campusbites.app.ui.HomeFragment;
import com.campusbites.app.ui.MenuFragment;
import com.campusbites.app.ui.ReservationFragment;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.badge.BadgeDrawable;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    public static final String EXTRA_OPEN_TAB = "open_tab";
    public static final String TAB_CART = "cart";

    private BottomNavigationView bottomNav;

    private final ActivityResultLauncher<String> notificationPermission =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        NotificationHelper.createChannels(this);
        askNotificationPermission();

        bottomNav = findViewById(R.id.bottom_nav);
        bottomNav.setOnItemSelectedListener(item -> {
            showFragment(item.getItemId());
            return true;
        });
        bottomNav.setOnItemReselectedListener(item -> {
        });

        if (savedInstanceState == null) {
            showFragment(R.id.nav_home);
            handleIntent(getIntent());
        }
    }

    @Override
    protected void onNewIntent(@NonNull Intent intent) {
        super.onNewIntent(intent);
        handleIntent(intent);
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshCartBadge();
    }

    private void handleIntent(Intent intent) {
        if (intent != null && TAB_CART.equals(intent.getStringExtra(EXTRA_OPEN_TAB))) {
            bottomNav.setSelectedItemId(R.id.nav_cart);
        }
    }

    private void askNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS);
        }
    }

    private void showFragment(int itemId) {
        Fragment fragment;
        if (itemId == R.id.nav_menu) {
            fragment = new MenuFragment();
        } else if (itemId == R.id.nav_cart) {
            fragment = new CartFragment();
        } else if (itemId == R.id.nav_reserve) {
            fragment = new ReservationFragment();
        } else if (itemId == R.id.nav_contact) {
            fragment = new ContactFragment();
        } else {
            fragment = new HomeFragment();
        }
        getSupportFragmentManager()
                .beginTransaction()
                .setCustomAnimations(android.R.anim.fade_in, android.R.anim.fade_out)
                .replace(R.id.fragment_container, fragment)
                .commit();
    }

    public void openTab(int navItemId) {
        bottomNav.setSelectedItemId(navItemId);
    }

    public View getBottomNav() {
        return bottomNav;
    }

    public void refreshCartBadge() {
        if (bottomNav == null) {
            return;
        }
        int count = DatabaseHelper.getInstance(this).getCartCount();
        BadgeDrawable badge = bottomNav.getOrCreateBadge(R.id.nav_cart);
        badge.setBackgroundColor(ContextCompat.getColor(this, R.color.secondary));
        badge.setNumber(count);
        badge.setVisible(count > 0);
    }
}
