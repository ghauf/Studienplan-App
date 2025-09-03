package com.example.studienplan.ui.activity;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;

import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.Toast;

import com.example.studienplan.*;
import com.example.studienplan.database.Database;
import com.example.studienplan.model.Event;

import java.text.SimpleDateFormat;
import java.util.Calendar;

/**
 * Activity zum Erstellen und Bearbeiten von Events im Studienplan.
 * <p>
 * - Neue Events können für eine bestimmte Woche oder für einen Datumsbereich erstellt werden
 * - Events können ganztägig oder mit Start-/Endzeit angelegt werden
 * - Wiederholende (wöchentliche) Events werden automatisch bis Jahresende erstellt
 * <p>
 * Verantwortlich für:
 * <p>
 * -Darstellung und Verarbeitung des Event-Formulars
 * -Speichern und Aktualisieren von Events in der Datenbank
 * -Datum- und Zeit-Picker</li>
 * -Umschalten zwischen Einmal-, Wochen- und Wiederholungs-Events
 * <p>
 *
 * Estellt von David Ghafourian (DG) & Nurettin Dursun (ND)
 */


public class EventActivity extends AppCompatActivity {

    private Button btnExit, btnSave;
    private EditText eventNameText, editStartTime, editEndTime, editDate, notesText;
    private CheckBox onlyWeekCheckbox;
    private EditText startDateInput, endDateInput;
    private Switch switchToggle, repeatToggle;
    private Database db;
    private Calendar calendar;
    private int week, year;
    private Event existingEvent;
    private boolean isEditMode = false;


    /**
     * Initialisiert die Activity, setzt Layout und UI-Elemente,
     * verarbeitet übergebene Intent-Daten (Event bearbeiten oder neues Event).
     * Erstellt von DG & ND
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_event);

        db = new Database(this);
        calendar = Calendar.getInstance();

        // Get intent data
        isEditMode = getIntent().getBooleanExtra("isEdit", false);
        if (isEditMode) {
            existingEvent = getIntent().getParcelableExtra("event");
        }

        // UI Elemente
        btnExit = findViewById(R.id.btnExit);
        btnSave = findViewById(R.id.btnSave);
        eventNameText = findViewById(R.id.eventNameText);
        editStartTime = findViewById(R.id.editStartTime);
        editEndTime = findViewById(R.id.editEndTime);
        editDate = findViewById(R.id.editDate);
        notesText = findViewById(R.id.notesText);
        onlyWeekCheckbox = findViewById(R.id.onlyWeekCheckbox);
        startDateInput = findViewById(R.id.startDateInput);
        endDateInput = findViewById(R.id.endDateInput);
        switchToggle = findViewById(R.id.switchToggle);
        repeatToggle = findViewById(R.id.repeatToggle);

        LinearLayout durationDateLayout = findViewById(R.id.durationDateLayout);

        // Set default values or populate with existing event data
        if (isEditMode && existingEvent != null) {
            populateFormWithExistingEvent();
        } else {
            setDefaultDate();
            // Get week and year from intent for new events
            week = getIntent().getIntExtra("week", calendar.get(Calendar.WEEK_OF_YEAR));
            year = getIntent().getIntExtra("year", calendar.get(Calendar.YEAR));
        }

        // Datum / Uhrzeit Picker
        editDate.setOnClickListener(v -> showDatePicker(editDate));
        editStartTime.setOnClickListener(v -> showTimePicker(editStartTime));
        editEndTime.setOnClickListener(v -> showTimePicker(editEndTime));
        startDateInput.setOnClickListener(v -> showDatePicker(startDateInput));
        endDateInput.setOnClickListener(v -> showDatePicker(endDateInput));

        // All day Switch
        switchToggle.setOnCheckedChangeListener((buttonView, isChecked) -> {
            editStartTime.setEnabled(!isChecked);
            editEndTime.setEnabled(!isChecked);
            if (isChecked) {
                editStartTime.setText("All day");
                editEndTime.setText("");
            } else {
                if (!isEditMode || !existingEvent.getStartTime().equals("All day")) {
                    editStartTime.setText("");
                    editEndTime.setText("");
                }
            }
        });
        repeatToggle.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b){
                    onlyWeekCheckbox.setChecked(true);
                    onlyWeekCheckbox.setEnabled(false);
                    durationDateLayout.setVisibility(View.GONE);
                }else {
                    onlyWeekCheckbox.setEnabled(true);
                }
            }
        });
        // Nur KW Checkbox
        onlyWeekCheckbox.setOnCheckedChangeListener((buttonView, isChecked) -> {
            durationDateLayout.setVisibility(isChecked ? View.GONE : View.VISIBLE);
            editStartTime.setVisibility(View.VISIBLE);
            editEndTime.setVisibility(View.VISIBLE);
        });

        btnExit.setOnClickListener(v -> finish());
        btnSave.setOnClickListener(v -> saveEvent());
    }

    /**
     * Füllt das Formular mit Daten eines bestehenden Events (Edit-Modus).
     * Erstellt von DG
     */
    private void populateFormWithExistingEvent() {
        // Populate form with existing event data
        eventNameText.setText(existingEvent.getTitle());
        editStartTime.setText(existingEvent.getStartTime());
        editEndTime.setText(existingEvent.getEndTime());
        notesText.setText(existingEvent.getNotes());

        // Set date based on day of week
        setDateFromDayOfWeek(existingEvent.getDay());

        // Set only week checkbox
        onlyWeekCheckbox.setChecked(existingEvent.isOnlyWeek());
        repeatToggle.setChecked(existingEvent.isRecurring());
        if (existingEvent.isRecurring()){
            onlyWeekCheckbox.setChecked(true);
            onlyWeekCheckbox.setEnabled(false);

        }
        if (existingEvent.isOnlyWeek()) {
            startDateInput.setVisibility(View.GONE);
            endDateInput.setVisibility(View.GONE);
        } else {
            startDateInput.setText(existingEvent.getStartDate());
            endDateInput.setText(existingEvent.getEndDate());
        }

        // Set all day switch
        boolean isAllDay = "All day".equals(existingEvent.getStartTime());
        switchToggle.setChecked(isAllDay);
        if (isAllDay) {
            editStartTime.setEnabled(false);
            editEndTime.setEnabled(false);
            editEndTime.setText("");
        }
    }

