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

### 2. Externa API-Integrationer
Tjänsten förlitar sig på två externa API:er:
*   **Väder-API (Sekundär):** Hämtas först för att avgöra kontext (t.ex. om det regnar eller är soligt). Använder API-nyckel via Query Parameter.
*   **Aktivitets-API (Primär):** Hämtar intressepunkter baserat på staden och det aktuella vädret (t.ex. "museum" om det regnar, "park" om det är soligt). Använder säkrare Bearer Token i Authorization-headern.

Alla anrop görs **asynkront och icke-blockerande** med hjälp av Spring WebFlux `WebClient`.

### 3. Resiliens & Feltolerans
Eftersom nätverk är opålitliga och externa API:er kan gå ner, implementerar arkitekturen robusta mönster för feltolerans:

*   **Retry Pattern (Inre Lagret):** Vid nätverksstörningar eller `HTTP 429 Too Many Requests` från de externa API:erna, görs upp till 3 försök med exponentiell backoff innan anropet markeras som misslyckat.
*   **Circuit Breaker (Yttre Lagret):** Övervakar hälsan på API-anropen i ett rullande fönster. Om felprocenten överstiger 50% slår kretsen om till **OPEN** och stoppar tillfälligt vidare anrop. Detta skyddar vårt system från att låsa sig och vänta på en död extern tjänst.
*   **Fallback-strategier:**
    *   Om *Väder-API:et* misslyckas, fångas felet internt och vi returnerar en standardväderlek (t.ex. "Soligt") för att ändå kunna fortsätta och söka aktiviteter.
    *   Om *Aktivitets-API:et* misslyckas, har vi en Fallback-metod som returnerar en hårdkodad "räddningslista" med pålitliga standardaktiviteter. På så sätt får användaren **alltid** ett svar och systemet kraschar aldrig helt.

## Bygg & Kör
Projektet använder **Java 21**, **Spring Boot 3.2+**, och **Resilience4j**.

```bash
# Bygg projektet
./mvnw clean install

# Kör applikationen
./mvnw spring-boot:run
```
