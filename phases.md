# Faser: Smart Reseassistent

Denna fil dokumenterar utvecklingsfaserna för Smart Reseassistent, baserat på kravspecifikationen (04.1-Smart Reseassistent - 2K4.pdf).

## Steg 1: Setup & API-design
*   **Spring Boot**: Skapa grunden för applikationen. Systemet byggs som en robust, fristående Spring Boot-tjänst.
*   **REST Endpoint**: Exponera en egen central ändpunkt för klienter: `GET /api/recommendations?location={city}`
*   **Data Transfer**: Skapa rena DTO:er (Data Transfer Objects) för att frikoppla den interna modellen från de externa API:erna.

## Steg 2 & 3: API-Integrationer
*   **Sekundär: Väder-API**
    *   Implementera icke-blockerande anrop med Spring WebClient.
    *   Integrera med valfritt väder-API, exempelvis [WeatherAPI](https://www.weatherapi.com/).
    *   Autentisering: API-nyckeln skickas osäkert som en Query Parameter i URL:en.
*   **Primär: Aktivitets-API**
    *   Använd WebClient mot ett API för intressepunkter (t.ex. [Geoapify](https://www.geoapify.com/)).
    *   Sökning anpassas efter staden och aktuellt väder (ex. "museum" vid regn).
    *   Autentisering: Implementera säker, header-baserad metod med Bearer Token.

## Steg 4: Resiliens och Feltolerans
*   **Retry (Inre lagret)**: Konfigurerad med exponentiell backoff (max 3 försök) för att överleva nätverksstörningar och HTTP 429-fel.
*   **Circuit Breaker (Yttre lagret)**: Övervakar anrop via ett rullande fönster (t.ex. 10 anrop).
    *   **Öppen krets (OPEN)**: Om feltröskeln når 50% bryts kretsen omedelbart för att förhindra kaskadfel i systemet.
    *   **Återhämtning**: Väntetid (ex. 10s) innan övergång till HALF-OPEN för att säkert testa om externa tjänsten är uppe igen.

## Steg 5: Fallback-strategier
*   **Väder-Fallback**: Om anropet till Väder-API:et misslyckas, fånga felet och skicka ett standardväder (t.ex. "Soligt") vidare till Aktivitets-API:et. Användaren får fortfarande tips.
*   **Aktivitets-Fallback**: Om Aktivitets-API:et misslyckas (eller om Circuit Breaker är OPEN), returnera en hårdkodad lista med standardaktiviteter till klienten. Systemet går aldrig ner helt.

## Steg 6: Testning och Verifiering
*   **Simulerade Nätverksfel (5xx & Timeouts)**
    *   Använd MockWebServer eller TestContainers för att skapa en kontrollerad testmiljö.
    *   Skriv tester som framtvingar serverfel eller timeouts.
    *   Bevisa att Circuit Breaker byter tillstånd till OPEN, och att Fallback-metoder returnerar korrekt reservdata (Negativa tester).
