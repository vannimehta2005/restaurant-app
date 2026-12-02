# AI prompts

I used Lovable for the frontend and Claude for the backend code, the integration and fixes. I also had help from another AI assistant during deployment and bug fixes. I wrote the prompts, read the output, ran it, and fixed what was wrong. The prompts below are copied word for word.

## A. Lovable: building the frontend (mock data first, then connected to my Spring Boot API)

### A1. First prompt: generate the whole frontend
Goal: create the full frontend (waiter, chef and manager screens) in one go.
Prompt (word for word):
# Restaurant Management System — Complete Frontend Development

Act as an experienced frontend developer and UI/UX designer. Build a complete, modern, responsive Restaurant Management System frontend.

The application has three user roles:

1. MANAGER
2. WAITER
3. CHEF

The goal is to create a polished, functional frontend with separate dashboards and role-specific workflows for all three users.

**IMPORTANT: This phase is strictly frontend development. Do not implement backend functionality, API integration, database connections or authentication services. Use realistic mock data and local state to demonstrate the complete application.**

---

# 1. TECHNOLOGY STACK

Use:

- React
- TypeScript
- Vite
- Tailwind CSS
- shadcn/ui
- Lucide icons
- React Router
- Recharts for charts
- React Context or suitable state management.

Create a clean, reusable and maintainable component-based architecture.

Keep the project structured so that a Spring Boot backend can be integrated later without redesigning the frontend.

# 2. DESIGN DIRECTION

Create a premium, modern restaurant management dashboard.

The application should look like a professional restaurant POS and management system, not a generic admin dashboard.

### Visual Theme

Use a sophisticated restaurant-inspired design:

- Warm off-white backgrounds.
- Dark charcoal text.
- Terracotta/orange as the primary accent.
- White cards with subtle shadows.
- Rounded corners.
- Clean typography.
- Minimal and elegant icons.
- Consistent spacing and visual hierarchy.

Avoid:
- Excessive gradients.
- Too many colors.
- Unnecessary animations.
- Cluttered layouts.
- Oversized dashboard cards.

The application should be practical for restaurant staff who need to operate it quickly.

### Shared Layout

Create a consistent layout with:

- Sidebar navigation.
- Top navigation bar.
- Page title and description.
- Main content area.
- User profile section.
- Notification icon where appropriate.

The sidebar should be collapsible on desktop and responsive on smaller screens.

Use consistent buttons, badges, forms, tables, cards and modal designs.

# 3. USER ROLES AND LOGIN EXPERIENCE

Create a login page with:

- Email field.
- Password field.
- Show/hide password.
- Login button.
- Form validation.
- Error messages.

Since there is no backend yet, create a mock login experience.

Provide three demo accounts:

- Manager
- Waiter
- Chef

Allow users to log in using these demo accounts or a simple role-selection mechanism for preview purposes.

After login, redirect users to their respective dashboards:

- Manager → Manager Dashboard
- Waiter → Waiter Dashboard
- Chef → Chef Dashboard

Create protected frontend routes based on the selected role.

Users should only see the navigation items and pages relevant to their role.

Do not create a public registration page.

# 4. MANAGER DASHBOARD

The manager should be able to manage the restaurant.

### Manager Sidebar

1. Dashboard
2. Staff Management
3. Tables
4. Menu Management
5. Orders
6. Payments
7. Reports
8. Order History
9. Logout

## A. Dashboard Home

Display summary cards:

- Total Orders Today
- Active Orders
- Completed Orders
- Total Revenue Today
- Pending Payments
- Total Staff

Include:

- Sales overview chart.
- Orders over time chart.
- Popular food items.
- Recent orders table.
- Current active orders.
- Order status distribution.

Use realistic mock data.

## B. Staff Management

Create a staff management page.

Display a table containing:

- Staff Name
- Email
- Phone
- Role
- Account Status
- Date Created
- Actions

Features:

- Add Staff.
- Search staff.
- Filter by role.
- Filter by active/inactive status.
- Edit staff details.
- Activate/deactivate accounts.

Add Staff form:

- Full Name
- Email
- Phone
- Password
- Role (WAITER or CHEF)

Do not allow creating another MANAGER through this form.

Use mock data and local state to demonstrate adding, editing and updating staff.

## C. Table Management

Create a visual table management page.

Display dining tables as cards in a grid.

Each table should show:

- Table Number
- Seating Capacity
- Current Status
- Current Order, if occupied

Table statuses:

- AVAILABLE — Green
- OCCUPIED — Orange
- RESERVED — Blue

Features:

- Add Table.
- Edit Table.
- Change Table Status.
- Delete Table where allowed.
- Filter by table status.

Use mock data and local state.

## D. Menu Management

Create a menu management section with two tabs.

### Categories

Display:

- Category Name
- Description
- Active Status
- Actions

Features:

- Add category.
- Edit category.
- Activate/deactivate category.
- Delete category where allowed.

### Menu Items

Display menu items in a clean card or table layout.

Each item should show:

- Item Name
- Category
- Description
- Price
- Availability
- Actions

Features:

- Add menu item.
- Edit item.
- Change price.
- Change availability.
- Filter by category.
- Search menu items.

Add Menu Item form:

- Item Name
- Description
- Category
- Price
- Availability

Use realistic sample categories and menu items.

## E. Order Management

Create an order management page with tabs:

- All Orders
- Placed
- Accepted
- Preparing
- Ready
- Served
- Cancelled

Display:

- Order Number
- Table Number
- Waiter
- Assigned Chef
- Order Amount
- Order Status
- Payment Status
- Order Time
- View Details

Provide search and filters.

Clicking an order should open a detailed order view showing:

- Table information.
- Waiter details.
- Assigned chef.
- All ordered items.
- Item quantities.
- Special instructions for every item.
- Item status.
- Order total.
- Payment status.
- Order timeline.
- Order history.

## F. Payments

Create a payments page.

Display:

- Order Number
- Table Number
- Total Amount
- Amount Paid
- Outstanding Amount
- Payment Status
- Payment Method
- Payment Date

Use mock payment records.

Allow the manager to view payment details.

## G. Reports

Create a reports dashboard with:

- Total Revenue.
- Total Orders.
- Average Order Value.
- Payment Summary.
- Daily Sales Chart.
- Monthly Sales Chart.
- Top-Selling Items.
- Order Status Distribution.

Include date filters:

- Today
- This Week
- This Month
- Custom Date Range

Use Recharts and realistic sample data.

# 5. WAITER DASHBOARD

The Waiter interface should be optimized for speed and ease of use.

The waiter needs to take orders, manage their tables and monitor kitchen progress.

### Waiter Sidebar

1. Dashboard
2. Tables
3. Create Order
4. My Orders
5. Payments
6. Logout

## A. Waiter Dashboard Home

Display:

