package org.cuatrovientos.mymail.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.fragment.app.Fragment;

import org.cuatrovientos.mymail.R;

public class DetailsFragment extends Fragment {
    private TextView tvSubject;
    private TextView tvFrom;
    private TextView tvMessage;

    public DetailsFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_details, container, false);
        tvSubject = view.findViewById(R.id.tvSubject);
        tvFrom = view.findViewById(R.id.tvFrom);
        tvMessage = view.findViewById(R.id.tvMessage);
        return view;
    }

    public void renderMail(String subject, String from, String message) {
        tvSubject.setText(subject);
        tvFrom.setText(from);
        tvMessage.setText(message);
    }
}