export type Project = {
  id: number;
  name: string;
  description?: string;
  createdAt: string;
  updatedAt: string;
};

async function req<T>(url: string, init?: RequestInit): Promise<T> {
  const res = await fetch(url, {
    headers: { "Content-Type": "application/json", ...(init?.headers || {}) },
    ...init
  });
  if (!res.ok) {
    throw new Error(await res.text());
  }
  if (res.status === 204) {
    return undefined as T;
  }
  return res.json();
}

export const api = {
  health: () => req<{ status: string }>("/api/health"),
  listProjects: () => req<Project[]>("/api/projects"),
  createProject: (body: { name: string; description?: string }) =>
    req<Project>("/api/projects", { method: "POST", body: JSON.stringify(body) }),
  listApis: (projectId: number) => req<any[]>(`/api/projects/${projectId}/apis`),
  listScenarios: (projectId: number) => req<any[]>(`/api/projects/${projectId}/scenarios`),
  listLogs: (projectId: number) => req<any[]>(`/api/projects/${projectId}/logs`),
  importOpenApi: (projectId: number, content: string, replaceExisting = true) =>
    req(`/api/projects/${projectId}/openapi/import`, {
      method: "POST",
      body: JSON.stringify({ content, replaceExisting })
    })
};
