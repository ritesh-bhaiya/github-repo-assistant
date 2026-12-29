import Link from "next/link";
import { ArrowRight, FolderGit2, MessageSquareCode, Sparkles } from "lucide-react";

import { DevPilotIcon } from "@/components/icons/devpilot-icon";
import { BrandMark } from "@/components/layout/app-shell";
import { ModeToggle } from "@/components/ui/mode-toggle";
import { buttonVariants } from "@/components/ui/button";
import { getGitHubLoginUrl } from "@/lib/api";
import { cn } from "@/lib/utils";

const features = [
  {
    icon: FolderGit2,
    title: "Connect GitHub",
    description:
      "OAuth with repo scope for public and private repositories.",
  },
  {
    icon: Sparkles,
    title: "Index with RAG",
    description: "Chunk and embed your code into Postgres + pgvector.",
  },
  {
    icon: MessageSquareCode,
    title: "Ask anything",
    description: "Get grounded answers with clickable citations.",
  },
];

export default function HomePage() {
  return (
    <div className="relative min-h-svh overflow-hidden">
      <div className="pointer-events-none absolute inset-0 bg-[radial-gradient(ellipse_at_top,var(--color-primary)/0.15,transparent_60%)]" />
      <header className="relative z-10 mx-auto flex h-14 w-full max-w-5xl items-center justify-between px-6">
        <BrandMark />
        <div className="flex items-center gap-2">
          <ModeToggle />
          <Link
            href="/login"
            className={cn(buttonVariants({ variant: "ghost", size: "sm" }))}
          >
            Sign in
          </Link>
        </div>
      </header>

      <main className="relative z-10 mx-auto flex max-w-5xl flex-col items-center px-6 pt-20 pb-24 text-center">
        <div className="flex max-w-2xl flex-col items-center gap-6">
          <div className="flex items-center justify-center">
            <DevPilotIcon className="size-14 rounded-2xl" />
          </div>
          <div className="space-y-3">
            <h1 className="font-heading text-4xl font-semibold tracking-tight sm:text-5xl">
              DevPilot
            </h1>
            <p className="text-lg text-muted-foreground text-balance">
              Connect GitHub, index any repository, and chat with your codebase
              using retrieval-augmented answers and citations.
            </p>
          </div>
          <div className="flex flex-wrap items-center justify-center gap-3">
            <a
              href={getGitHubLoginUrl()}
              className={cn(
                buttonVariants({ size: "lg" }),
                "inline-flex items-center gap-1.5"
              )}
            >
              <FolderGit2 className="size-4" />
              Continue with GitHub
              <ArrowRight className="size-4" />
            </a>
            <Link
              href="/login"
              className={cn(buttonVariants({ variant: "outline", size: "lg" }))}
            >
              See how it works
            </Link>
          </div>
        </div>

        <section className="mt-20 grid w-full gap-4 text-left sm:grid-cols-3">
          {features.map((feature) => (
            <div
              key={feature.title}
              className="rounded-xl border border-border bg-card/50 p-5 backdrop-blur-sm"
            >
              <div className="mb-3 flex size-9 items-center justify-center rounded-lg border border-border bg-muted/50">
                <feature.icon className="size-4 text-foreground" />
              </div>
              <h2 className="font-medium text-foreground">{feature.title}</h2>
              <p className="mt-1 text-sm text-muted-foreground">
                {feature.description}
              </p>
            </div>
          ))}
        </section>
      </main>
    </div>
  );
}