    /**
     * Setzt das Formular-Datum auf den nächsten Wochentag des gegebenen Events.
     * @param dayOfWeek Tag der Woche (1=Montag, 7=Sonntag)
     * Erstellt von DG
     */
    private void setDateFromDayOfWeek(int dayOfWeek) {
        // Set date to the next occurrence of this day of week
        Calendar cal = Calendar.getInstance();
        int currentDayOfWeek = cal.get(Calendar.DAY_OF_WEEK);
        int daysToAdd = (dayOfWeek - currentDayOfWeek + 7) % 7;
        if (daysToAdd == 0) daysToAdd = 7; // Next week if today
        cal.add(Calendar.DAY_OF_MONTH, daysToAdd);

        int day = cal.get(Calendar.DAY_OF_MONTH);
        int month = cal.get(Calendar.MONTH) + 1;
        int year = cal.get(Calendar.YEAR);
        editDate.setText(String.format("%02d/%02d/%04d", day, month, year));
    }

    /**
     * Setzt das heutige Datum als Standardwert ins Datumsfeld
     * Erstellt von DG
     */
    private void setDefaultDate() {
        int day = calendar.get(Calendar.DAY_OF_MONTH);
        int month = calendar.get(Calendar.MONTH) + 1;
        int year = calendar.get(Calendar.YEAR);
        editDate.setText(String.format("%02d/%02d/%04d", day, month, year));
    }

    /**
     * Öffnet einen DatePickerDialog und schreibt das gewählte Datum in das übergebene Feld
     * @param field EditText, in den das Datum geschrieben wird
     * Erstellt von ND
     */
    private void showDatePicker(final EditText field) {
        Calendar cal = Calendar.getInstance();
        int year = cal.get(Calendar.YEAR);
        int month = cal.get(Calendar.MONTH);
        int day = cal.get(Calendar.DAY_OF_MONTH);

        new DatePickerDialog(this, (view, y, m, d) -> {
            field.setText(String.format("%02d/%02d/%04d", d, m + 1, y));
        }, year, month, day).show();
    }

