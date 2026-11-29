package dk.navimowwidget

/** Vejledningen vises i appen (knappen VEJLEDNING). */
object Help {
    val sections: List<Pair<String, String>> = listOf(
        "Hvad kan appen?" to
            "Appen laver widgets med store knapper på din hjemmeskærm, så du kan styre din Segway Navimow-plæneklipper med ét tryk. " +
            "Knapperne kan være START, PAUSE, FORTSÆT, STOP, HJEM og STATUS. STATUS fortæller, hvad klipperen gør, og hvor meget batteri den har. " +
            "Du kan vælge 1 til 6 knapper pr. widget og lave flere widgets, fx én pr. klipper.\n\n" +
            "Bemærk: STOP gør det samme som PAUSE hos Navimow. Rutiner og zoner kan ikke styres herfra, kun i Navimow-appen.",

        "1. Installér appen" to
            "1. Åbn download-linket i Chrome på din Android-telefon.\n" +
            "2. Tryk Hent, og tryk på Åbn, når filen er hentet. Du kan også finde den i appen Filer under Overførsler.\n" +
            "3. Hvis telefonen siger, at installation ikke er tilladt, så tryk Indstillinger, og slå Tillad fra denne kilde til for Chrome. Gå tilbage og tryk Installer.\n" +
            "4. Senere opdateringer kan installeres oven på denne uden at afinstallere først.",

        "2. Log ind (kun første gang)" to
            "Navimow bruger et login via browseren. Det ser lidt mærkeligt ud, men det er sådan, det skal være.\n\n" +
            "Trin A: Tryk på knappen 1. ÅBN NAVIMOW LOGIN på hovedsiden. Din browser åbner Navimows loginside.\n\n" +
            "Trin B: Log ind med din Navimow-konto (samme e-mail og adgangskode som i Navimow-appen).\n\n" +
            "Trin C: Bagefter viser browseren en fejlside, fx 'Webstedet kan ikke nås' eller 'localhost'. Det er helt normalt og er ikke en fejl.\n\n" +
            "Trin D: Tryk i adresselinjen øverst i browseren, vælg al teksten, og kopiér den. Adressen ligner: localhost:1/callback?code=... og indeholder en lang kode.\n\n" +
            "Trin E: Gå tilbage til appen Navimow (brug knappen for seneste apps, eller tryk Tilbage). Tryk på INDSÆT FRA UDKLIPSHOLDER, og tryk derefter på 2. LOG IND.\n\n" +
            "Når det lykkes, står der Klar og navnet på din klipper. Koden virker kun én gang og kun i kort tid, så gør trin A til E i ét stræk. Går det galt, så start forfra fra trin A.\n\n" +
            "Efter første gang fornyer appen selv adgangen. Hvis den en dag siger, at du skal logge ind igen, så gør trin A til E igen.",

        "3. Tilføj en widget" to
            "1. Hold fingeren på en tom plads på hjemmeskærmen.\n" +
            "2. Tryk på Widgets.\n" +
            "3. Find Navimow, og træk widgetten ud på skærmen.\n" +
            "4. Der åbner en indstillingsside. Vælg klipper, antal knapper (1 til 6) og hvad hver knap skal gøre. Tryk til sidst på GEM.\n\n" +
            "Vil du have en widget mere, så gentag trin 1 til 4. Hver widget får sine egne indstillinger.\n\n" +
            "Vil du ændre en widget bagefter, så hold fingeren på den og vælg Indstillinger (på nyere Android). Kan du ikke finde den mulighed, så fjern widgetten og tilføj en ny.\n\n" +
            "Du kan gøre widgetten større ved at holde fingeren på den og trække i kanten.",

        "4. Brug knapperne" to
            "Tryk på en knap. Telefonen vibrerer og bipper kort for at vise, at trykket blev modtaget, og bagefter vises en kort besked, fx OK eller en fejl. " +
            "Du kan slå lyd og vibration til og fra med knappen på hovedsiden.\n\n" +
            "Hvis intet sker: tjek at telefonen har internet, og at klipperen er online i Navimow-appen.",

        "5. Hvis noget går galt" to
            "• 'Koden blev afvist': Koden er brugt eller for gammel. Start forfra fra trin A i afsnittet Log ind.\n" +
            "• 'Log ind igen': Adgangen er udløbet. Gør login (trin A til E) igen.\n" +
            "• 'Ingen klippere fundet': Tjek at klipperen er knyttet til din konto i Navimow-appen. Kontoen skal være en europæisk konto.\n" +
            "• Knapperne gør ingenting: Prøv at trykke STATUS. Svarer den ikke, så log ind igen.\n" +
            "• Du får ikke vibration: Tjek telefonens indstillinger for lyd og vibration, og at LYD OG VIBRATION er slået til i appen.\n\n" +
            "Appen er uofficiel og bruger Segways åbne API til Navimow. Segway kan ændre det, og så kan appen holde op med at virke, indtil den opdateres.",

        "Om sikkerhed" to
            "Din adgangskode skrives kun på Navimows egen loginside og gemmes aldrig i denne app. Appen gemmer kun et adgangsbevis på din telefon. " +
            "Det bruges til at tale med Navimows servere. Afinstallerer du appen, slettes det."
    )
}