- My Active Orders
- Orders Waiting for Kitchen
- Orders Preparing
- Orders Ready to Serve
- Orders Served Today

Include:

- Recent orders.
- Order status summary.
- Tables currently occupied.
- Quick Create Order button.

## B. Tables Page

Display all dining tables in a visual grid.

Each table card should show:

- Table Number
- Capacity
- Availability
- Current Order, if occupied

Waiters should be able to view tables and select available tables to create orders.

Do not show table-management controls to waiters.

## C. Create New Order — MOST IMPORTANT SCREEN

Create an intuitive POS-style order-taking interface.

The workflow should be:

### Step 1: Select Table

Show available tables.

The waiter selects a table before creating an order.

### Step 2: Select Menu Items

Display menu items grouped by category.

Example categories:

- Starters
- Main Course
- Breads
- Beverages
- Desserts

Each food item should display:

- Name
- Description
- Price
- Add button

Include category filters and search.

### Step 3: Customize Each Item

When the waiter adds an item, show it in the order summary/cart.

For every individual item, allow:

- Increase quantity.
- Decrease quantity.
- Remove item before placing order.
- Add special instructions.

**Special instructions are extremely important. Every individual food item must have its own separate comment field.**

Example:

<text>Paneer Tikka × 2</text>

Special instructions: Less spicy, no onions.

<text>Dal Makhani × 1</text>

Special instructions: Less butter.

The instructions must be associated with the respective food item, not shared across the entire order.

### Step 4: Order Summary

Display:

- Selected table.
- All selected items.
- Item quantities.
- Individual prices.
- Special instructions.
- Item subtotals.
- Grand total.

Allow the waiter to add optional general order notes.

Calculate the displayed total using item prices and quantities.

### Step 5: Place Order

Show a confirmation before submitting.

On confirmation:

- Create the order in mock application state.
- Generate a mock order number.
- Display a success message.
- Redirect to the order details/progress screen.

The newly created order must also appear in the Chef's incoming orders queue.

## D. My Orders

Create a page displaying orders created by the waiter or orders they are collaborating on.

Show:

- Order Number
- Table Number
- Items Count
- Total Amount
- Order Status
- Payment Status
- Assigned Chef
- Time Placed

Use clear status badges.

Allow the waiter to open an order and see its full details.

## E. Order Details and Kitchen Progress

Create a detailed order screen.

Show a visual order progress tracker:

PLACED → ACCEPTED → PREPARING → READY → SERVED

Display:

- Current status.
- Assigned chef.
- Order items.
- Special instructions.
- Item quantities.
- Total amount.
- Order timeline.

When the order status becomes READY, display a prominent "Mark as Served" button.

Only show this button when the order is READY.

The waiter must not be able to change chef preparation statuses.

Allow cancellation only before preparation begins.

## F. Add Items to Existing Order

Provide an Add More Items option where appropriate.

Allow the waiter to:

- Browse menu items.
- Select additional items.
- Set quantities.
- Add separate special instructions.
- Review additional items.
- Add them to the order.

## G. Item Void Functionality

Allow the waiter to void an item where the workflow permits it.

Require a reason before voiding.

Display voided items with a clear VOIDED badge.

Do not permanently delete items from order history.

## H. Order Collaboration

Allow authorized waiters to collaborate on an order.

Features:

- View current collaborators.
- Add another waiter.
- Remove a collaborator where allowed.

Only display waiter accounts as potential collaborators.

## I. Payments

Create a payment collection screen.

Payments should only be available after an order has been marked SERVED.

Display:

- Order Number
- Table Number
- Total Amount
- Amount Already Paid
- Outstanding Amount
- Payment Status

Allow the waiter to record:

- Full Payment
- Partial Payment

Payment form:

- Amount.
- Payment Method: CASH, UPI, CARD, OTHER.
- Transaction Reference (optional).

After recording a payment in mock state:

- Refresh payment information.
- Update the outstanding amount.
- Update payment status.

Payment statuses:

- UNPAID
- PARTIALLY_PAID
- PAID

Never allow the waiter to enter an amount greater than the outstanding amount.

# 6. CHEF DASHBOARD

The Chef interface should be different from the Manager and Waiter interfaces.

It should be optimized for kitchen operations, with large readable order cards and minimal navigation.

### Chef Sidebar

1. Kitchen Dashboard
2. Incoming Orders
3. My Active Orders
4. Completed Orders
5. Logout

Do not show payments, revenue, staff management or menu management.

## A. Chef Dashboard Home

Display:

- New Incoming Orders
- Orders Assigned to Me
- Orders Preparing
- Orders Ready

Include:

- Incoming order queue.
- My active orders.
- Recently completed orders.

## B. Incoming Orders Queue — CRITICAL SCREEN

All chefs should see the same unassigned incoming orders.

Display each order as a clear card.

Each card should show:

- Order Number
- Table Number
- Waiter Name
- Time Placed
- Number of Items
- List of food items
- Quantity of each item
- Special instructions for every item

Special instructions should be visually prominent.

Example:

Paneer Tikka × 2

Less spicy, no onions.

Dal Makhani × 1

Less butter.

Each incoming order should have an "Accept Order" button.

When a chef clicks Accept:

- Assign the order to the logged-in chef in mock application state.
- Remove it from the unassigned queue.
- Move it to My Active Orders.
- Update the same order across all three dashboards.

If another chef has already accepted an order in the mock state, prevent the second chef from accepting it.

## C. My Active Orders

Display only orders assigned to the logged-in chef.

Show:

- Order Number
- Table Number
- Waiter Name
- Order Items
- Quantities
- Special Instructions
- Current Status
- Time Placed

Each order should have the appropriate action based on its current status.

Workflow:

1. ACCEPTED → Show "Start Preparing".
2. PREPARING → Show "Mark as Ready".
3. READY → Display "Waiting for Waiter to Serve".

When the chef starts preparation, update the order status to PREPARING.

When the chef marks the order ready, update the status to READY.

The changes must immediately reflect in the Waiter and Manager dashboards using shared mock state.

## D. Completed Orders

Display orders that the chef has completed preparing.

Show:

- Order Number
- Table Number
- Items
- Time Completed
- Status

Do not display payment-related information.

# 7. ORDER WORKFLOW — CONSISTENT ACROSS ALL DASHBOARDS

Implement the same order workflow throughout the application.

PLACED → ACCEPTED → PREPARING → READY → SERVED

CANCELLED is a terminal status.

The workflow should operate as follows:

1. Waiter creates an order.
2. Order status becomes PLACED.
3. All chefs can see the order in Incoming Orders.
4. One chef accepts the order.
5. Order status becomes ACCEPTED.
6. The assigned chef starts preparation.
7. Order status becomes PREPARING.
8. Chef completes preparation.
9. Order status becomes READY.
10. Waiter sees the READY status.
11. Waiter serves the order.
12. Order status becomes SERVED.
13. Waiter can now record payment.
14. Payment status updates independently.

