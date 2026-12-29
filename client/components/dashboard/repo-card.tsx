"use client";

import { useRouter } from "next/navigation";
import {
  ArrowRight,
  ExternalLink,
  GitBranch,
  Lock,
  MessageSquare,
  RotateCcw,
  Sparkles,
} from "lucide-react";

import { IndexErrorAlert } from "@/components/dashboard/index-error-alert";
import { LanguageBadge } from "@/components/dashboard/language-badge";
import { IndexStatusBadge } from "@/components/dashboard/repo-status";
import { LanguageIcon } from "@/components/icons/language-icon";
import { Button } from "@/components/ui/button";
import { Progress } from "@/components/ui/progress";
import { Spinner } from "@/components/ui/spinner";
import { getRepoProgress, useStartIndexing } from "@/hooks/use-repo";
import type { Repository } from "@/lib/api";
import { cn } from "@/lib/utils";

export function RepoCard({ repo }: { repo: Repository }) {
  const router = useRouter();
  const { mutate: startIndexing, isPending } = useStartIndexing();

  const isIndexing = repo.indexStatus === "INDEXING";
  const isReady = repo.indexStatus === "READY";
  const isFailed = repo.indexStatus === "FAILED";
  const progress = getRepoProgress(repo);

  return (
    <div
      className={cn(
        "flex flex-col gap-4 rounded-xl border bg-card p-4",
        isFailed && "border-destructive/50"
      )}
    >
      <div className="flex items-start gap-3">
        <LanguageIcon language={repo.language} size="lg" />
        <div className="min-w-0 flex-1">
          <div className="flex items-center gap-2">
            <h3 className="truncate font-semibold">{repo.name}</h3>
            {repo.isPrivate && <Lock className="size-3 shrink-0" />}
          </div>
          <p className="truncate text-xs text-muted-foreground">{repo.owner}</p>
        </div>
        <IndexStatusBadge status={repo.indexStatus} />
      </div>

      <p className="line-clamp-2 text-sm text-muted-foreground">
        {repo.description ?? "No description"}
      </p>

      <div className="flex items-center gap-4 text-xs text-muted-foreground">
        <LanguageBadge language={repo.language} iconSize="sm" />
        <span className="flex items-center gap-1">
          <GitBranch className="size-3" />
          {repo.defaultBranch}
        </span>
        {repo.htmlUrl && (
          <a
            href={repo.htmlUrl}
            target="_blank"
            rel="noreferrer"
            className="ml-auto flex items-center gap-1 hover:underline"
          >
            GitHub
            <ExternalLink className="size-3" />
          </a>
        )}
      </div>

      {isIndexing && (
        <div className="space-y-1">
          <Progress value={progress} />
          <p className="text-xs text-muted-foreground">
            {repo.filesProcessed} of {repo.filesTotal} files ({progress}%)
          </p>
        </div>
      )}

      {isFailed && repo.errorMessage && (
        <IndexErrorAlert message={repo.errorMessage} />
      )}

      <div className="mt-auto">
        {isReady ? (
          <Button
            className="w-full"
            onClick={() => router.push(`/dashboard/repos/${repo.id}`)}
          >
            <MessageSquare className="mr-2 size-4" />
            Open chat
            <ArrowRight className="ml-2 size-4" />
          </Button>
        ) : (
          <Button
            className="w-full"
            disabled={isPending || isIndexing}
            onClick={() => startIndexing(repo.id)}
          >
            {isPending || isIndexing ? (
              <Spinner className="mr-2" />
            ) : isFailed ? (
              <RotateCcw className="mr-2 size-4" />
            ) : (
              <Sparkles className="mr-2 size-4" />
            )}
            {isIndexing ? "Indexing…" : isFailed ? "Retry" : "Index repository"}
          </Button>
        )}
      </div>
    </div>
  );
}