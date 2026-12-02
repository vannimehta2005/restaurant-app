# Restaurant Orders (Assignment 09)

## Links
- Live app (frontend): https://restaurant-frontend-xsug.onrender.com
- API (backend): https://restaurant-backend-tmca.onrender.com
- Repo: https://github.com/vannimehta2005/restaurant-app

## Demo logins (password for all: Demo@12345)
- Manager: manager@restaurant.com
- Waiter: waiter1@demo.com, waiter2@demo.com
- Chef: chef@demo.com

## Please read first: the server sleeps
Both services are on Render's free plan and sleep after 15 minutes of no use. The first request can take 1 to 2 minutes. Open the live link, wait, then log in. After that it is fast.

## Stack
Backend: Java 21, Spring Boot 4, Spring Security (JWT), JPA/Hibernate, Maven, Docker. Frontend: React with charts (built with Lovable, then connected to my API). Database: MySQL locally, TiDB Cloud Starter when hosted. Hosting: Render (frontend and backend), TiDB Cloud (database), all free tiers, deployed with help from an AI assistant.

## How I built it
I first understood what the app needs and designed the database and tables. With Claude's help I created a workflow for understanding the requirements, then built the frontend in Lovable after explaining the database requirements and what each screen has to display. I designed the backend around the features the frontend shows, with JWT authentication and role-based authorization.

## Where the docs are
docs/architecture.md, docs/schema.md, docs/plan.md, docs/decisions.md, docs/ai-prompts.md

## Git history note
I built this on my own computer first and committed it to GitHub in logical steps (setup, models, services, controllers, Docker, frontend, then fixes), so the commit times are close together and do not show the real working time. The work took about 6 to 7 days, roughly 2 hours at a time. The sessions are in docs/plan.md.

## The ten goals: checklist (tested against the live API on 3 Dec 2026)
1. Accounts and roles: Sign in with email and password (JWT). Roles are manager, waiter and chef. The roles are enforced on the server: a waiter gets 403 on menu changes and on other waiters' orders. Menu items can be deleted only if they were never ordered; there is no separate archive for menu items.
2. Orders: Orders are created for a table and the creator is the primary waiter. Archive and restore are not built yet.
3. Order lines: Each line keeps the item name and price from the time it was added, and the server calculates the total. Lines can be added until the chef starts preparing.
4. Lifecycle rules: Placed > Accepted > Preparing > Ready > Served. Cancel works only in Placed or Accepted; after that the server returns 409 with a message. Voiding needs a reason and marks the line instead of deleting it. Illegal moves get 409 with an explanation. Differences from the brief: voiding stops once the order is Ready (the brief says until Served), the last active line cannot be voided (the order is cancelled instead), only waiters can void, and the cancel reason is optional.
5. Collaborators: A waiter can add other waiters to an order. They can then see and edit it, and "my orders" shows orders the waiter created or collaborates on.
6. Finding orders: Not built yet. The order lists have only an optional status filter on the server. Search, waiter and date filters, sorting and pagination with a total are done in the browser.
7. Bulk menu change and CSV: Not built yet.
8. Dashboard: The manager screens show headline numbers and charts, calculated in the browser from the loaded orders. The backend has report endpoints (daily sales and others) that the screens do not use yet. There is no server-side breakdown by waiter.
9. History: Every status change, line added, changed or voided (with reason), payment and collaborator change is stored with who did it and the old and new value. The API has no edit or delete for history. Notes on the timeline are not built, and the database itself does not block edits.
10. Slow-order alerts: Not built yet.

## Reflection
I spent a lot of my time on the chef role and payments, which the brief did not ask for. In hindsight I should have built goals 6 and 10 first.

## What I would do with more time
Goals 6, 7 and 10 first, then archive, notes on the timeline, optimistic locking for races, tests, and server-side dashboard numbers.

## Time spent
About 13 to 15 hours in total, spread over about 6 to 7 days, roughly 2 hours at a time. The extra time went on bug fixes and deploying.

## AI use
See docs/ai-prompts.md (Lovable and Claude).
