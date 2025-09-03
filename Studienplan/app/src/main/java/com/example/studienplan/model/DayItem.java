package com.example.studienplan.model;

/**
 *  Modellklasse für ein Tag im Kalender
 * <p>
 *  Besitzt Informationen
 * <p>
 * Erstellt von: David Ghafourian
 */
public class DayItem {
    private String dayNumber;
    private boolean isToday;
    private boolean isHoliday;
    private Integer eventCount;

    /**
     * Konstruktor für einen Tag
     *
     * @param dayNumber Tagesnummer als String
     * @param isToday   True wenn der Tag dem heutigen Datum entspricht
     * @param isHoliday True, wenn Feiertag ist
     * @param eventCount Anzahl der Events an diesem Tag
     */

    public DayItem(String dayNumber, boolean isToday, boolean isHoliday, Integer eventCount) {
        this.dayNumber = dayNumber;
        this.isToday = isToday;
        this.isHoliday = isHoliday;
        this.eventCount = eventCount;
    }

    /**
     * Gibt Tagesnummer zurück
     * @return Tagesnummer als String
     */
    public String getDayNumber() { return dayNumber; }


    /**
     * Prüft ob Tag heute ist
     * @return true, wemm der Tag heute ist
     */
    public boolean isToday() { return isToday; }

    /**
     * Prüft ob Tag ein Feiertag ist
     *
     * @return true, wenn Feiertag
     */
    public boolean isHoliday() { return isHoliday; }

    /**
     * Gibt Anzahl der Events an diesem Tag zurück
     *
     * @return Anzahl der Events
     */
    public Integer getEventCount() { return eventCount; }
}