Use buttons displayed only when the current role and order status permit that action.

Do not let users manually select arbitrary order statuses from dropdowns.

### Status Badge Colors

- PLACED — Blue
- ACCEPTED — Purple
- PREPARING — Orange
- READY — Green
- SERVED — Dark/Neutral
- CANCELLED — Red

Payment statuses must be displayed separately from order statuses.

# 8. ORDER HISTORY AND ACTIVITY TIMELINE

For every order, create an Order History section.

Display events in chronological order:

- Order created.
- Chef accepted order.
- Preparation started.
- Order marked ready.
- Order served.
- Item added.
- Item voided.
- Payment recorded.
- Collaborator added or removed.
- Order cancelled.

Each event should display:

- Event description.
- User who performed the action.
- Date and time.

Use mock activity records and update them when actions are performed.

# 9. SHARED MOCK DATA AND STATE MANAGEMENT

This is essential.

Do not create independent hardcoded order lists for the Manager, Waiter and Chef dashboards.

Create a centralized mock data/state layer so that all dashboards use the same underlying application state.

For example:

- When a waiter creates an order, it appears in the Manager's order list and Chef's incoming queue.
- When a chef accepts an order, it disappears from the unassigned queue and appears in that chef's active orders.
- When a chef marks an order READY, the waiter sees it as READY.
- When the waiter marks it SERVED, the Manager sees the updated status.
- When the waiter records a payment, the Manager's payment dashboard reflects it.

Use realistic initial mock data for:

- Staff.
- Tables.
- Menu categories.
- Menu items.
- Orders.
- Order items.
- Payments.
- Order history.
- Collaborators.

Use shared React Context or another suitable state management solution.

Keep mock data separate from UI components.

Persist preview data using localStorage if useful, so changes survive a page refresh.

Make the mock data easy to replace with real backend data in the future.

# 10. PROJECT STRUCTURE

Organize the frontend cleanly.

Suggested structure:

src/
├── components/
│   ├── common/
│   ├── layout/
│   ├── dashboard/
│   ├── orders/
│   ├── menu/
│   ├── tables/
│   └── payments/
│
├── pages/
│   ├── auth/
│   ├── manager/
│   ├── waiter/
│   └── chef/
│
├── context/
│   ├── AuthContext.tsx
│   └── RestaurantContext.tsx
│
├── mock/
│   ├── users.ts
│   ├── tables.ts
│   ├── menu.ts
│   ├── orders.ts
│   └── payments.ts
│
├── types/
├── hooks/
├── utils/
├── routes/
└── App.tsx

You may adjust this structure if necessary, but maintain clear separation of concerns.

Create reusable components such as:

- Sidebar
- Header
- DashboardCard
- StatusBadge
- DataTable
- SearchBar
- FilterDropdown
- Modal
- ConfirmationDialog
- FormField
- OrderCard
- OrderDetails
- OrderTimeline
- MenuItemCard
- TableCard
- PaymentForm

# 11. GENERAL UI/UX REQUIREMENTS

Across all pages:

- Use confirmation dialogs for destructive actions.
- Use toast notifications for successful and failed actions.
- Use skeleton loaders where appropriate.
- Display helpful empty states.
- Add search and filters wherever appropriate.
- Validate forms before submission.
- Disable buttons during simulated processing if needed.
- Prevent duplicate submissions.
- Display currency in Indian Rupees (₹).
- Format dates and times consistently.
- Ensure special instructions are never hidden or difficult to read.
- Ensure all navigation links and buttons work.
- Use responsive layouts across desktop, tablet and mobile.

# 12. FINAL DEVELOPMENT INSTRUCTIONS

Follow this order:

1. Create the overall design system and application layout.
2. Build the login and role-selection experience.
3. Build role-based navigation.
4. Build the Manager Dashboard and all its pages.
5. Build the Waiter Dashboard and complete order-taking workflow.
6. Build the Chef Dashboard and kitchen workflow.
7. Implement shared mock state across all dashboards.
8. Implement forms, modals, filters, search and notifications.
9. Test all major user workflows.
10. Verify responsiveness across screen sizes.

**STRICT REQUIREMENTS:**

- Do not build only a landing page or a static dashboard.
- Do not put the entire application into one component.
- Do not create three separate copies of the same shared data.
- Do not invent additional roles or business features.
- Do not add backend APIs, Axios, database connections or backend authentication.
- Do not leave important buttons non-functional.
- Do not use fake success messages without actually updating the mock application state.
- Do not compromise the order workflow described above.

**FINAL GOAL:** Deliver a complete, polished, interactive Restaurant Management System frontend with three separate role-based dashboards, a working POS-style order creation experience, a kitchen order queue, order progress tracking, payment screens and shared mock data. The application must be ready for backend integration in a later development phase.

What came out: a full frontend with mock data, but pages failed to load. Almost every iteration before my last three prompts ended with pages that would not load, and it used up all my Lovable credits at once.

### A2. Update prompt: payment tracking and dynamic chef assignment
Goal: add payments (kept separate from order status) and change the chef flow so a chef is NOT assigned when a waiter creates the order; orders go to a shared kitchen queue and the first chef who accepts gets it.
Prompt (word for word):

