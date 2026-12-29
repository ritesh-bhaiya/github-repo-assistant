"use client";

import { useState } from "react";
import { AlertCircle, ChevronDown } from "lucide-react";

import { Alert, AlertDescription, AlertTitle } from "@/components/ui/alert";
import {
  Collapsible,
  CollapsibleContent,
  CollapsibleTrigger,
} from "@/components/ui/collapsible";
import { cn } from "@/lib/utils";

const SUMMARY_LIMIT = 100;

function getErrorSummary(message: string) {
  const line = message.split("\n").find((part) => part.trim())?.trim() ?? message;
  if (line.length <= SUMMARY_LIMIT) return line;
  return `${line.slice(0, SUMMARY_LIMIT - 1)}…`;
}

export function IndexErrorAlert({ message }: { message: string }) {
  const [open, setOpen] = useState(false);
  const summary = getErrorSummary(message);
  const isExpandable = message.trim().length > summary.length;

  return (
    <Alert variant="destructive">
      <AlertCircle className="size-4" />
      <AlertTitle>Indexing failed</AlertTitle>
      <AlertDescription>
        <p className="break-words">{summary}</p>

        {isExpandable && (
          <Collapsible open={open} onOpenChange={setOpen}>
            <CollapsibleTrigger className="mt-2 flex items-center gap-1 text-xs font-medium underline-offset-4 hover:underline">
              {open ? "Hide details" : "Show details"}
              <ChevronDown
                className={cn("size-3 transition-transform", open && "rotate-180")}
              />
            </CollapsibleTrigger>
            <CollapsibleContent>
              <pre className="mt-2 max-h-48 overflow-auto whitespace-pre-wrap break-words rounded-md bg-muted p-3 text-xs">
                {message}
              </pre>
            </CollapsibleContent>
          </Collapsible>
        )}
      </AlertDescription>
    </Alert>
  );
}