package com.example.studienplan.model;

import java.util.Date;

    /**
    * Repräsentiert einen Feiertag mit Namen, Datum und optionaler id
    * <p>
    * Erstellt von Nurettin Dursun
    */
public class Holidays {
    private String name;
    private Date date;
    private int id;

    /**
     * Konstruktor für einen Feiertag mit Name, Datum und ID
     * @param name Name des Feiertags
     * @param date Datum des Feiertags
     * @param id ID
     */
    public Holidays(String name, Date date, int id){
        this.name = name;
        this.date = date;
        this.id = id;
    }


    /**
     * Konstruktor für einen Feiertag ohne ID
     * @param name Name des Feiertags
     * @param date Datum des Feiertags
     */
    public Holidays(String name, Date date) {
        this.name = name;
        this.date = date;
        this.id = -1; // Standart ID
    }



    /**
     * Gibt den Namen des Feiertags zurück
     * @return Name des Feiertags
     */
    public String getName(){
        return this.name;
    }

    /**
     * Gibt die ID des Feiertags zurück
     * @return ID des Feiertags
     */
    public int getId(){
        return this.id;
    }

    /**
     * Gibt das Datum des Feiertags zurück.
     * @return Datum des Feiertags
     */
    public Date getDate(){
        return this.date;
    }

    /**
     * Prüft, ob der Feiertag auf ein bestimmtes Datum fällt.
     * @param otherDate Datum, das überprüft wird
     * @return true, wenn Datum mit Feiertag übereinstimmt
     */
    public boolean isOnDate(Date otherDate){
        return this.date.equals(otherDate);
    }

}
