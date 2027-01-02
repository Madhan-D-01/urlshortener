# Snip: URL Shortener with Analytics

A full-stack URL shortener with private click analytics.

**Live app:** https://snipurlshortner.netlify.app
(Free hosting: the first request after an idle period can take a few minutes.)

## Features
- Short links with random 7-character codes, custom aliases and optional expiry
- Private analytics: only a link's owner can view or delete it
- JWT authentication with BCrypt password hashing
- Redis rate limiting on link creation, login and registration
- New destinations checked with Google Safe Browsing
- Reported links can be disabled

## Tech stack
| Layer | Technology |
|---|---|
| Frontend | React, Vite |
| Backend | Java 17, Spring Boot, Spring Security |
| Database | MySQL (TiDB Cloud in production), Flyway |
| Cache and rate limits | Redis |
| Hosting | Netlify, Render, Docker |

## API
| Method | Path | Login |
|---|---|---|
| POST | `/api/v1/auth/register` | No |
| POST | `/api/v1/auth/login` | No |
| POST | `/api/v1/urls/shorten` | Optional |
| GET | `/r/{shortCode}` | No |
| GET | `/api/v1/analytics/{shortCode}` | Owner |
| DELETE | `/api/v1/urls/{shortCode}` | Owner |

## Run locally
Create `urlshortener/.env`:
```
JWT_SECRET=at_least_32_random_characters
MYSQL_ROOT_PASSWORD=choose_one
MYSQL_PASSWORD=choose_another
SAFE_BROWSING_API_KEY=optional
```
Backend:
```bash
cd urlshortener
docker-compose up --build -d
```
Frontend:
```bash
cd snip-frontend
npm install
npm run dev
```
Open http://localhost:5173

## Tests
```bash
cd urlshortener
mvn test
```

## Known limitations
- Simultaneous clicks can be undercounted
- Redirects read from the database, not the Redis cache
- Links created without logging in have no owner
- Safe Browsing runs only when a link is created