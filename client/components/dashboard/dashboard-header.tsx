  "use client";

import { RefreshCw, Search } from "lucide-react";

import { ModeToggle } from "@/components/ui/mode-toggle";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Separator } from "@/components/ui/separator";
import { SidebarTrigger } from "@/components/ui/sidebar";
import { cn } from "@/lib/utils";
import type { IndexStatus } from "@/lib/api";

type FilterStatus = "ALL" | IndexStatus;

type DashboardHeaderProps = {
  search: string;
  onSearchChange: (value: string) => void;
  visibility: "all" | "public" | "private";
  onVisibilityChange: (value: "all" | "public" | "private") => void;
  status: FilterStatus;
  onStatusChange: (value: FilterStatus) => void;
  totalCount?: number;
  readyCount?: number;
  onSync: () => void;
  isSyncing?: boolean;
};

const VISIBILITY_OPTIONS = ["all", "public", "private"] as const;

const STATUS_OPTIONS: FilterStatus[] = [
  "ALL",
  "READY",
  "INDEXING",
  "PENDING",
  "FAILED",
];

export function DashboardHeader({
  search,
  onSearchChange,
  visibility,
  onVisibilityChange,
  status,
  onStatusChange,
  totalCount = 0,
  readyCount = 0,
  onSync,
  isSyncing = false,
}: DashboardHeaderProps) {
  return (
    <header className="flex flex-col gap-4 border-b p-4">
      <div className="flex items-center gap-3">
        <SidebarTrigger />
        <Separator orientation="vertical" className="h-6" />

        <div className="flex-1">
          <h1 className="text-lg font-semibold">Repositories</h1>
          <p className="text-sm text-muted-foreground">
            {totalCount} total · {readyCount} ready
          </p>
        </div>

        <Button variant="outline" onClick={onSync} disabled={isSyncing}>
          <RefreshCw className={cn("mr-2 size-4", isSyncing && "animate-spin")} />
          {isSyncing ? "Syncing…" : "Sync"}
        </Button>
        <ModeToggle />
      </div>

      <div className="flex flex-wrap items-center gap-3">
        <div className="relative min-w-60 flex-1">
          <Search className="absolute left-3 top-1/2 size-4 -translate-y-1/2 text-muted-foreground" />
          <Input
            value={search}
            onChange={(e) => onSearchChange(e.target.value)}
            placeholder="Search repositories…"
            className="pl-9"
          />
        </div>

        <div className="flex gap-1">
          {VISIBILITY_OPTIONS.map((option) => (
            <Button
              key={option}
              size="sm"
              variant={visibility === option ? "default" : "outline"}
              onClick={() => onVisibilityChange(option)}
              className="capitalize"
            >
              {option}
            </Button>
          ))}
        </div>

        <div className="flex flex-wrap gap-1">
          {STATUS_OPTIONS.map((option) => (
            <Button
              key={option}
              size="sm"
              variant={status === option ? "secondary" : "ghost"}
              onClick={() => onStatusChange(option)}
            >
              {option.charAt(0) + option.slice(1).toLowerCase()}
            </Button>
          ))}
        </div>
      </div>
    </header>
  );
}