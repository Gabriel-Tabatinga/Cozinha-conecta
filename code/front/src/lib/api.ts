const BASE_URL = process.env.NEXT_PUBLIC_API_URL || 'http://localhost:9090';
//import { API_BASE_URL } from './config';
export type HttpMethod = 'GET' | 'POST' | 'PUT' | 'PATCH' | 'DELETE';

export interface RequestOptions<TBody = any> {
  path: string;
  method?: HttpMethod;
  body?: TBody | FormData;
  headers?: Record<string, string>;
  signal?: AbortSignal;
}

export class ApiError extends Error {
  status: number;
  details?: any;
  constructor(status: number, message: string, details?: any) {
    super(message);
    this.name = 'ApiError';
    this.status = status;
    this.details = details;
  }
}

export const apiUrl = (path: string) => `${BASE_URL}${path}`;

export function openSSE(pathWithQuery: string): EventSource {
  return new EventSource(apiUrl(pathWithQuery), { withCredentials: true });
}

let isRefreshing = false;
let refreshPromise: Promise<boolean> | null = null;

async function refreshSession(): Promise<boolean> {
  if (isRefreshing && refreshPromise) return refreshPromise;
  isRefreshing = true;
  refreshPromise = (async () => {
    try {
      const res = await fetch(`${BASE_URL}/auth/refresh-token`, {
        method: 'POST',
        credentials: 'include',
      });
      return res.ok;
    } catch {
      return false;
    } finally {
      isRefreshing = false;
      refreshPromise = null;
    }
  })();
  return refreshPromise;
}

function isFormData(body: any): body is FormData {
  return typeof FormData !== 'undefined' && body instanceof FormData;
}

async function doFetch<TBody>(opts: RequestOptions<TBody>): Promise<Response> {
  const { path, method = 'GET', body, headers = {}, signal } = opts;
  const h: Record<string, string> = { Accept: 'application/json', ...headers };
  if (body !== undefined && !isFormData(body)) h['Content-Type'] = 'application/json';

  return fetch(`${BASE_URL}${path}`, {
    method,
    headers: h,
    body: isFormData(body) ? (body as any) : body !== undefined ? JSON.stringify(body) : undefined,
    signal,
    credentials: 'include', // envia cookies HttpOnly
  });
}

async function parseBody<T>(resp: Response): Promise<T> {
  const text = await resp.text();
  if (!text) return undefined as any;
  try {
    return JSON.parse(text) as T;
  } catch {
    return text as any;
  }
}

async function safeErrorMessage(resp: Response) {
  try {
    const j = await resp.clone().json();
    return j?.message || j?.error || resp.statusText;
  } catch {
    try {
      const t = await resp.text();
      return t || resp.statusText;
    } catch {
      return resp.statusText;
    }
  }
}

export async function request<TResp, TBody = any>(opts: RequestOptions<TBody>): Promise<TResp> {
  const first = await doFetch(opts);

  // Se 401, tenta refresh (evita loop em login/refresh/logout)
  const isAuthEndpoint = opts.path.startsWith('/auth/');
  if (first.status === 401 && !isAuthEndpoint) {
    const refreshed = await refreshSession();
    if (refreshed) {
      const retry = await doFetch(opts);
      if (retry.ok) return parseBody<TResp>(retry);
      if (retry.status === 401) throw new ApiError(401, 'Sessão expirada. Faça login novamente.');
      throw new ApiError(retry.status, await safeErrorMessage(retry));
    }
    throw new ApiError(401, 'Sessão expirada. Faça login novamente.');
  }

  if (!first.ok) {
    throw new ApiError(first.status, await safeErrorMessage(first));
  }
  return parseBody<TResp>(first);
}

export const api = {
  get<T>(path: string, opts: Omit<RequestOptions, 'path' | 'method' | 'body'> = {}) {
    return request<T>({ path, method: 'GET', ...opts });
  },
  post<T, B = any>(path: string, body?: B, opts: Omit<RequestOptions, 'path' | 'method' | 'body'> = {}) {
    return request<T, B>({ path, method: 'POST', body, ...opts });
  },
  put<T, B = any>(path: string, body?: B, opts: Omit<RequestOptions, 'path' | 'method' | 'body'> = {}) {
    return request<T, B>({ path, method: 'PUT', body, ...opts });
  },
  patch<T, B = any>(path: string, body?: B, opts: Omit<RequestOptions, 'path' | 'method' | 'body'> = {}) {
    return request<T, B>({ path, method: 'PATCH', body, ...opts });
  },
  delete<T>(path: string, opts: Omit<RequestOptions, 'path' | 'method' | 'body'> = {}) {
    return request<T>({ path, method: 'DELETE', ...opts });
  },
};

