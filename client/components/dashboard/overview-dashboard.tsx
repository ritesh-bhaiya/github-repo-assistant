"use client";

import Link from "next/link";
import {
  AlertCircle,
  CheckCircle2,
  FolderGit2,
  LoaderCircle,
  MessageSquareCode,
} from "lucide-react";

import { RepoCard } from "@/components/dashboard/repo-card";
import { Badge } from "@/components/ui/badge";
import {
  Card,
  CardContent,
  CardDescription,
  CardHeader,
  CardTitle,
} from "@/components/ui/card";
import { Skeleton } from "@/components/ui/skeleton";
import { useRepos } from "@/hooks/use-repo";

function StatCard({
  label,
  value,
  icon: Icon,
}: {
  label: string;
  value: number;
  icon: typeof FolderGit2;
}) {
  return (
    <Card>
      <CardHeader className="flex flex-row items-center justify-between">
        <CardDescription>{label}</CardDescription>
        <Icon className="size-4 text-muted-foreground" />
      </CardHeader>
      <CardContent>
        <p className="text-2xl font-semibold">{value}</p>
      </CardContent>
    </Card>
  );
}

export function OverviewDashboard() {
  const { data: repos = [], isLoading, error } = useRepos();

  const ready = repos.filter((repo) => repo.indexStatus === "READY").length;
  const indexing = repos.filter((repo) => repo.indexStatus === "INDEXING").length;
  const failed = repos.filter((repo) => repo.indexStatus === "FAILED").length;

  if (isLoading) {
    return (
      <div className="grid gap-4 p-4 sm:grid-cols-2 lg:grid-cols-4">
        {[1, 2, 3, 4].map((item) => (
          <Skeleton key={item} className="h-28" />
        ))}
      </div>
    );
  }

  if (error) {
    return <p className="p-4 text-sm text-destructive">{error.message}</p>;
  }

  return (
    <div className="space-y-6 p-4">
      <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
        <StatCard label="Repositories" value={repos.length} icon={FolderGit2} />
        <StatCard label="Ready" value={ready} icon={CheckCircle2} />
        <StatCard label="Indexing" value={indexing} icon={LoaderCircle} />
        <StatCard label="Failed" value={failed} icon={AlertCircle} />
      </div>

      <Card>
        <CardHeader>
          <CardTitle className="flex items-center gap-2">
            <MessageSquareCode className="size-5" />
            Recent repositories
            <Badge variant="secondary">{repos.length}</Badge>
          </CardTitle>
          <CardDescription>
            <Link href="/dashboard/repos" className="hover:underline">
              View all repositories
            </Link>
          </CardDescription>
        </CardHeader>
        <CardContent className="grid gap-4 md:grid-cols-2 xl:grid-cols-3">
          {repos.slice(0, 6).map((repo) => (
            <RepoCard key={repo.id} repo={repo} />
          ))}
        </CardContent>
      </Card>
    </div>
  );
}