IMPORTANT APPLICATION UPDATES — PAYMENT TRACKING AND DYNAMIC CHEF ASSIGNMENT
Update the existing Restaurant Order Management System with the following additional functionality. Preserve the existing design, pages, components, navigation, and three user roles: Manager, Waiter, and Chef.
1. PAYMENT MANAGEMENT
Introduce a separate payment tracking system for every order.
IMPORTANT: Order status and payment status are two independent fields.
An order can be Served but still Unpaid. Do not automatically mark an order as Paid when it is served.
Payment Statuses
Support three payment statuses:
* Unpaid
* Partially Paid
* Paid
Payment Information
Every order should support:
* Total Order Amount.
* Amount Paid.
* Remaining Balance.
* Payment Status.
* Payment Method.
* Payment Date and Time.
* User who recorded the payment.
Payment methods:
* Cash
* UPI
* Card
* Other
Payment Actions
Allow authorized managers and waiters to:
* Record a payment.
* Record partial payments.
* Record additional payments.
* View payment history.
* View the remaining balance.
When recording a payment, show a modal containing:
* Order ID.
* Total Amount.
* Previously Paid Amount.
* Remaining Balance.
* New Payment Amount.
* Payment Method.
* Confirm Payment button.
Automatically calculate the remaining balance and payment status.
Validation:
* Payment amount must be greater than zero.
* Payment amount cannot exceed the remaining balance.
* Paid orders should not accept additional payments unless a valid refund workflow is implemented.
* Preserve all payment transactions in a read-only payment history.
Role Permissions
Manager:
* View payment information for every order.
* Record payments.
* View payment history.
Waiter:
* View payment information for accessible orders.
* Record payments for orders they are authorized to manage.
Chef:
* Must not see payment information or payment actions.
UI Updates
Add Payment Status and Amount Paid columns to the Manager Orders table.
Add payment status to the Waiter's Orders table.
Display payment information in the Order Details page.
Add payment summary cards to the Manager Dashboard:
* Total Revenue Collected Today.
* Total Outstanding Payments.
* Number of Unpaid Orders.
* Number of Partially Paid Orders.
Add payment breakdowns to the Reports page.
Use realistic mock payment transactions.
Do not confuse total order value with actual collected revenue.
2. DYNAMIC CHEF ASSIGNMENT — IMPORTANT
Change the existing chef assignment workflow.
A chef must NOT be assigned when a waiter creates an order.
Instead, all newly placed orders should initially enter a shared kitchen queue.
The order should have:
* Status: Placed
* Assigned Chef: null
* Assignment Status: Waiting for Chef
Display "Waiting for Chef" in the Manager and Waiter dashboards until a chef accepts the order.
3. SHARED KITCHEN ORDER QUEUE
Whenever a waiter places a new order, it must immediately appear in the kitchen dashboard as a new incoming order.
All available chefs should be able to see the same unassigned orders.
Each incoming order card should display:
* Order ID.
* Table Number.
* Time Received.
* Time Elapsed.
* Primary Waiter.
* Ordered Items.
* Quantities.
* Individual special instructions.
Include a prominent Accept Order button.
Do not automatically assign an order to any chef.
4. FIRST-COME, FIRST-ACCEPTED ASSIGNMENT
Implement a first-come, first-accepted assignment workflow.
When a chef clicks Accept Order:
1. Assign the order to the chef who accepted it.
2. Change the assignment status to Assigned.
3. Change the order status from Placed to Accepted.
4. Record the chef's ID and name.
5. Record the assignment timestamp.
6. Remove the order from the available queues of all other chefs.
7. Move the order to the assigned chef's active preparation queue.
If two chefs attempt to accept the same order, only one should successfully claim it.
For the frontend prototype, simulate this with shared application state and immediately update all chef dashboards.
The actual backend must enforce exclusive assignment using a transactional or atomic operation to prevent duplicate assignments.
5. CHEF DASHBOARD UPDATES
The Chef Dashboard must have three main sections:
Available Orders
Show all unassigned orders with Placed status.
These orders must be visible to every chef.
Each card should display all food items and their individual special instructions.
Include an Accept Order button.
My Active Orders
Show only orders accepted by the currently logged-in chef.
Include orders with:
* Accepted
* Preparing
Provide:
* Start Preparing
* Mark as Ready
Ready Orders
Show orders that this chef has completed and marked Ready.
Display:
* Order ID.
* Table Number.
* Items.
* Time marked Ready.
The order should remain visible as Ready until the waiter marks it Served.
Do not allow chefs to serve orders.
6. ORDER DETAILS AND HISTORY UPDATES
Display the assigned chef's name after the order is accepted.
Before acceptance, show:
"Waiting for Chef"
After acceptance, show:
"Accepted by: Chef Name"
Record the following events in Order History:
* Order placed and added to kitchen queue.
* Order accepted by Chef Name.
* Order preparation started.
* Order marked Ready.
* Order marked Served.
* Every payment recorded.
Each event should include the responsible user and timestamp.
7. MANAGER AND WAITER DASHBOARD UPDATES
Manager:
* View all unassigned orders.
* View assigned chef for every accepted order.
* View orders waiting for chef acceptance.
* Monitor kitchen workload by chef.
Waiter:
* View the chef assignment status.
* See "Waiting for Chef" before acceptance.
* See the chef's name after acceptance.
* Track order preparation progress.
* See when the order is Ready.
* Record payment for authorized orders.
8. SHARED DATA AND CONSISTENCY
All three roles must interact with the same shared order data.
Example:
1. Waiter creates Order #101.
2. Order #101 appears in every chef's Available Orders section.
3. Chef A accepts Order #101.
4. Order #101 disappears from Chef B and Chef C's available queues.
5. Order #101 appears in Chef A's My Active Orders.
6. Manager sees Chef A as the assigned chef.
7. Waiter sees Chef A as the assigned chef.
8. Chef A marks the order Ready.
9. Waiter sees the Ready status.
10. Waiter serves the order.
11. Waiter records payment separately.
12. Order history records all actions.
Ensure all dashboards update from the same shared mock application state.
Do not use separate hardcoded order lists for each role.
Preserve all existing features, role permissions, responsive design, and future Spring Boot integration architecture.





### A3. Clarification prompt: dine-in payment workflow
Goal (in my words): payment is taken after the customer has eaten, like a normal Indian restaurant, so payment can be recorded only when the order is SERVED.
Prompt (word for word):
IMPORTANT: STANDARD DINE-IN PAYMENT WORKFLOW
Follow the standard dine-in restaurant payment process.
Customers pay only after their food has been served and they have finished eating.
Payment must not be collected or recorded while an order is Placed, Accepted, Preparing, or Ready.
Payment recording becomes available only when the order reaches Served status.
Payment statuses:
* Unpaid
* Partially Paid
* Paid

Allow authorized managers and waiters to record full or partial payments after serving.
Automatically calculate:
* Total Order Amount
* Amount Paid
* Remaining Balance
* 
When the full amount is received, automatically update the payment status to Paid.
Maintain a payment history containing the amount, payment method, timestamp, and user who recorded each transaction.
Chefs must not have access to payment information.
Keep payment status independent of order status. A Served order can remain Unpaid or Partially Paid until the customer completes payment.



### A4. Last three prompts, number 1 (these made the missing pages load and work)
Short name: page-building prompt 1: waiter create order, order details, waiter orders, chef pages
Goal: build only the missing pages, spending as few credits as possible. This is the first of the three short prompts, written after the full-frontend prompt kept failing to load pages.
Prompt (word for word):
Continue this existing project. Work is blocked only by missing pages.
CREDIT RULES (very important): Do NOT rewrite, refactor, rename or re-read files that already work. Do NOT change the design, router (TanStack Router, file-based, keep it), RestaurantContext, AuthContext, types, mock data or components/common and components/layout unless a page needs a missing prop. Do NOT add tests, docs, new libraries or extra features. Do NOT open a browser to test; only make sure TypeScript builds. Write all the files for this task in one go, then reply with at most 5 lines.

