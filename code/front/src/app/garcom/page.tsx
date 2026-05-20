"use client";

import { useState, useEffect } from "react";
import { useAuth } from "@/contexts/AuthContext";
import { api } from "@/lib/api";
import { FaUser, FaConciergeBell, FaCheckCircle, FaClock } from 'react-icons/fa';

interface Pedido {
  id: string;
  nomeCliente: string;
  mesa: string;
  itens: { nome: string; quantidade: number; observacao?: string; modificadores?: string[] }[];
  status: string;
  dataHora: string;
  tempoDePreparo?: number;
  entregaConfirmada?: boolean;
  garcomEntrega?: string;
}

export default function GarcomPage() {
  const { user, loading } = useAuth();
  const [pedidos, setPedidos] = useState<Pedido[]>([]);
  const [fetchLoading, setFetchLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [confirmandoEntrega, setConfirmandoEntrega] = useState<string | null>(null);
  

  useEffect(() => {
    if (!user) {
      setFetchLoading(false);
      return;
    }

    const fetchPedidos = async () => {
      setFetchLoading(true);
      setError(null);
      try {
        const data = await api.get<Pedido[]>("/api/pedidos");
        const pedidosProntos = data.filter(p => p.status === 'PRONTO' && !p.entregaConfirmada);
        setPedidos(pedidosProntos);
      } catch (err: any) {
        setError(err.message || "Erro desconhecido ao buscar pedidos.");
      } finally {
        setFetchLoading(false);
      }
    };

    fetchPedidos();
    
    const interval = setInterval(fetchPedidos, 300000);
    return () => clearInterval(interval);
  }, [user]);

const confirmarEntrega = async (pedidoId: string) => {
  if (!user || !user.name) {
    alert("Erro: Usuário não identificado. Por favor, faça login novamente.");
    return;
  }

  setConfirmandoEntrega(pedidoId);
  setError(null);

  try {
    await api.patch(`/api/pedidos/${pedidoId}/confirmar-entrega`, {
      garcomId: user.name
    });
    
    setPedidos(prev => prev.filter(p => p.id !== pedidoId));
    alert("Entrega confirmada com sucesso!");
  } catch (err: any) {
    const errorMessage = err.response?.data?.message || err.message || "Erro ao confirmar entrega";
    setError(errorMessage);
    alert("Erro ao confirmar entrega: " + errorMessage);
  } finally {
    setConfirmandoEntrega(null);
  }
};

  const formatarTempo = (segundos?: number) => {
    if (segundos === undefined) return null;
    const minutos = Math.floor(segundos / 60);
    const segs = segundos % 60;
    return `${minutos}min ${segs}s`;
  };

  if (loading) {
    return (
      <main className="min-h-screen w-full bg-[#f4f7f6] flex justify-center items-center">
        <p className="text-gray-800 text-xl">A carregar...</p>
      </main>
    );
  }

  if (!user) {
    return (
      <main className="min-h-screen w-full bg-[#f4f7f6] flex justify-center items-center">
        <p className="text-gray-800 text-xl">Acesso negado. Por favor, faça login.</p>
      </main>
    );
  }

  return (

    <main className="min-h-screen w-full bg-[#f4f7f6] text-zinc-800 p-8 pt-24">
      <div className="max-w-7xl mx-auto">
        <header className="mb-10">
          <h1 className="text-4xl font-bold text-gray-800">Painel do Garçom</h1>
          <p className="text-lg text-gray-600 mt-2">
            Pedidos prontos aguardando entrega
          </p>
        </header>

        <div className="space-y-6">
          {fetchLoading && <p className="text-center text-gray-600">Carregando pedidos...</p>}
          {error && <p className="text-center text-red-600">{error}</p>}
          {!fetchLoading && pedidos.length === 0 && (
            <div className="text-center text-gray-500 py-20 bg-white rounded-xl shadow-sm">
              <FaConciergeBell className="mx-auto text-5xl mb-4 text-gray-300" />
              <p className="text-xl">Nenhum pedido pronto aguardando entrega</p>
            </div>
          )}

          {!fetchLoading && pedidos.map((pedido) => (
            <div key={pedido.id} className="bg-white rounded-xl shadow-lg p-6 transition-shadow hover:shadow-2xl">
              <div className="flex flex-col sm:flex-row justify-between sm:items-start gap-4 mb-4">
                <h2 className="text-2xl font-bold text-gray-800">Mesa {pedido.mesa}</h2>
                <span className="px-3 py-1 text-sm font-bold rounded-full border bg-orange-100 text-orange-800 border-orange-300">
                  PRONTO
                </span>
              </div>

              <div className="flex flex-wrap gap-x-6 gap-y-2 text-gray-600 mb-4">
                <div className="flex items-center gap-2">
                  <FaUser className="text-gray-400" /> 
                  <strong>Cliente:</strong> {pedido.nomeCliente}
                </div>

                {pedido.tempoDePreparo && (
                  <div className="flex items-center gap-2">
                    <FaClock className="text-green-500" /> 
                    <strong>Tempo de Preparo:</strong> 
                    <span className="text-green-600 font-semibold">{formatarTempo(pedido.tempoDePreparo)}</span>
                  </div>
                )}
              </div>

              <div className="border-t border-gray-200 pt-4 mb-4">
                <h3 className="font-semibold text-gray-700 mb-2">Itens do Pedido:</h3>
                <div className="space-y-2">
                  {pedido.itens.map((item, idx) => (
                    <div key={idx} className="flex flex-col text-gray-600">
                      <div className="flex justify-between">
                        <span className="font-medium">{item.nome}</span>
                        <span className="font-bold text-gray-800">x{item.quantidade}</span>
                      </div>
                      {item.observacao && (
                        <span className="text-sm text-gray-500 italic ml-4">Obs: {item.observacao}</span>
                      )}
                      {item.modificadores && item.modificadores.length > 0 && (
                        <span className="text-sm text-blue-600 ml-4">
                          + {item.modificadores.join(', ')}
                        </span>
                      )}
                    </div>
                  ))}
                </div>
              </div>

              <button
                onClick={() => confirmarEntrega(pedido.id)}
                disabled={confirmandoEntrega === pedido.id}
                className="w-full bg-green-600 text-white py-3 rounded-lg hover:bg-green-700 disabled:bg-gray-400 disabled:cursor-not-allowed transition-all font-semibold flex items-center justify-center gap-2"
              >
                {confirmandoEntrega === pedido.id ? (
                  <>Confirmando...</>
                ) : (
                  <>
                    <FaCheckCircle /> Confirmar Entrega
                  </>
                )}
              </button>
            </div>
          ))}
        </div>
      </div>
    </main>

  );

}