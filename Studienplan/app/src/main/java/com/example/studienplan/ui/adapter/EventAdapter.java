package com.example.studienplan.ui.adapter;



import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studienplan.database.Database;
import com.example.studienplan.model.Event;
import com.example.studienplan.R;

import java.util.List;


/**
 * Adapter für die Anzeige von Event-Objekten in einem RecyclerView
 *
 * <p>Zeigt Titel, Zeitspanne und optionale Notizen an
 * Unterstützt Klick-Events zum Bearbeiten oder Löschen eines Events über {@link OnEventActionListener}.</p>
 *
 * <p>Feiertage werden gesondert markiert und deaktivieren Interaktionen.</p>
 *
 * Erstellt von Nurettin Dursun
 */
public class EventAdapter extends RecyclerView.Adapter<EventAdapter.EventViewHolder> {

    //Liste der Events, die angezeigt werden
    private List<Event> events;

    //Datenbankinstanz zur Bearbeitung
    private Database db;

    //Listener für Event-Aktionen wie Bearbeiten oder Löschen
    private OnEventActionListener listener;


    /**
     * Interface für Aktionen auf einem Event
     * Die aufrufende Activity/Fragment implementiert dies
     */
    public interface OnEventActionListener {
        void onEditEvent(Event event);
        void onDeleteEvent(Event event);
    }

    /**
     * Konstruktor für EventAdapter.
     * @param events Liste der Events
     * @param db Datenbankobjekt
     * @param listener Listener für Edit/Delete Aktionen
     */
    public EventAdapter(List<Event> events, Database db, OnEventActionListener listener) {
        this.events = events;
        this.db = db;
        this.listener = listener;
    }

    @NonNull
    @Override
    public EventViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Layout für einzelne Event Items aufblähen
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.event_item, parent, false);
        return new EventViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull EventViewHolder holder, int position) {
        // Event-Objekt an den ViewHolder binden
        Event event = events.get(position);
        holder.bind(event);
    }

    //Getter
    @Override
    public int getItemCount() {
        return events.size();
    }


    /**
     * Aktualisiert die Liste der Events und refresh das RecyclerView
     * @param newEvents neue Liste von Events
     */
    public void updateEvents(List<Event> newEvents) {
        events = newEvents;
        notifyDataSetChanged();
    }


    /**
     * ViewHolder für einzelne Events
     * Enthält TextViews für Titel, Zeit, Notizen und Buttons für Edit/Delete
     */
    class EventViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvTime, tvRoom;
        Button btnEdit, btnDelete;
        View holidayIndicator;

        EventViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvEventTitle);
            tvTime = itemView.findViewById(R.id.tvEventTime);
            tvRoom = itemView.findViewById(R.id.tvRoomNumber);
            btnEdit = itemView.findViewById(R.id.btnSettings);
            btnDelete = itemView.findViewById(R.id.btnDelete);
            holidayIndicator = itemView.findViewById(R.id.holidayIndicator);

            // Button zum Bearbeiten eines Events
            btnEdit.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION && listener != null) {
                    listener.onEditEvent(events.get(position));
                }
            });

            // Button zum Löschen eines Events
            btnDelete.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION && listener != null) {
                    listener.onDeleteEvent(events.get(position));
                }
            });
        }

        /**
         * Bindet ein Event-Objekt an die Views und passt das Layout entsprechend an
         * Feiertage werden gesondert hervorgehoben und deaktivieren Buttons
         * @param event Event-Objekt
         */
        void bind(Event event) {
            tvTitle.setText(event.getTitle());
            // Prüfen ob es sich um einen Feiertag handelt (Emoji 🎉)
            boolean isHoliday = event.getTitle().contains("🎉");
            if (isHoliday) {
                // Holiday styling
                holidayIndicator.setVisibility(View.VISIBLE);
                tvTime.setVisibility(View.GONE);
                tvRoom.setVisibility(View.GONE);
                btnEdit.setVisibility(View.GONE);
                btnDelete.setVisibility(View.GONE);
                itemView.setBackgroundColor(0x30FF0000); // hellroter Hintergrund
            } else {
                // Regular event styling
                holidayIndicator.setVisibility(View.GONE);
                tvTime.setVisibility(View.VISIBLE);
                tvRoom.setVisibility(View.VISIBLE);
                btnEdit.setVisibility(View.VISIBLE);
                btnDelete.setVisibility(View.VISIBLE);
                itemView.setBackgroundColor(0xFFFFFFFF);} // weißer Hintergrund


                // Zeitspanne anzeigen
                tvTime.setText(event.getStartTime() + " - " + event.getEndTime());

            // Notizen / Raum anzeigen
            if (event.getNotes() != null && !event.getNotes().isEmpty()) {
                tvRoom.setText(event.getNotes());
                tvRoom.setVisibility(View.VISIBLE);
            } else {
                tvRoom.setVisibility(View.GONE);
            }

        }

    }
}