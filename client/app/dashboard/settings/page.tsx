"use client";

import { AppShell } from "@/components/layout/app-shell";
import { RequireAuth } from "@/components/providers/require-auth";

export default function SettingsPage() {
  return (
    <RequireAuth>
      <AppShell title="Settings">
        <div className="p-6">
          <h1 className="text-2xl font-semibold">Settings</h1>
          <p className="mt-2 text-muted-foreground">
            Your account settings will appear here.
          </p>
        </div>
      </AppShell>
    </RequireAuth>
  );
}