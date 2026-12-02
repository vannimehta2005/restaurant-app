import { createFileRoute } from "@tanstack/react-router";
import { MyOrdersPage } from "@/pages/waiter/MyOrdersPage";

export const Route = createFileRoute("/waiter/orders/")({
  component: MyOrdersPage,
});
