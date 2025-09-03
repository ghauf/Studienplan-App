package com.example.studienplan.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.studienplan.model.Event;
import com.example.studienplan.model.Holidays;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * Datenbank-Helper-Klasse für die Studienplan-App
 * <p>
 * Verwaltet die SQLite-Datenbank mit Tabellen für Termine und Feiertage
 *
 * Erstellt von David Ghafourian & Nurettin Dursun
 */
public class Database extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "studienplan.db";
    private static final int DATABASE_VERSION = 4; // Updated version

    // Tabellen
    private static final String TABLE_TERMIN = "Termin";
    private static final String TABLE_HOLIDAYS = "Holidays";

    // Event-Tabelle
    private static final String KEY_TERMIN_YEAR = "year";
    private static final String KEY_TERMIN_ID = "id";
    private static final String KEY_TERMIN_TITLE = "title";
    private static final String KEY_TERMIN_DAY = "day";
    private static final String KEY_TERMIN_STARTTIME = "startTime";
    private static final String KEY_TERMIN_ENDTIME = "endTime";
    private static final String KEY_TERMIN_NOTES = "notes";
    private static final String KEY_TERMIN_STARTDATE = "startDate";
    private static final String KEY_TERMIN_ENDDATE = "endDate";
    private static final String KEY_TERMIN_ONLYWEEK = "onlyWeek";
    private static final String KEY_TERMIN_WEEK = "week";
    private static final String KEY_TERMIN_RECURRING = "isRecurring"; // NEW

    // Holidays-Tabelle
    private static final String KEY_HOLIDAYS_ID = "id";
    private static final String KEY_HOLIDAYS_NAME = "name";
    private static final String KEY_HOLIDAYS_DATE = "date";

    /**
     * Konstruktor für die Datenbank
     * @param context Anwendungskontext
     */
    public Database(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    /**
     * Wird aufgerufen, wenn die Datenbank zum ersten Mal erstellt wird
     * @param db Datenbankobjekt
     */
    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_TERMIN_TABLE =
                "CREATE TABLE " + TABLE_TERMIN + " (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "title TEXT, " +
                        "day INTEGER, " +
                        "startTime TEXT, " +
                        "endTime TEXT, " +
                        "notes TEXT, " +
                        "startDate TEXT, " +
                        "endDate TEXT, " +
                        "onlyWeek INTEGER, " +
                        "week INTEGER, " +
                        "year INTEGER, " +
                        "isRecurring INTEGER" +   // NEW
                        ")";

        String CREATE_HOLIDAYS_TABLE =
                "CREATE TABLE " + TABLE_HOLIDAYS + " (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "name TEXT, " +
                        "date TEXT" +
                        ")";

        db.execSQL(CREATE_TERMIN_TABLE);
        db.execSQL(CREATE_HOLIDAYS_TABLE);
    }

    /**
     * Wird aufgerufen, wenn die Datenbank aktualisiert werden muss
     * @param db Datenbankobjekt
     * @param oldVersion alte Versionsnummer
     * @param newVersion neue Versionsnummer
     */
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 4) {
            // Add the new column for recurring events
            db.execSQL("ALTER TABLE " + TABLE_TERMIN + " ADD COLUMN isRecurring INTEGER DEFAULT 0");
        } else {
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_TERMIN);
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_HOLIDAYS);
            onCreate(db);
        }
    }

    /**
     * Speichert einen Termin in der Datenbank
     * @param event Event-Objekt, das gespeichert werden soll
     * @return ID des neu eingefügten Datensatzes
     */
    public long saveTermin(Event event) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(KEY_TERMIN_TITLE, event.getTitle());
        values.put(KEY_TERMIN_DAY, event.getDay());
        values.put(KEY_TERMIN_STARTTIME, event.getStartTime());
        values.put(KEY_TERMIN_ENDTIME, event.getEndTime());
        values.put(KEY_TERMIN_NOTES, event.getNotes());
        values.put(KEY_TERMIN_RECURRING, event.isRecurring() ? 1 : 0); // NEW

        if (event.isOnlyWeek() || event.isRecurring()) {
            values.put(KEY_TERMIN_ONLYWEEK, 1);
            values.put(KEY_TERMIN_WEEK, event.getWeek());
            values.put(KEY_TERMIN_YEAR, event.getYear());
            values.put(KEY_TERMIN_STARTDATE, event.getStartDate());
            values.put(KEY_TERMIN_ENDDATE, event.getEndDate());
        } else {
            values.put(KEY_TERMIN_ONLYWEEK, 0);
            values.put(KEY_TERMIN_WEEK, 0);
            values.put(KEY_TERMIN_YEAR, 0);
            values.put(KEY_TERMIN_STARTDATE, event.getStartDate());
            values.put(KEY_TERMIN_ENDDATE, event.getEndDate());
        }

        long result = db.insert(TABLE_TERMIN, null, values);
        db.close();
        return result;
    }

    /**
     * Löscht einen Event aus der Datenbank
     * @param e Event-Objekt, das gelöscht werden soll
     */
    public void deleteEvent(Event e) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_TERMIN, KEY_TERMIN_ID + "=?", new String[]{String.valueOf(e.getId())});
        db.close();
    }

    /**
     * Aktualisiert einen Event in der Datenbank
     * @param e Event-Objekt mit aktualisierten Daten
     */
    public void updateEvent(Event e) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(KEY_TERMIN_TITLE, e.getTitle());
        values.put(KEY_TERMIN_DAY, e.getDay());
        values.put(KEY_TERMIN_STARTTIME, e.getStartTime());
        values.put(KEY_TERMIN_ENDTIME, e.getEndTime());
        values.put(KEY_TERMIN_NOTES, e.getNotes());
        values.put(KEY_TERMIN_STARTDATE, e.getStartDate());
        values.put(KEY_TERMIN_ENDDATE, e.getEndDate());
        values.put(KEY_TERMIN_ONLYWEEK, e.isOnlyWeek() ? 1 : 0);
        values.put(KEY_TERMIN_WEEK, e.getWeek());
        values.put(KEY_TERMIN_YEAR, e.getYear());
        values.put(KEY_TERMIN_RECURRING, e.isRecurring() ? 1 : 0); // NEW
        db.update(TABLE_TERMIN, values, KEY_TERMIN_ID + "=?", new String[]{String.valueOf(e.getId())});
        db.close();
    }

    /**
     * Lädt alle Termine aus der Datenbank
     * @return Liste aller Event-Objekte
     */
    public List<Event> getAllEvents() {
        List<Event> events = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_TERMIN, null);

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(KEY_TERMIN_ID));
                String title = cursor.getString(cursor.getColumnIndexOrThrow(KEY_TERMIN_TITLE));
                int day = cursor.getInt(cursor.getColumnIndexOrThrow(KEY_TERMIN_DAY));
                String startTimeStr = cursor.getString(cursor.getColumnIndexOrThrow(KEY_TERMIN_STARTTIME));
                String endTimeStr = cursor.getString(cursor.getColumnIndexOrThrow(KEY_TERMIN_ENDTIME));
                String notes = cursor.getString(cursor.getColumnIndexOrThrow(KEY_TERMIN_NOTES));
                String startDate = cursor.getString(cursor.getColumnIndexOrThrow(KEY_TERMIN_STARTDATE));
                String endDate = cursor.getString(cursor.getColumnIndexOrThrow(KEY_TERMIN_ENDDATE));
                boolean onlyWeek = cursor.getInt(cursor.getColumnIndexOrThrow(KEY_TERMIN_ONLYWEEK)) == 1;
                int week = cursor.getInt(cursor.getColumnIndexOrThrow(KEY_TERMIN_WEEK));
                int year = cursor.getInt(cursor.getColumnIndexOrThrow("year"));
                boolean isRecurring = cursor.getInt(cursor.getColumnIndexOrThrow(KEY_TERMIN_RECURRING)) == 1; // NEW

                Event e = new Event(
                        id,
                        title,
                        day,
                        startTimeStr,
                        endTimeStr,
                        notes,
                        week,
                        startDate,
                        endDate,
                        onlyWeek,
                        year,
                        isRecurring  // NEW
                );

                events.add(e);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return events;
    }

    /**
     * Speichert einen Feiertag in der Datenbank
     * @param h Holidays-Objekt, das gespeichert werden soll
     */
    public void saveHolidays(Holidays h) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(KEY_HOLIDAYS_DATE, new SimpleDateFormat("yyyy-MM-dd").format(h.getDate()));
        values.put(KEY_HOLIDAYS_NAME, h.getName());
        db.insert(TABLE_HOLIDAYS, null, values);
        db.close();
    }

    /**
     * Löscht einen Feiertag aus der Datenbank
     * @param h Holidays-Objekt, das gelöscht werden soll
     */
    public void deleteHolidays(Holidays h) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_HOLIDAYS, KEY_HOLIDAYS_ID + "=?", new String[]{String.valueOf(h.getId())});
        db.close();
    }

    /**
     * Lädt alle Feiertage aus der Datenbank
     * @return Liste aller Holidays-Objekte
     */
    public List<Holidays> getAllHolidays() {
        List<Holidays> holidays = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_HOLIDAYS, null);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault());

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(KEY_HOLIDAYS_ID));
                String name = cursor.getString(cursor.getColumnIndexOrThrow(KEY_HOLIDAYS_NAME));
                String dateStr = cursor.getString(cursor.getColumnIndexOrThrow(KEY_HOLIDAYS_DATE));

                Date date = null;
                try {
                    date = sdf.parse(dateStr);
                } catch (Exception e) {
                    e.printStackTrace();
                }
                Holidays holidays1 = new Holidays(name, date, id);
                holidays.add(holidays1);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return holidays;
    }

    /**
     * Löscht alle Termine aus der Datenbank
     */
    public void deleteAllTermine() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_TERMIN, null, null);
        db.close();
    }

    /**
     * Gibt alle Events der Datenbank zur Debugging-Zwecken aus
     */
    public void debugPrintAllEvents() {
        List<Event> events = getAllEvents();
        for (Event event : events) {
            System.out.println("DB Event: " + event.getTitle() +
                    ", Day: " + event.getDay() +
                    ", Week: " + event.getWeek() +
                    ", Year: " + event.getYear() +
                    ", OnlyWeek: " + event.isOnlyWeek() +
                    ", Recurring: " + event.isRecurring()); // NEW
        }
    }

    /**
     * Lädt vordefinierte Feiertage für ein bestimmtes Jahr in die Datenbank
     * @param year Jahr, für das Feiertage geladen werden sollen
     */
    public void preloadCommonHolidays(int year) {
        SQLiteDatabase db = this.getWritableDatabase();

        // Check if holidays for this specific year already exist
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_HOLIDAYS +
                " WHERE date LIKE ?", new String[]{"%/" + year});

        if (cursor.moveToFirst() && cursor.getInt(0) > 0) {
            cursor.close();
            return; // Holidays for this year already exist
        }
        cursor.close();

        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");

        try {
            // Fixed date holidays for the specified year
            saveHolidays(new Holidays("Neujahr", sdf.parse("01/01/" + year)));
            saveHolidays(new Holidays("Tag der Arbeit", sdf.parse("01/05/" + year)));
            saveHolidays(new Holidays("Tag der Deutschen Einheit", sdf.parse("03/10/" + year)));
            saveHolidays(new Holidays("Erster Weihnachtstag", sdf.parse("25/12/" + year)));
            saveHolidays(new Holidays("Zweiter Weihnachtstag", sdf.parse("26/12/" + year)));

            // Calculate moving holidays (Easter-based)
            Calendar easter = calculateEaster(year);

            // Karfreitag (Good Friday) - 2 days before Easter
            Calendar goodFriday = (Calendar) easter.clone();
            goodFriday.add(Calendar.DAY_OF_MONTH, -2);
            saveHolidays(new Holidays("Karfreitag", goodFriday.getTime()));

            // Ostermontag (Easter Monday) - 1 day after Easter
            Calendar easterMonday = (Calendar) easter.clone();
            easterMonday.add(Calendar.DAY_OF_MONTH, 1);
            saveHolidays(new Holidays("Ostermann", easterMonday.getTime()));

            // Christi Himmelfahrt (Ascension Day) - 39 days after Easter
            Calendar ascension = (Calendar) easter.clone();
            ascension.add(Calendar.DAY_OF_MONTH, 39);
            saveHolidays(new Holidays("Christi Himmelfahrt", ascension.getTime()));

            // Pfingstmontag (Whit Monday) - 50 days after Easter
            Calendar whitMonday = (Calendar) easter.clone();
            whitMonday.add(Calendar.DAY_OF_MONTH, 50);
            saveHolidays(new Holidays("Pfingstmontag", whitMonday.getTime()));

            // Fronleichnam (Corpus Christi) - 60 days after Easter (Catholic regions)
            Calendar corpusChristi = (Calendar) easter.clone();
            corpusChristi.add(Calendar.DAY_OF_MONTH, 60);
            saveHolidays(new Holidays("Fronleichnam", corpusChristi.getTime()));

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Berechnet das Osterdatum für ein bestimmtes Jahr (Gauss-Algorithmus)
     * @param year Jahr, für das Ostern berechnet werden soll
     * @return Calendar-Objekt mit dem Osterdatum
     */
    private Calendar calculateEaster(int year) {
        int a = year % 19;
        int b = year % 4;
        int c = year % 7;
        int k = year / 100;
        int p = (8 * k + 13) / 25;
        int q = k / 4;
        int m = (15 + k - p - q) % 30;
        int n = (4 + k - q) % 7;
        int d = (19 * a + m) % 30;
        int e = (2 * b + 4 * c + 6 * d + n) % 7;

        int day = 22 + d + e;
        int month = 3; // March

        if (day > 31) {
            day -= 31;
            month = 4; // April
        }

        Calendar easter = Calendar.getInstance();
        easter.set(year, month - 1, day);
        return easter;
    }

    /**
     * Löscht alle wiederkehrenden Events mit gleichem Titel und Wochentag
     * @param title Titel der Events
     * @param dayOfWeek Wochentag der Events (0-6)
     */
    public void deleteRecurringEvents(String title, int dayOfWeek) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_TERMIN,
                KEY_TERMIN_TITLE + "=? AND " + KEY_TERMIN_DAY + "=? AND " + KEY_TERMIN_RECURRING + "=1",
                new String[]{title, String.valueOf(dayOfWeek)});
        db.close();
    }
}