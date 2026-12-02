import { MessageSquareWarning } from "lucide-react";
import { cn } from "@/lib/utils";

/** Special instructions must always be easy to read. */
export function Instructions({ text, size = "sm" }: { text: string; size?: "sm" | "lg" }) {
  if (!text.trim()) return null;
  return (
    <p className={cn("mt-1 flex items-start gap-1.5 rounded-md border-l-4 border-warning bg-warning-soft px-2 py-1 font-medium text-foreground",
      size === "lg" ? "text-base" : "text-sm")}>
      <MessageSquareWarning className={cn("mt-0.5 shrink-0 text-warning", size === "lg" ? "size-4" : "size-3.5")} />
      <span>{text}</span>
    </p>
  );
}
