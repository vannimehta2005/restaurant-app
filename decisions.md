# Decisions

## 1. Spring Boot + JPA + MySQL, REST API with JWT
Chose: Java 21, Spring Boot 4, MySQL, stateless JWT login. Rejected: server sessions (harder with a separate frontend host). Why: I know Spring Boot and have experience building backends with it, so I chose this stack.

## 2. Snapshot the name and price on each order line
Chose: OrderItem copies itemName and unitPrice when added; the server calculates totals, never the browser. Rejected: reading the price from MenuItem every time. Why: a price change must not change old orders and nobody can fake a price from the client.

## 3. Void instead of delete; every change writes an OrderEvent
Chose: voided lines stay (itemStatus VOIDED, reason, time); every action writes a history row in the same transaction. There is no edit/delete API for history. Why: the order record must stay intact.

## 4. Per-order access rules in one place
Chose: OrderAccessService decides who may see/act (manager all, waiter only own or collaborator, chef only incoming or assigned), on top of role checks on each endpoint. Why: enforced on the server, one place to read.

## 5. Add a chef role and a chef-owned status flow
Chose: waiter places, chef accepts/prepares/readies (only the assigned chef), waiter serves. Rejected: waiters changing kitchen status. Why: it matches how a real kitchen works. The accept step needs a row lock so two chefs cannot both take an order.

## 6. Hosting: Render (backend and frontend) and TiDB Cloud (database)
Chose: free tiers only, as the brief requires. Deployed sites: the backend (Docker) and the frontend both run on Render, and the database runs on TiDB Cloud. Locally I used MySQL; I moved to TiDB Cloud for hosting, because I needed a free hosted database (MySQL compatible, so the same driver works). Cost: the free backend sleeps after 15 min, so the first request is slow (written in SUBMISSION.md). This move later caused the problem in decision 7.

## 7. REVERSED: removed the pessimistic locks (@Lock PESSIMISTIC_WRITE)
First: I locked the table row when creating an order and the order row when changing it, to stop two waiters taking one table and two chefs accepting one order. Problem: after moving to TiDB, placing an order returned a 500 error on the live site, because TiDB does not support that lock mode the same way. Commits ee2244f and ce6f8b2 ("Remove pessimistic lock(s), unsupported on TiDB") removed them. Why this fix: it was the quickest way to get order placing working. Other options were optimistic locking with a @Version column or a conditional UPDATE. What I lose: the race protection is weaker now. The table-AVAILABLE check and the "already accepted" check still exist, but two requests at the same millisecond could both pass. I should add @Version or an atomic update. The method names (findWithLock...) still say "lock" and some comments are outdated, I should clean that up.
Lesson: I tested login but not a full order before calling it live; the problem only showed on the real database.

## 8. Lovable for the frontend, then connect to my own API
Chose: generate the UI in Lovable with mock data, then replace mocks with real API calls (BACKEND_INTEGRATION.md). Rejected: writing every screen by hand. Why: faster for building a UI. Cost: the code was not run end to end at first; reports are calculated in the browser, and I had to fix first-run problems.

## 9. Config out of git: application.properties.example
Chose: commit only an example file with placeholder values, real values from environment variables on Render. Why: no passwords in a public repo.

## 10. Fix times with TZ=Asia/Kolkata on Render (no code change)
Problem: the server runs in UTC and returns times without a timezone, so the browser showed "5h 31m ago" for a new order. Chose: set the TZ environment variable on the Render backend. Rejected: changing the code to store UTC with a zone, or shifting the browser time. Why: fastest and no code change. Cost: it is a hosting setting, not in the repo, and old rows saved before the fix still hold UTC times (I chose to leave them). Better long-term: store Instant/UTC and convert in the browser.

## 11. Polling every 8 seconds instead of websockets
Chose: simple refresh. Why: simplest and works on free hosting. Cost: up to 8 seconds delay and extra traffic.

## 12. Backend deploys are manual on Render
Not a design choice, a fact: pushing to GitHub did not redeploy the backend; I had to press Manual Deploy.

## 13. Short, targeted Lovable prompts after the first one
Problem: the first full-frontend prompt left pages that would not load, and every retry used up credits. Chose: three short, focused fix prompts instead of regenerating. Why: save credits.
