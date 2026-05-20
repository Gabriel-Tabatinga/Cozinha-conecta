'use client';

import { useState, FormEvent } from 'react';
import { useRouter, useSearchParams } from 'next/navigation';
import { useAuth } from '@/contexts/AuthContext';
import Image from 'next/image';
import { FaUser, FaLock } from 'react-icons/fa';

export default function LoginPage() {
  const { login } = useAuth();
  const router = useRouter();
  const searchParams = useSearchParams();
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState(false);

  const handleSubmit = async (event: FormEvent) => {
    event.preventDefault();
    setLoading(true);
    setError(null);
    try {
      await login(username, password);
      const from = searchParams.get('from') || '/';
      router.push(from);
    } catch (err: any) {
      const msg = err?.message || 'Credenciais inválidas ou falha na conexão.';
      setError(msg);
    } finally {
      setLoading(false);
    }
  };

  return (
    <main className="min-h-screen grid grid-cols-1 lg:grid-cols-2">
      {/* Lado Esquerdo - Visual (visível apenas em telas grandes) */}
      <div className="relative hidden lg:flex flex-col justify-end p-12 bg-cover bg-center" style={{ backgroundImage: "url('/images/background_login.avif')" }}>
        {/* Overlay escuro para legibilidade */}
        <div className="absolute inset-0 bg-gradient-to-t from-brand-dark via-black/70 to-transparent"></div>
        
        <div className="relative z-10 text-white">
          <h1 className="text-5xl font-bold">CozinhaConecta</h1>
          <p className="mt-4 text-xl text-gray-300">
            Conectando sabores, agilizando processos.
          </p>
        </div>
      </div>

      {/* Lado Direito - Formulário */}
      <div className="bg-white flex flex-col justify-center items-center p-8">
        <div className="w-full max-w-sm space-y-8">
          <div className="text-center">
            <Image
              src="/images/logo.png"
              alt="Logo CozinhaConecta"
              width={80}
              height={80}
              priority
              className="mx-auto"
            />
            <h2 className="mt-6 text-3xl font-bold text-gray-900">
              Faça seu login
            </h2>
            <p className="mt-2 text-sm text-gray-600">
              Entre para gerenciar seus pedidos.
            </p>
          </div>

          <form onSubmit={handleSubmit} className="space-y-6">
            <div>
              <div className="relative">
                <span className="absolute inset-y-0 left-0 flex items-center pl-3">
                  <FaUser className="h-5 w-5 text-gray-400" />
                </span>
                <input
                  id="username"
                  type="text"
                  required
                  autoComplete="username"
                  value={username}
                  onChange={(e) => setUsername(e.target.value)}
                  className="w-full pl-10 pr-3 py-3 bg-gray-50 border text-gray-900 border-gray-300 rounded-lg shadow-sm placeholder-gray-400 focus:outline-none focus:ring-2 focus:ring-brand-primary focus:border-transparent transition"
                  placeholder="Nome de usuário"
                />
              </div>
            </div>

            <div>
              <div className="relative">
                <span className="absolute inset-y-0 left-0 flex items-center pl-3">
                  <FaLock className="h-5 w-5 text-gray-400" />
                </span>
                <input
                  id="password"
                  type="password"
                  required
                  autoComplete="current-password"
                  value={password}
                  onChange={(e) => setPassword(e.target.value)}
                  className="w-full pl-10 pr-3 py-3 bg-gray-50 border text-gray-900 border-gray-300 rounded-lg shadow-sm placeholder-gray-400 focus:outline-none focus:ring-2 focus:ring-brand-primary focus:border-transparent transition"
                  placeholder="Senha"
                />
              </div>
            </div>

            {error && (
              <div className="bg-red-100 border-l-4 border-red-500 text-red-700 p-4 rounded-md text-sm">
                {error}
              </div>
            )}

            <div>
                          <button
              type="submit"
              disabled={loading}
              className="w-full flex justify-center py-3 px-4 border border-transparent rounded-lg text-md font-semibold text-white bg-[#69d287] hover:bg-[#5dbb78] focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-primary disabled:bg-gray-400 disabled:cursor-not-allowed transition-all"
            >
                {loading ? (
                  <svg className="animate-spin h-5 w-5 text-white" xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24">
                    <circle className="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" strokeWidth="4"></circle>
                    <path className="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"></path>
                  </svg>
                ) : 'Entrar'}
              </button>
            </div>
          </form>
        </div>
      </div>
    </main>
  );
}