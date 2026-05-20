"use client";

import { useEffect, useRef, useState } from "react";
import { api, openSSE } from "@/lib/api";
import { useAuth } from "@/contexts/AuthContext";

type Mensagem = {
  id: string;
  remetente: string;
  conteudo: string;
  horario: string;
};

const CANAL = "cozinha-salao";

export default function SalaoPage() {
  const { user } = useAuth();
  const meuNome = user?.name || user?.username || "Garçom";

  const [mensagens, setMensagens] = useState<Mensagem[]>([]);
  const [mensagem, setMensagem] = useState("");
  const mensagensEndRef = useRef<HTMLDivElement | null>(null);
  const esRef = useRef<EventSource | null>(null);
  const seenIds = useRef<Set<string>>(new Set());

  useEffect(() => {
    if (!user) return;

    let cleanupFn: (() => void) | undefined;
    let closed = false;

    const connect = async () => {
      try {
        const historico = await api.get<Mensagem[]>(
          `/api/mensagens/historico?canal=${encodeURIComponent(CANAL)}&limit=50`
        );
        if (closed) return;
        historico.forEach((m) => seenIds.current.add(m.id));
        setMensagens(historico);
      } catch (e) {
        console.error("Falha ao carregar histórico:", e);
      }

      // 2) Conecta SSE para mensagens em tempo real
      const es = openSSE(
        `/api/mensagens/stream?canal=${encodeURIComponent(CANAL)}`
      );

      const onMsg = (e: MessageEvent) => {
        const data = JSON.parse(e.data) as Mensagem;
        if (seenIds.current.has(data.id)) return;
        seenIds.current.add(data.id);
        setMensagens((prev) => [...prev, data]);
      };

      es.addEventListener("mensagem", onMsg as any);
      es.onerror = () => {
      };

      esRef.current = es;

      cleanupFn = () => {
        es.removeEventListener("mensagem", onMsg as any);
        es.close();
        esRef.current = null;
      };
    };

    connect();

    return () => {
      closed = true;
      if (cleanupFn) cleanupFn();
    };
  }, [user]);

  useEffect(() => {
    mensagensEndRef.current?.scrollIntoView({ behavior: "smooth" });
  }, [mensagens]);

  const enviarMensagem = async () => {
    if (!mensagem.trim()) return;
    await api.post<unknown, { canal: string; conteudo: string }>(
      "/api/mensagens",
      {
        canal: CANAL,
        conteudo: mensagem,
      }
    );
    setMensagem("");
  };

  const formatHora = (iso: string) =>
    new Date(iso).toLocaleTimeString([], {
      hour: "2-digit",
      minute: "2-digit",
    });

  return (
    <div className="flex flex-col items-center justify-center min-h-screen p-4 bg-gray-50">
      <div className="w-full max-w-2xl bg-white rounded-2xl shadow-lg flex flex-col h-[80vh] overflow-hidden border border-gray-300">
        <div className="bg-white text-[#0870ff] text-lg font-semibold p-4 border-b border-gray-300 flex justify-between items-center rounded-t-2xl">
          <span>💬 Comunicação - Salão</span>
          <span className="text-sm text-gray-500 opacity-80">Online</span>
        </div>

        <div className="flex-1 overflow-y-auto p-4 space-y-3 scrollbar-thin scrollbar-thumb-[#0870ff]/60 scrollbar-track-gray-100">
          {mensagens.map((m) => (
            <div
              key={m.id}
              className={`flex ${
                m.remetente === meuNome ? "justify-end" : "justify-start"
              }`}
            >
              <div
                className={`max-w-[75%] px-4 py-2 rounded-2xl shadow break-words ${
                  m.remetente === meuNome
                    ? "bg-[#0870ff] text-white rounded-br-none"
                    : "bg-gray-100 text-gray-800 rounded-bl-none"
                }`}
              >
                <div className="text-sm font-semibold opacity-80">
                  {m.remetente}
                </div>
                <div className="text-base">{m.conteudo}</div>
                <div className="text-xs text-gray-500 text-right mt-1">
                  {formatHora(m.horario)}
                </div>
              </div>
            </div>
          ))}
          <div ref={mensagensEndRef} />
        </div>

        <div className="p-3 border-t border-gray-300 bg-white flex items-center gap-3 rounded-b-2xl">
          <input
            type="text"
            placeholder="Digite sua mensagem..."
            className="flex-1 bg-gray-100 border border-gray-300 rounded-xl px-4 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-[#0870ff] text-gray-800"
            value={mensagem}
            onChange={(e) => setMensagem(e.target.value)}
            onKeyDown={(e) => e.key === "Enter" && enviarMensagem()}
          />
          <button
            onClick={enviarMensagem}
            className="bg-[#0870ff] hover:bg-[#005ad6] transition-all px-5 py-2 rounded-xl text-white font-medium shadow-md"
          >
            Enviar
          </button>
        </div>
      </div>
    </div>
  );
}