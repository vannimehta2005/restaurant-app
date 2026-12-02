import { createFileRoute } from "@tanstack/react-router";
import { WaiterPayments } from "@/pages/waiter/WaiterPayments";

export const Route = createFileRoute("/waiter/payments")({
  component: WaiterPayments,
});
