import { createFileRoute } from "@tanstack/react-router";
import { ManagerOrders } from "@/pages/manager/ManagerOrders";

export const Route = createFileRoute("/manager/orders/")({
  component: ManagerOrders,
});
