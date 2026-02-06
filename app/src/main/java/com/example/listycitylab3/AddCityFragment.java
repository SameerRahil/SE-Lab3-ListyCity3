package com.example.listycitylab3;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

public class AddCityFragment extends DialogFragment {

    public interface AddCityDialogListener {
        void addCity(City city);
        void editCity(int position, String newCityName, String newProvince);
    }

    private AddCityDialogListener listener;

    private static final String ARG_MODE = "mode";
    private static final String MODE_ADD = "add";
    private static final String MODE_EDIT = "edit";

    private static final String ARG_POSITION = "position";
    private static final String ARG_CITY = "city";

    public AddCityFragment() { }

    public static AddCityFragment newInstanceForAdd() {
        AddCityFragment fragment = new AddCityFragment();
        Bundle args = new Bundle();
        args.putString(ARG_MODE, MODE_ADD);
        fragment.setArguments(args);
        return fragment;
    }

    public static AddCityFragment newInstanceForEdit(City city, int position) {
        AddCityFragment fragment = new AddCityFragment();
        Bundle args = new Bundle();
        args.putString(ARG_MODE, MODE_EDIT);
        args.putInt(ARG_POSITION, position);
        args.putSerializable(ARG_CITY, city); //got aid from ai here for better UI in app
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof AddCityDialogListener) {
            listener = (AddCityDialogListener) context;
        } else {
            throw new RuntimeException(context + " must implement AddCityDialogListener");
        }
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {

        View view = LayoutInflater.from(getContext()).inflate(R.layout.fragment_add_city, null);

        EditText editCityName = view.findViewById(R.id.edit_text_city_text);
        EditText editProvinceName = view.findViewById(R.id.edit_text_province_text);

        Bundle args = getArguments();
        String mode = (args != null) ? args.getString(ARG_MODE, MODE_ADD) : MODE_ADD;
        int position = (args != null) ? args.getInt(ARG_POSITION, -1) : -1;

        City city = null;
        if (args != null) {
            Object obj = args.getSerializable(ARG_CITY);
            if (obj instanceof City) city = (City) obj;
        }

        boolean isEdit = MODE_EDIT.equals(mode) && city != null && position >= 0;

        if (isEdit) {
            editCityName.setText(city.getName());
            editProvinceName.setText(city.getProvince());
        }

        final boolean isEditFinal = isEdit;
        final int positionFinal = position;

        String title = isEdit ? "Edit city" : "Add a city";
        String positive = isEdit ? "Save" : "Add";

        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        return builder
                .setView(view)
                .setTitle(title)
                .setNegativeButton("Cancel", null)
                .setPositiveButton(positive, (dialog, which) -> {
                    String newName = editCityName.getText().toString().trim();
                    String newProv = editProvinceName.getText().toString().trim();

                    if (isEditFinal) {
                        listener.editCity(positionFinal, newName, newProv);
                    } else {
                        listener.addCity(new City(newName, newProv));
                    }
                })
                .create();
    }
}
