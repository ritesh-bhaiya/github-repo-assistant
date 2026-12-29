"use client";

import { Plus } from "lucide-react";
import { Button } from "@/components/ui/button";
import { useChatSessions, useCreateChatSession } from "@/hooks/use-chat";
import type { Repository } from "@/lib/api";

type Props = {
  repo: Repository;
  sessionId: number | null;
  onSelectSession: (id: number) => void;
};

export function ChatSidebar({ repo, sessionId, onSelectSession }: Props) {
  const id = Number(repo.id);
  const ready = repo.indexStatus === "READY";
  const sessions = useChatSessions(id, ready);
  const createSession = useCreateChatSession(id);

  return (
    <aside className="flex w-full flex-col gap-2 border-b p-4 md:w-72 md:border-r md:border-b-0">
      <Button
        disabled={!ready || createSession.isPending}
        onClick={() =>
          createSession.mutate(undefined, {
            onSuccess: (s) => onSelectSession(s.id),
          })
        }
      >
        <Plus data-icon="inline-start" />
        New chat
      </Button>

      {sessions.data?.map((s) => (
        <Button
          key={s.id}
          variant={s.id === sessionId ? "secondary" : "ghost"}
          className="justify-start"
          onClick={() => onSelectSession(s.id)}
        >
          <span className="truncate">{s.title || `Chat ${s.id}`}</span>
        </Button>
      ))}
    </aside>
  );
}