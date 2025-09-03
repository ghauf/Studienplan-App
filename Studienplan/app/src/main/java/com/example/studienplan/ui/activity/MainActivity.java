package com.example.studienplan.ui.activity;

import android.os.Bundle;

import com.example.studienplan.model.Event;
import com.example.studienplan.R;
import com.example.studienplan.database.Database;
import com.example.studienplan.dialog.AddTerminDialog;
import com.example.studienplan.listener.AddTerminListener;
import com.google.android.material.snackbar.Snackbar;

import androidx.appcompat.app.AppCompatActivity;

import android.view.View;

import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;

import com.example.studienplan.databinding.ActivityMainBinding;

import android.view.Menu;
import android.view.MenuItem;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;



/**
 * Haupt-Activity der App, zeigt die Events der aktuellen Kalenderwoche an
 *
 * <p>Verantwortlich für:

 * -Anzeigen von Terminen in einem TextView
 * -Hinzufügen von Terminen über einen Dialog
 * -Filterung der Termine nach aktueller Kalenderwoche
 * -Integration von Navigation und Toolbar
 *
 * </p>
 *
 * Implementiert {@link AddTerminListener} um neue Events zu empfangen
 *
 * Erstellt von David Ghafourian & Nurettin Dursun
 */
public class MainActivity extends AppCompatActivity implements AddTerminListener {

    private AppBarConfiguration appBarConfiguration;
    private ActivityMainBinding binding;
    private TextView termineTextView;

    /**
     * Initialisiert die Activity, Toolbar, Navigation und lädt die Termine
     * @param savedInstanceState Bundle mit vorherigem Zustand
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Database db = new Database(this);
        //db.deleteAllTermine();
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setSupportActionBar(binding.toolbar);
        termineTextView = findViewById(R.id.termineTextView);

        // Navigation Setup
        NavController navController = Navigation.findNavController(this, R.id.nav_host_fragment_content_main);
        appBarConfiguration = new AppBarConfiguration.Builder(navController.getGraph()).build();
        NavigationUI.setupActionBarWithNavController(this, navController, appBarConfiguration);

        // Termine laden
        loadTermine();

        // FAB öffnet den AddTerminDialog
        binding.fab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Dialog erstellen und anzeigen
                AddTerminDialog dialog = new AddTerminDialog();
                dialog.show(getSupportFragmentManager(), "AddTerminDialog");
            }
        });

    }


    /**
     * Callback vom {@link AddTerminDialog}, wenn ein neuer Termin hinzugefügt wurde
     * Speichert den Event in der Datenbank und aktualisiert die Anzeige
     * @param event der hinzugefügte Event
     * Erstellt von Nurettin Dursun
     */
    @Override
    public void onTerminAdded(Event event) {
        Database db = new Database(this);
        db.saveTermin(event);
        loadTermine();
        Snackbar.make(binding.getRoot(), "Event gespeichert: " + event.getTitle(), Snackbar.LENGTH_LONG).show();
    }


    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // Handle action bar item clicks here. The action bar will
        // automatically handle clicks on the Home/Up button, so long
        // as you specify a parent activity in AndroidManifest.xml.
        int id = item.getItemId();

        //noinspection SimplifiableIfStatement
        if (id == R.id.action_settings) {
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    //Back button, KW nach hinten.

    /**
     * Handhabt die Navigation beim Klick auf den Up-Button in der Toolbar
     * @return true, wenn Navigation erfolgreich war, sonst false
     * Erstellt von David Ghafourian
     */
    @Override
    public boolean onSupportNavigateUp() {
        NavController navController = Navigation.findNavController(this, R.id.nav_host_fragment_content_main);
        return NavigationUI.navigateUp(navController, appBarConfiguration)
                || super.onSupportNavigateUp();
    }

    /**
     * Lädt alle Events aus der Datenbank und filtert sie für die aktuelle KW.
     * Anzeige erfolgt im {@link #termineTextView}.
     * Erstellt von David Ghafourian
     */
    private void loadTermine() {
        Database db = new Database(this);

        Calendar cal = Calendar.getInstance();
        int aktuelleKW = cal.get(Calendar.WEEK_OF_YEAR);
        int aktuellesJahr = cal.get(Calendar.YEAR);

        List<Event> gefiltert = filterTermine(db.getAllEvents(), aktuellesJahr, aktuelleKW);

        // Text fürs UI aufbauen
        StringBuilder builder = new StringBuilder();
        builder.append("KW ").append(aktuelleKW).append(":\n");

        for (Event t : gefiltert) {
            builder.append("- ").append(t.getTitle()).append("\n");
        }

        // Ausgabe ins TextView
        termineTextView.setText(builder.toString());
    }


    /**
     * Filtert eine Liste von Events nach Kalenderwoche und Jahr
     * @param alle alle Events
     * @param aktuelleKW aktuelle Kalenderwoche
     * @param aktuelleJahr aktuelles Jahr
     * @return gefilterte Liste von Events, die in der KW liegen
     *
     * Erstellt von David Ghafourian & Nurettin Dursun
     */
    private List<Event> filterTermine(List<Event> alle, int aktuelleKW, int aktuelleJahr) {
        List<Event> gefiltert = new ArrayList<>();
        Calendar cal = Calendar.getInstance();

        // KW-Start (Montag) und Ende (Sonntag)
        cal.set(Calendar.YEAR, aktuelleJahr);
        cal.set(Calendar.WEEK_OF_YEAR, aktuelleKW);
        cal.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
        Date kwStart = cal.getTime();
        cal.set(Calendar.DAY_OF_WEEK, Calendar.SUNDAY);
        Date kwEnde = cal.getTime();

        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");

        for (Event t : alle) {
            if (t.isOnlyWeek()) {
                // Nur KW-Termine: prüfen, ob KW + Jahr passen
                if (t.getWeek() == aktuelleKW && t.getYear() == aktuelleJahr) {
                    gefiltert.add(t);
                }
            } else {
                // Zeitraum-Termine: prüfen, ob irgendein Tag der KW im Zeitraum liegt
                try {
                    Date start = sdf.parse(t.getStartDate());
                    Date ende = sdf.parse(t.getEndDate());
                    if (!start.after(kwEnde) && !ende.before(kwStart)) {
                        gefiltert.add(t);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
        return gefiltert;
    }



}
