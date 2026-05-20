"use client";

import { useAuth } from "@/contexts/AuthContext";
import Link from "next/link";
import {
  FaUserShield,
  FaClipboardList,
  FaPlusCircle,
  FaUtensils,
  FaConciergeBell,
  FaMoneyBillWave,
  FaComments,
} from "react-icons/fa";

const ActionCard = ({
  href,
  icon,
  title,
  description,
}: {
  href: string;
  icon: React.ReactNode;
  title: string;
  description: string;
}) => (
  <Link
    href={href}
    className="group block bg-white rounded-xl shadow-lg p-6 hover:shadow-2xl hover:-translate-y-2 transition-all duration-300"
  >
    <div className="flex items-center gap-4 mb-3">
      <div className="bg-gray-100 p-3 rounded-full text-brand-primary group-hover:bg-brand-primary group-hover:text-white transition-colors">
        {icon}
      </div>
      <h2 className="text-2xl font-semibold text-gray-800">{title}</h2>
    </div>
    <p className="text-gray-600">{description}</p>
  </Link>
);

export default function HomePage() {
  const { user, loading } = useAuth();

  if (loading || !user) {
    return (
      <main className="min-h-screen w-full bg-[#f4f7f6] flex justify-center items-center">
        <p className="text-gray-800 text-xl animate-pulse">
          Carregando informações...
        </p>
      </main>
    );
  }

  return (
    <main className="min-h-screen w-full bg-[#f4f7f6] text-zinc-800 p-8 pt-24">
      <div className="max-w-7xl mx-auto">
        <header className="mb-12">
          <h1 className="text-4xl md:text-5xl font-bold text-gray-800">
            Bem-vindo de volta,{" "}
            <span className="text-brand-primary">{user.username}</span>!
          </h1>
          <p className="text-lg text-gray-600 mt-2">
            Aqui estão os atalhos para suas tarefas mais comuns.
          </p>
        </header>

        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-8">
          {/* Ações Comuns para todos os usuários logados */}
          <ActionCard
            href="/historico"
            icon={<FaClipboardList size={24} />}
            title="Histórico"
            description="Consulte todos os pedidos realizados."
          />

          {/* Ações para Garçons, Gerentes e Proprietários */}
          {(user.role === "WAITER" ||
            user.role === "MANAGER" ||
            user.role === "OWNER") && (
            <ActionCard
              href="/pedido"
              icon={<FaPlusCircle size={24} />}
              title="Novo Pedido"
              description="Crie um novo pedido para uma mesa."
            />
          )}

          {/* Ações para Cozinheiros, Gerentes e Proprietários */}
          {(user.role === "CHEF" ||
            user.role === "MANAGER" ||
            user.role === "OWNER") && (
            <ActionCard
              href="/cozinha"
              icon={<FaUtensils size={24} />}
              title="Painel da Cozinha"
              description="Visualize e gerencie os pedidos em tempo real."
            />
          )}

          {/* Ações para Gerentes e Proprietários */}
          {(user.role === "MANAGER" || user.role === "OWNER") && (
            <ActionCard
              href="/admin"
              icon={<FaUserShield size={24} />}
              title="Painel Admin"
              description="Gerencie mesas, cardápio e usuários."
            />
          )}

          {/* Ações para Garçons, Gerentes e Proprietários */}
          {(user.role === "WAITER" ||
            user.role === "MANAGER" ||
            user.role === "OWNER") && (
            <ActionCard
              href="/fechamento"
              icon={<FaMoneyBillWave size={24} />}
              title="Fechar Mesa"
              description="Finalize pedidos e realize o fechamento da conta."
            />
          )}
          {/* Ações para Garçons, Gerentes e Proprietários */}
          {(user.role === "WAITER" ||
            user.role === "MANAGER" ||
            user.role === "OWNER") && (
            <ActionCard
              href="/garcom"
              icon={<FaConciergeBell size={24} />}
              title="Pedidos Prontos"
              description="Entregar e encerrar pedidos"
            />
          )}
          {(user.role === "WAITER" ||
            user.role === "MANAGER" ||
            user.role === "OWNER") && (
            <ActionCard
              href="/comunicacao/salao"
              icon={<FaComments size={24} />}
              title="Chat do Salão"
              description="Acompanhe e envie mensagens para a cozinha em tempo real."
            />
          )}
          {(user.role === "CHEF" ||
            user.role === "MANAGER" ||
            user.role === "OWNER") && (
            <ActionCard
              href="/comunicacao/cozinha"
              icon={<FaComments size={24} />}
              title="Chat da Cozinha"
              description="Acompanhe e envie mensagens para o salão em tempo real."
            />
          )}
        </div>
      </div>
    </main>
  );
}
