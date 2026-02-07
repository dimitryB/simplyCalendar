package com.kitten.offlinecalendar.ui.export;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.content.DialogInterface;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.kitten.offlinecalendar.R;
import com.kitten.offlinecalendar.util.font.TypefaceUtil;

public class ExportDialogFragment extends DialogFragment {
    public interface Listener {
        void onExportHorizonSelected(int days);
    }

    private Listener listener;

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof Listener) {
            listener = (Listener) context;
        }
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        View view = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_export, null, false);
        TypefaceUtil.applyToViewTree(requireContext(), view);

        final Spinner spinnerHorizon = view.findViewById(R.id.spinnerHorizon);
        final EditText editCustomDays = view.findViewById(R.id.editCustomDays);

        ArrayAdapter<String> adapter = new ArrayAdapter<String>(requireContext(), android.R.layout.simple_spinner_item,
                new String[]{"30", "90", "180", "365", "Custom"});
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerHorizon.setAdapter(adapter);

        spinnerHorizon.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                editCustomDays.setVisibility(position == 4 ? View.VISIBLE : View.GONE);
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {
            }
        });

        return new AlertDialog.Builder(requireContext())
                .setTitle(R.string.export_csv)
                .setView(view)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.share, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        int days = 365;
                        String selected = (String) spinnerHorizon.getSelectedItem();
                        if (!"Custom".equals(selected)) {
                            days = Integer.parseInt(selected);
                        } else if (!TextUtils.isEmpty(editCustomDays.getText())) {
                            try {
                                days = Integer.parseInt(editCustomDays.getText().toString().trim());
                            } catch (Exception ignored) {
                                days = 365;
                            }
                        }
                        if (listener != null) {
                            listener.onExportHorizonSelected(Math.max(1, days));
                        }
                    }
                })
                .create();
    }
}
