# Smart Reseassistent

En feltolerant backend-arkitektur för kontextuella reserekommendationer. Byggd med Spring Boot, WebClient och externa API:er.

## Arkitektur

Systemet är utformat som en Single-Page Application (SPA) arkitektur där backend-tjänsten agerar som en central punkt för att hämta, transformera och leverera data till frontend.

```mermaid
graph LR
    Client[Klient SPA / Webb] -->|GET /api/recommendations| Controller[REST Controller]
    Controller --> Service[Recommendation Service]
    
    Service -.->|Fallback: Soligt| Service
    Service -->|WebClient| WeatherAPI[Väder API - weatherapi.com]
    
    Service -.->|Fallback: Standardlista| Service
    Service -->|WebClient| ActivityAPI[Aktivitets API - geoapify.com]

    Controller -.->|Felhantering| ExHandler[GlobalExceptionHandler]
```

### 1. Central REST Endpoint
Klienter kommunicerar med systemet via en enda, ren GET-endpoint:
`/api/recommendations?location={city}`

Tjänsten returnerar Data Transfer Objects (DTO:er) vilket frikopplar den interna modellen och klienterna från de strukturer som returneras av de externa API:erna.

### 2. Externa API-Integrationer & Reaktiv Geocoding
Tjänsten förlitar sig på två externa API-leverantörer:
*   **Väder-API (WeatherAPI):** Hämtas först för att avgöra kontext (t.ex. om det regnar eller är soligt).
*   **Aktivitets-API (Geoapify):**
    *   *Geocoding:* Först används `flatMap` i WebFlux för att anropa Geocoding API:et och asynkront översätta stadsnamnet till faktiska koordinater (Longitud/Latitud).
    *   *Places:* Därefter används koordinaterna för att hämta intressepunkter baserat på det aktuella vädret (t.ex. "museum" om det regnar, "park" om det är soligt) inom en viss radie.
    *   *Autentisering:* Demonstrerar både Bearer Token (för betygskrav) och API Key i URL.

Alla anrop görs **asynkront och icke-blockerande** med hjälp av Spring WebFlux `WebClient`.

### 3. Resiliens & Feltolerans
Eftersom nätverk är opålitliga och externa API:er kan gå ner, implementerar arkitekturen robusta mönster för feltolerans:

*   **Retry Pattern (Inre Lagret):** Vid nätverksstörningar eller `HTTP 429 Too Many Requests` från de externa API:erna, görs upp till 3 försök med exponentiell backoff innan anropet markeras som misslyckat.
*   **Circuit Breaker (Yttre Lagret):** Övervakar hälsan på API-anropen i ett rullande fönster. Om felprocenten överstiger 50% slår kretsen om till **OPEN** och stoppar tillfälligt vidare anrop. Detta skyddar vårt system från att låsa sig och vänta på en död extern tjänst.
*   **Fallback-strategier:**
    *   Om *Väder-API:et* misslyckas, fångas felet internt och vi returnerar en standardväderlek (t.ex. "Soligt") för att ändå kunna fortsätta och söka aktiviteter.
    *   Om *Aktivitets-API:et* misslyckas, har vi en Fallback-metod som returnerar en hårdkodad "räddningslista" med pålitliga standardaktiviteter. På så sätt får användaren **alltid** ett svar och systemet kraschar aldrig helt.

### 4. Felhantering (Global Exception Handler)
Applikationen använder en `@RestControllerAdvice` (`GlobalExceptionHandler`) som fångar upp alla oväntade fel och returnerar ett konsekvent JSON-svar till klienten:

| Exception                  | HTTP Status | Beskrivning                                          |
|----------------------------|-------------|------------------------------------------------------|
| `CityNotFoundException`    | 404         | Geocoding kunde inte hitta den angivna staden        |
| `ExternalApiException`     | 503         | Externt API returnerade ett oväntat fel               |
| `MissingServletRequestParameterException` | 400 | Obligatorisk query-parameter saknas (t.ex. `location`) |
| Övriga exceptions          | 500         | Oväntade serverfel                                    |

Exempel på felsvar:
```json
{
  "status": 404,
  "error": "City Not Found",
  "message": "Geocoding failed: Could not find city 'XYZ'",
  "path": "/api/recommendations",
  "timestamp": "2026-06-15T22:00:00"
}
```

### 5. Användargränssnitt (Frontend)
Projektet inkluderar en responsiv och vacker Single-Page Application (SPA) byggd helt utan tunga ramverk (Vanilla JS, HTML, CSS):
*   **Glassmorphism-design:** Modernt gränssnitt med halvgenomskinliga kort och dynamiska CSS-animationer.
*   **Smarta Notiser (Toasts):** Ett skräddarsytt system för att informera användaren snyggt och elegant när backend-systemet tvingas använda Fallback-data (vid API-bortfall).
*   **Sömlös Integration:** Frontend använder Fetch API för att kommunicera med backend och uppdatera väder/aktiviteter dynamiskt utan sidomladdningar.

---

## Projektstruktur

