"use client";

import { useMemo, useState } from "react";
import { FolderGit2 } from "lucide-react";

import { DashboardHeader } from "@/components/dashboard/dashboard-header";
import { RepoCard } from "@/components/dashboard/repo-card";
import { Button } from "@/components/ui/button";
import {
  Empty,
  EmptyDescription,
  EmptyHeader,
  EmptyMedia,
  EmptyTitle,
} from "@/components/ui/empty";
import { Skeleton } from "@/components/ui/skeleton";
import { useRefreshRepos, useRepos } from "@/hooks/use-repo";
import type { IndexStatus } from "@/lib/api";

type FilterStatus = "ALL" | IndexStatus;

export function RepoDashboard() {
  const reposQuery = useRepos();
  const refresh = useRefreshRepos();
  const [search, setSearch] = useState("");
  const [status, setStatus] = useState<FilterStatus>("ALL");
  const [visibility, setVisibility] = useState<"all" | "public" | "private">("all");

  const repos = useMemo(() => reposQuery.data ?? [], [reposQuery.data]);

  const filteredRepos = useMemo(() => {
    const term = search.trim().toLowerCase();

    return repos.filter((repo) => {
      const matchesSearch =
        !term ||
        repo.fullName.toLowerCase().includes(term) ||
        (repo.description?.toLowerCase().includes(term) ?? false);
      const matchesStatus = status === "ALL" || repo.indexStatus === status;
      const matchesVisibility =
        visibility === "all" || repo.isPrivate === (visibility === "private");

      return matchesSearch && matchesStatus && matchesVisibility;
    });
  }, [repos, search, status, visibility]);

  const readyCount = repos.filter((repo) => repo.indexStatus === "READY").length;

  return (
    <div className="flex flex-col">
      <DashboardHeader
        search={search}
        onSearchChange={setSearch}
        visibility={visibility}
        onVisibilityChange={setVisibility}
        status={status}
        onStatusChange={setStatus}
        totalCount={repos.length}
        readyCount={readyCount}
        onSync={() => refresh.mutate()}
        isSyncing={refresh.isPending}
      />

      <main className="p-4">
        {reposQuery.isLoading ? (
          <div className="grid gap-4 md:grid-cols-2 xl:grid-cols-3">
            {[1, 2, 3, 4, 5, 6].map((item) => (
              <Skeleton key={item} className="h-56 rounded-xl" />
            ))}
          </div>
        ) : reposQuery.isError ? (
          <div className="space-y-3">
            <p className="text-sm text-destructive">{reposQuery.error.message}</p>
            <Button variant="outline" onClick={() => reposQuery.refetch()}>
              Try again
            </Button>
          </div>
        ) : filteredRepos.length === 0 ? (
          <Empty>
            <EmptyHeader>
              <EmptyMedia variant="icon">
                <FolderGit2 />
              </EmptyMedia>
              <EmptyTitle>No repositories found</EmptyTitle>
              <EmptyDescription>
                Change your filters or sync with GitHub.
              </EmptyDescription>
            </EmptyHeader>
          </Empty>
        ) : (
          <div className="grid gap-4 md:grid-cols-2 xl:grid-cols-3">
            {filteredRepos.map((repo) => (
              <RepoCard key={repo.id} repo={repo} />
            ))}
          </div>
        )}
      </main>
    </div>
  );
}