Already built: login page, AuthContext, RestaurantContext (all actions: createOrder, acceptOrder, startPreparing, markReady, markServed, cancelOrder, addItems, voidItem, addCollaborator, removeCollaborator, recordPayment, staff/table/menu actions), mock data, AppLayout + sidebar (nav in components/layout/nav.ts), and common components (Modal, ConfirmDialog, DataTable, StatusBadge, SearchBar, FilterDropdown, FormField, PageHeader, EmptyState, DashboardCard, Panel). Reuse them. Call existing context actions; never duplicate data.
Routes needed exactly match the urls in nav.ts, as file routes under src/routes (e.g. waiter.new-order.tsx, waiter.orders.$orderId.tsx), and each page renders inside the existing /waiter, /manager, /chef layout routes. Put page UI in src/pages/<role>/ and keep route files tiny.

BUILD NOW (only these):
1. Waiter > Create Order (/waiter/new-order): step 1 pick an AVAILABLE table, step 2 menu grouped by category with category filter + search + Add button, step 3 cart where EACH line has its own quantity +/-, remove, and its own special-instructions textarea; step 4 summary with table, lines, prices, subtotals, grand total (₹), optional order notes; confirm dialog; then createOrder and redirect to the order details page with a toast.
2. Order details page shared by roles (/waiter/orders/$orderId, /manager/orders/$orderId): table, waiter, chef, items with quantities and clearly visible special instructions, VOIDED badge, totals, progress tracker PLACED→ACCEPTED→PREPARING→READY→SERVED, order timeline from history. Waiter-only buttons shown only when allowed: Mark as Served (only when READY), Cancel (only before PREPARING, with reason), Add More Items (modal with the same menu picker), Void item (reason required), Collaborators (waiters only, add/remove), Record Payment (only when SERVED; amount cannot exceed outstanding; method CASH/UPI/CARD/OTHER; optional reference). Waiter must never change chef statuses. Manager sees details read-only.
3. Waiter > My Orders (/waiter/orders): table of own and collaborating orders with search + status filter + View.
4. All four Chef pages (/chef, /chef/incoming, /chef/active, /chef/completed): large order cards, special instructions prominent, Accept Order (disable/hide if another chef already took it), Start Preparing, Mark as Ready, then "Waiting for Waiter to Serve". No payment or revenue info anywhere for chefs.


### A5. Last three prompts, number 2
Short name: page-building prompt 2: waiter dashboard/tables/payments, manager dashboard/staff/tables
Prompt (word for word):
Same CREDIT RULES as before. Build only these, in one go, reply in 5 lines max:
- Waiter Dashboard (/waiter): cards (my active orders, waiting for kitchen, preparing, ready to serve, served today), recent orders, occupied tables, Quick Create Order button.
- Waiter Tables (/waiter/tables): table grid, no management controls, clicking an AVAILABLE table starts Create Order with that table preselected.
- Waiter Payments (/waiter/payments): list of SERVED orders with total, paid, outstanding, payment status; button opens the same payment form used in order details.
- Manager Dashboard (/manager): summary cards (orders today, active, completed, revenue today, pending payments, staff), sales chart, orders over time, popular items, order status distribution, recent orders table (Recharts, data derived from the shared store).
- Manager Staff (/manager/staff): table, search, role filter, status filter, Add/Edit modal (role WAITER or CHEF only, never MANAGER), activate/deactivate with confirm.
- Manager Tables (/manager/tables): card grid with status colours, add/edit/change status/delete (blocked if occupied) with confirm.



### A6. Last three prompts, number 3
Short name: page-building prompt 3: manager menu, orders, payments, reports, history
Prompt (word for word):
Same CREDIT RULES. Build only these, reply in 5 lines max:
- Manager Menu (/manager/menu): two tabs. Categories (add/edit/activate/delete) and Menu Items (add/edit/price/availability, category filter, search).
- Manager Orders (/manager/orders): tabs All/Placed/Accepted/Preparing/Ready/Served/Cancelled, search, columns order no, table, waiter, chef, amount, order status, payment status, time, View (opens /manager/orders/$orderId).
- Manager Payments (/manager/payments): table with total, paid, outstanding, status, method, date, with a detail modal.
- Manager Reports (/manager/reports): revenue, orders, average order value, payment summary, daily and monthly sales charts, top items, status distribution, date filter Today / This Week / This Month / Custom.
- Manager Order History (/manager/history): global timeline of events (event, user, date and time) with search.
Finally fix any TypeScript or build errors. Do not do anything else.





For A4 to A6 I kept the instructions short and strict ("do not rewrite working files", "reply in 5 lines max", "do not open a browser to test") because earlier iterations burned all my credits while pages still failed to load. These last three prompts helped the pages load and work.

### Where AI output was wrong, and what I changed
1) Claude (B3), locking: my prompt asked for an atomic or locked way to stop two chefs accepting the same order. Claude suggested pessimistic locks (@Lock PESSIMISTIC_WRITE) in the repositories. They worked on my local MySQL, but failed on TiDB once hosted: placing an order returned a 500 error. I removed the locks (commits ee2244f and ce6f8b2) and kept the status checks in the service. See decisions.md, decision 7.
2) Lovable (A1): pages did not load and retries used up my credits. I changed my approach: instead of asking for a full rebuild again, I sent the last three short prompts (A4 to A6) that list exactly which pages to build, which files must not be touched, and a limit on the reply.
3) Java version (B3): my prompt asked for Java 27. My version of IntelliJ did not support it, so I moved the project to Java 21 and fixed the build problems that caused.

## B. Claude: backend

### B1. Database entities
Goal: create only the 9 JPA entity classes (no repositories, services or controllers), so the database design is fixed first.
Prompt (word for word):
1. Creating database entities in spring boot 
I am developing a Restaurant Order Management System using Java Spring Boot, Spring Data JPA, Hibernate, and MySQL.
I only want you to create the Java entity classes corresponding to the physical database tables. Do not generate repositories, interfaces, controllers, services, DTOs, or any other application layers.
1. Database Tables Required
Create exactly these 9 entity classes:
1. User
    * userId (Long, Primary Key, Auto Increment)
    * fullName (String)
    * email (String, Unique)
    * passwordHash (String)
    * role (String: MANAGER, WAITER, CHEF)
    * phone (String)
    * isActive (Boolean)
    * createdAt (LocalDateTime)
2. DiningTable
    * tableId (Long, Primary Key, Auto Increment)
    * tableNumber (String, Unique)
    * capacity (Integer)
    * tableStatus (String: AVAILABLE, OCCUPIED, RESERVED)
    * createdAt (LocalDateTime)
3. MenuCategory
    * categoryId (Long, Primary Key, Auto Increment)
    * categoryName (String)
    * description (String)
    * isActive (Boolean)
4. MenuItem
    * itemId (Long, Primary Key, Auto Increment)
    * category (Foreign Key referencing MenuCategory)
    * itemName (String)
    * description (String)
    * price (BigDecimal)
    * isAvailable (Boolean)
    * createdAt (LocalDateTime)
    * updatedAt (LocalDateTime)