```
smart-reseassistent/
├── pom.xml
├── src/
│   ├── main/
│   │   ├── java/com/reseassistent/
│   │   │   ├── SmartReseassistentApplication.java   # Startpunkt
│   │   │   ├── client/
│   │   │   │   ├── WeatherApiClient.java            # Väder-API (Retry + CB + Fallback)
│   │   │   │   ├── ActivityApiClient.java           # Aktivitets-API (Geocoding + Places)
│   │   │   │   └── dto/
│   │   │   │       ├── WeatherApiResponse.java      # Intern DTO för WeatherAPI
│   │   │   │       └── ActivityApiResponse.java     # Intern DTO för Geoapify
│   │   │   ├── config/
│   │   │   │   └── WebClientConfig.java             # WebClient-konfiguration (Bearer + Query)
│   │   │   ├── controller/
│   │   │   │   └── RecommendationController.java    # REST: GET /api/recommendations
│   │   │   ├── exception/
│   │   │   │   ├── CityNotFoundException.java       # 404 — Staden hittades inte
│   │   │   │   ├── ExternalApiException.java        # 503 — Externt API-fel
│   │   │   │   ├── ErrorResponse.java               # Standardiserad fel-DTO
│   │   │   │   └── GlobalExceptionHandler.java      # @RestControllerAdvice
│   │   │   ├── model/
│   │   │   │   ├── WeatherDto.java                  # Klient-DTO för väder
│   │   │   │   ├── ActivityDto.java                 # Klient-DTO för aktivitet
│   │   │   │   └── RecommendationResponse.java      # Huvudsvar till klienten
│   │   │   └── service/
│   │   │       ├── RecommendationService.java       # Interface
│   │   │       └── RecommendationServiceImpl.java   # Orkestreringslogik
│   │   └── resources/
│   │       ├── application.yml                      # API-nycklar + Resilience4j-konfiguration
│   │       └── static/                              # Frontend (HTML, CSS, JS)
│   └── test/
│       └── java/com/reseassistent/
│           ├── controller/
│           │   └── RecommendationControllerIT.java  # E2E-test mot riktig server
│           └── service/
│               ├── RecommendationServiceImplTest.java        # Enhetstester (Mockito)
│               └── RecommendationServiceIntegrationTest.java # MockWebServer (500-fel)
```

---

## Bygg & Kör
Projektet använder **Java 21+**, **Spring Boot 3.2.5**, och **Resilience4j**.

```bash
# Bygg projektet
mvn clean install

# Kör applikationen
mvn spring-boot:run
```

Applikationen startar på `http://localhost:8080`.

---

## Testning

Projektet innehåller tre typer av tester som tillsammans bevisar att alla krav uppfylls:

### Enhetstester (`RecommendationServiceImplTest`)
Verifierar affärslogiken isolerat med Mockito:
```bash
mvn test -Dtest=RecommendationServiceImplTest
```
| Test                                        | Verifierar                                          |
|---------------------------------------------|-----------------------------------------------------|
| `SunnyWeather_ShouldReturnSights`           | Soligt väder → söker `tourism.sights`                |
| `RainyWeather_ShouldReturnMuseums`          | Regnigt väder → söker `entertainment.museum`         |
| `EmptyActivities_ShouldReturnEmptyList`     | Tom lista från API:et → returnerar tom lista          |
| `NullFeatures_ShouldReturnEmptyList`        | `null` features → returnerar tom lista (edge case)   |

### Integrationstester (`RecommendationServiceIntegrationTest`)
Använder **MockWebServer** för att simulera nätverksfel och bevisa att Fallback fungerar:
```bash
mvn test -Dtest=RecommendationServiceIntegrationTest
```
| Test                            | Verifierar                                                           |
|---------------------------------|----------------------------------------------------------------------|
| `testFallbackOnNetworkErrorOr5xx` | 500-fel (3 retries per API) → Väder-Fallback ("Soligt") + Aktivitets-Fallback ("Centralparken") |

### E2E-test (`RecommendationControllerIT`)
Testar hela det reaktiva flödet från Controller → Service → riktiga API:er:
```bash
mvn test -Dtest=RecommendationControllerIT
```

### Kör alla tester
```bash
mvn test
```

---

## Så här testar du Circuit Breaker & Fallback

För att demonstrera och testa feltoleransen (Resilience4j) manuellt:

### Alternativ 1: Felaktig API-nyckel (Snabbtest)
1. Gå till `src/main/resources/application.yml` och modifiera en API-nyckel så den blir ogiltig (t.ex. ta bort sista bokstaven).
2. Starta om servern och sök på en stad i användargränssnittet.
3. Titta i **terminalen**: Du kommer se att systemet försöker anropa API:et 3 gånger i rad (detta är `@Retry` i aktion).
4. Efter 3 misslyckanden öppnas kretsen (`Circuit Breaker OPEN`) och systemet fångar felet och returnerar Fallback-data.
5. Titta i **webbläsaren**: Applikationen kraschar inte. Istället visas en gul varning (Toast) om att systemet använder reservdata.

### Alternativ 2: Stresstest (Load Testing) på Mac / Terminal
För att se hur Circuit Breaker skyddar servern under hård belastning kan du köra detta skript i en ny terminal (medan servern är igång och API-nyckeln är ogiltig/nätverket är nere):
```bash
for i in {1..20}
do 
  curl -s -o /dev/null -w "Status: %{http_code}\n" "http://localhost:8080/api/recommendations?location=Stockholm"
done
```
* **Vad händer?** De första anropen tar tid på grund av `Retry`. När 50% har misslyckats slår Circuit Breaker om till `OPEN`. De resterande anropen avvisas omedelbart (på 1ms) och returnerar Fallback-data utan att belasta serverns CPU!

### Alternativ 3: Live Övervakning med Spring Boot Actuator
Du kan övervaka hälsan och statusen på dina Circuit Breakers i realtid (CLOSED, OPEN, HALF_OPEN) genom att besöka:
👉 [http://localhost:8080/actuator/health](http://localhost:8080/actuator/health) i din webbläsare.
