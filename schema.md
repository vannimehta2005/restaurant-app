# Schema

The tables are generated from the JPA entities in the Model package (ddl-auto=update creates them).

Types: BIGINT = auto id, VARCHAR = text, DECIMAL(10,2) = money, DATETIME = LocalDateTime. Status values are plain strings kept in AppConstants (no Java enums).

## Tables
User(userId PK, fullName, email UNIQUE, passwordHash (BCrypt), role MANAGER|WAITER|CHEF, phone, isActive, createdAt)
DiningTable(tableId PK, tableNumber UNIQUE, capacity, tableStatus AVAILABLE|OCCUPIED|RESERVED, createdAt)
MenuCategory(categoryId PK, categoryName, description, isActive)
MenuItem(itemId PK, category_id FK->MenuCategory, itemName, description, price DECIMAL(10,2), isAvailable, createdAt, updatedAt)
`Order`(orderId PK, orderNumber UNIQUE like ORD-20261203-00004, table_id FK, created_by FK->User (primary waiter), assigned_chef FK->User null, orderStatus, paymentStatus UNPAID|PARTIALLY_PAID|PAID, totalAmount, notes, placedAt, acceptedAt, preparingAt, readyAt, servedAt, cancelledAt)
OrderItem(orderItemId PK, order_id FK, item_id FK->MenuItem, itemNameSnapshot, quantity, unitPrice, itemTotal, specialInstructions, itemStatus ACTIVE|VOIDED, voidReason, addedAt, voidedAt)
OrderCollaborator(collaboratorId PK, order_id FK, user_id FK, added_by FK, addedAt, UNIQUE(order_id,user_id))
OrderEvent(eventId PK, order_id FK, performed_by FK->User, eventType, oldValue, newValue, eventDescription (max 255), eventTime)
Payment(paymentId PK, order_id FK, recorded_by FK, amount, paymentMethod CASH|UPI|CARD|OTHER, transactionReference, paymentTime, createdAt)
The table is called `Order` (with backticks) because ORDER is a SQL keyword.

## Relationships
One-to-many: User->Order (created_by), User->Order (assigned_chef), DiningTable->Order, MenuCategory->MenuItem, Order->OrderItem, Order->OrderEvent, Order->Payment, MenuItem->OrderItem.
Many-to-many: Order <-> User (waiters) through OrderCollaborator. A waiter can collaborate on any number of orders and an order can have any number of collaborators.

## What the database enforces vs what the code enforces
Database: primary keys, foreign keys, NOT NULL, UNIQUE on email, tableNumber, orderNumber, and (order, user) in OrderCollaborator. DECIMAL for money.
Application only (no DB constraint): allowed status values and transitions (e.g. cancel only in PLACED/ACCEPTED), roles, who may touch which order, "at least one active line", price > 0, void reason required, one waiter per table at a time, payment not above the total.
The database has no CHECK constraints; these rules are enforced in the application code.

## Deliberately denormalised
- OrderItem stores itemNameSnapshot and unitPrice, so a later menu price change does not change old orders.
- Order.totalAmount stores the sum of active lines (recalculated on every change) instead of summing each time.
- Order.paymentStatus is stored next to the Payment rows.
- Order keeps one timestamp column per stage (acceptedAt, preparingAt, readyAt, servedAt, cancelledAt) as well as the OrderEvent history.

## What breaks first at 100x the data
1. Order lists: the manager screens load all orders (plus payments and history) and filter in the browser. This breaks first. Fix: server-side paging, filters and a date range with indexes on placedAt, orderStatus, created_by.
2. Reports are computed by loading rows into memory in Java (ReportService); they should be SQL GROUP BY queries.
3. Some code does one query per order (N+1), for example counting items per order for every order in a list.
4. OrderEvent grows fastest (several rows per order). It needs an index on order_id and possibly archiving.
5. No indexes beyond keys/uniques, since Hibernate generates only those.
6. Free-tier TiDB and Render limits.
