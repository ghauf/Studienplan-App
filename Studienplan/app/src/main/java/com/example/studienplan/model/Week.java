package com.example.studienplan.model;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;

/**
 * Repräsentiert eine Kalenderwoche mit zugehörigen Events, Start- und Enddatum
 *
 * Erstellt von David Ghafourian & Nurettin Dursun
 */
public class Week {
    private ArrayList<Event> event;
    private int calendarWeek;
    private Date startDate;
    private Date endDate;


    /**
     * Konstruktor zum Erstellen einer Woche
     * @param calendarWeek Kalenderwoche (1–52)
     * @param startDate Startdatum der Woche
     * @param endDate Enddatum der Woche
     */
    Week(int calendarWeek, Date startDate, Date endDate){
        this.event = new ArrayList<>();
        this.calendarWeek = calendarWeek;
        this.startDate = startDate;
        this.endDate = endDate;
    }

    //Getter
    public int getCalendarWeek(){
        return calendarWeek;
    }
    public Date getStartDate(){
        return startDate;
    }
    public Date getEndDate(){
        return endDate;
    }

    /**
     * Fügt einen Event zur Woche hinzu
     * @param t Event-Objekt
     */
    public void addEvent(Event t){
        event.add(t);
    }

    /**
     * Entfernt einen Event aus der Woche
     * @param t Event-Objekt
     */
    public void removeEvent(Event t){
        event.remove(t);
    }


    /**
     * Liefert alle Events zurück, die in dieser Woche stattfinden
     * @param startWeek Kalenderstart der Woche als Calendar-Objekt
     * @return Liste der Events in dieser Woche
     *
     * Funktion erstellt von David Ghafourian
     */
    public ArrayList<Event> getEventsForWeek (Calendar startWeek){
        ArrayList<Event> eventsThisWeek = new ArrayList<>();
        for (Event t : event){
            Calendar cal = Calendar.getInstance();
            cal.setTime(startDate);
            for (int i = 0; i < 7; i++){
                if (t.occursOn(cal.getTime())){
                    eventsThisWeek.add(t);
                    break;
                }
                cal.add(Calendar.DAY_OF_MONTH, 1);
            }
        }
        return eventsThisWeek;
    }
}
