# Datenschutzrichtlinie — StullGlaze

**Gültigkeitsdatum:** 28. Dezember 2026  
**Entwickler:** Northfield Software LTD (Maani Singh), 89 Queens Head Road, Birmingham, UK  
**Kontakt:** support@northfieldsoftware.co.uk

## 1. Lokale Studiendaten
StullGlaze arbeitet zu 100 % offline. Ihre Glasurrezepte, eigenen Oxidmaterialien, Ofenbrandprotokolle und Testkachel-Fotoreferenzen verbleiben im lokalen Gerätespeicher (Room &amp; DataStore). Ausgewählte Testkachelfotos nutzen den Android-Foto-Picker ohne Berechtigungen.

## 2. Optionale Cloud-Synchronisierung &amp; Google-Anmeldung
Wenn Sie sich dafür entscheiden, sich mit Google anzumelden (optional in den Studio-Einstellungen), ist Ihre Firebase-Authentifizierungsidentität auf den dedizierten Mandanten `stull-glaze-qsq93` beschränkt und wird streng mit Ihren privaten `/users/{uid}`-Datensätzen in der Cloud Firestore-Datenbank `stull-glaze` synchronisiert. Sie können sich jederzeit abmelden oder Ihre Daten exportieren.

## 3. Optionale KI-Fehlerinspektion
Wenn ein Studio Pro-Benutzer eine Gemini 2.5 Flash Testkachel-Analyse über Firebase AI Logic anfordert, werden nur das ausgewählte Testkachelfoto und die UMF-Zusammenfassung der Glasur für diese Analyse gesendet. Es werden keine Hintergrund-Telemetriedaten, Werbe-SDKs oder Tracker von Drittanbietern verwendet.

## 4. Käufe
In-app-Abonnements und lebenslange Freischaltungen werden sicher über Google Play Billing (`com.northfield.stullglaze`) abgewickelt. Northfield Software LTD speichert keine Zahlungskartennummern.
