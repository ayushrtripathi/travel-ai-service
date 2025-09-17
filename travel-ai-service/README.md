# Hackathon App Backend (Spring Boot)

Mock backend for itinerary generation (via Gemini) and booking operations.

## Endpoints
- POST `/api/itineraries/search` – generate itinerary from payload
- POST `/api/bookings` – create booking (mock)
- GET `/api/bookings/{id}` – fetch booking status (mock)
- GET `/api/health` – health check

## Configuration
- Environment variable `GEMINI_API_KEY` (optional). If absent, service returns a built-in mock itinerary.
- Port: `8080` (configurable in `src/main/resources/application.yml`).

## Run locally
```bash
mvn -f testApp/pom.xml clean package
java -jar testApp/target/hackathon-app-0.0.1-SNAPSHOT.jar
```

Or run via Maven plugin:
```bash
mvn -f testApp/pom.xml spring-boot:run
```

## CORS
Controllers are annotated with `@CrossOrigin` for quick UI integration.
