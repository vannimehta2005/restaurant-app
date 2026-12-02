import type { ReactNode } from "react";
import { Label } from "@/components/ui/label";

export function FormField({ label, htmlFor, error, children, hint }: { label: string; htmlFor: string; error?: string | undefined; children: ReactNode; hint?: string }) {
  return (
    <div className="space-y-1.5">
      <Label htmlFor={htmlFor}>{label}</Label>
      {children}
      {error ? <p className="text-xs font-medium text-destructive">{error}</p> : hint ? <p className="text-xs text-muted-foreground">{hint}</p> : null}
    </div>
  );
}
