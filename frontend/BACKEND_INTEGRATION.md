# Connecting this frontend to the Spring Boot backend

The frontend no longer uses mock data. Everything now comes from the REST API.

## What changed (only these files)

| File | What it does now |
|---|---|
| `src/api/client.ts` | Sends the requests (`fetch`), adds the JWT token, turns server errors into readable messages |
| `src/api/mappers.ts` | Converts the backend's JSON (numeric ids, `fullName`, `orderStatus`, ...) into the shapes the pages already use |
| `src/context/AuthContext.tsx` | Real login: `POST /api/auth/login`, token saved in the browser, `GET /api/auth/me` on reload |
| `src/context/RestaurantContext.tsx` | Loads data per role and every action (accept order, add payment, ...) calls the API |
| `src/routes/index.tsx` | Sign-in page without the demo buttons |
| `src/components/layout/AppLayout.tsx` | Shows a loading screen / "Could not load data" with a retry button |
| pages that call actions | `await` the result (they now return a Promise) |
| `src/mock/` | deleted |

No new npm packages were added.

## Run it

1. Start MySQL and the Spring Boot backend (IntelliJ). It listens on `http://localhost:8080`.
2. In this folder: copy `.env.example` to `.env` (change `VITE_API_URL` only if the backend is somewhere else).
3. `bun install` (or `npm install`), then `bun run dev` (or `npm run dev`).
4. Open the address the terminal prints.

### If the frontend and the backend both want port 8080
Run the frontend on another port: `bun run dev --port 5173` (or `npm run dev -- --port 5173`).
The backend only accepts browser calls from `http://localhost:3000` and `http://localhost:5173`.
If your frontend uses a different address, add it to `app.cors.allowed-origins` in the backend `application.properties`
and restart the backend.

## First run (the database is empty)

The backend creates ONE manager when it starts (the `app.bootstrap.manager-email/password` lines in `application.properties`).

1. Sign in with that manager account.
2. **Tables** -> add tables (use plain numbers like 1, 2, 3).
3. **Menu** -> add a category, then menu items.
4. **Staff** -> add at least one Waiter and one Chef (password: at least 8 characters).
5. Sign out, sign in as the Waiter, create an order. Sign in as the Chef (use a second browser/profile to see both at once).

## How live updates work
There is no push connection. The app re-reads the data every 8 seconds, when you come back to the tab, and right after
every action. So a new order appears on the chef's screen within about 8 seconds.

## Known limits (honest list)
* **Not run end to end.** The code was type-checked only in part (the frontend packages could not be installed where it was written)
  and nothing was started against the real backend or MySQL. Expect to fix small things on the first run.
* **Reports are calculated in the browser** from the loaded orders. The backend `/api/reports/...` endpoints exist but are not used yet.
* **Manager screens load every order, plus its payments and history.** Fine for a restaurant's first weeks; for thousands of old
  orders the backend needs paging (and a date filter) first.
* Collaborator changes made by *another* waiter show up after the next change to that order or a reload.
* Table numbers must be numbers (1, 2, 3...). A backend table named "T1" is shown as table 1.
* Editing a staff member can change name, email, phone and password, but **not the role** (the backend does not allow it).
