package com.example.studienplan.dialog;

import android.app.Dialog;
import android.app.TimePickerDialog;
import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.NumberPicker;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;

import com.example.studienplan.listener.AddTerminListener;
import com.example.studienplan.model.Event;
import com.example.studienplan.R;

import java.text.SimpleDateFormat;
import java.util.Calendar;


/**
DialogFragment, welches ermöglicht einen neuen Termin einzutragen

Erstellt von: Nurettin Dursun
 **/

public class AddTerminDialog extends DialogFragment {
    /**Listener für das hinzufügen eines neuen Termins**/
    private AddTerminListener listener;

    /**
     * wird aufgerufen, wenn das Fragment an einem Kontext angehängt wird.
     * Wird geprüft, ob der Kontext das Interface {@link AddTerminListener} implementiert.
     */
    @Override
    public void onAttach(@NonNull Context context){
        super.onAttach(context);
        if(context instanceof AddTerminListener){
            listener = (AddTerminListener) context;
        } else{
            throw new RuntimeException(context.toString() + " must implement AddTerminListener");
        }
    }


    /**
     *Erstellt den Dialog, inistialisiert die UI Elemente und setzt
     * Listener für Datum, Uhrzeit und das Speichern.
     *
     * @param savedInstanceState
     * @return der erstellte Dialog
     */
    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        View view = LayoutInflater.from(getContext()).inflate(R.layout.dialog_add_termin, null);

        //UI-Elemnte
        EditText titleInput = view.findViewById(R.id.editTitle);
        EditText notesInput = view.findViewById(R.id.editNotes);
        EditText startDateInput = view.findViewById(R.id.startDateInput);
        EditText endDateInput = view.findViewById(R.id.endDateInput);
        EditText startTimeInput = view.findViewById(R.id.editStartTime);
        EditText endTimeInput = view.findViewById(R.id.editEndTime);
        NumberPicker dayPicker = view.findViewById(R.id.dayPicker);
        CheckBox onlyWeekCheckbox = view.findViewById(R.id.onlyWeekCheckbox);

        // Datum/Uhrzeit-Picker
        startDateInput.setOnClickListener(v -> showDatePicker(startDateInput));
        endDateInput.setOnClickListener(v -> showDatePicker(endDateInput));
        startTimeInput.setOnClickListener(v -> showTimePicker(startTimeInput));
        endTimeInput.setOnClickListener(v -> showTimePicker(endTimeInput));

        // Wochentage für Event
        dayPicker.setMinValue(1);
        dayPicker.setMaxValue(7);
        dayPicker.setDisplayedValues(new String[]{"Mo","Di","Mi","Do","Fr","Sa","So"});

        return new AlertDialog.Builder(requireContext())
                .setTitle("Neuen Event eintragen")
                .setView(view)
                .setPositiveButton("Speichern", (dialog, which) -> {
                    // Eingaben auslesen
                    String title = titleInput.getText().toString().trim();
                    String notes = notesInput.getText().toString().trim();
                    int day = dayPicker.getValue();
                    String startTime = startTimeInput.getText().toString().trim();
                    String endTime = endTimeInput.getText().toString().trim();
                    String startDate = startDateInput.getText().toString().trim();
                    String endDate = endDateInput.getText().toString().trim();
                    boolean onlyWeek = onlyWeekCheckbox.isChecked();

                    Event event;
                    if (onlyWeek) {
                        //Nur für die Woche gültig -> Checkbox Nur KW
                        Calendar cal = Calendar.getInstance();
                        try {
                            if (!startDate.isEmpty()) {
                                cal.setTime(new SimpleDateFormat("dd/MM/yyyy").parse(startDate));
                            }
                        } catch (Exception e) { e.printStackTrace(); }

                        int week = cal.get(Calendar.WEEK_OF_YEAR);
                        int year = cal.get(Calendar.YEAR);

                        event = new Event(title, day, startTime, endTime, notes, week, "", "", true, year);

                    } else {
                        // Zeitraum-Event
                        if (startDate.isEmpty()) startDate = "";
                        if (endDate.isEmpty()) endDate = "";
                        event = new Event(title, day, startTime, endTime, notes, 0, startDate, endDate, false, 0);
                    }

                    // Event an Listener übergeben
                    listener.onTerminAdded(event);
                })
                .setNegativeButton("Abbrechen", null)
                .create();
    }


    /**
     * Zeigt einen TimePickerDialog zum Auswählen der Zeiten an.
     *
     *
     * @param field EditText-Feld
     */
    private void showTimePicker(EditText field){
        Calendar cal = Calendar.getInstance();
        int hour = cal.get(Calendar.HOUR_OF_DAY);
        int minute = cal.get(Calendar.MINUTE);

        new TimePickerDialog(requireContext(), (view, h, m) -> {
            field.setText(String.format("%02d:%02d", h, m));
        }, hour, minute, true).show();
    }

    private void showDatePicker(EditText field){
        Calendar cal = Calendar.getInstance();
        int year = cal.get(Calendar.YEAR);
        int month = cal.get(Calendar.MONTH);
        int day = cal.get(Calendar.DAY_OF_MONTH);

        new android.app.DatePickerDialog(requireContext(), (view, y, m, d) -> {
            field.setText(String.format("%02d/%02d/%04d", d, m+1, y));
        }, year, month, day).show();
    }
}
