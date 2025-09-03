package com.example.studienplan.ui.view;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.example.studienplan.database.Database;
import com.example.studienplan.model.Holidays;
import com.example.studienplan.model.Event;
import com.example.studienplan.R;
import com.example.studienplan.ui.activity.EventActivity;
import com.example.studienplan.ui.activity.HolidaysActivity;
import com.example.studienplan.ui.adapter.EventAdapter;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.List;

/**
 * Aktivität zur Anzeige der Wochenansicht mit Terminen und Feiertagen
 * <p>
 * Erstellt von David Ghafourian
 */
public class WeekView extends AppCompatActivity implements EventAdapter.OnEventActionListener {

    private TextView weekHeader;
    private Button btnPrevWeek, btnNextWeek, btnAddEvent;
    private Database db;
    private RecyclerView eventsRecyclerView;
    private EventAdapter eventAdapter;
    private static final int ADD_EVENT_REQUEST = 1;
    private static final int EDIT_EVENT_REQUEST = 2;

    private int currentWeek;
    private int currentYear;
    private int selectedDayOfWeek;
    private TextView[] dateTextViews; // Add this

    /**
     * Wird aufgerufen, wenn die Aktivität erstellt wird
     * @param savedInstanceState gespeicherter Zustand der Aktivität
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_week_view);

        db = new Database(this);
        Button btnHolidays = findViewById(R.id.btnHolidays);

        weekHeader = findViewById(R.id.tvWeekHeader);
        btnPrevWeek = findViewById(R.id.btnPrevWeek);
        btnNextWeek = findViewById(R.id.btnNextWeek);
        btnAddEvent = findViewById(R.id.btnAddEvent);
        eventsRecyclerView = findViewById(R.id.eventsRecyclerView);

        // Initialize date TextViews
        dateTextViews = new TextView[]{
                findViewById(R.id.tvMonDate),
                findViewById(R.id.tvTueDate),
                findViewById(R.id.tvWedDate),
                findViewById(R.id.tvThuDate),
                findViewById(R.id.tvFriDate),
                findViewById(R.id.tvSatDate),
                findViewById(R.id.tvSunDate)
        };

        // Setup RecyclerView
        eventsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        eventAdapter = new EventAdapter(new ArrayList<>(), db, this);
        eventsRecyclerView.setAdapter(eventAdapter);

        Calendar calendar = Calendar.getInstance();
        currentWeek = calendar.get(Calendar.WEEK_OF_YEAR);
        currentYear = calendar.get(Calendar.YEAR);
        selectedDayOfWeek = getTodayDayOfWeek();

        db.preloadCommonHolidays(currentYear);

        updateWeekHeader();
        updateWeekDates(); // Add this
        loadWeekEvents();

        // Day click listeners
        TextView[] dayTextViews = new TextView[]{
                findViewById(R.id.tvMon),
                findViewById(R.id.tvTue),
                findViewById(R.id.tvWed),
                findViewById(R.id.tvThu),
                findViewById(R.id.tvFri),
                findViewById(R.id.tvSat),
                findViewById(R.id.tvSun)
        };

        for (int i = 0; i < dayTextViews.length; i++) {
            final int day = i + 1;
            dayTextViews[i].setOnClickListener(v -> {
                selectedDayOfWeek = day;
                highlightSelectedDay(dayTextViews);
                loadWeekEvents();
            });
        }
        btnHolidays.setOnClickListener(view -> {Intent intent = new Intent(WeekView.this, HolidaysActivity.class);
            startActivity(intent);});
        btnPrevWeek.setOnClickListener(v -> goToPreviousWeek());
        btnNextWeek.setOnClickListener(v -> goToNextWeek());
        btnAddEvent.setOnClickListener(v -> addNewEvent());
        // In WeekView onCreate()
        Button btnMonthView = findViewById(R.id.btnMonthView);
        btnMonthView.setOnClickListener(v -> {
            Intent intent = new Intent(WeekView.this, MonthView.class);
            startActivity(intent);
            finish();
        });
    }

    /**
     * Aktualisiert die Datumsanzeigen für die aktuelle Woche
     */
    private void updateWeekDates() {
        // Calculate the Monday of the current week
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.YEAR, currentYear);
        cal.set(Calendar.WEEK_OF_YEAR, currentWeek);
        cal.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);

        SimpleDateFormat dayFormat = new SimpleDateFormat("d", java.util.Locale.getDefault());

        // Update each date TextView
        for (int i = 0; i < dateTextViews.length; i++) {
            Calendar dayCal = (Calendar) cal.clone();
            dayCal.add(Calendar.DAY_OF_MONTH, i);

            String dayNumber = dayFormat.format(dayCal.getTime());
            dateTextViews[i].setText(dayNumber);
        }
    }

    /**
     * Wird aufgerufen, wenn ein Event bearbeitet werden soll
     * @param event Event-Objekt, das bearbeitet werden soll
     */
    @Override
    public void onEditEvent(Event event) {
        Intent intent = new Intent(WeekView.this, EventActivity.class);
        intent.putExtra("event", event);
        intent.putExtra("isEdit", true);
        startActivityForResult(intent, EDIT_EVENT_REQUEST);
    }

    /**
     * Wird aufgerufen, wenn ein Event gelöscht werden soll
     * @param event Event-Objekt, das gelöscht werden soll
     */
    @Override
    public void onDeleteEvent(Event event) {
        db.deleteEvent(event);
        loadWeekEvents(); // Refresh the list
    }

    /**
     * Aktualisiert die Wochenüberschrift mit der aktuellen Kalenderwoche
     */
    private void updateWeekHeader() {
        weekHeader.setText("KW " + currentWeek);
    }

    /**
     * Öffnet die Aktivität zum Hinzufügen eines neuen Events
     */
    private void addNewEvent() {
        Intent intent = new Intent(WeekView.this, EventActivity.class);
        intent.putExtra("week", currentWeek);
        intent.putExtra("year", currentYear);
        startActivityForResult(intent, ADD_EVENT_REQUEST);
    }

    /**
     * Wechselt zur nächsten Woche
     */
    private void goToNextWeek() {
        currentWeek++;
        if (currentWeek > 52) {
            currentWeek = 1;
            currentYear++;
        }
        updateWeekHeader();
        updateWeekDates(); //
        loadWeekEvents();
    }

    /**
     * Wechselt zur vorherigen Woche
     */
    private void goToPreviousWeek() {
        currentWeek--;
        if (currentWeek < 1) {
            currentWeek = 52;
            currentYear--;
        }
        updateWeekHeader();
        updateWeekDates(); // Add this
        loadWeekEvents();
    }

    /**
     * Lädt alle Events für die aktuelle Woche
     */
    private void loadWeekEvents() {
        db.debugPrintAllEvents();
        List<Event> allEvents = db.getAllEvents();
        List<Event> filteredEvents = new ArrayList<>();
        List<Holidays> allHolidays = db.getAllHolidays(); // Get all holidays

        // Calculate the Monday of the current week
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.YEAR, currentYear);
        cal.set(Calendar.WEEK_OF_YEAR, currentWeek);
        cal.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);

        // Get the date for the selected day
        Calendar selectedDayCal = (Calendar) cal.clone();
        selectedDayCal.add(Calendar.DAY_OF_MONTH, selectedDayOfWeek - 1);

        Date selectedDate = selectedDayCal.getTime();

        // Debug: Print the date we're checking
        SimpleDateFormat sdf = new SimpleDateFormat("EEE, dd/MM/yyyy");
        System.out.println("Checking events for: " + sdf.format(selectedDate) +
                " (day of week: " + selectedDayOfWeek + ")");

        // Check for holidays on this date
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        boolean isHoliday = false;
        String holidayName = "";

        for (Holidays holiday : allHolidays) {
            if (dateFormat.format(holiday.getDate()).equals(dateFormat.format(selectedDate))) {
                isHoliday = true;
                holidayName = holiday.getName();
                break;
            }
        }

        // If it's a holiday, create a special "Holiday" event
        if (isHoliday) {
            Event holidayEvent = new Event(
                    "🎉 " + holidayName, // Event title with emoji
                    0, // day doesn't matter for holidays
                    "All day",
                    "",
                    "Public Holiday",
                    0, "", "", false, 0
            );
            filteredEvents.add(holidayEvent);
        }

        // Add regular events
        for (Event event : allEvents) {
            System.out.println("Checking event: " + event.getTitle() +
                    " (day: " + event.getDay() +
                    ", onlyWeek: " + event.isOnlyWeek() +
                    ", week: " + event.getWeek() +
                    ", year: " + event.getYear() + ")");

            boolean occurs = event.occursOn(selectedDate);
            System.out.println("Event occurs on this date: " + occurs);

            if (occurs) {
                filteredEvents.add(event);
            }
        }

        // Sort by start time (holidays first, then other events)
        Collections.sort(filteredEvents, (t1, t2) -> {
            // Holidays should appear first
            boolean t1IsHoliday = t1.getTitle().contains("🎉");
            boolean t2IsHoliday = t2.getTitle().contains("🎉");

            if (t1IsHoliday && !t2IsHoliday) return -1;
            if (!t1IsHoliday && t2IsHoliday) return 1;

            // For non-holidays, sort by start time
            int t1Minutes = convertTimeToMinutes(t1.getStartTime());
            int t2Minutes = convertTimeToMinutes(t2.getStartTime());
            return Integer.compare(t1Minutes, t2Minutes);
        });

        eventAdapter.updateEvents(filteredEvents);
    }

    /**
     * Verarbeitet das Ergebnis von zurückkehrenden Aktivitäten
     * @param requestCode Anfragecode, der die ursprüngliche Anfrage identifiziert
     * @param resultCode Ergebniscode, der den Erfolg der Operation anzeigt
     * @param data Intent, der die Ergebnisdaten enthält
     */
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if ((requestCode == ADD_EVENT_REQUEST || requestCode == EDIT_EVENT_REQUEST)
                && resultCode == RESULT_OK) {
            loadWeekEvents();
        }
    }

    /**
     * Ermittelt den aktuellen Wochentag (1=Montag, 7=Sonntag)
     * @return Nummer des aktuellen Wochentags
     */
    private int getTodayDayOfWeek() {
        int day = Calendar.getInstance().get(Calendar.DAY_OF_WEEK);
        return (day == Calendar.SUNDAY) ? 7 : day - 1;
    }

    /**
     * Konvertiert eine Zeitzeichenkette in Minuten
     * @param time Zeitzeichenkette im Format "HH:MM"
     * @return Zeit in Minuten seit Mitternacht
     */
    private int convertTimeToMinutes(String time) {
        if (time == null || time.isEmpty() || time.equals("All day")) return 0;
        String[] parts = time.split(":");
        int hour = Integer.parseInt(parts[0]);
        int minute = Integer.parseInt(parts[1]);
        return hour * 60 + minute;
    }

    /**
     * Hebt den ausgewählten Wochentag visuell hervor
     * @param dayTextViews Array von TextViews für die Wochentage
     */
    private void highlightSelectedDay(TextView[] dayTextViews) {
        for (int i = 0; i < dayTextViews.length; i++) {
            if (i + 1 == selectedDayOfWeek) {
                dayTextViews[i].setBackgroundColor(getResources().getColor(R.color.primary));
                dayTextViews[i].setTextColor(getResources().getColor(android.R.color.white));
            } else {
                dayTextViews[i].setBackgroundColor(getResources().getColor(android.R.color.transparent));
                dayTextViews[i].setTextColor(getResources().getColor(android.R.color.black));
            }
        }
    }
}