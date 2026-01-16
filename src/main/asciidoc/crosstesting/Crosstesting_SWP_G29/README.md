# Weißbach-Kantine-README

## User Login-Daten
    Ihnen stehen bereits 3 User zur verfügung.

    Alice
    Email: alice@gmail.com
    Passwort: 123
    cardID: 1234567890

    Admin
    Email: admin@weissbachkueche.de
    Passwort: 123
    cardID: 9876543210

    Küchenpersonal
    Email: kitchen.staff@weissbachkueche.de
    cardID: 1111111111
    

## Rollenbeschreibung
    
    ADMIN - Vollzugriff (Menü-Bearbeitung, Nutzerübersicht, Statistiken, Bestellungsanfragen)
    KITCHENSTAFF - Bestellungsübersicht, Ausgabeterminal, Export der Bestellungen
    USER - Basis-Rolle mit eingeschränktem Zugriff, Bestellungen + Bestellungsanfragen, Editierung eigenes Profil, Muss beim Login kokretisiert werden
    STUDENT / EMPLOYEE / EXTERNAL - konkrete Nutzer (für Statistik)

## Wichtige Hinweise


1. SYSTEMSTART:
    - Starten Sie die Anwendung mit: java -jar swt25w029-1.0.0.BUILD-SNAPSHOT.jar
    - Die Anwendung ist dann unter http://localhost:8080 erreichbar
2. PFADE
    - Alle Pages und SubPages sind über die Navigation erreichbar
    - Errors werden mit Errorpages abgefangen
3. WEITERE HILFE
    - admin_anleitung.txt   -Anleitung für spezielle Admin-Funktionalitäten
    - küchenpersonal_anleitung.txt    - Anleitung für spezielle Küchenpersonal-Funktionalitäten
    - benutzer_anleitung.txt    -Anleitung für Funktionalitäten eines normalen Benutzer
    - pflichtenheft.pdf    - Vollständige Systemdokumentation