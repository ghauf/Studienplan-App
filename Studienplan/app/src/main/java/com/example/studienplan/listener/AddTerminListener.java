package com.example.studienplan.listener;

import com.example.studienplan.model.Event;

/**
 * Interface für das hinzufügen eines neuen Termins
 * <p>
 * Erstellt von Nurettin Dursun
 */


public interface AddTerminListener {

    /**
     *wird aufgerufen, wenn ein neuer Termin erstellt wird
     *
     * @param event {@link Event}-Objekt,
     */
    void onTerminAdded(Event event);

}
