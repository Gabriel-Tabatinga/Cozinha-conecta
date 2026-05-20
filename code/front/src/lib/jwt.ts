export type JwtPayload = { exp?: number; [k: string]: any };

export function decodeJwt(token: string): JwtPayload | null {
  try {
    const [, payload] = token.split('.');
    const normalized = payload.replace(/-/g, '+').replace(/_/g, '/');
    const json = typeof window !== 'undefined'
      ? atob(normalized)
      : Buffer.from(normalized, 'base64').toString('utf8');
    return JSON.parse(json);
  } catch {
    return null;
  }
}

export function isExpired(token?: string | null) {
  if (!token) return true;
  const p = decodeJwt(token);
  if (!p?.exp) return false;
  return p.exp * 1000 < Date.now() + 10_000;
}