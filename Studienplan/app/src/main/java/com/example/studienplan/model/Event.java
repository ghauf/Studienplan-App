package com.example.studienplan.model;

import android.os.Parcel;
import android.os.Parcelable;

import java.util.Calendar;
import java.util.Date;
import java.text.ParseException;
import java.text.SimpleDateFormat;

/**
 * Räpresentiert ein Termin Event mit Titel, Zeit, Datum, Notizen und Wiederholungspption (optional)
 *
 * Erstellt von David Ghafourian
 */
public class Event implements Parcelable {
    private int id;
    private String title;
    private int day;
    private String startTime;
    private String endTime;
    private String notes;
    private String startDate;   // "dd/MM/yyyy" oder ""
    private String endDate;     // "dd/MM/yyyy" oder ""
    private boolean onlyWeek;   // true = nur KW
    private int week;
    private int year;
    private boolean isRecurring; // NEW: for weekly recurrence

    /**
     * Konstruktor zum Wiederherstellen eines Events auf einem Pacel (Anrdoid Parcelable)
     * @param in Parcel mit gespeicherten Event-Daten
     */
    protected Event(Parcel in){
        id = in.readInt();
        title = in.readString();
        day = in.readInt();
        startTime = in.readString();
        endTime = in.readString();
        notes = in.readString();
        week = in.readInt();
        startDate = in.readString();
        endDate = in.readString();
        onlyWeek = in.readByte() != 0;
        year = in.readInt();
        isRecurring = in.readByte() != 0; // NEW
    }

    /**
     * Vollständiger Konstruktor für Event
     * @param id ID
     * @param title Titel des Termins
     * @param day Wochentag (1=Mo , 7=So)
     * @param startTime Startzeit(z.B. 10:00)
     * @param endTime Endzeit (z.B. 12:00)
     * @param notes Notizen
     * @param week Kalenderwoche
     * @param startDate Startdatum (Format dd/MM/yyyy)
     * @param endDate Enddatum (Format dd/MM/yyyy)
     * @param onlyWeek true, wenn Termin nur für eine KW gültig
     * @param year Jahr
     * @param isRecurring true, wenn sich der Termin wöchentlich wiederholt
     */
    public Event(int id, String title, int day, String startTime, String endTime,
                 String notes, int week, String startDate, String endDate, boolean onlyWeek, int year, boolean isRecurring) {
        this.id = id;
        this.title = title;
        this.day = day;
        this.startTime = startTime;
        this.endTime = endTime;
        this.notes = notes;
        this.week = week;
        this.startDate = startDate;
        this.endDate = endDate;
        this.onlyWeek = onlyWeek;
        this.year = year;
        this.isRecurring = isRecurring; // NEW
    }

    // nur KW + Jahr
    public Event(String title, int day, String startTime, String endTime,
                 String notes, int week, String startDate, String endDate, boolean onlyWeek, int year) {
        this(0, title, day, startTime, endTime, notes, week, startDate, endDate, onlyWeek, year, false);
    }

    // Neu: Konstruktor mit recurring parametern
    public Event(String title, int day, String startTime, String endTime,
                 String notes, int week, String startDate, String endDate, boolean onlyWeek, int year, boolean isRecurring) {
        this(0, title, day, startTime, endTime, notes, week, startDate, endDate, onlyWeek, year, isRecurring);
    }


    //Getter & Setter
    public String getTitle() {
        return title;
    }
    public void setTitle(String title) {
        this.title = title;
    }
    public int getYear() {return year;}
    public int getDay() {
        return day;
    }
    public void setDay(int day) {
        this.day = day;}
    public String getStartTime() {
        return startTime;}
    public void setStartTime(String startTime) {
        this.startTime = startTime;}
    public String getEndTime() {
        return endTime;}
    public void setEndTime(String endTime) {
        this.endTime = endTime;}
    public String getNotes() {
        return notes;}
    public void setNotes(String notes) {
        this.notes = notes;}
    public int getId() {
        return id;}
    public void setId(int id) {
        this.id = id;}
    public void setWeek(int week){
        this.week = week;
    }
    public void setYear(int year){
        this.year = year;
    }

    public String getStartDate() { return startDate; }
    public void setStartDate(String startDate) { this.startDate = startDate; }

    public String getEndDate() { return endDate; }
    public void setEndDate(String endDate) { this.endDate = endDate; }

    public int getWeek(){ return week;};
    public boolean isOnlyWeek() { return onlyWeek; }
    public void setOnlyWeek(boolean onlyWeek) { this.onlyWeek = onlyWeek; }

    //Recurring getter und setter
    public boolean isRecurring() { return isRecurring; }
    public void setRecurring(boolean recurring) { isRecurring = recurring; }



    /**
     * Bearbeitet bestimmte Felder eines bestehenden Events.
     * Null-Werte werden ignoriert.
     * @param title neuer Titel oder null
     * @param day neuer Wochentag (1–7) oder ungültig, keine Änderung
     * @param startTime neue Startzeit oder null
     * @param endTime neue Endzeit oder null
     * @param notes neue Notizen oder null
     */
    public void editTermin(String title, int day, String startTime, String endTime, String notes) {
        if (title != null) this.title = title;
        if (day >= 1 && day <= 7) this.day = day;
        if (startTime != null) this.startTime = startTime;
        if (endTime != null) this.endTime = endTime;
        if (notes != null) this.notes = notes;
    }

