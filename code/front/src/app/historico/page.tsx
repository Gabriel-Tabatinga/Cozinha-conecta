"use client";

import { useState, useEffect } from "react";
import { useAuth } from "@/contexts/AuthContext";
import { api } from "@/lib/api";
// Adicionado FaChevronLeft e FaChevronRight para os botões de paginação
import { FaUser, FaCalendarAlt, FaTag, FaClipboardList, FaChevronLeft, FaChevronRight, FaClock, FaCheckCircle } from 'react-icons/fa';

interface Pedido {
  id: string;
  nomeCliente: string;
  mesa: string;
  itens: { nome: string; quantidade: number }[];
  status: string;
  dataHora: string;
  tempoDePreparo?: number;
  entregaConfirmada?: boolean;
  garcomEntrega?: string;
}

interface Mesa {
  id: string;
  numero: string;
  status: string;
}

function useMesas() {
  const [mesas, setMesas] = useState<Mesa[]>([]);
  useEffect(() => {
    api.get<Mesa[]>("/api/mesas")
      .then(response => setMesas(response))
      .catch(err => console.error("Erro ao buscar mesas:", err));
  }, []);
  return mesas;
}

export default function HistoricoPedidos() {
  const { user, loading } = useAuth();
  const [pedidos, setPedidos] = useState<Pedido[]>([]);
  const [fetchLoading, setFetchLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [mesaSelecionada, setMesaSelecionada] = useState("");
  const [statusSelecionado, setStatusSelecionado] = useState("");

  // --- NOVO ESTADO PARA PAGINAÇÃO ---
  const [currentPage, setCurrentPage] = useState(1);
  const itemsPerPage = 10; // Limite de 20 pedidos por página
  // --- FIM DO NOVO ESTADO ---

  const mesas = useMesas();

  const statusStyles: Record<string, { bg: string; text: string; border: string }> = {
    CRIADO: { bg: 'bg-blue-100', text: 'text-blue-800', border: 'border-blue-300' },
    EM_PREPARO: { bg: 'bg-yellow-100', text: 'text-yellow-800', border: 'border-yellow-300' },
    PRONTO: { bg: 'bg-orange-100', text: 'text-orange-800', border: 'border-orange-300' },
    FINALIZADO: { bg: 'bg-green-100', text: 'text-green-800', border: 'border-green-300' },
    CANCELADO: { bg: 'bg-red-100', text: 'text-red-800', border: 'border-red-300' },
    default: { bg: 'bg-gray-100', text: 'text-gray-800', border: 'border-gray-300' },
  };

  const statusesDisponiveis = Object.keys(statusStyles).filter(key => key !== 'default');

  useEffect(() => {
    if (!user) {
      setFetchLoading(false);
      return;
    }

    const fetchPedidos = async () => {
      setFetchLoading(true);
      setError(null);
      try {
        const response = await api.get<Pedido[]>("/api/pedidos");
        setPedidos(response);
      } catch (err: any) {
        setError(err.message || "Erro desconhecido ao buscar pedidos.");
      } finally {
        setFetchLoading(false);
      }
    };

    fetchPedidos();
  }, [user]);

  // --- NOVO EFFECT PARA RESETAR A PÁGINA ---
  // Reseta para a página 1 sempre que os filtros mudarem
  useEffect(() => {
    setCurrentPage(1);
  }, [mesaSelecionada, statusSelecionado]);
  // --- FIM DO NOVO EFFECT ---

  if (loading) {
    return <main className="min-h-screen w-full bg-[#f4f7f6] flex justify-center items-center"><p className="text-gray-800 text-xl">A carregar...</p></main>;
  }

  if (!user) {
    return <main className="min-h-screen w-full bg-[#f4f7f6] flex justify-center items-center"><p className="text-gray-800 text-xl">Acesso negado.</p></main>;
  }

  const pedidosFiltrados = pedidos.filter(pedido => {
    const filtroMesaOk = !mesaSelecionada || pedido.mesa === mesaSelecionada;
    const filtroStatusOk = !statusSelecionado || pedido.status === statusSelecionado;
    return filtroMesaOk && filtroStatusOk;
  });

  // --- LÓGICA DE PAGINAÇÃO ---
  const totalPedidos = pedidosFiltrados.length;
  const totalPages = Math.ceil(totalPedidos / itemsPerPage);

  const indexOfLastItem = currentPage * itemsPerPage;
  const indexOfFirstItem = indexOfLastItem - itemsPerPage;

  // 'currentPedidos' são os pedidos a serem exibidos na página atual
  const currentPedidos = pedidosFiltrados.slice(indexOfFirstItem, indexOfLastItem);

  // Funções para mudar de página
  const handlePrevPage = () => {
    setCurrentPage((prev) => Math.max(prev - 1, 1));
  };

  const handleNextPage = () => {
    setCurrentPage((prev) => Math.min(prev + 1, totalPages));
  };
  // --- FIM DA LÓGICA DE PAGINAÇÃO ---

  return (
    <main className="min-h-screen w-full bg-[#f4f7f6] text-zinc-800 p-8 pt-24">
      <div className="max-w-7xl mx-auto">
        <header className="mb-10">
          <h1 className="text-4xl font-bold text-gray-800">Histórico de Pedidos</h1>
          <p className="text-lg text-gray-600 mt-2">
            Consulte e filtre todos os pedidos realizados no sistema.
          </p>
        </header>

        {/* Painel de Filtros */}
        <div className="bg-white p-6 rounded-xl shadow-md mb-8 flex flex-wrap gap-6 items-center">
          <div className="flex-1 min-w-[250px]">
            <label htmlFor="filtro-mesa" className="block text-sm font-medium text-gray-700 mb-1">Filtrar por Mesa</label>
            <select
              id="filtro-mesa"
              value={mesaSelecionada}
              onChange={(e) => setMesaSelecionada(e.target.value)}
              className="w-full border-gray-300 rounded-lg shadow-sm focus:ring-indigo-500 focus:border-indigo-500"
            >
              <option value="">Todas as mesas</option>
              {mesas.map((mesa) => (
                <option key={mesa.id} value={mesa.numero}>Mesa {mesa.numero}</option>
              ))}
            </select>
          </div>
          <div className="flex-1 min-w-[250px]">
            <label htmlFor="filtro-status" className="block text-sm font-medium text-gray-700 mb-1">Filtrar por Status</label>
            <select
              id="filtro-status"
              value={statusSelecionado}
              onChange={(e) => setStatusSelecionado(e.target.value)}
              className="w-full border-gray-300 rounded-lg shadow-sm focus:ring-indigo-500 focus:border-indigo-500"
            >
              <option value="">Todos os status</option>
              {statusesDisponiveis.map((status) => (
                <option key={status} value={status}>{status.replace('_', ' ')}</option>
              ))}
            </select>
          </div>
        </div>

        {/* Lista de Pedidos */}
        <div className="space-y-6">
          {fetchLoading && <p className="text-center text-gray-600">Carregando pedidos...</p>}
          {error && <p className="text-center text-red-600">{error}</p>}

          {/* A mensagem de "Nenhum pedido" agora usa pedidosFiltrados.length para checar o total, não apenas a página atual */}
          {!fetchLoading && !error && pedidosFiltrados.length === 0 && (
            <div className="text-center text-gray-500 py-20 bg-white rounded-xl shadow-sm">
              <FaClipboardList className="mx-auto text-5xl mb-4 text-gray-300" />
              Nenhum pedido encontrado para os filtros selecionados.
            </div>
          )}

          {/* --- MAPA ATUALIZADO --- */}
          {/* Mapeia 'currentPedidos' (pedidos da página atual) em vez de 'pedidosFiltrados' (todos) */}
          {!fetchLoading && currentPedidos.map((pedido) => {
            const style = statusStyles[pedido.status] || statusStyles.default;
            const formatarTempo = (segundos?: number) => {
              if (segundos === undefined || segundos === null) return null;
              const minutos = Math.floor(segundos / 60);
              const segs = segundos % 60;
              return `${minutos}min ${segs}s`;
            };
            
            return (
              <div key={pedido.id} className="bg-white rounded-xl shadow-lg p-6 transition-shadow hover:shadow-2xl">
                <div className="flex flex-col sm:flex-row justify-between sm:items-start gap-4 mb-4">
                  <h2 className="text-2xl font-bold text-gray-800">Mesa {pedido.mesa}</h2>
                  <span className={`px-3 py-1 text-sm font-bold rounded-full border ${style.bg} ${style.text} ${style.border}`}>
                    {pedido.status.replace('_', ' ')}
                  </span>
                </div>

                <div className="flex flex-wrap gap-x-6 gap-y-2 text-gray-600 mb-4">
                  <div className="flex items-center gap-2">
                    <FaUser className="text-gray-400" /> <strong>Cliente:</strong> {pedido.nomeCliente}
                  </div>
                  <div className="flex items-center gap-2">
                    <FaCalendarAlt className="text-gray-400" /> <strong>Data:</strong> {new Intl.DateTimeFormat("pt-BR", { dateStyle: "short", timeStyle: "short" }).format(new Date(pedido.dataHora))}
                  </div>
                  {pedido.tempoDePreparo && (
                    <div className="flex items-center gap-2">
                      <FaClock className="text-green-500" /> 
                      <strong>Tempo de Preparo:</strong> 
                      <span className="text-green-600 font-semibold">{formatarTempo(pedido.tempoDePreparo)}</span>
                    </div>
                  )}
                  {pedido.entregaConfirmada && (
                    <div className="flex items-center gap-2">
                      <FaCheckCircle className="text-green-500" /> 
                      <strong>Entrega Confirmada por:</strong> 
                      <span className="text-green-600">{pedido.garcomEntrega}</span>
                    </div>
                  )}
                </div>

                <div className="border-t border-gray-200 pt-4">
                  <h3 className="font-semibold text-gray-700 mb-2">Itens do Pedido:</h3>
                  <div className="space-y-1">
                    {pedido.itens.map((item, idx) => (
                      <div key={idx} className="text-gray-600">
                        <span className="font-medium text-gray-800">{item.quantidade}x</span> {item.nome}
                      </div>
                    ))}
                  </div>
                </div>
              </div>
            )
          })}
        </div>

        {/* --- NOVOS CONTROLES DE PAGINAÇÃO --- */}
        {totalPages > 1 && (
          <div className="mt-10 flex justify-center items-center gap-4">
            <button
              onClick={handlePrevPage}
              disabled={currentPage === 1}
              className="flex items-center justify-center p-2 rounded-lg bg-white shadow-md text-gray-700 hover:bg-gray-100 disabled:opacity-50 disabled:cursor-not-allowed transition-colors"
            >
              <FaChevronLeft />
              <span className="ml-2 hidden sm:inline">Anterior</span>
            </button>

            <span className="text-gray-700 font-medium">
              Página {currentPage} de {totalPages}
            </span>

            <button
              onClick={handleNextPage}
              disabled={currentPage === totalPages}
              className="flex items-center justify-center p-2 rounded-lg bg-white shadow-md text-gray-700 hover:bg-gray-100 disabled:opacity-50 disabled:cursor-not-allowed transition-colors"
            >
              <span className="mr-2 hidden sm:inline">Próxima</span>
              <FaChevronRight />
            </button>
          </div>
        )}
        {/* --- FIM DOS CONTROLES DE PAGINAÇÃO --- */}

      </div>
    </main>
  );
}