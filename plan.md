# Plan

## Note about history
I built the backend and the Lovable frontend on my Mac first, then committed them to GitHub in logical steps on 2 Dec 2026 (setup, entities, repositories, DTOs, security, services, controllers, Docker, then frontend). So the commit times are close together and do not show the real working time. The real work took about 6 to 7 days, as listed in the sessions below.

## How I split the work (sessions)
I worked over about 6 to 7 days, roughly 2 hours at a time.
1. Session 1: I read the brief, understood what the app needs and chose the stack (React, Spring Boot, MySQL). I designed the entities and the order lifecycle. I decided to build it like a real restaurant system, including a chef role where orders are accepted dynamically by whichever chef takes them first.
2. Session 2: I generated the manager, waiter and chef screens with Lovable, using mock data.
3. Session 3: Backend: users, login with JWT, role-based security, tables, menu categories and menu items.
4. Session 4: The chef role (accept, prepare, ready, serve) and payments. I worked out the workflow: order lines with snapshot pricing, the order lifecycle with errors for illegal moves, and the cancel and void rules.
5. Session 5: I connected the frontend to the real API (API client, mappers, auth context). I fixed build problems when moving from Java 27 to Java 21, because my version of IntelliJ did not support Java 27.
6. Session 6 and after: sample data, deployment (Render and TiDB Cloud, with help from an AI assistant), the bug fixes that only showed up once hosted (locks, timezone, favicon), and the documentation. Bug fixes and deploying took a lot of extra time.

## Build order and why
I started with the design: what the app needs, the entities and the order lifecycle. Then I generated the frontend screens with mock data, so I knew exactly what each screen has to display. The backend came next, built around those screens, with the rules (lifecycle, roles, history, totals) enforced on the server. Then the connection between the two, and hosting last.
Within the backend I built login and roles first, then orders; the order lifecycle and the history log came before reports, because history and rules matter more than extra screens.

## Estimated vs actual
Actual: about 13 to 15 hours in total, spread over about 6 to 7 days, roughly 2 hours at a time.
The extra time went on bug fixes and deploying (the problems that only appeared on the hosted database and server, like the lock error and the timezone), and on features the brief did not ask for.

## Reflection
I spent a lot of the time on the chef role and payments, which the brief did not ask for. In hindsight I should have built goals 6 (server-side search, filters, pagination) and 10 (slow-order alerts) first.

## What I cut when short on time
Not built: archive/restore orders, server-side search/filter/sort/pagination, bulk menu edit with per-item results, CSV export, slow-order alerts with acknowledge, a notes feature on the timeline, a server-built dashboard (the frontend calculates its own). I also chose to add a chef role and a payments flow, which the brief did not ask for. I added them because they match how a real restaurant kitchen works.
Reports exist in the backend (/api/reports/...) but the frontend does not use them yet.

## What I would do next
1. Order search/filter/pagination on the server. 2. Slow-order alerts. 3. Bulk menu update and CSV. 4. Archive. 5. Tests.
