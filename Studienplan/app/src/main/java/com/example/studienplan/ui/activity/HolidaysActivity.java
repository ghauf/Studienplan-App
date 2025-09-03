package com.example.studienplan.ui.activity;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.studienplan.database.Database;
import com.example.studienplan.model.Holidays;
import com.example.studienplan.R;
import com.example.studienplan.ui.view.WeekView;

import java.text.SimpleDateFormat;
import java.util.Calendar;


/**
 * Activity zum Hinzufügen von Feiertagen.
 * <p>
 * Benutzer können einen Namen und ein Datum für einen Feiertag eingeben
 * Das Datum wird über einen DatePickerDialog ausgewählt
 * Nach dem Speichern wird automatisch zur WeekView zurückgekehrt
 * </p>
 * Erstellt von Nurettin Dursun
 */

public class HolidaysActivity extends AppCompatActivity {

    /** Datenbank-Instanz zum Speichern von Feiertagen */
    private Database db;

    /** Eingabefeld für den Feiertagsnamen und Feiertagsdatum */
    private EditText editHolidayName, editHolidayDate;

    /** Button zum Speichern des Feiertags */
    private Button btnSaveHoliday;

    /** Ausgewähltes Datum */
    private Calendar selectedDate = Calendar.getInstance();


    /**
     * Lifecycle-Methode, wird beim Erstellen der Activity aufgerufen
     * Initialisiert UI-Komponenten und Listener
     *
     * @param savedInstanceState Zustand der Activity, falls vorhanden
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_holidays);

        db = new Database(this);
        editHolidayName = findViewById(R.id.editHolidayName);
        editHolidayDate = findViewById(R.id.editHolidayDate);
        btnSaveHoliday = findViewById(R.id.btnSaveHoliday);

        // Klick auf Datum öffnet DatePickerDialog
        editHolidayDate.setOnClickListener(v -> showDatePicker());

        // Klick auf Speichern-Button speichert Feiertag
        btnSaveHoliday.setOnClickListener(v -> saveHoliday());
    }

    /**
     * Zeigt einen DatePickerDialog an, um ein Datum auszuwählen
     * Das ausgewählte Datum wird im EditText angezeigt
     */
    private void showDatePicker() {
        int year = selectedDate.get(Calendar.YEAR);
        int month = selectedDate.get(Calendar.MONTH);
        int day = selectedDate.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePicker = new DatePickerDialog(this,
                (view, year1, month1, dayOfMonth) -> {
                    selectedDate.set(year1, month1, dayOfMonth);
                    SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
                    editHolidayDate.setText(sdf.format(selectedDate.getTime()));
                }, year, month, day);
        datePicker.show();
    }


    /**
     * Speichert den Feiertag in der Datenbank
     * <p>
     * Prüft, ob Name und Datum eingegeben wurden
     * Nach erfolgreichem Speichern wird ein Toast angezeigt
     * und zur WeekView zurückgekehrt
     * </p>
     */
    private void saveHoliday() {
        String name = editHolidayName.getText().toString();

        if (name.isEmpty() || editHolidayDate.getText().toString().isEmpty()) {
            Toast.makeText(this, "Bitte Name und Datum eingeben", Toast.LENGTH_SHORT).show();
            return;
        }

        Holidays h = new Holidays(name, selectedDate.getTime());
        db.saveHolidays(h);
        Toast.makeText(this, "Feiertag gespeichert", Toast.LENGTH_SHORT).show();

        // Zur WeekView zurückkehren
        Intent intent = new Intent(this, WeekView.class);
        startActivity(intent);
        finish(); // HolidaysActivity schließen
     }
    }

