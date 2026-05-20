"use client";

import { useState, useEffect } from 'react';
import { useAuth } from '@/contexts/AuthContext';
import { api } from '@/lib/api';
import { Client } from '@stomp/stompjs';
import SockJS from 'sockjs-client';
import { PedidoCard } from '@/components/PedidoCard';
import { FaClipboardList } from 'react-icons/fa';

type StatusPedido = 'CRIADO' | 'EM_PREPARO' | 'PRONTO' | 'FINALIZADO' | 'CANCELADO';

interface Pedido {
  id: string;
  mesa: string;
  itens: { nome: string; quantidade: number,
    observacao?: string;
    modificadores?: string[];}[];
  status: StatusPedido;
  dataHora: string;
}

export default function CozinhaPage() {
  const { user, loading: authLoading } = useAuth();
  const [todosOsPedidos, setTodosOsPedidos] = useState<Pedido[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    if (!user) {
      setLoading(false);
      return;
    }

    const fetchInitialPedidos = async () => {
      try {
        const pedidosDaApi = await api.get<Pedido[]>('/api/pedidos');
        setTodosOsPedidos(pedidosDaApi.filter(p => p.status === 'CRIADO' || p.status === 'EM_PREPARO').sort((a, b) => new Date(a.dataHora).getTime() - new Date(b.dataHora).getTime()));
        setError(null);
      } catch (err: any) {
        setError(err.message || 'Falha ao buscar pedidos iniciais.');
        console.error(err);
      } finally {
        setLoading(false);
      }
    };

    fetchInitialPedidos();

    const client = new Client({
        webSocketFactory: () => new SockJS('http://localhost:9090/ws'),
        reconnectDelay: 5000,
        onConnect: () => {
          console.log('Conectado ao WebSocket via STOMP!');
          client.subscribe('/topic/cozinha', (message) => {
            const pedidoAtualizado = JSON.parse(message.body) as Pedido;
  
            setTodosOsPedidos(prevPedidos => {
              const index = prevPedidos.findIndex(p => p.id === pedidoAtualizado.id);
              if (index !== -1) {
                if (['PRONTO', 'FINALIZADO', 'CANCELADO'].includes(pedidoAtualizado.status)) {
                  return prevPedidos.filter(p => p.id !== pedidoAtualizado.id);
                }
                const novosPedidos = [...prevPedidos];
                novosPedidos[index] = pedidoAtualizado;
                return novosPedidos.sort((a, b) => new Date(a.dataHora).getTime() - new Date(b.dataHora).getTime());
              }
              if (pedidoAtualizado.status === 'CRIADO' || pedidoAtualizado.status === 'EM_PREPARO') {
                return [...prevPedidos, pedidoAtualizado].sort((a, b) => new Date(a.dataHora).getTime() - new Date(b.dataHora).getTime());
              }
              return prevPedidos;
            });
          });
        },
        onStompError: (frame) => {
          console.error('Broker reported error: ' + frame.headers['message']);
          setError("Erro na comunicação em tempo real.");
        },
      });

    client.activate();

    return () => {
      client.deactivate();
    };
  }, [user]);

  const handleUpdateStatus = async (pedidoId: string, novoStatus: 'EM_PREPARO' | 'CANCELADO' | 'PRONTO') => {
    try {
      await api.patch(`/api/pedidos/${pedidoId}/status`, { status: novoStatus });
    } catch (err: any) {
      console.error('Falha ao atualizar status:', err);
      alert(`Erro ao atualizar o pedido.`);
    }
  };


  if (authLoading || loading) {
    return <div className="min-h-screen w-full bg-[#f4f7f6] flex justify-center items-center"><p className="text-gray-800 text-xl">A carregar...</p></div>;
  }

  if (!user) {
    return <div className="min-h-screen w-full bg-[#f4f7f6] flex justify-center items-center"><p className="text-gray-800 text-xl">Acesso negado.</p></div>;
  }

  const pedidosParaConfirmar = todosOsPedidos.filter(p => p.status === 'CRIADO');
  const pedidosEmPreparo = todosOsPedidos.filter(p => p.status === 'EM_PREPARO');

  return (
    <main className="min-h-screen w-full bg-[#f4f7f6] text-zinc-800 p-8 pt-24">
      <div className="max-w-7xl mx-auto">
        <header className="mb-10">
            <h1 className="text-4xl font-bold text-gray-800">Painel da Cozinha</h1>
            <p className="text-lg text-gray-600 mt-2">
              Gerencie os pedidos em tempo real.
            </p>
        </header>

        {error && <div className="bg-red-100 border border-red-400 text-red-700 p-4 rounded-lg text-center mb-6">{error}</div>}

        <div className="grid grid-cols-1 lg:grid-cols-2 gap-8">

          {/* Coluna 1: Pedidos para Confirmar */}
          <section>
            <div className="flex items-center gap-4 mb-4">
                <h2 className="text-2xl font-bold text-gray-700">Aguardando Confirmação</h2>
                <span className="bg-orange-400 text-white text-base font-bold w-8 h-8 flex items-center justify-center rounded-full">
                  {pedidosParaConfirmar.length}
                </span>
            </div>
            <div className="space-y-6">
              {pedidosParaConfirmar.length === 0 ? (
                <div className="text-center text-gray-500 py-20 bg-white rounded-xl shadow-sm">
                  <FaClipboardList className="mx-auto text-5xl mb-4 text-gray-300" />
                  Nenhum pedido novo.
                </div>
              ) : (
                pedidosParaConfirmar.map(pedido => (
                  <PedidoCard 
                    key={pedido.id} 
                    pedido={pedido} 
                    onUpdateStatus={handleUpdateStatus} 
                    accentColor="border-orange-400"
                  />
                ))
              )}
            </div>
          </section>

          {/* Coluna 2: Pedidos em Preparo */}
          <section>
            <div className="flex items-center gap-4 mb-4">
                <h2 className="text-2xl font-bold text-gray-700">Em Preparo</h2>
                <span className="bg-sky-400 text-white text-base font-bold w-8 h-8 flex items-center justify-center rounded-full">
                  {pedidosEmPreparo.length}
                </span>
            </div>
            <div className="space-y-6">
              {pedidosEmPreparo.length === 0 ? (
                <div className="text-center text-gray-500 py-20 bg-white rounded-xl shadow-sm">
                  <FaClipboardList className="mx-auto text-5xl mb-4 text-gray-300" />
                  Nenhum pedido em preparo.
                </div>
              ) : (
                pedidosEmPreparo.map(pedido => (
                  <PedidoCard 
                    key={pedido.id} 
                    pedido={pedido} 
                    onUpdateStatus={handleUpdateStatus} 
                    accentColor="border-sky-400"
                  />
                ))
              )}
            </div>
          </section>

        </div>
      </div>
    </main>
  );
}