    /**
     * Prüft, ob das Event an einem gegebenen Datum stattfindet
     * Berücksichtigt Wiederholung, KW/Jahr oder Datumsbereich
     * @param currentDate Datum, das überprüft wird
     * @return true, wenn Event an diesem Datum aktiv ist
     */
    public boolean occursOn(Date currentDate) {
        if (currentDate == null) return false;

        Calendar cal = Calendar.getInstance();
        cal.setTime(currentDate);

        if (onlyWeek || isRecurring) {
            // Für wöchtnliche Events: check tag von woche UND (week/year Oder if  recurring)
            int currentDayOfWeek = cal.get(Calendar.DAY_OF_WEEK);
            int adjustedCurrentDay = (currentDayOfWeek == Calendar.SUNDAY) ? 7 : currentDayOfWeek - 1;

            //Erst checken ob tag oder woche matchen
            if (adjustedCurrentDay != this.day) {
                return false;
            }

            if (isRecurring) {
                // Für wiederkehrende Ervents prüfen, ob das aktuelle Datum nach dem Startdatum liegt
                try {
                    SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
                    if (startDate != null && !startDate.isEmpty()) {
                        Date startDateObj = sdf.parse(this.startDate);
                        return !currentDate.before(startDateObj);
                    }
                    return true; // Wenn kein Startdatum vorhanden ist, wird es als gültig angenommen
                } catch (ParseException e) {
                    e.printStackTrace();
                    return false;
                }
            } else {
                // Für nicht wiederkehrende wöchentliche Ereignisse, prüfen ob Woche und Jahr übereinstimmen
                int currentWeek = cal.get(Calendar.WEEK_OF_YEAR);
                int currentYear = cal.get(Calendar.YEAR);
                return this.week == currentWeek && this.year == currentYear;
            }
        } else {
            //Für Datumsbereich-Ereignisse, NUR prüfen, ob das aktuelle Datum innerhalb des Bereichs liegt
            // Das Tagesfeld wird bei Datumsbereich-Ereignissen ignoriert
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");

            try {
                // Start- und Enddatum parsen
                Date start = null;
                Date end = null;

                if (startDate != null && !startDate.isEmpty()) {
                    start = sdf.parse(startDate);
                }

                if (endDate != null && !endDate.isEmpty()) {
                    end = sdf.parse(endDate);
                }

                // Wenn kein Startdatum gesetzt ist, wird angenommen, dass es ab dem Beginn der Zeit startet
                if (start == null) {
                    start = new Date(0);
                }

                // Wenn kein Enddatum gesetzt ist, wird angenommen, dass es unendlich weiterläuft
                if (end == null) {
                    end = new Date(Long.MAX_VALUE);
                }

                // Zeit zurücksetzen, um nur die Daten zu vergleichen
                Calendar currentCal = Calendar.getInstance();
                currentCal.setTime(currentDate);
                resetTime(currentCal);

                Calendar startCal = Calendar.getInstance();
                startCal.setTime(start);
                resetTime(startCal);

                Calendar endCal = Calendar.getInstance();
                endCal.setTime(end);
                resetTime(endCal);
                endCal.add(Calendar.DAY_OF_MONTH, 1); // Enddatum einschließen

                return !currentCal.before(startCal) && currentCal.before(endCal);

            } catch (ParseException e) {
                e.printStackTrace();
                return false;
            }
        }
    }

     /**
     * Setzt Uhrzeit-Komponenten eines Kalenders auf 00:00:00 damit nur das Datum verglichen wird
     * @param cal Kalenderobjekt
     */
    private void resetTime(Calendar cal) {
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
    }

    /**
     * Prüft ob zwei Daten in derselben Kalenderwoche desselben Jahres liegen
     * @param d1 erstes Datum
     * @param d2 zweites Datum
     * @return true, wenn gleiche KW und Jahr
     */
    private boolean isSameWeek(Date d1, Date d2){
        Calendar cal1 = Calendar.getInstance();
        Calendar cal2 = Calendar.getInstance();
        cal1.setTime(d1);
        cal2.setTime(d2);
        return cal1.get(Calendar.WEEK_OF_YEAR) == cal2.get(Calendar.WEEK_OF_YEAR)
                && cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR);
    }


    /**
     * Parcelable CREATOR für Event.
     * Wird von Android verwendet, um Event Objekte aus Parcel Daten zu erstellen.
     */
    public static final Creator<Event> CREATOR = new Creator<Event>() {
        @Override
        public Event createFromParcel(Parcel in) {
            return new Event(in);
        }

        @Override
        public Event[] newArray(int size) {
            return new Event[size];
        }
    };

    /**
     * Parcelable: beschreibt spezielle Inhalte (immer 0)
     * @return 0
     */
    @Override
    public int describeContents() {
        return 0;
    }

    /**
     * Schreibt Event-Daten in Parcel
     * @param dest Parcel zum Schreiben
     * @param flags Flags
     */
    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(id);
        dest.writeString(title);
        dest.writeInt(day);
        dest.writeString(startTime);
        dest.writeString(endTime);
        dest.writeString(notes);
        dest.writeInt(week);
        dest.writeString(startDate);
        dest.writeString(endDate);
        dest.writeByte((byte) (onlyWeek ? 1 : 0));
        dest.writeInt(year);
        dest.writeByte((byte) (isRecurring ? 1 : 0)); // NEW
    }
}