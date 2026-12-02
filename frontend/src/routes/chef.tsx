import { createFileRoute } from "@tanstack/react-router";
import { AppLayout } from "@/components/layout/AppLayout";

export const Route = createFileRoute("/chef")({
  component: () => <AppLayout role="CHEF" />,
});
