package com.campusbites.app.ui;

import android.app.DatePickerDialog;
import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.campusbites.app.MainActivity;
import com.campusbites.app.R;
import com.campusbites.app.data.DatabaseHelper;
import com.campusbites.app.data.Reservation;
import com.campusbites.app.notify.NotificationHelper;
import com.campusbites.app.util.Prefs;
import com.campusbites.app.util.TimeUtils;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class ReservationFragment extends Fragment {

    private static final long REMINDER_BEFORE_MS = 30 * 60 * 1000L;
    private static final long MIN_REMINDER_DELAY_MS = 10_000L;
    private static final int MAX_GUESTS = 8;

    private DatabaseHelper db;

    private TextInputLayout nameLayout;
    private TextInputLayout idLayout;
    private TextInputLayout dateLayout;
    private TextInputEditText nameInput;
    private TextInputEditText idInput;
    private TextInputEditText dateInput;
    private TextInputEditText notesInput;
    private TextView availabilityText;
    private LinearLayout reservationsContainer;
    private TextView noReservations;

    private final List<String> timeSlots = TimeUtils.timeSlots();
    private List<String> areas;
    private String selectedDate;
    private int timeIndex = 0;
    private int guests = 1;
    private int areaIndex = 0;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_reservation, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        db = DatabaseHelper.getInstance(requireContext());
        areas = Arrays.asList(getResources().getStringArray(R.array.seating_areas));

        nameLayout = view.findViewById(R.id.name_layout);
        idLayout = view.findViewById(R.id.student_id_layout);
        dateLayout = view.findViewById(R.id.date_layout);
        nameInput = view.findViewById(R.id.name_input);
        idInput = view.findViewById(R.id.student_id_input);
        dateInput = view.findViewById(R.id.date_input);
        notesInput = view.findViewById(R.id.notes_input);
        availabilityText = view.findViewById(R.id.availability_text);
        reservationsContainer = view.findViewById(R.id.reservations_container);
        noReservations = view.findViewById(R.id.no_reservations);

        nameInput.setText(Prefs.studentName(requireContext()));
        idInput.setText(Prefs.studentId(requireContext()));
        dateInput.setOnClickListener(v -> pickDate());

        List<String> timeLabels = new ArrayList<>();
        for (String slot : timeSlots) {
            timeLabels.add(TimeUtils.displayTime(slot));
        }
        List<String> guestLabels = new ArrayList<>();
        for (int i = 1; i <= MAX_GUESTS; i++) {
            guestLabels.add(String.valueOf(i));
        }

        setupDropdown(view.findViewById(R.id.time_input), timeLabels, timeIndex, position -> {
            timeIndex = position;
            updateAvailability();
        });
        setupDropdown(view.findViewById(R.id.guests_input), guestLabels, guests - 1,
                position -> guests = position + 1);
        setupDropdown(view.findViewById(R.id.area_input), areas, areaIndex, position -> {
            areaIndex = position;
            updateAvailability();
        });

        view.findViewById(R.id.btn_reserve).setOnClickListener(v -> submit());
        updateAvailability();
    }

    @Override
    public void onResume() {
        super.onResume();
        requireActivity().setTitle(R.string.title_reserve);
        loadReservations();
    }

    private interface OnPick {
        void picked(int position);
    }

    private void setupDropdown(MaterialAutoCompleteTextView field, List<String> options, int selected,
                               OnPick listener) {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_list_item_1, options);
        field.setAdapter(adapter);
        field.setText(options.get(selected), false);
        field.setOnItemClickListener((parent, v, position, id) -> listener.picked(position));
    }

    private void pickDate() {
        Calendar now = Calendar.getInstance();
        DatePickerDialog dialog = new DatePickerDialog(requireContext(), (picker, year, month, day) -> {
            selectedDate = String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, day);
            dateInput.setText(TimeUtils.displayDate(selectedDate));
            dateLayout.setError(null);
            updateAvailability();
        }, now.get(Calendar.YEAR), now.get(Calendar.MONTH), now.get(Calendar.DAY_OF_MONTH));
        dialog.getDatePicker().setMinDate(now.getTimeInMillis() - 1000);
        Calendar max = Calendar.getInstance();
        max.add(Calendar.DAY_OF_MONTH, 30);
        dialog.getDatePicker().setMaxDate(max.getTimeInMillis());
        dialog.show();
    }

    private void updateAvailability() {
        if (availabilityText == null) {
            return;
        }
        if (selectedDate == null) {
            availabilityText.setText(R.string.select_date_hint);
            availabilityText.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_secondary));
            return;
        }
        int free = db.countAvailableTables(selectedDate, timeSlots.get(timeIndex), areas.get(areaIndex));
        availabilityText.setText(getResources().getQuantityString(R.plurals.tables_available, free,
                free, DatabaseHelper.TABLES_PER_AREA));
        availabilityText.setTextColor(ContextCompat.getColor(requireContext(),
                free > 0 ? R.color.success : R.color.error));
    }

    private String text(TextInputEditText input) {
        return input.getText() == null ? "" : input.getText().toString().trim();
    }

    private void submit() {
        String name = text(nameInput);
        String studentId = text(idInput);
        String notes = text(notesInput);

        boolean valid = true;
        if (name.isEmpty()) {
            nameLayout.setError(getString(R.string.error_required));
            valid = false;
        } else {
            nameLayout.setError(null);
        }
        if (!studentId.matches("\\d{9}")) {
            idLayout.setError(getString(R.string.error_student_id));
            valid = false;
        } else {
            idLayout.setError(null);
        }
        if (selectedDate == null) {
            dateLayout.setError(getString(R.string.error_date));
            valid = false;
        } else {
            dateLayout.setError(null);
        }
        if (!valid) {
            return;
        }

        String time = timeSlots.get(timeIndex);
        long startMillis = TimeUtils.toMillis(selectedDate, time);
        if (startMillis <= System.currentTimeMillis()) {
            showMessage(getString(R.string.error_time_passed));
            return;
        }

        String area = areas.get(areaIndex);
        Reservation r = db.addReservation(name, studentId, selectedDate, time, guests, area, notes);
        if (r == null) {
            showMessage(getString(R.string.error_no_tables));
            updateAvailability();
            return;
        }
        Prefs.saveStudent(requireContext(), name, studentId);
        notifyReservation(r, startMillis);

        notesInput.setText("");
        updateAvailability();
        loadReservations();
        showMessage(getString(R.string.reservation_success, r.tableNo, r.area));
    }

    private void notifyReservation(Reservation r, long startMillis) {
        Context app = requireContext().getApplicationContext();
        int notificationId = NotificationHelper.RESERVATION_BASE_ID + (int) r.id;
        String when = TimeUtils.displayDate(r.date) + ", " + TimeUtils.displayTime(r.time);
        String details = getResources().getQuantityString(R.plurals.reservation_details, r.guests,
                r.tableNo, r.area, when, r.guests);

        NotificationHelper.show(app, NotificationHelper.CHANNEL_RESERVATIONS, notificationId,
                getString(R.string.reservation_confirmed_title), details);

        long delay = Math.max(startMillis - REMINDER_BEFORE_MS - System.currentTimeMillis(), MIN_REMINDER_DELAY_MS);
        NotificationHelper.schedule(app, tag(r.id), NotificationHelper.CHANNEL_RESERVATIONS, notificationId,
                getString(R.string.reservation_reminder_title),
                getString(R.string.reservation_reminder_text, TimeUtils.displayTime(r.time), r.tableNo, r.area),
                delay, -1);
    }

    private static String tag(long reservationId) {
        return "reservation_" + reservationId;
    }

    private void loadReservations() {
        if (reservationsContainer == null) {
            return;
        }
        reservationsContainer.removeAllViews();
        List<Reservation> list = db.getUpcomingReservations(TimeUtils.today());
        noReservations.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
        LayoutInflater inflater = LayoutInflater.from(requireContext());
        for (Reservation r : list) {
            View row = inflater.inflate(R.layout.item_reservation, reservationsContainer, false);
            ((TextView) row.findViewById(R.id.res_datetime)).setText(
                    TimeUtils.displayDate(r.date) + " • " + TimeUtils.displayTime(r.time));
            ((TextView) row.findViewById(R.id.res_details)).setText(getResources().getQuantityString(
                    R.plurals.reservation_row, r.guests, r.area, r.tableNo, r.guests));
            ((TextView) row.findViewById(R.id.res_name)).setText(
                    getString(R.string.reservation_for, r.studentName, r.studentId));
            row.findViewById(R.id.btn_cancel_reservation).setOnClickListener(v -> confirmCancel(r));
            reservationsContainer.addView(row);
        }
    }

    private void confirmCancel(Reservation r) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.cancel_reservation_title)
                .setMessage(R.string.cancel_reservation_message)
                .setNegativeButton(R.string.keep, null)
                .setPositiveButton(R.string.cancel_reservation, (d, w) -> {
                    db.deleteReservation(r.id);
                    NotificationHelper.cancel(requireContext().getApplicationContext(), tag(r.id),
                            NotificationHelper.RESERVATION_BASE_ID + (int) r.id);
                    loadReservations();
                    updateAvailability();
                    showMessage(getString(R.string.reservation_cancelled));
                })
                .show();
    }

    private void showMessage(String message) {
        MainActivity activity = (MainActivity) requireActivity();
        Snackbar.make(requireView(), message, Snackbar.LENGTH_LONG)
                .setAnchorView(activity.getBottomNav())
                .show();
    }
}
