import { createFileRoute } from "@tanstack/react-router";
import { NewOrderPage } from "@/pages/waiter/NewOrderPage";

export const Route = createFileRoute("/waiter/new-order")({
  validateSearch: (s: Record<string, unknown>): { table?: string } => (typeof s["table"] === "string" ? { table: s["table"] } : {}),
  component: Page,
});

function Page() {
  const { table } = Route.useSearch();
  return <NewOrderPage initialTableId={table} />;
}
