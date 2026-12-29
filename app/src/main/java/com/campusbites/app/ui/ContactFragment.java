package com.campusbites.app.ui;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.campusbites.app.R;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class ContactFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_contact, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        view.findViewById(R.id.btn_email).setOnClickListener(v ->
                sendEmail(getString(R.string.contact_email), getString(R.string.email_subject), ""));
        view.findViewById(R.id.btn_phone).setOnClickListener(v ->
                open(new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + getString(R.string.contact_phone)))));
        view.findViewById(R.id.btn_x).setOnClickListener(v -> openUrl(getString(R.string.contact_x_url)));
        view.findViewById(R.id.btn_instagram).setOnClickListener(v -> openUrl(getString(R.string.contact_instagram_url)));
        view.findViewById(R.id.btn_location).setOnClickListener(v -> open(new Intent(Intent.ACTION_VIEW,
                Uri.parse("geo:0,0?q=" + Uri.encode(getString(R.string.contact_location_query))))));

        TextInputLayout messageLayout = view.findViewById(R.id.message_layout);
        TextInputEditText messageInput = view.findViewById(R.id.message_input);
        view.findViewById(R.id.btn_send).setOnClickListener(v -> {
            String message = messageInput.getText() == null ? "" : messageInput.getText().toString().trim();
            if (message.isEmpty()) {
                messageLayout.setError(getString(R.string.error_required));
                return;
            }
            messageLayout.setError(null);
            sendEmail(getString(R.string.contact_email), getString(R.string.feedback_subject), message);
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        requireActivity().setTitle(R.string.title_contact);
    }

    private void sendEmail(String to, String subject, String body) {
        Uri uri = Uri.parse("mailto:" + to
                + "?subject=" + Uri.encode(subject)
                + "&body=" + Uri.encode(body));
        Intent intent = new Intent(Intent.ACTION_SENDTO, uri);
        intent.putExtra(Intent.EXTRA_SUBJECT, subject);
        intent.putExtra(Intent.EXTRA_TEXT, body);
        open(intent);
    }

    private void openUrl(String url) {
        open(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
    }

    private void open(Intent intent) {
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(requireContext(), R.string.no_app_found, Toast.LENGTH_SHORT).show();
        }
    }
}