5. Order
    * orderId (Long, Primary Key, Auto Increment)
    * orderNumber (String, Unique)
    * diningTable (Foreign Key referencing DiningTable)
    * createdBy (Foreign Key referencing User)
    * assignedChef (Foreign Key referencing User, initially NULL)
    * orderStatus (String: PLACED, ACCEPTED, PREPARING, READY, SERVED, CANCELLED)
    * paymentStatus (String: UNPAID, PARTIALLY_PAID, PAID)
    * totalAmount (BigDecimal)
    * notes (String)
    * placedAt (LocalDateTime)
    * acceptedAt (LocalDateTime)
    * servedAt (LocalDateTime)
    * cancelledAt (LocalDateTime)
6. OrderItem
    * orderItemId (Long, Primary Key, Auto Increment)
    * order (Foreign Key referencing Order)
    * menuItem (Foreign Key referencing MenuItem)
    * itemNameSnapshot (String)
    * quantity (Integer)
    * unitPrice (BigDecimal)
    * itemTotal (BigDecimal)
    * specialInstructions (String)
    * itemStatus (String: ACTIVE, VOIDED)
    * voidReason (String)
    * addedAt (LocalDateTime)
    * voidedAt (LocalDateTime)
7. Payment
    * paymentId (Long, Primary Key, Auto Increment)
    * order (Foreign Key referencing Order)
    * recordedBy (Foreign Key referencing User)
    * amount (BigDecimal)
    * paymentMethod (String: CASH, UPI, CARD, OTHER)
    * transactionReference (String)
    * paymentTime (LocalDateTime)
    * createdAt (LocalDateTime)
8. OrderEvent
    * eventId (Long, Primary Key, Auto Increment)
    * order (Foreign Key referencing Order)
    * performedBy (Foreign Key referencing User)
    * eventType (String)
    * oldValue (String)
    * newValue (String)
    * eventDescription (String)
    * eventTime (LocalDateTime)
9. OrderCollaborator
    * collaboratorId (Long, Primary Key, Auto Increment)
    * order (Foreign Key referencing Order)
    * user (Foreign Key referencing User)
    * addedBy (Foreign Key referencing User)
    * addedAt (LocalDateTime)
2. Entity Relationships
Use appropriate JPA annotations to establish the foreign key relationships:
* MenuCategory → MenuItem: One-to-Many
* DiningTable → Order: One-to-Many
* User → Order: One-to-Many for order creator
* User → Order: One-to-Many for assigned chef
* Order → OrderItem: One-to-Many
* MenuItem → OrderItem: One-to-Many
* Order → Payment: One-to-Many
* Order → OrderEvent: One-to-Many
* Order → OrderCollaborator: One-to-Many
* User → OrderCollaborator: One-to-Many
Use @Entity, @Table, @Id, @GeneratedValue, @Column, @ManyToOne, @OneToMany, and @JoinColumn wherever appropriate.
3. Important Instructions
* Do not use Java enums. Use String fields for all roles, statuses, and payment methods.
* Use Long for primary keys.
* Use BigDecimal for monetary values.
* Use LocalDateTime for timestamps.
* Use GenerationType.IDENTITY for auto-increment IDs.
* Add appropriate unique and nullable constraints.
* Use a unique constraint on the combination of order and user in OrderCollaborator.
* Use suitable relationship mappings and avoid infinite JSON recursion.
* Keep the Java code beginner-friendly.
* Use normal Java getters, setters, and constructors. Avoid unnecessary Lombok dependencies.
* Do not implement any business logic.
4. Expected Output
Generate exactly these 9 Java files:
* User.java
* DiningTable.java
* MenuCategory.java
* MenuItem.java
* Order.java
* OrderItem.java
* Payment.java
* OrderEvent.java
* OrderCollaborator.java
Place them inside the appropriate entity package.
Also briefly explain the JPA relationship annotations used and how these classes map to MySQL tables.
Do not generate any other files or classes.

What happened: these became the Model package (User, DiningTable, MenuCategory, MenuItem, Order, OrderItem, Payment, OrderEvent, OrderCollaborator).

### B2. Repository interfaces
Goal: create the repository package.
Prompt (word for word):
2. Creating interface repo package 
now create the interface for all these classes in this format 
and you may add the methods like find by name etc where ever neede to declare in repo package
package com.restaurant.restaurantmanagement.Repo;

