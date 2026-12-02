# Architecture

## How I built it (my process)
1. I first understood what the application needs.
2. I designed the database and the tables that are needed (see schema.md).
3. With the help of Claude, I created a workflow for understanding the basic prompt and the requirements.
4. I created the frontend in Lovable. I explained all the database requirements to Lovable and what each screen has to display.
5. I designed the backend around the features the frontend displays, and added JWT authentication and role-based authorization.
6. I then connected the frontend to the backend, deployed it, and fixed the bugs that came up.

## The pieces
1. Frontend: a React app. I first built the screens in Lovable with mock data, then connected them to my own backend (see frontend/BACKEND_INTEGRATION.md). Hosted on Render as a separate service: https://restaurant-frontend-xsug.onrender.com
2. Backend: Spring Boot 4 (Java 21, Maven), REST API under /api, JWT login, Spring Security, JPA/Hibernate. Packaged with a Dockerfile and hosted on Render (free tier): https://restaurant-backend-tmca.onrender.com
3. Database: MySQL-compatible. Locally I used MySQL. In hosting I use TiDB Cloud Starter (free tier), which speaks the MySQL protocol, so the same mysql-connector-j driver works.

## How they talk
Browser (frontend) -> HTTPS JSON calls with "Authorization: Bearer <JWT>" -> Spring Boot API -> JPA -> TiDB.
There is no websocket. The frontend re-reads data every 8 seconds, when the tab regains focus, and after every action. That is how a chef sees a new order within about 8 seconds.
CORS: the backend only accepts browser calls from origins listed in app.cors.allowed-origins.
Config: secrets (DB URL, DB password, JWT secret, first manager login) are environment variables on Render. application.properties is not committed; I commit application.properties.example instead.

## Where each runs
- Frontend: Render static/web service
- Backend: Render web service (Docker). Free plan sleeps after 15 minutes idle, so the first request after a break takes 1 to 2 minutes.
- Database: TiDB Cloud
- Backend env var TZ=Asia/Kolkata so order times are in IST (see decisions.md).

## One request end to end: waiter places an order
1. Waiter picks table 1 and items on the New Order page and presses Place.
2. Frontend (api/client.ts) sends POST /api/orders with {tableId, notes, items:[{menuItemId, quantity, specialInstructions}]} and the JWT.
3. JwtAuthenticationFilter checks the token and loads the user and role. @PreAuthorize("hasRole('WAITER')") on OrderController lets it through.
4. OrderService.createOrder (one transaction): loads the table, checks it is AVAILABLE (else 409), loads the menu items and checks each is available and its category is active, creates the Order as PLACED, builds order lines with name and price copied from the menu at that moment, sums the total on the server, marks the table OCCUPIED, writes an ORDER_CREATED row in OrderEvent.
5. The response is the full order. The price never comes from the browser.
6. The chef's screen picks the order up on its next 8-second refresh, accepts it (PATCH /api/orders/{id}/accept), and so on: PREPARING, READY, then the waiter marks SERVED, then payment is recorded and the table is freed.

## Who may do what
Manager: menu, tables, staff, reports, sees all orders, can cancel any order before preparation. Waiter: creates orders, edits/voids lines and serves only orders they created or were added to. Chef (extra role I added): accepts, prepares, marks ready. Checked in the controller (@PreAuthorize) and again per order in OrderAccessService.

## Scope of this version
Not included in this version:
- Websockets or push updates. The screens refresh by polling every 8 seconds.
- Automated tests beyond the default Spring context test and one frontend routing test.
- Database-level protection of the order history table. It is protected because the API has no edit or delete for it.
Next steps for the order features: server-side search, filters, sorting and pagination for orders (the lists are currently filtered in the browser), order archive and restore, bulk menu changes with CSV export, and slow-order alerts.

## Config
backend/src/main/resources/application.properties.example lists every setting the backend reads: database, JWT, CORS and the first manager account. Copy it to application.properties and fill in your own values. On Render the same values are set as environment variables.
