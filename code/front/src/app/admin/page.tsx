'use client'

import Link from 'next/link'
import { FaChair, FaBookOpen, FaUserPlus } from 'react-icons/fa'

export default function AdminDashboard() {
  const adminLinks = [
    {
      href: '/admin/mesas',
      title: 'Gerenciar Mesas',
      description: 'Adicione, edite ou remova as mesas do estabelecimento.',
      icon: <FaChair size={32} className="text-indigo-500" />,
    },
    {
      href: '/admin/cardapio',
      title: 'Gerenciar Cardápio',
      description: 'Atualize os itens, preços e descrições do cardápio.',
      icon: <FaBookOpen size={32} className="text-teal-500" />,
    },
    {
      href: '/admin/cadastro',
      title: 'Cadastrar Usuário',
      description: 'Crie contas para novos funcionários (gerentes, garçons, etc.).',
      icon: <FaUserPlus size={32} className="text-sky-500" />,
    },
  ]

  return (
    <div className="bg-[#f4f7f6] min-h-screen p-8 text-zinc-800 pt-24">
      <header className="mb-10">
        <h1 className="text-4xl font-bold text-gray-800">Painel Administrativo</h1>
        <p className="text-lg text-gray-600 mt-2">
          Acesse e gerencie as configurações do seu estabelecimento.
        </p>
      </header>

      <main>
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-8">
          {adminLinks.map((link) => (
            <Link
              key={link.href}
              href={link.href}
              className="group block bg-white rounded-xl shadow-lg p-6 hover:shadow-2xl hover:-translate-y-2 transition-all duration-300"
            >
              <div className="flex items-center gap-4 mb-4">
                <div className="bg-gray-100 p-3 rounded-full">
                    {link.icon}
                </div>
                <h2 className="text-2xl font-semibold text-gray-800 group-hover:text-indigo-600 transition-colors">
                  {link.title}
                </h2>
              </div>
              <p className="text-gray-600">{link.description}</p>
            </Link>
          ))}
        </div>
      </main>
    </div>
  )
}