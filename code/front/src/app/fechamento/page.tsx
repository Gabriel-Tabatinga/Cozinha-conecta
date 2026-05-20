"use client";

import { useEffect, useState } from "react";
import { api } from "@/lib/api";

interface Mesa {
  id: string;
  numero: string;
  status: "OCUPADA" | "LIVRE";
}

interface ItemPedido {
  nome: string;
  quantidade: number;
  valor: number | null;
}

interface PagamentoPreview {
  valorTotal: number;
  itens: ItemPedido[];
}

export default function FechamentoPage() {
  const [mesas, setMesas] = useState<Mesa[]>([]);
  const [mesaSelecionada, setMesaSelecionada] = useState<string>("");
  const [metodoPagamento, setMetodoPagamento] = useState("DINHEIRO");
  const [loading, setLoading] = useState(false);
  const [pagamentoPreview, setPagamentoPreview] =
    useState<PagamentoPreview | null>(null);

  // Buscar mesas ocupadas
  useEffect(() => {
    const fetchMesas = async () => {
      try {
        const todasMesas: Mesa[] = await api.get("/api/mesas");
        const mesasOcupadas = todasMesas.filter(
          (mesa) => mesa.status === "OCUPADA"
        );
        setMesas(mesasOcupadas);
      } catch (error) {
        console.error(error);
        setMesas([]);
      }
    };

    fetchMesas();
  }, []);

  // Exibe o total antes de fechar
  const handleFechamentoPreview = async () => {
    if (!mesaSelecionada) {
      alert("Selecione uma mesa para visualizar o fechamento.");
      return;
    }

    setLoading(true);
    setPagamentoPreview(null);

    try {
      const preview: PagamentoPreview = await api.post(
        `/pagamentos/calcular-mesa/${mesaSelecionada}`
      );

      if (!preview || preview.itens.length === 0) {
        alert(
          "Não é possível fechar a mesa pois ela não possui pedidos finalizados."
        );
        setLoading(false);
        return;
      }

      setPagamentoPreview(preview);
    } catch (error: unknown) {
      console.error(error);
      if (error instanceof Error) {
        if (
          error.message.includes("não possui pedidos finalizados") ||
          error.message.includes("Nenhum pedido")
        ) {
          alert(
            "Não é possível fechar a mesa pois ela não possui pedidos finalizados."
          );
        } else {
          alert("Erro ao calcular o pagamento da mesa.");
        }
      } else {
        alert("Erro inesperado ao calcular o pagamento da mesa.");
      }
    } finally {
      setLoading(false);
    }
  };

  // Confirma o fechamento da mesa
  const handleConfirmarFechamento = async () => {
    if (!pagamentoPreview) {
      alert("Selecione uma mesa e calcule o fechamento antes de confirmar.");
      return;
    }

    setLoading(true);

    try {
      // Fechamento no backend
      await api.post(`/pagamentos/fechar-mesa/${mesaSelecionada}`, {
        metodoPagamento,
      });

      // Usa o valor que já está correto no preview
      alert(
        `Mesa ${mesaSelecionada} fechada! Total: R$ ${pagamentoPreview.valorTotal.toFixed(
          2
        )}`
      );

      // Remove a mesa da lista
      setMesas((prevMesas) =>
        prevMesas.filter((mesa) => mesa.numero !== mesaSelecionada)
      );

      setMesaSelecionada("");
      setPagamentoPreview(null);
    } catch (error: unknown) {
      console.error(error);

      if (error instanceof Error) {
        if (error.message.includes("não possui pedidos finalizados")) {
          alert(
            "Não é possível fechar a mesa pois ela não possui pedidos finalizados."
          );
        } else {
          alert("Erro ao finalizar o pagamento.");
        }
      } else {
        alert("Erro inesperado ao finalizar o pagamento.");
      }
    } finally {
      setLoading(false);
    }
  };

  return (
    <main className="min-h-screen w-full bg-[#f4f7f6] p-8 pt-24 text-gray-800">
      <div className="max-w-2xl mx-auto bg-white p-8 rounded-2xl shadow-md">
        <h1 className="text-3xl font-bold mb-6 text-center">
          Fechamento de Mesas
        </h1>

        {mesas.length === 0 ? (
          <p className="text-center text-gray-500">
            Nenhuma mesa ocupada no momento.
          </p>
        ) : pagamentoPreview ? (
          <div className="text-center">
            <p className="text-4xl font-extrabold text-red-600 mb-4">
              Total: R$ {pagamentoPreview.valorTotal.toFixed(2)}
            </p>
            <div className="mb-6">
              <h2 className="text-xl font-semibold mb-2">Itens:</h2>
              <ul className="text-left max-w-sm mx-auto">
                {pagamentoPreview.itens.map((item, index) => (
                  <li key={index}>
                    {item.quantidade}x {item.nome}{" "}
                    {item.valor !== null
                      ? `- R$ ${(item.valor * item.quantidade).toFixed(2)}`
                      : ""}
                  </li>
                ))}
              </ul>
            </div>
            <button
              onClick={handleConfirmarFechamento}
              disabled={loading}
              className="px-6 py-3 font-semibold rounded-md bg-green-600 text-white hover:bg-green-700"
            >
              {loading ? "Confirmando..." : "Confirmar Fechamento"}
            </button>
          </div>
        ) : (
          <>
            <div className="space-y-4 mb-6">
              <label className="block font-medium mb-2">
                Selecione uma mesa ocupada:
              </label>
              <select
                value={mesaSelecionada}
                onChange={(e) => setMesaSelecionada(e.target.value)}
                className="w-full p-3 border rounded-md focus:ring-2 focus:ring-brand-primary outline-none"
              >
                <option value="">-- Escolha uma mesa --</option>
                {mesas.map((mesa) => (
                  <option key={mesa.id} value={mesa.numero}>
                    Mesa {mesa.numero}
                  </option>
                ))}
              </select>
            </div>

            <div className="space-y-4 mb-6">
              <label className="block font-medium mb-2">
                Método de pagamento:
              </label>
              <select
                value={metodoPagamento}
                onChange={(e) => setMetodoPagamento(e.target.value)}
                className="w-full p-3 border rounded-md focus:ring-2 focus:ring-brand-primary outline-none"
              >
                <option value="DINHEIRO">Dinheiro</option>
                <option value="CARTAO">Cartão</option>
                <option value="PIX">Pix</option>
              </select>
            </div>

            <button
              onClick={handleFechamentoPreview}
              disabled={loading}
              className={`w-full font-semibold py-3 rounded-md text-white transition-all ${
                loading
                  ? "bg-gray-400 cursor-not-allowed"
                  : "bg-red-500 hover:bg-red-600"
              }`}
            >
              {loading ? "Calculando..." : "Fechar Mesa"}
            </button>
          </>
        )}
      </div>
    </main>
  );
}
