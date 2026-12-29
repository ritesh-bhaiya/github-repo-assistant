"use client";

import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { useCallback, useRef, useState } from "react";

import { api, type ChatMessage } from "@/lib/api";
import { queryKeys } from "@/lib/query-keys";
import { streamChatMessage } from "@/lib/stream-chat";
import { toast } from "@/components/ui/toast";

function showError(error: unknown, fallback = "Something went wrong") {
  toast.add({
    title: error instanceof Error ? error.message : fallback,
    type: "error",
  });
}

export function useChatSessions(repositoryId: number, enabled = true) {
  return useQuery({
    queryKey: queryKeys.chat.sessions(repositoryId),
    queryFn: () => api.listSessions(repositoryId),
    enabled: Boolean(repositoryId) && enabled,
  });
}

export function useChatMessages(sessionId: number | null) {
  return useQuery({
    queryKey: queryKeys.chat.messages(sessionId ?? 0),
    queryFn: () => api.getMessages(sessionId!),
    enabled: Boolean(sessionId),
  });
}

export function useCreateChatSession(repositoryId: number) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (title?: string) => api.createSession(repositoryId, title),
    onSuccess: () => {
      queryClient.invalidateQueries({
        queryKey: queryKeys.chat.sessions(repositoryId),
      });
    },
    onError: (error) => showError(error, "Failed to create chat"),
  });
}

export function useStreamChat(sessionId: number | null, repositoryId: number) {
  const queryClient = useQueryClient();
  const [text, setText] = useState("");
  const [activeId, setActiveId] = useState<number | null>(null);
  const abortRef = useRef<AbortController | null>(null);

  const send = useCallback(
    async (content: string) => {
      if (!sessionId || abortRef.current || !content.trim()) return;

      const controller = new AbortController();
      abortRef.current = controller;
      setActiveId(sessionId);
      setText("");

      const queryKey = queryKeys.chat.messages(sessionId);
      const append = (message: ChatMessage) =>
        queryClient.setQueryData<ChatMessage[]>(queryKey, (old = []) =>
          old.some((m) => m.id === message.id) ? old : [...old, message]
        );

      try {
        await queryClient.cancelQueries({ queryKey });
        await streamChatMessage(sessionId, content, {
          signal: controller.signal,
          onUserMessage: append,
          onToken: (token) => setText((prev) => prev + token),
          onAssistantMessage: (message) => {
            append(message);
            setText("");
          },
          onError: (error) => showError(error),
        });
      } catch (error) {
        if (!controller.signal.aborted) {
          showError(error, "Failed to send message");
        }
      } finally {
        abortRef.current = null;
        setActiveId(null);
        setText("");
        queryClient.invalidateQueries({ queryKey });
        queryClient.invalidateQueries({
          queryKey: queryKeys.chat.sessions(repositoryId),
        });
      }
    },
    [sessionId, repositoryId, queryClient]
  );

  const stop = useCallback(() => abortRef.current?.abort(), []);

  return {
    send,
    stop,
    streaming: activeId !== null,
    streamText: activeId === sessionId ? text : "",
  };
}