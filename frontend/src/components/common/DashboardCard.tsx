import type { LucideIcon } from "lucide-react";
import type { ReactNode } from "react";
import { cn } from "@/lib/utils";

export function DashboardCard({ label, value, icon: Icon, hint, tone = "primary" }: {
  label: string; value: ReactNode; icon: LucideIcon; hint?: string;
  tone?: "primary" | "success" | "info" | "warning" | "violet" | "neutral";
}) {
  const tones = {
    primary: "bg-accent text-primary", success: "bg-success-soft text-success", info: "bg-info-soft text-info",
    warning: "bg-warning-soft text-warning", violet: "bg-violet-soft text-violet", neutral: "bg-secondary text-foreground",
  };
  return (
    <div className="rounded-xl border bg-card p-4 shadow-card">
      <div className="flex items-start justify-between gap-3">
        <p className="text-xs font-medium uppercase tracking-wider text-muted-foreground">{label}</p>
        <span className={cn("grid size-8 shrink-0 place-items-center rounded-lg", tones[tone])}><Icon className="size-4" /></span>
      </div>
      <p className="mt-2 text-2xl font-semibold tabular-nums">{value}</p>
      {hint && <p className="mt-0.5 text-xs text-muted-foreground">{hint}</p>}
    </div>
  );
}
