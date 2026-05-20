'use client';

import { useState, useEffect } from 'react';
import { FaCheck, FaTimes, FaConciergeBell, FaClock } from 'react-icons/fa';

interface Pedido {
  id: string;
  mesa: string;
  itens: { nome: string; quantidade: number; observacao?: string; modificadores?: string[] }[];
  status: string;
  dataHora: string;
  tempoDePreparo?: number;
  entregaConfirmada?: boolean;
  garcomEntrega?: string;
}

interface PedidoCardProps {
  pedido: Pedido;
  onUpdateStatus: (id: string, status: 'EM_PREPARO' | 'CANCELADO' | 'PRONTO') => void;
  accentColor: string; // ex: 'border-orange-400'
}

const formatTimeElapsed = (startTime: Date): string => {
    const seconds = Math.floor((new Date().getTime() - startTime.getTime()) / 1000);
    if (seconds < 60) return `${seconds}s`;
    const minutes = Math.floor(seconds / 60);
    const remainingSeconds = seconds % 60;
    return `${minutes}m ${remainingSeconds}s`;
};

export function PedidoCard({ pedido, onUpdateStatus, accentColor }: PedidoCardProps) {
  const [tempoDecorrido, setTempoDecorrido] = useState(() => formatTimeElapsed(new Date(pedido.dataHora)));

  useEffect(() => {
    const timer = setInterval(() => {
      setTempoDecorrido(formatTimeElapsed(new Date(pedido.dataHora)));
    }, 1000);
    return () => clearInterval(timer);
  }, [pedido.dataHora]);


  return (
    // CARD ALTERADO: Fundo branco, sombra, cantos arredondados
    <div className={`bg-white rounded-xl shadow-lg p-5 flex flex-col border-l-4 ${accentColor} transition-shadow hover:shadow-2xl`}>
      {/* CABEÇALHO ALTERADO: Cores de texto para tema claro */}
      <div className="flex justify-between items-center mb-3">
        <h3 className="text-4xl font-extrabold text-gray-800">Mesa {pedido.mesa}</h3>
        <div className="flex items-center gap-2 text-gray-700 font-semibold bg-gray-100 px-3 py-1 rounded-full">
            <FaClock className="text-gray-500" />
            <span>{tempoDecorrido}</span>
        </div>
      </div>
      
      {/* LISTA DE ITENS ALTERADA: Cores de texto */}
      <div className="border-t border-gray-200 my-2"></div>
      <ul className="space-y-2 flex-grow mb-4 text-gray-600">
  {pedido.itens.map((item, index) => (
    <li key={index} className="flex flex-col gap-1 border-b pb-1">
      <span>
        <span className="font-bold text-lg text-gray-800">{item.quantidade}x</span> {item.nome}
      </span>

      {/* Observação */}
      {item.observacao && (
        <span className="text-sm text-gray-500">Observação: {item.observacao}</span>
      )}

      {/* Modificadores */}
      {item.modificadores && item.modificadores.length > 0 && (
        <span className="text-sm text-gray-500">
          Modificadores: {item.modificadores.join(', ')}
        </span>
      )}
    </li>
  ))}
</ul>

      
      {/* AÇÕES (Botões não precisam de muitas alterações) */}
      <div className="mt-auto">
        {pedido.status === 'CRIADO' && (
          <div className="grid grid-cols-2 gap-3">
            <button
              onClick={() => onUpdateStatus(pedido.id, 'CANCELADO')}
              className="flex items-center justify-center gap-2 py-2 bg-red-600 text-white font-bold rounded-md hover:bg-red-700 transition-colors"
            >
              <FaTimes /> Recusar
            </button>
            <button
              onClick={() => onUpdateStatus(pedido.id, 'EM_PREPARO')}
              className="flex items-center justify-center gap-2 py-2 bg-green-500 text-white font-bold rounded-md hover:opacity-90 transition-opacity"
            >
              <FaCheck /> Aceitar
            </button>
          </div>
        )}
        {pedido.status === 'EM_PREPARO' && (
          <button
            onClick={() => onUpdateStatus(pedido.id, 'PRONTO')}
            className="flex items-center justify-center gap-2 w-full py-3 bg-sky-500 text-white font-bold rounded-md hover:bg-sky-600 transition-colors"
          >
            <FaConciergeBell /> Marcar como Pronto
          </button>
        )}
      </div>
    </div>
  );
}