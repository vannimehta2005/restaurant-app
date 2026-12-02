import { createFileRoute } from "@tanstack/react-router";
import { OrderDetailsPage } from "@/pages/shared/OrderDetailsPage";

export const Route = createFileRoute("/manager/orders/$orderId")({
  component: Page,
});

function Page() {
  const { orderId } = Route.useParams();
  return <OrderDetailsPage orderId={orderId} role="MANAGER" />;
}
