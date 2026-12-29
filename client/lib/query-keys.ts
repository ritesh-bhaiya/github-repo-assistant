export const queryKeys = {
  auth: {
    all: ["auth"] as const,
    me: () => [...queryKeys.auth.all, "me"] as const,
  },
  repos: {
    all: ["repos"] as const,
    list: () => [...queryKeys.repos.all, "list"] as const,
    detail: (id: number) =>
      [...queryKeys.repos.all, "detail", id] as const,
    status: (id: number) =>
      [...queryKeys.repos.all, "status", id] as const,
  },
  chat: {
    all: ["chat"] as const,
    sessions: (repositoryId: number) =>
      [...queryKeys.chat.all, "sessions", repositoryId] as const,
    messages: (sessionId: number) =>
      [...queryKeys.chat.all, "messages", sessionId] as const,
  },
};