"use client";

import { useEffect, useRef } from "react";
import { ChatMarkdown } from "@/components/chat/chat-markdown";
import { CitationChips } from "@/components/chat/citation-chips";
import { Skeleton } from "@/components/ui/skeleton";
import type { ChatMessage, Repository } from "@/lib/api";

type Props = {
  repo: Repository;
  messages: ChatMessage[];
  streamText: string;
  isLoading: boolean;
};

export function ChatMessages({ repo, messages, streamText, isLoading }: Props) {
  const bottomRef = useRef<HTMLDivElement>(null);

  useEffect(() => {
    bottomRef.current?.scrollIntoView({ block: "nearest" });
  }, [messages.length, streamText]);

  return (
    <div className="min-h-0 flex-1 space-y-4 overflow-y-auto p-4">
      {isLoading && <Skeleton className="h-20 rounded-xl" />}

      {!isLoading && !messages.length && !streamText && (
        <p className="text-center text-sm text-muted-foreground">
          Ask your first question about {repo.fullName}
        </p>
      )}

      {messages.map((m) =>
        m.role === "USER" ? (
          <div
            key={m.id}
            className="ml-auto w-fit max-w-[85%] rounded-xl bg-primary px-4 py-2 text-sm whitespace-pre-wrap text-primary-foreground"
          >
            {m.content}
          </div>
        ) : (
          <div key={m.id}>
            <ChatMarkdown content={m.content} />
            <CitationChips citations={m.citations} />
          </div>
        )
      )}

      {streamText && <ChatMarkdown content={streamText} />}
      <div ref={bottomRef} />
    </div>
  );
}