import com.restaurant.restaurantmanagement.Model.User;
import org.springframework.data.jpa.repository.JpaRepository;
public interface IUserRepo extends JpaRepository<User, Long> {

What happened: this became the Repo package (IOrderRepo and the other repositories).

### B3. Full backend REST API and controllers
Goal: build services, controllers, security and the order rules (roles, lifecycle, chef accept, history).
Prompt (word for word):
3. Creating API and Controller structure 
Prompt: Build Complete Backend REST APIs for Restaurant Management System
* Act as a senior Java Spring Boot backend developer. I am building a Restaurant Management System and need you to implement the complete backend, including REST APIs, authentication, authorization, database operations, validations, and business logic.
* I am a beginner in Spring Boot, so write clean, maintainable code and explain important implementation decisions in simple language.
* 1. Existing Technology Stack
* Use the following technologies:
* Java 27
* Spring Boot 4.0.10
* Maven
* Spring Data JPA
* Spring Security
* JWT (JSON Web Token) for authentication
* MySQL database
* Hibernate
* Jakarta Bean Validation
* REST APIs
* Postman for API testing
* Do not change my Java or Spring Boot versions.
* My existing database configuration is:
* Database: Restaurant
* Username: root
* Database URL: jdbc:mysql://localhost:3306/Restaurant
* Use the existing application.properties configuration and add only the required security and JWT properties.
* 2. User Roles
* The system has three roles:
* MANAGER
* Manage users (waiters and chefs).
* Add, update, activate and deactivate staff accounts.
* Manage menu categories and menu items.
* View all restaurant orders.
* View payments and
* 
* restaurant reports.
* View order history and activity logs.
* WAITER
* View available dining tables.
* Create new orders.
* Select a dining table.
* Add multiple food items to an order.
* Specify quantity and special instructions for each item.
* Add more items to an existing order.
* View order status and preparation progress.
* View orders they created or are collaborating on.
* Mark an order as SERVED once the kitchen marks it READY.
* Record full or partial payments after serving.
* CHEF
* View all incoming orders that have not yet been assigned to a chef.
* Accept an incoming order.
* View order details and special instructions.
* Update the order status to PREPARING and READY.
* View orders assigned to them.
* Cannot access payments, staff management, menu management or manager-only features.
* 3. Database Entities
* Create the following JPA entities. Use Java String fields for roles, statuses and payment methods instead of Java enums.
* User
* userId
* fullName
* email
* passwordHash
* role
* phone
* isActive
* createdAt
* DiningTable
* tableId
* tableNumber
* capacity
* tableStatus
* createdAt
* MenuCategory
* categoryId
* categoryName
* description
* isActive
* MenuItem
* itemId
* category (ManyToOne relationship)
* itemName
* description
* price (BigDecimal)
* isAvailable
* createdAt
* updatedAt
* Order
* orderId
* orderNumber
* diningTable (ManyToOne)
* createdBy (User relationship)
* assignedChef (nullable User relationship)
* orderStatus
* paymentStatus
* totalAmount (BigDecimal)
* notes
* placedAt
* acceptedAt
* servedAt
* cancelledAt
* OrderItem
* orderItemId
* order (ManyToOne)
* menuItem (ManyToOne)
* itemNameSnapshot
* quantity
* unitPrice (BigDecimal)
* itemTotal (BigDecimal)
* specialInstructions
* itemStatus
* voidReason
* addedAt
* voidedAt
* Payment
* paymentId
* order (ManyToOne)
* recordedBy (User relationship)
* amount (BigDecimal)
* paymentMethod
* transactionReference
* paymentTime
* createdAt
* OrderEvent
* eventId
* order (ManyToOne)
* performedBy (User relationship)
* eventType
* oldValue
* newValue
* eventDescription
* eventTime
* OrderCollaborator
* collaboratorId
* order (ManyToOne)
* user (ManyToOne)
* addedBy (User relationship)
* addedAt
* Add appropriate primary keys, foreign keys, unique constraints, indexes and relationships.
* Use BigDecimal for all monetary values. Do not use double or float for prices or payments.
* 4. Authentication and Authorization
* Implement authentication using Spring Security and JWT.
* Required features:
* Login using email and password.
* Hash passwords using BCrypt.
* Generate JWT access tokens after successful login.
* Validate JWT tokens for protected endpoints.
* Extract the user's ID, email and role from the authenticated user context.
* Implement role-based access control.
* Prevent unauthorized users from accessing restricted APIs.
* Return appropriate HTTP status codes:
    * 200 OK
    * 201 CREATED
    * 400 BAD REQUEST
    * 401 UNAUTHORIZED
    * 403 FORBIDDEN
    * 404 NOT FOUND
    * 409 CONFLICT
    * 500 INTERNAL SERVER ERROR
* Important security requirements:
* Do not allow public registration.
* Only a MANAGER can create staff accounts.
* Never accept the user's role from an ordinary registration or staff-creation request without validating manager authorization.
* Never store or return plain-text passwords.
* Never expose passwordHash in API responses.
* Use a secure JWT secret from application configuration, not hardcoded in Java code.
* Use stateless session management.
* Configure CORS appropriately for the frontend.
* Do not rely only on frontend role-based restrictions. Enforce authorization on the backend.
* Return consistent error responses.
* 5. API Modules to Implement
* Create REST APIs for the following modules.
* A. Authentication APIs
* POST /api/auth/login
* GET /api/auth/me
* The login response should contain the JWT token and basic user details, including role.
* B. User Management APIs — MANAGER ONLY
* POST /api/users
* GET /api/users
* GET /api/users/{id}
* PUT /api/users/{id}
* PATCH /api/users/{id}/status
* A manager should be able to create WAITER and CHEF accounts, update their details, and activate or deactivate them.
* C. Dining Table APIs
* POST /api/tables
* GET /api/tables
* GET /api/tables/{id}
* PUT /api/tables/{id}
* PATCH /api/tables/{id}/status
* DELETE /api/tables/{id}
* Only the manager should manage tables. Waiters should be able to view tables.
* D. Menu Category APIs
* POST /api/categories
* GET /api/categories
* GET /api/categories/{id}
* PUT /api/categories/{id}
* PATCH /api/categories/{id}/status
* DELETE /api/categories/{id}
* Only MANAGER can create, update or deactivate categories. Waiters and chefs can view active categories.
* E. Menu Item APIs
* POST /api/menu-items
* GET /api/menu-items
* GET /api/menu-items/{id}
* GET /api/menu-items/category/{categoryId}
* PUT /api/menu-items/{id}
* PATCH /api/menu-items/{id}/availability
* DELETE /api/menu-items/{id}
* Only MANAGER can manage menu items. Waiters and chefs can view available menu items.
* F. Order APIs
* POST /api/orders
* GET /api/orders
* GET /api/orders/{id}
* GET /api/orders/my-orders
* GET /api/orders/unassigned
* GET /api/orders/assigned-to-me
* PATCH /api/orders/{id}/accept
* PATCH /api/orders/{id}/status
* PATCH /api/orders/{id}/serve
* PATCH /api/orders/{id}/cancel
* Order creation should allow a waiter to:
* Select a dining table.
* Add multiple menu items.
* Specify quantities.
* Add special instructions separately for each item.
* Add optional order-level notes.
* Each item must preserve its own special instructions. For example:
* Item: Paneer Tikka
* Quantity: 2
* Special instructions: Less spicy, no onions.
* G. Order Item APIs
* POST /api/orders/{orderId}/items
* GET /api/orders/{orderId}/items
* PATCH /api/orders/{orderId}/items/{itemId}
* PATCH /api/orders/{orderId}/items/{itemId}/void
* Allow waiters to add items to an order and update permitted item details.
* Items should not be permanently deleted. Use VOIDED status and record the reason, user and timestamp.
* H. Order Collaboration APIs
* POST /api/orders/{orderId}/collaborators
* GET /api/orders/{orderId}/collaborators
* DELETE /api/orders/{orderId}/collaborators/{userId}
* Only authorized waiters and managers should be able to manage collaboration. Only waiters should be added as collaborators.
* I. Payment APIs
* POST /api/orders/{orderId}/payments
* GET /api/orders/{orderId}/payments
* GET /api/payments/{paymentId}
* Only MANAGER and authorized WAITER users should access payment APIs. CHEF must never access payment data.
* Support:
* CASH
* UPI
* CARD
* OTHER
* Allow partial and full payments.
* Validate that:
* Payment amount is greater than zero.
* Payment amount does not exceed the outstanding amount.
* Payments can only be recorded after the order is SERVED.
* Payment status is updated correctly:
    * UNPAID
    * PARTIALLY_PAID
    * PAID
* Never overwrite or delete previous payment transactions.
* J. Reports APIs — MANAGER ONLY
* GET /api/reports/sales
* GET /api/reports/orders
* GET /api/reports/payments
* GET /api/reports/top-selling-items
* Support date-range filters where appropriate.
* K. Order History APIs
* GET /api/orders/{orderId}/history
* Record important events such as:
* Order created.
* Chef accepted order.
* Order moved to PREPARING.
* Order marked READY.
* Order marked SERVED.
* Order cancelled.
* Item added.
* Item voided.
* Payment recorded.
* Collaborator added or removed.
* 6. Important Business Logic
* Implement these workflows carefully.
* Order Status Workflow
* PLACED → ACCEPTED → PREPARING → READY → SERVED
* CANCELLED is a terminal status.
* Rules:
* A new order starts as PLACED.
* Its assignedChef is initially NULL.
* All chefs can see unassigned PLACED orders.
* A chef can accept an unassigned order.
* The first chef to accept the order gets assigned to it.
* Prevent two chefs from accepting the same order using an atomic database operation or suitable transaction and locking mechanism.
* Only the assigned chef can update the preparation status.
* The chef can update the order to PREPARING and then READY.
* Only a waiter with access to that order can mark it SERVED.
* Cancellation should only be allowed before preparation begins. Do not allow cancellation once the order is PREPARING, READY or SERVED.
* Every status change must be recorded in OrderEvent.
* Order Amount Calculation
* Calculate item totals using quantity × unit price.
* Calculate the order total using active order items only.
* Never trust the total amount sent by the frontend.
* Store the menu item's price snapshot in OrderItem so historical order totals do not change if menu prices are updated later.
* Recalculate the total whenever an item is added or voided.
* Dining Table Status
* Use these statuses:
* AVAILABLE
* OCCUPIED
* RESERVED
* Update table status when an order is created and when the order is served, cancelled or otherwise completed according to the business workflow.
* 7. Project Architecture
* Use a clean layered architecture:
* entity
* repository
* dto
* service
* controller
* config
* security
* exception
* Use DTOs for request and response bodies. Do not expose JPA entities directly through controllers.
* Use:
* Repository layer for database operations.
* Service layer for business logic.
* Controller layer for HTTP endpoints.
* DTOs for request/response handling.
* Global exception handling using @RestControllerAdvice.
* Validation annotations such as @NotBlank, @NotNull, @Email, @Positive and @Size.
* @Transactional for multi-step database operations.
* Avoid unnecessary complexity and avoid bidirectional relationships unless they are genuinely needed.
* 8. Implementation Instructions
* Please follow this order:
* Inspect my existing project structure and pom.xml before making changes.
* Identify the dependencies that are missing and add only the necessary ones.
* Create all entity classes and relationships.
* Create repositories.
* Create DTOs.
* Implement JWT authentication and Spring Security configuration.
* Implement role-based authorization.
* Implement services and business logic.
* Implement controllers and REST APIs.
* Add global exception handling and validation.
* Test compilation and application startup.
* Provide API testing instructions for Postman.
* Do not rewrite or delete my existing main application class unnecessarily.
* Before implementing, check compatibility with Spring Boot 4.0.10 and Java 27. Use the correct dependency names and imports for this version.
* 9. How I Want You to Work
* First inspect my existing code and project structure.
* Do not assume that files or classes already exist.
* Do not generate duplicate classes.
* Implement the project in manageable stages.
* Show me which files you are creating or modifying.
* Provide complete code for each file, not incomplete snippets.
* Explain where each file belongs.
* Ensure imports and package names match my existing project.
* Do not skip important business logic just to finish quickly.
* Do not use deprecated APIs.
* Do not hardcode secrets or credentials.
* Do not claim an API is implemented or tested unless you have actually implemented and tested it.
* After each stage, verify compilation before moving to the next stage.
* If you encounter an error, diagnose and fix it instead of starting the project from scratch.
* Important: Start by inspecting my existing project. Do not immediately generate all the code in one response. First tell me what is already present, what needs to be added, and the implementation plan. Then proceed step by step.

What happened: this produced the Service, Controller, Security and Exceptions packages. Two parts of the prompt changed later: the Java 27 requirement (I used Java 21, Spring Boot 4.0.10) and the locking requirement (see the examples above).

### B4. DTO package
Goal: create the request/response objects so entities are not sent directly.
Prompt (word for word):
4. Creating DTO package for variable transfer 

DTO Structure and API Request/Response Handling 
* Create a separate dto package in the project.
* Inside the DTO package, create separate DTO classes for each entity and API operation wherever required.
* Do NOT use JPA entity classes directly as API request or response bodies. Do NOT send all entity fields to the frontend when only a few fields are needed.
* Follow this approach:
* Example DTO
* package com.restaurant.restaurantmanagement.dto;
* 
* public class CreateUpdateMenuItemDto {
*     public String itemName;
*     public String description;
*     public BigDecimal price;
*     public Long categoryId;
* }
* Create separate DTOs based on API operations
* For example, for User:
* CreateUserDto
* UpdateUserDto
* UserResponseDto
* LoginRequestDto
* LoginResponseDto
* For MenuItem:
* CreateMenuItemDto
* UpdateMenuItemDto
* MenuItemResponseDto
* For Order:
* CreateOrderDto
* OrderResponseDto
* UpdateOrderStatusDto
* For OrderItem:
* AddOrderItemDto
* UpdateOrderItemDto
* VoidOrderItemDto
* OrderItemResponseDto
* For Payment:
* CreatePaymentDto
* PaymentResponseDto
* Create similar DTOs for other modules wherever required.
* DTO Rules
* Each DTO should contain only the fields required for that particular API operation.
* Create and Update DTOs should be separate if they require different fields or validation rules.
* Response DTOs should contain only information that the frontend needs.
* Never include passwordHash in any response DTO.
* Do not allow the frontend to send protected fields such as userId, assignedChef, orderStatus, paymentStatus, or totalAmount when those values must be controlled by backend business logic.
* Use @Valid and Jakarta validation annotations in request DTOs.
* Use DTOs to transfer related IDs, such as categoryId, tableId, and menuItemId, instead of accepting complete nested JPA entities.
* Convert entities to response DTOs in the service layer or using dedicated mapper classes.
* Keep DTOs in the separate DTO package, not inside entity, controller, or service packages.
* Use simple Java DTO classes with public fields if appropriate, following the example above. Getters/setters or records are also acceptable, but maintain consistency throughout the project.
* The final project structure should keep entities and DTOs separate, for example:
* com.restaurant.restaurantmanagement
* │
* ├── controller
* ├── service
* ├── repository
* ├── entity
* ├── dto
* │   ├── user
* │   ├── menu
* │   ├── order
* │   └── payment
* ├── security
* ├── config
* └── exception
* The DTOs must be designed around the API operations, not simply created as copies of the entity classes.

What happened: this became the DTO package and DtoMapper.

## What I verified myself
After I deployed and connected everything, I tested the app myself. I placed orders as a waiter, accepted them and marked them ready in the chef dashboard, and checked the results on the manager side.

Once it was deployed I hit a backend error: I could not place an order (the API returned a 500). The cause was the @Lock(PESSIMISTIC_WRITE) locks in the repositories. They worked on local MySQL but failed on TiDB. I removed them in commits ee2244f and ce6f8b2 and redeployed the backend manually. Placing orders worked after that. This is the same problem as item 1 in "Where AI output was wrong".

### Other AI help
I also had help from an AI assistant during deployment (Render and TiDB Cloud) and while fixing bugs that only appeared once the app was hosted.
