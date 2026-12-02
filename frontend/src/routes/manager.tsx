import { createFileRoute } from "@tanstack/react-router";
import { AppLayout } from "@/components/layout/AppLayout";

export const Route = createFileRoute("/manager")({
  component: () => <AppLayout role="MANAGER" />,
});
