import { createFileRoute } from "@tanstack/react-router";
import { ChefPage } from "@/pages/chef/ChefPages";

export const Route = createFileRoute("/chef/completed")({
  component: () => <ChefPage view="completed" />,
});
