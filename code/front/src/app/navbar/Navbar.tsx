'use client'

import { useState } from 'react'
import Image from 'next/image'
import Link from 'next/link'
import { useAuth } from '@/contexts/AuthContext'

export default function Navbar() {
  const { user, logout } = useAuth()
  const [menuOpen, setMenuOpen] = useState(false)

  const displayName = user?.username || 'Visitante'
  // const displayRole = user?.role
  //   ? user.role.charAt(0).toUpperCase() + user.role.slice(1).toLowerCase()
  //   : ''
    const displayRole = user?.role
    ? user.role === 'OWNER'
      ? 'Proprietário'
      : user.role === 'MANAGER'
        ? 'Gerente'
        : user.role === 'WAITER'
          ? 'Garçom'
          : user.role === 'CHEF'
            ? 'Cozinheiro'
            : ''
    : '';

  const closeMenu = () => setMenuOpen(false)

  const navLinks = [
    { href: '/', label: 'Home', show: true },
    { href: '/cozinha', label: 'Cozinha', show: user && ['OWNER', 'MANAGER', 'CHEF'].includes(user.role) },
    { href: '/pedido', label: 'Criar Pedido', show: user && ['OWNER', 'MANAGER', 'WAITER'].includes(user.role) },
    { href: '/garcom', label: 'Confirmar Entregas', show: user && ['OWNER', 'MANAGER', 'WAITER'].includes(user.role) },
    { href: '/historico', label: 'Histórico', show: user },
    { href: '/admin', label: 'Área restrita', show: user && ['OWNER', 'MANAGER'].includes(user.role) },
  ]

  return (
    <nav className="bg-[#69d287] text-white shadow-md fixed w-full top-0 z-50">
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div className="flex items-center h-16 justify-between">
          <div className="flex items-center space-x-2">
            <Link href="/" onClick={closeMenu}>
              <Image
                src="/images/logo.png"
                alt="Logo CozinhaConecta"
                width={50}
                height={50}
                priority
                onError={(e) => { e.currentTarget.src = 'https://placehold.co/50x50/69d287/FFFFFF?text=Logo' }}
              />
            </Link>
            <span className="font-medium">Olá, {displayName}</span>
          </div>

          {user && (
            <div className="flex-1 text-center font-bold text-xl hidden md:block">
              {displayRole}
            </div>
          )}

          {/* Menu Desktop */}
          <div className="hidden md:flex space-x-6 items-center">
            {navLinks.map(link => link.show && (
              <Link key={link.href} href={link.href} className="hover:text-gray-100 transition-colors">
                {link.label}
              </Link>
            ))}

            {user ? (
              <button
                onClick={logout}
                className="bg-red-500 px-3 py-1 rounded hover:bg-red-600 transition"
              >
                Sair
              </button>
            ) : (
              <Link href="/login" className="hover:text-gray-100 transition-colors">
                Login
              </Link>
            )}
          </div>

          {/* Botão Mobile */}
          <div className="md:hidden flex items-center">
            <button
              onClick={() => setMenuOpen(!menuOpen)}
              className="text-white focus:outline-none text-2xl"
            >
              {menuOpen ? '✖' : '☰'}
            </button>
          </div>
        </div>
      </div>

      {/* Menu Mobile */}
      {menuOpen && (
        <div className="md:hidden bg-[#5dbb78] px-4 pt-2 pb-4 space-y-2 absolute w-full">
          {navLinks.map(link => link.show && (
            <Link key={link.href} href={link.href} onClick={closeMenu} className="block hover:text-gray-100 py-2">
              {link.label}
            </Link>
          ))}
          
          {user ? (
            <button
              onClick={() => {
                logout()
                closeMenu()
              }}
              className="w-full text-left bg-red-500 px-3 py-2 mt-2 rounded hover:bg-red-600 transition"
            >
              Sair
            </button>
          ) : (
            <Link href="/login" onClick={closeMenu} className="block hover:text-gray-100 py-2">
              Login
            </Link>
          )}
        </div>
      )}
    </nav>
  )
}