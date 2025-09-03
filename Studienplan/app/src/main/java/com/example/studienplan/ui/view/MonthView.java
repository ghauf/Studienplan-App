package com.example.studienplan.ui.view;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.widget.Button;
import android.widget.TextView;

import com.example.studienplan.database.Database;
import com.example.studienplan.model.Holidays;
import com.example.studienplan.model.Event;
import com.example.studienplan.R;
import com.example.studienplan.ui.adapter.DayAdapter;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import com.example.studienplan.model.DayItem;

/**
 * Aktivität zur Anzeige der Monatsansicht mit Kalender und Event-Indikatoren
 * <p>
 * Erstellt von Nurettin Dursun
 */
public class MonthView extends AppCompatActivity implements DayAdapter.OnDayClickListener {

    private TextView monthHeader;
    private Button btnPrevMonth, btnNextMonth, btnWeekView;
    private Database db;
    private RecyclerView calendarRecyclerView;
    private DayAdapter dayAdapter;

    private int currentMonth;
    private int currentYear;
    private Calendar calendar;

    /**
     * Wird aufgerufen, wenn die Aktivität erstellt wird
     * @param savedInstanceState gespeicherter Zustand der Aktivität
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_month_view);

        db = new Database(this);

        monthHeader = findViewById(R.id.tvMonthHeader);
        btnPrevMonth = findViewById(R.id.btnPrevMonth);
        btnNextMonth = findViewById(R.id.btnNextMonth);
        btnWeekView = findViewById(R.id.btnWeekView);
        calendarRecyclerView = findViewById(R.id.calendarRecyclerView);

        // Setup RecyclerView with 7 columns (days of week)
        calendarRecyclerView.setLayoutManager(new GridLayoutManager(this, 7));
        dayAdapter = new DayAdapter(new ArrayList<>(), this);
        calendarRecyclerView.setAdapter(dayAdapter);

        calendar = Calendar.getInstance();
        currentMonth = calendar.get(Calendar.MONTH);
        currentYear = calendar.get(Calendar.YEAR);

        updateMonthHeader();
        loadMonthData();

        btnPrevMonth.setOnClickListener(v -> goToPreviousMonth());
        btnNextMonth.setOnClickListener(v -> goToNextMonth());
        btnWeekView.setOnClickListener(v -> switchToWeekView());
    }

    /**
     * Aktualisiert die Monatsüberschrift mit dem aktuellen Monat und Jahr
     */
    private void updateMonthHeader() {
        SimpleDateFormat monthFormat = new SimpleDateFormat("MMMM yyyy", java.util.Locale.getDefault());
        calendar.set(Calendar.MONTH, currentMonth);
        calendar.set(Calendar.YEAR, currentYear);
        monthHeader.setText(monthFormat.format(calendar.getTime()));
    }

    /**
     * Lädt die Kalenderdaten für den aktuellen Monat
     */
    private void loadMonthData() {
        List<DayItem> dayItems = new ArrayList<>();

        // Get first day of month and determine day of week
        Calendar monthCal = Calendar.getInstance();
        monthCal.set(Calendar.YEAR, currentYear);
        monthCal.set(Calendar.MONTH, currentMonth);
        monthCal.set(Calendar.DAY_OF_MONTH, 1);

        int firstDayOfWeek = monthCal.get(Calendar.DAY_OF_WEEK);
        int daysInMonth = monthCal.getActualMaximum(Calendar.DAY_OF_MONTH);

        // Add empty cells for days before the first day of month
        for (int i = 1; i < firstDayOfWeek; i++) {
            dayItems.add(new DayItem("", false, false, null));
        }

        // Get all events and holidays for the month
        List<Event> allEvents = db.getAllEvents();
        List<Holidays> allHolidays = db.getAllHolidays();

        // Add days of the month
        for (int day = 1; day <= daysInMonth; day++) {
            monthCal.set(Calendar.DAY_OF_MONTH, day);
            Date currentDate = monthCal.getTime();

            // Check if today
            Calendar todayCal = Calendar.getInstance();
            boolean isToday = todayCal.get(Calendar.YEAR) == currentYear &&
                    todayCal.get(Calendar.MONTH) == currentMonth &&
                    todayCal.get(Calendar.DAY_OF_MONTH) == day;

            // Check if holiday
            boolean isHoliday = false;
            for (Holidays holiday : allHolidays) {
                if (isSameDay(holiday.getDate(), currentDate)) {
                    isHoliday = true;
                    break;
                }
            }

            // Count events for this day
            int eventCount = 0;
            for (Event event : allEvents) {
                if (event.occursOn(currentDate)) {
                    eventCount++;
                }
            }

            dayItems.add(new DayItem(String.valueOf(day), isToday, isHoliday, eventCount));
        }

        dayAdapter.updateDays(dayItems);
    }

    /**
     * Prüft, ob zwei Datumsobjekte auf den gleichen Tag verweisen
     * @param date1 erstes Datum
     * @param date2 zweites Datum
     * @return true, wenn beide Daten auf den gleichen Tag verweisen
     */
    private boolean isSameDay(Date date1, Date date2) {
        Calendar cal1 = Calendar.getInstance();
        Calendar cal2 = Calendar.getInstance();
        cal1.setTime(date1);
        cal2.setTime(date2);
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
                cal1.get(Calendar.MONTH) == cal2.get(Calendar.MONTH) &&
                cal1.get(Calendar.DAY_OF_MONTH) == cal2.get(Calendar.DAY_OF_MONTH);
    }

    /**
     * Wechselt zum vorherigen Monat
     */
    private void goToPreviousMonth() {
        currentMonth--;
        if (currentMonth < Calendar.JANUARY) {
            currentMonth = Calendar.DECEMBER;
            currentYear--;
        }
        updateMonthHeader();
        loadMonthData();
    }

    /**
     * Wechselt zum nächsten Monat
     */
    private void goToNextMonth() {
        currentMonth++;
        if (currentMonth > Calendar.DECEMBER) {
            currentMonth = Calendar.JANUARY;
            currentYear++;
        }
        updateMonthHeader();
        loadMonthData();
    }

    /**
     * Wechselt zur Wochenansicht
     */
    private void switchToWeekView() {
        Intent intent = new Intent(this, WeekView.class);
        startActivity(intent);
        finish();
    }

    /**
     * Wird aufgerufen, wenn ein Tag im Kalender angeklickt wird
     * @param day Nummer des angeklickten Tages
     */
    @Override
    public void onDayClick(int day) {
        if (day > 0) {
            // Show day details or switch to week view for that day
            Calendar selectedCal = Calendar.getInstance();
            selectedCal.set(currentYear, currentMonth, day);
            int week = selectedCal.get(Calendar.WEEK_OF_YEAR);

            Intent intent = new Intent(this, WeekView.class);
            intent.putExtra("week", week);
            intent.putExtra("year", currentYear);
            startActivity(intent);
        }
    }
}