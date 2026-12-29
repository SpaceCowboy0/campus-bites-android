package com.campusbites.app.ui;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.campusbites.app.ItemDetailsActivity;
import com.campusbites.app.MainActivity;
import com.campusbites.app.R;
import com.campusbites.app.adapter.FoodAdapter;
import com.campusbites.app.data.DatabaseHelper;
import com.campusbites.app.data.FoodItem;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.List;

public class MenuFragment extends Fragment implements FoodAdapter.Listener {

    private DatabaseHelper db;
    private FoodAdapter adapter;
    private TextView resultCount;
    private TextView emptyView;

    private String query = "";
    private String category = null;
    private int sort = DatabaseHelper.SORT_RECOMMENDED;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_menu, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        db = DatabaseHelper.getInstance(requireContext());
        resultCount = view.findViewById(R.id.result_count);
        emptyView = view.findViewById(R.id.empty_view);

        RecyclerView list = view.findViewById(R.id.menu_list);
        list.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new FoodAdapter(this);
        list.setAdapter(adapter);

        EditText search = view.findViewById(R.id.search_input);
        search.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                query = s.toString();
                load();
            }
        });

        setupChips(view.findViewById(R.id.category_chips));
        setupSort(view.findViewById(R.id.sort_spinner));
        load();
    }

    @Override
    public void onResume() {
        super.onResume();
        requireActivity().setTitle(R.string.title_menu);
        load();
    }

    private void setupChips(ChipGroup group) {
        List<String> names = new ArrayList<>();
        names.add(getString(R.string.all));
        names.addAll(db.getCategories());
        LayoutInflater inflater = LayoutInflater.from(requireContext());
        for (int i = 0; i < names.size(); i++) {
            Chip chip = (Chip) inflater.inflate(R.layout.item_chip, group, false);
            chip.setId(View.generateViewId());
            chip.setText(names.get(i));
            chip.setTag(i == 0 ? null : names.get(i));
            group.addView(chip);
            if (i == 0) {
                chip.setChecked(true);
            }
        }
        group.setOnCheckedStateChangeListener((g, checkedIds) -> {
            if (checkedIds.isEmpty()) {
                return;
            }
            Chip chip = g.findViewById(checkedIds.get(0));
            category = chip == null ? null : (String) chip.getTag();
            load();
        });
    }

    private void setupSort(Spinner spinner) {
        ArrayAdapter<CharSequence> sortAdapter = ArrayAdapter.createFromResource(requireContext(),
                R.array.sort_options, android.R.layout.simple_spinner_item);
        sortAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(sortAdapter);
        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (sort != position) {
                    sort = position;
                    load();
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    private void load() {
        if (adapter == null || !isAdded()) {
            return;
        }
        List<FoodItem> items = db.searchMenuItems(query, category, sort);
        adapter.submit(items);
        resultCount.setText(getResources().getQuantityString(R.plurals.items_found, items.size(), items.size()));
        emptyView.setVisibility(items.isEmpty() ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onItemClick(FoodItem item) {
        startActivity(ItemDetailsActivity.intent(requireContext(), item.id));
    }

    @Override
    public void onAddClick(FoodItem item) {
        db.addToCart(item.id, 1);
        MainActivity activity = (MainActivity) requireActivity();
        activity.refreshCartBadge();
        Snackbar.make(requireView(), getString(R.string.added_to_cart, item.name), Snackbar.LENGTH_SHORT)
                .setAnchorView(activity.getBottomNav())
                .setAction(R.string.view_cart, v -> activity.openTab(R.id.nav_cart))
                .show();
    }
}
