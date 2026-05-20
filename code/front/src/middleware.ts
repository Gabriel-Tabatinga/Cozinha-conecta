import { NextResponse } from 'next/server'
import type { NextRequest } from 'next/server'

const AUTH_COOKIE_NAME = 'accessToken'; 

const protectedRoutes = [
  '/', 
  '/admin',
  '/cozinha',
  '/historico',
  '/pedidos',
];

export function middleware(request: NextRequest) {
  const tokenCookie = request.cookies.get(AUTH_COOKIE_NAME);
  const { pathname } = request.nextUrl;

  const isProtectedRoute = protectedRoutes.some(route => 
    pathname === route || pathname.startsWith(`${route}/`)
  );

  if (isProtectedRoute && !tokenCookie) {
    return NextResponse.redirect(new URL('/login', request.url));
  }

  if (tokenCookie && pathname === '/login') {
    return NextResponse.redirect(new URL('/', request.url));
  }

  return NextResponse.next();
}