    /**
     * Öffnet einen TimePickerDialog und schreibt die gewählte Zeit in das übergebene Feld
     * @param field EditText, in den die Uhrzeit geschrieben wird
     * Erstellt von ND
     */
    private void showTimePicker(final EditText field) {
        Calendar cal = Calendar.getInstance();
        new TimePickerDialog(this, (view, hour, minute) -> {
            field.setText(String.format("%02d:%02d", hour, minute));
        }, cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), true).show();
    }


    /**
     * Speichert das aktuelle Event in der Datenbank.
     * <p>
     * -Im Edit-Modus → bestehendes Event wird aktualisiert
     * -Im Create-Modus → neues Event wird erstellt
     * <p>
     * Validiert Eingaben (Titel, Datum) und berücksichtigt Event-Typ
     * - Nur Woche
     * - Datumsbereich
     * - Wöchentliche Wiederholung
     * Estellt von DG & ND
     */
    private void saveEvent() {
        String title = eventNameText.getText().toString().trim();
        String startTime = editStartTime.getText().toString().trim();
        String endTime = editEndTime.getText().toString().trim();
        String date = editDate.getText().toString().trim();
        String notes = notesText.getText().toString().trim();
        boolean onlyWeek = onlyWeekCheckbox.isChecked();
        boolean repeatWeekly = repeatToggle.isChecked();
        String startDateStr = startDateInput.getText().toString().trim();
        String endDateStr = endDateInput.getText().toString().trim();

        if (title.isEmpty() || date.isEmpty()) {
            Toast.makeText(this, "Bitte Titel und Datum eingeben", Toast.LENGTH_SHORT).show();
            return;
        }

        int terminDay = getDayOfWeek(date); // This calculates day of week from the selected date

        if (isEditMode && existingEvent != null) {
            // Update existing event
            existingEvent.setTitle(title);
            existingEvent.setStartTime(startTime);
            existingEvent.setEndTime(endTime);
            existingEvent.setNotes(notes);
            existingEvent.setOnlyWeek(onlyWeek);

            if (onlyWeek) {
                // For weekly events: set day, week, and year
                Calendar cal = Calendar.getInstance();
                try {
                    cal.setTime(new SimpleDateFormat("dd/MM/yyyy").parse(date));
                } catch (Exception e) { e.printStackTrace(); }
                existingEvent.setDay(terminDay); // Set day of week
                existingEvent.setWeek(cal.get(Calendar.WEEK_OF_YEAR));
                existingEvent.setYear(cal.get(Calendar.YEAR));
                existingEvent.setStartDate("");
                existingEvent.setEndDate("");
            } else {
                // For date range events: don't set day, set start and end dates
                if (startDateStr.isEmpty()) startDateStr = date;
                if (endDateStr.isEmpty()) endDateStr = date;
                existingEvent.setStartDate(startDateStr);
                existingEvent.setEndDate(endDateStr);
                existingEvent.setWeek(0);
                existingEvent.setYear(0);
                // Don't set day for date range events, or set it to 0
                existingEvent.setDay(0);
            }

            db.updateEvent(existingEvent);
            Toast.makeText(this, "Event aktualisiert!", Toast.LENGTH_SHORT).show();
        } else {
            if (repeatWeekly){
                createWeeklyEvents(title,terminDay,startTime,endTime,notes,date);
                Toast.makeText(this,"Wöchentliche Termine gespeichert", Toast.LENGTH_SHORT).show();
            }else {
                // Create new event
                Event event;
                if (onlyWeek) {
                    Calendar cal = Calendar.getInstance();
                    try {
                        cal.setTime(new SimpleDateFormat("dd/MM/yyyy").parse(date));
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    int kw = cal.get(Calendar.WEEK_OF_YEAR);
                    int yearValue = cal.get(Calendar.YEAR);
                    event = new Event(title, terminDay, startTime, endTime, notes, kw, "", "", true, yearValue);
                } else {
                    if (startDateStr.isEmpty()) startDateStr = date;
                    if (endDateStr.isEmpty()) endDateStr = date;
                    // For date range events, set day to 0 (or any value that won't conflict)
                    event = new Event(title, 0, startTime, endTime, notes, 0, startDateStr, endDateStr, false, 0);
                }


                db.saveTermin(event);
                Toast.makeText(this, "Event gespeichert!", Toast.LENGTH_SHORT).show();
            }
        }

        setResult(RESULT_OK);
        finish();
    }



    /**
     * Erstellt automatisch wöchentliche Events von Startdatum bis Jahresende.
     * @param title Titel des Events
     * @param dayOfWeek Wochentag (1=Montag, 7=Sonntag)
     * @param startTime Startzeit
     * @param endTime Endzeit
     * @param notes Notizen
     * @param startDateStr Startdatum als String (dd/MM/yyyy)
     * Erstellt von DG
     */
    private void createWeeklyEvents(String title, int dayOfWeek, String startTime,
                                    String endTime, String notes, String startDateStr) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
            Calendar startCal = Calendar.getInstance();
            startCal.setTime(sdf.parse(startDateStr));

            // Create events for the rest of the year (or adjust as needed)
            Calendar endCal = Calendar.getInstance();
            endCal.set(Calendar.MONTH, Calendar.DECEMBER);
            endCal.set(Calendar.DAY_OF_MONTH, 31);

            Calendar currentCal = (Calendar) startCal.clone();

            while (!currentCal.after(endCal)) {
                if (currentCal.get(Calendar.DAY_OF_WEEK) - 1 == dayOfWeek ||
                        (dayOfWeek == 7 && currentCal.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY)) {

                    int week = currentCal.get(Calendar.WEEK_OF_YEAR);
                    int year = currentCal.get(Calendar.YEAR);

                    Event event = new Event(title, dayOfWeek, startTime, endTime,notes, week, "", "", true, year);
                    db.saveTermin(event);
                }
                currentCal.add(Calendar.DAY_OF_MONTH, 1);
            }
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Fehler beim Erstellen der wöchentlichen Termine", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Berechnet den Wochentag aus einem Datum.
     * @param dateStr Datum im Format dd/MM/yyyy
     * @return Wochentag (1=Montag, …, 7=Sonntag)
     * Erstellt von ND
     */
    private int getDayOfWeek(String dateStr) {
        try {
            String[] parts = dateStr.split("/");
            int dayOfMonth = Integer.parseInt(parts[0]);
            int month = Integer.parseInt(parts[1]) - 1;
            int year = Integer.parseInt(parts[2]);

            Calendar cal = Calendar.getInstance();
            cal.set(year, month, dayOfMonth);
            int dayOfWeek = cal.get(Calendar.DAY_OF_WEEK);
            return (dayOfWeek == Calendar.SUNDAY) ? 7 : dayOfWeek - 1;
        } catch (Exception e) {
            e.printStackTrace();
            return 1; // Standardmäßig auf Montag setzen wemm das Parsen fehlschlägt
        }
    }
}
