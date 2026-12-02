import { createFileRoute } from "@tanstack/react-router";
import { ManagerPayments } from "@/pages/manager/ManagerPayments";

export const Route = createFileRoute("/manager/payments")({
  component: ManagerPayments,
});
