# Studienplan - Universitätsplaner (Android)

Eine übersichtliche und intuitive Android-App, die speziell für Studierende entwickelt wurde, um Universitätsalltag und private Termine effizient zu verwalten. Entwickelt als Projektarbeit für das Modul "Programmierung 3" an der Hochschule Osnabrück.

Für Src-Code: Studienplan/app/src/main/java/com/example

## Funktionen

*   **Wochen- & Monatsansicht:** Erhalte eine detaillierte Übersicht deiner Woche oder eine kompakte Zusammenfassung deines gesamten Monats.
*   **Flexible Termintypen:**
    *   **Einzeltermine:** Einmalige Ereignisse (z.B. Arzttermine).
    *   **Tägliche Termine:** Sich jeden Tag wiederholende Ereignisse über einen Zeitraum.
    *   **Wöchentliche Termine:** Regelmäßige Termine an einem bestimmten Wochentag (z.B. Vorlesungen).
*   **Intuitive Benutzeroberfläche:** Klare Struktur und einfache Bedienbarkeit mit einem ansprechenden, benutzerfreundlichen Design (Primärfarbe: Blau, Sekundärfarbe: Orange).
*   **Chronologische Sortierung:** Termine werden automatisch nach ihrer Startzeit sortiert angezeigt.
*   **Feiertagsverwaltung:** Vordefinierte Feiertage werden angezeigt und benutzerdefinierte Feiertage können hinzugefügt werden.
*   **Lokal persistente Speicherung:** Alle Daten werden zuverlässig in einer lokalen SQLite-Datenbank gespeichert.

## Technische Umsetzung

Die App wurde in **Java** mit **Android Studio** entwickelt und folgt wichtigen Software-Architekturprinzipien:

*   **Schichtenarchitektur:** Trennung von UI-Logik (Aktivitäten/Adapter), Geschäftslogik und Datenzugriff.
*   **SQLite-Datenbank:** Verwendet `SQLiteOpenHelper` für robuste Datenpersistenz.
*   **Modellklassen:** Zentrale Klassen (`Event`, `Week`, `Holidays`) kapseln die Geschäftslogik und Datenstruktur.

## Installation

1.  Klone dieses Repository.
2.  Öffne das Projekt in **Android Studio**.
3.  Synchronisiere das Gradle-Projekt.
4.  Führe die App auf einem Emulator oder einem verbundenen Android-Gerät aus (mindestens API-Level 24).

## Nutzung

1.  Starte die App und du landest auf dem Hauptbildschirm (Wochenansicht).
2.  Nutze die Pfeile, um durch die Kalenderwochen zu navigieren.
3.  Tippe auf das **"+"-Symbol**, um einen neuen Termin hinzuzufügen, und wähle den gewünschten Typ.
4.  Tippe auf **"Monatsansicht"**, um eine Übersicht über den gesamten Monat zu erhalten.
5.  Bestehende Termine können durch Antippen **bearbeitet** oder **gelöscht** werden.

## Entwickler

*   David Ghafourian
*   Nurettin Dursun

Hochschule Osnabrück, Fakultät für Ingenieurwissenschaften und Informatik, 2025.
