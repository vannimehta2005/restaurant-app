package com.restaurant.restaurantmanagement.Util;

/**
 * All fixed String values used by the app (no Java enums, as requested).
 * Example: AppConstants.Role.MANAGER
 */
public final class AppConstants {

    private AppConstants() {
    }

    public static final class Role {
        public static final String MANAGER = "MANAGER";
        public static final String WAITER = "WAITER";
        public static final String CHEF = "CHEF";

        private Role() {
        }
    }

    public static final class OrderStatus {
        public static final String PLACED = "PLACED";
        public static final String ACCEPTED = "ACCEPTED";
        public static final String PREPARING = "PREPARING";
        public static final String READY = "READY";
        public static final String SERVED = "SERVED";
        public static final String CANCELLED = "CANCELLED";

        private OrderStatus() {
        }
    }

    public static final class PaymentStatus {
        public static final String UNPAID = "UNPAID";
        public static final String PARTIALLY_PAID = "PARTIALLY_PAID";
        public static final String PAID = "PAID";

        private PaymentStatus() {
        }
    }

    public static final class TableStatus {
        public static final String AVAILABLE = "AVAILABLE";
        public static final String OCCUPIED = "OCCUPIED";
        public static final String RESERVED = "RESERVED";

        private TableStatus() {
        }
    }

    public static final class ItemStatus {
        public static final String ACTIVE = "ACTIVE";
        public static final String VOIDED = "VOIDED";

        private ItemStatus() {
        }
    }

    public static final class PaymentMethod {
        public static final String CASH = "CASH";
        public static final String UPI = "UPI";
        public static final String CARD = "CARD";
        public static final String OTHER = "OTHER";

        private PaymentMethod() {
        }
    }

    public static final class EventType {
        public static final String ORDER_CREATED = "ORDER_CREATED";
        public static final String ORDER_ACCEPTED = "ORDER_ACCEPTED";
        public static final String STATUS_CHANGED = "STATUS_CHANGED";
        public static final String ORDER_SERVED = "ORDER_SERVED";
        public static final String ORDER_CANCELLED = "ORDER_CANCELLED";
        public static final String ITEM_ADDED = "ITEM_ADDED";
        public static final String ITEM_UPDATED = "ITEM_UPDATED";
        public static final String ITEM_VOIDED = "ITEM_VOIDED";
        public static final String PAYMENT_RECORDED = "PAYMENT_RECORDED";
        public static final String COLLABORATOR_ADDED = "COLLABORATOR_ADDED";
        public static final String COLLABORATOR_REMOVED = "COLLABORATOR_REMOVED";

        private EventType() {
        }
    }
}
