# Travel Trip Planner

Simple full-stack app: Spring Boot backend with MySQL and a minimal HTML/CSS/JS frontend. Includes weather, geocoding, and places recommendations via public APIs.

## Tech
- Backend: Spring Boot 3, Java 17, Maven, Spring Web, Spring Data JPA
- DB: MySQL 8+
- Frontend: Vanilla HTML/CSS/JS

## Project Structure
- `travel-trip-planner-backend/` — Spring Boot app
- `frontend/` — static HTML/CSS/JS UI

## Prerequisites
- Java 17+
- Maven 3.9+
- MySQL 8+ (create DB `travel_planner` or change connection URL)

## Configure Environment
Set env vars (recommended) or edit `travel-trip-planner-backend/src/main/resources/application.properties`.

Required DB vars (with defaults):
- `DB_URL` (default: `jdbc:mysql://localhost:3306/travel_planner?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC`)
- `DB_USERNAME` (default: `root`)
- `DB_PASSWORD` (default: `password`)

Optional external API keys:
- `WEATHER_API_KEY` (WeatherAPI). If missing, falls back to Open‑Meteo (no key)
- `GEOCODING_API_KEY` (OpenCage). If missing, falls back to Nominatim (no key)
- `PLACES_API_KEY` (OpenTripMap). Optional; some endpoints work without a key for small quotas

CORS (for local dev):
- `CORS_ORIGINS` default: `http://localhost:5500,http://127.0.0.1:5500`

## Setup MySQL (example)
```sql
CREATE DATABASE travel_planner CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER 'trip_user'@'%' IDENTIFIED BY 'trip_password';
GRANT ALL PRIVILEGES ON travel_planner.* TO 'trip_user'@'%';
FLUSH PRIVILEGES;
```
Then set:
- `DB_USERNAME=trip_user`
- `DB_PASSWORD=trip_password`

## Run Backend (Windows PowerShell)
```powershell
cd "travel-trip-planner-backend"
$env:DB_URL="jdbc:mysql://localhost:3306/travel_planner?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
$env:DB_USERNAME="trip_user"   # or root
$env:DB_PASSWORD="trip_password"
# Optional keys:
# $env:WEATHER_API_KEY="..."
# $env:GEOCODING_API_KEY="..."
# $env:PLACES_API_KEY="..."
# CORS for local static server:
$env:CORS_ORIGINS="http://localhost:5500,http://127.0.0.1:5500"

mvn spring-boot:run
```
Backend will start on `http://localhost:8080`.

API samples:
- `GET /api/trips`
- `POST /api/trips` body:
```json
{"title":"Paris Summer","destination":"Paris","startDate":"2025-07-01","endDate":"2025-07-10","notes":"Light packing"}
```
- `GET /api/geocode?q=paris`
- `GET /api/weather?lat=48.8566&lon=2.3522`
- `GET /api/places?lat=48.8566&lon=2.3522&radius=2000`

## Run Frontend (simple static server)
Use any static server. Example with VS Code Live Server or Python:

- VS Code Live Server: open `frontend/index.html` and click "Go Live" (usually `http://127.0.0.1:5500`)
- Python 3:
```powershell
cd "frontend"
python -m http.server 5500
```

Set the backend base URL used by the frontend in your browser console:
```js
localStorage.setItem('backendBase', 'http://localhost:8080');
```
Reload `index.html`. The UI can:
- Save trips (list and create implemented)
- Lookup location (geocoding)
- Get weather for the selected location
- List nearby places

## Notes
- DB schema is managed by JPA with `spring.jpa.hibernate.ddl-auto=update` for convenience.
- External APIs use public/free options and graceful fallbacks.
- For production, secure API keys, add error handling, rate limiting, and validations.

## Troubleshooting
- If CORS errors occur, verify `CORS_ORIGINS` and your frontend origin.
- If MySQL login fails, check user/password and `DB_URL`.
- If external APIs throttle, add keys or reduce request frequency.
