export type IndexStatus="PENDING"|"INDEXING"|"READY"|"FAILED";

export type User = {
  id: string;
  githubId: number;
  githubUsername: string;
  displayName: string;
  avatarUrl: string | null;
};

export type Repository = {
  id: number; // was string (Long on the backend)
  githubRepoId: number;
  owner: string;
  name: string;
  fullName: string;
  isPrivate: boolean;
  defaultBranch: string;
  language: string | null;
  htmlUrl: string | null;
  description: string | null;
  indexStatus: IndexStatus;
  indexedAt: string | null;
  chunkCount: number;
  filesTotal: number;
  filesProcessed: number;
  errorMessage: string | null;
};

export type IndexStatusResponse = {
  repositoryId: number; // was string (Long on the backend)
  indexStatus: IndexStatus;
  filesTotal: number;
  filesProcessed: number;
  chunkCount: number;
  indexedAt: string | null;
  errorMessage: string | null;
};

export class ApiError extends Error {
  status: number;

  constructor(status: number, message: string) {
    super(message);
    this.status = status;
  }
}

export type ChatSession={
  id:number;
  repositoryId:number;
  title:string;
  createdAt:string;
}
export type Citation = {
  filePath: string;
  startLine: number | null;
  endLine: number | null;
  language: string | null;
};

export type ChatMessage = {
  id: number;
  role: "USER" | "ASSISTANT";
  content: string;
  citations: Citation[];
  createdAt: string;
};

export function getApiBaseUrl() {
  return process.env.NEXT_PUBLIC_API_BASE_URL || "http://localhost:8080";
}

export function getGitHubLoginUrl() {
  return `${getApiBaseUrl()}/oauth2/authorization/github`;
} 


async function parseError(res: Response): Promise<string> {
  try {
    const data = await res.json();
    return data.message ?? data.error ?? res.statusText;
  } catch {
    return res.statusText || "Request failed";
  }
}

export async function apiFetch<T>(
  path: string,
  init?: RequestInit
): Promise<T> {
  const res = await fetch(`${getApiBaseUrl()}${path}`, {
    ...init,
    credentials: "include",
    headers: {
      "Content-Type": "application/json",
      ...(init?.headers ?? {}),
    },
  });

  if (!res.ok) {
    throw new ApiError(res.status, await parseError(res));
  }

  if (res.status === 204) {
    return undefined as T;
  }

  return res.json() as Promise<T>;
}

export const api={
    me: ()=> apiFetch<User>("/api/auth/me"),
    logout:()=>
        apiFetch<void>("/api/auth/logout",{
            method:"POST",
        }),

        listRepos: (refresh = true) =>
  apiFetch<Repository[]>(`/api/repos?refresh=${refresh}`),
getRepo: (id: number) => apiFetch<Repository>(`/api/repos/${id}`),
startIndex: (id: number) =>
  apiFetch<Repository>(`/api/repos/${id}/index`, { method: "POST" }),
indexStatus: (id: number) =>
  apiFetch<IndexStatusResponse>(`/api/repos/${id}/status`),
createSession: (repositoryId: number, title?: string) =>
    apiFetch<ChatSession>("/api/chat/sessions", {
      method: "POST",
      body: JSON.stringify({ repositoryId, title }),
    }),
  listSessions: (repositoryId: number) =>
    apiFetch<ChatSession[]>( 
      `/api/chat/sessions?repositoryId=${encodeURIComponent(repositoryId)}`
    ),
  getMessages: (sessionId: number) =>
    apiFetch<ChatMessage[]>(`/api/chat/sessions/${sessionId}`),
}; 