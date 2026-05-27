# Smart Reseassistent

En feltolerant backend-arkitektur för kontextuella reserekommendationer. Byggd med Spring Boot, WebClient och externa API:er.

## Arkitektur

Systemet är utformat som en Single-Page Application (SPA) arkitektur där backend-tjänsten (som vi bygger) agerar som en central punkt för att hämta, transformera och leverera data till frontend (webb/mobilklient).

```mermaid
graph LR
    Client[Klient SPA / Webb] -->|GET /api/recommendations| Controller[REST Controller]
    Controller --> Service[Recommendation Service]
    
    Service -.->|Fallback: Soligt| Service
    Service -->|WebClient| WeatherAPI[Väder API - weatherapi.com]
    
    Service -.->|Fallback: Standardlista| Service
    Service -->|WebClient| ActivityAPI[Aktivitets API - geoapify.com]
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

### 4. Användargränssnitt (Frontend)
Projektet inkluderar en responsiv och vacker Single-Page Application (SPA) byggd helt utan tunga ramverk (Vanilla JS, HTML, CSS):
*   **Glassmorphism-design:** Modernt gränssnitt med halvgenomskinliga kort och dynamiska CSS-animationer.
*   **Smarta Notiser (Toasts):** Ett skräddarsytt system för att informera användaren snyggt och elegant när backend-systemet tvingas använda Fallback-data (vid API-bortfall).
*   **Sömlös Integration:** Frontend använder Fetch API för att kommunicera med backend och uppdatera väder/aktiviteter dynamiskt utan sidomladdningar.

## Bygg & Kör
Projektet använder **Java 21**, **Spring Boot 3.2+**, och **Resilience4j**.

```bash
# Bygg projektet
./mvnw clean install

# Kör applikationen
./mvnw spring-boot:run
```
