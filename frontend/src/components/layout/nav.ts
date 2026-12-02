import {
  LayoutDashboard, Users, Armchair, UtensilsCrossed, ClipboardList, Wallet, BarChart3, History,
  PlusCircle, ChefHat, Inbox, Flame, CheckCircle2, type LucideIcon,
} from "lucide-react";
import type { Role } from "@/types";

export interface NavItem { title: string; url: string; icon: LucideIcon; exact?: boolean }

export const NAV: Record<Role, NavItem[]> = {
  MANAGER: [
    { title: "Dashboard", url: "/manager", icon: LayoutDashboard, exact: true },
    { title: "Staff Management", url: "/manager/staff", icon: Users },
    { title: "Tables", url: "/manager/tables", icon: Armchair },
    { title: "Menu Management", url: "/manager/menu", icon: UtensilsCrossed },
    { title: "Orders", url: "/manager/orders", icon: ClipboardList },
    { title: "Payments", url: "/manager/payments", icon: Wallet },
    { title: "Reports", url: "/manager/reports", icon: BarChart3 },
    { title: "Order History", url: "/manager/history", icon: History },
  ],
  WAITER: [
    { title: "Dashboard", url: "/waiter", icon: LayoutDashboard, exact: true },
    { title: "Tables", url: "/waiter/tables", icon: Armchair },
    { title: "Create Order", url: "/waiter/new-order", icon: PlusCircle },
    { title: "My Orders", url: "/waiter/orders", icon: ClipboardList },
    { title: "Payments", url: "/waiter/payments", icon: Wallet },
  ],
  CHEF: [
    { title: "Kitchen Dashboard", url: "/chef", icon: ChefHat, exact: true },
    { title: "Incoming Orders", url: "/chef/incoming", icon: Inbox },
    { title: "My Active Orders", url: "/chef/active", icon: Flame },
    { title: "Completed Orders", url: "/chef/completed", icon: CheckCircle2 },
  ],
};
