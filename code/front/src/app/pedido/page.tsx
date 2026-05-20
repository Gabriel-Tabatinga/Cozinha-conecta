'use client'

import { useState, useEffect } from 'react'
import { api } from '../../lib/api'

const base = process.env.NEXT_PUBLIC_API_BASE_URL ?? ''

interface ItemCardapio {
  id: string
  nome: string
  descricao: string
  preco: number
  imagemUrl?: string | null
}

interface PedidoItem {
  itemId: string
  nome: string
  quantidade: number
  observacao?: string
  modificadores?: string[]
}

interface Mesa {
  id: string
  numero: string
  status: string
}

export default function CriarPedido() {
  const [pedidoItems, setPedidoItems] = useState<PedidoItem[]>([])
  const [mesas, setMesas] = useState<Mesa[]>([])
  const [cardapio, setCardapio] = useState<ItemCardapio[]>([])
  const [mesaSelecionada, setMesaSelecionada] = useState('')
  const [nomeCliente, setNomeCliente] = useState('Cliente Padrão')
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState<string | null>(null)
  const [success, setSuccess] = useState<string | null>(null)

  useEffect(() => {
    async function fetchData() {
      try {
        const mesasData = await api.get<Mesa[]>('/api/mesas')
        setMesas(mesasData)

        const cardapioData = await api.get<ItemCardapio[]>('/api/cardapio')
        setCardapio(cardapioData)

      } catch (err) {
        const message = err instanceof Error ? err.message : 'Erro ao carregar dados.'
        setError(message)
      }
    }
    fetchData()
  }, [])

  function adicionarItem(item: ItemCardapio) {
    setPedidoItems(prevItems => {
      const existente = prevItems.find(i => i.itemId === item.id)
      if (existente) {
        return prevItems.map(i =>
          i.itemId === item.id ? { ...i, quantidade: i.quantidade + 1 } : i
        )
      }
      return [...prevItems, { itemId: item.id, nome: item.nome, quantidade: 1 }]
    })
  }

  function removerItem(index: number) {
    const novos = [...pedidoItems]
    novos.splice(index, 1)
    setPedidoItems(novos)
  }

  async function criarPedido() {
    setError(null)
    setSuccess(null)

    if (!mesaSelecionada) return setError('Selecione uma mesa.')
    if (pedidoItems.length === 0) return setError('Adicione pelo menos um item.')

    setLoading(true)
    try {
      await api.post('/api/pedidos', {
        nomeCliente,
        mesa: mesaSelecionada,
        itens: pedidoItems.map(i => ({
          itemId: i.itemId,
          quantidade: i.quantidade,
          observacao: i.observacao,
          modificadores: i.modificadores
        }))
      })

      setSuccess('Pedido criado com sucesso!')
      setPedidoItems([])
      setMesaSelecionada('')
      setTimeout(() => setSuccess(null), 3000)

    } catch (err) {
      const message = err instanceof Error ? err.message : 'Erro ao criar pedido.'
      setError(message)
    } finally {
      setLoading(false)
    }
  }

  function handleObservacaoChange(index: number, valor: string) {
    const itens = [...pedidoItems]
    itens[index].observacao = valor
    setPedidoItems(itens)
  }

  function handleModificadorToggle(index: number, mod: string) {
    const itens = [...pedidoItems]
    const mods = itens[index].modificadores || []
    itens[index].modificadores = mods.includes(mod)
      ? mods.filter(m => m !== mod)
      : [...mods, mod]
    setPedidoItems(itens)
  }

  return (
    <div className="bg-[#f4f7f6] min-h-screen p-8 text-zinc-800 pt-24">
      <header className="mb-8">
        <h1 className="text-4xl font-bold text-gray-800">Criar Pedido</h1>
      </header>

      <main className="grid grid-cols-1 lg:grid-cols-4 gap-8">
        <div className="lg:col-span-2 bg-white rounded-xl shadow-lg p-6">
          <h2 className="text-2xl font-semibold mb-4 text-gray-700">Cardápio</h2>
          <div className="grid grid-cols-2 md:grid-cols-3 gap-4">

            {cardapio.length > 0 ? (
              cardapio.map(item => (
                <button
                  key={item.id}
                  onClick={() => adicionarItem(item)}
                  className="bg-gray-100 p-4 rounded-lg hover:bg-indigo-100 transition-colors flex flex-col gap-2 text-left"
                >
              <img
                src={`${base}${item.imagemUrl}`}
                alt={item.nome}
                className="w-42 h-42 object-cover rounded-md self-center"
              />
                  <span className="font-semibold">{item.nome}</span>
                  <span className="text-sm text-gray-500">{item.descricao}</span>
                  <span className="text-right text-indigo-600 font-bold">
                    R$ {item.preco.toFixed(2)}
                  </span>
                </button>
              ))
            ) : (
              <p className="text-gray-500 col-span-full">Carregando cardápio...</p>
            )}

          </div>
        </div>

        {/* RESUMO DO PEDIDO */}
        <div className="bg-white rounded-xl shadow-lg p-6">
          <h2 className="text-2xl font-semibold mb-4 text-gray-700">Seu Pedido</h2>

          {pedidoItems.length === 0 && (
            <div className="text-gray-500 bg-gray-50 rounded-lg p-4 text-center">
              Nenhum item adicionado
            </div>
          )}

          <ul className="mb-4 space-y-2">
            {pedidoItems.map((item, index) => (
              <li key={index} className="flex flex-col gap-2 py-2 border-b">
                <div className="flex justify-between items-center">
                  <span>{item.quantidade}x {item.nome}</span>
                  <button
                    onClick={() => removerItem(index)}
                    className="text-red-500 hover:text-red-700 text-sm font-semibold"
                  >
                    Remover
                  </button>
                </div>
                <input
                  type="text"
                  placeholder="Observação"
                  value={item.observacao || ''}
                  onChange={e => handleObservacaoChange(index, e.target.value)}
                  className="w-full p-2 border rounded-lg"
                />
              </li>
            ))}
          </ul>

          <label className="block mb-2 font-medium">Mesa</label>
          <select
            value={mesaSelecionada}
            onChange={e => setMesaSelecionada(e.target.value)}
            className="w-full p-2 border rounded-lg mb-4"
          >
            <option value="">Selecione uma mesa</option>
            {mesas.map(m => (
              <option key={m.id} value={m.numero}>
                Mesa {m.numero} ({m.status})
              </option>
            ))}
          </select>

          <button
            onClick={criarPedido}
            disabled={!mesaSelecionada || pedidoItems.length === 0 || loading}
            className="w-full bg-indigo-600 text-white py-3 rounded-lg hover:bg-indigo-700 disabled:bg-gray-400"
          >
            {loading ? 'Criando...' : 'Criar Pedido'}
          </button>

          {error && <p className="text-red-600 mt-3">{error}</p>}
          {success && <p className="text-green-600 mt-3">{success}</p>}
        </div>
      </main>
    </div>
  )
}
