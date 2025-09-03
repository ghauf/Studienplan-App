package com.example.studienplan.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.studienplan.R;
import java.util.List;

import com.example.studienplan.model.DayItem;


/**
 * Adapter für die Anzeige von Tagen in einem RecyclerView
 *
 * <p>Zeigt für jeden Tag die Tagesnummer und ggf. die Anzahl der Events an
 * Unterstützt Klick-Events über {@link OnDayClickListener}</p>
 *
 * Erstellt von David Ghafourian
 */
public class DayAdapter extends RecyclerView.Adapter<DayAdapter.DayViewHolder> {

    /**
     * Listener-Interface für Klicks auf einen Tag
     */
    public interface OnDayClickListener {

        /**
         * Wird aufgerufen, wenn ein Tag angeklickt wird
         * @param day Tagesnummer (1–31)
         */
        void onDayClick(int day);
    }

    private List<DayItem> dayItems;
    private OnDayClickListener listener;


    /**
     * Konstruktor für DayAdapter
     * @param dayItems Liste der DayItem-Objekte
     * @param listener Listener für Tag-Klicks
     */
    public DayAdapter(List<DayItem> dayItems, OnDayClickListener listener) {
        this.dayItems = dayItems;
        this.listener = listener;
    }



    /**
     * Wird aufgerufen, um das ViewHolder-Layout zu erzeugen
     * @param parent ViewGroup
     * @param viewType Typ des ViewHolders
     * @return DayViewHolder
     */
    @NonNull
    @Override
    public DayViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.activity_day_item, parent, false);
        return new DayViewHolder(view);


    }



    /**
     * Bindet ein DayItem an das ViewHolder-Objekt
     * @param holder DayViewHolder
     * @param position Position in der Liste
     */
    @Override
    public void onBindViewHolder(@NonNull DayViewHolder holder, int position) {
        DayItem dayItem = dayItems.get(position);
        holder.bind(dayItem);
    }

    //Getter für items
    @Override
    public int getItemCount() {
        return dayItems.size();
    }

    /**
     * Aktualisiert die Liste der Tage und refresh das RecyclerView
     * @param newDayItems neue Liste von DayItem-Objekten
     */
    public void updateDays(List<DayItem> newDayItems) {
        dayItems = newDayItems;
        notifyDataSetChanged();
    }

    /**
     * ViewHolder-Klasse für einzelne Tage
     * Verwaltet die TextViews für Tagesnummer und Event-Anzahl
     */
    class DayViewHolder extends RecyclerView.ViewHolder {
        // TextView für die Tagesnummer
        TextView tvDayNumber, tvEventCount;

        DayViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDayNumber = itemView.findViewById(R.id.tvDayNumber);
            tvEventCount = itemView.findViewById(R.id.tvEventCount);

            // Klick-Listener für das gesamte Item
            itemView.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION) {
                    DayItem dayItem = dayItems.get(position);
                    try {
                        int day = Integer.parseInt(dayItem.getDayNumber());
                        listener.onDayClick(day); // Callback aufrufen
                    } catch (NumberFormatException e) {
                        // Falls die Tagesnummer ungültig ist, Standard 0 zurückgeben
                        listener.onDayClick(0);
                    }
                }
            });
        }

        /**
         * Bindet ein DayItem an die Views und passt das Layout entsprechend an.
         * @param dayItem DayItem-Objekt, das angezeigt werden soll
         */
        void bind(DayItem dayItem) {
            tvDayNumber.setText(dayItem.getDayNumber());

            if (dayItem.isToday()) {
                itemView.setBackgroundResource(R.drawable.today_bg);
            } else if (dayItem.isHoliday()) {
                itemView.setBackgroundResource(R.drawable.holiday_bg);
            } else {
                itemView.setBackgroundResource(R.drawable.normal_day_bg);
            }

            if (dayItem.getEventCount() != null && dayItem.getEventCount() > 0) {
                tvEventCount.setVisibility(View.VISIBLE);
                tvEventCount.setText(String.valueOf(dayItem.getEventCount()));
            } else {
                tvEventCount.setVisibility(View.GONE);
            }
        }
    }
}