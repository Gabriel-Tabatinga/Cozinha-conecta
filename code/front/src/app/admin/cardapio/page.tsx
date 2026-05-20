'use client'

import { useState, useEffect, FormEvent, useRef, ChangeEvent } from 'react'
import { api } from '../../../lib/api'

interface ItemCardapio {
  id: string
  nome: string
  descricao: string
  preco: number
  imagemUrl?: string | null
}

const formInitialState = {
  nome: '',
  descricao: '',
  preco: ''
}

type ItemPayload = {
  nome: string
  descricao: string
  preco: number
  imagemUrl?: string | null
}

const withBackendBase = (url?: string | null) => {
  if (!url) return ''
  if (/^https?:\/\//i.test(url)) return url
  const base = process.env.NEXT_PUBLIC_API_BASE_URL ?? ''
  return `${base}${url}` 
}

export default function GerenciarCardapio() {
  const [items, setItems] = useState<ItemCardapio[]>([])
  const [editingItem, setEditingItem] = useState<ItemCardapio | null>(null)
  const [formData, setFormData] = useState(formInitialState)

  const [imageFile, setImageFile] = useState<File | null>(null)
  const [imagePreview, setImagePreview] = useState<string | null>(null)
  const fileInputRef = useRef<HTMLInputElement | null>(null)

  const [loading, setLoading] = useState(false)
  const [error, setError] = useState<string | null>(null)
  const [success, setSuccess] = useState<string | null>(null)

  const fetchItems = async () => {
    try {
      setLoading(true)
      const data = await api.get<ItemCardapio[]>('/api/cardapio')
      setItems(data)
    } catch {
      setError('Falha ao carregar o cardápio.')
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    fetchItems()
  }, [])

  const clearFeedback = () => {
    setError(null)
    setSuccess(null)
  }

  const handleFileChange = (e: ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0] || null

    if (imagePreview) URL.revokeObjectURL(imagePreview)

    setImageFile(file)
    if (file) {
      setImagePreview(URL.createObjectURL(file))
    } else {
      setImagePreview(null)
    }
  }

  const uploadImagem = async (itemId: string, file: File) => {
    const fd = new FormData()
    fd.append('arquivo', file)
    await api.post(`/api/cardapio/${itemId}/imagem`, fd)
  }

  const handleSubmit = async (e: FormEvent) => {
    e.preventDefault()
    clearFeedback()
    setLoading(true)

    try {
      const precoNumber = parseFloat(formData.preco)
      if (Number.isNaN(precoNumber)) {
        setError('Preço inválido.')
        setLoading(false)
        return
      }

      const payload: ItemPayload = {
        nome: formData.nome,
        descricao: formData.descricao,
        preco: precoNumber,
        ...(editingItem?.imagemUrl ? { imagemUrl: editingItem.imagemUrl } : {})
      }

      if (editingItem) {
        await api.put<ItemCardapio>(`/api/cardapio/${editingItem.id}`, payload)

        if (imageFile) {
          await uploadImagem(editingItem.id, imageFile)
        }

        setSuccess('Item atualizado com sucesso!')
      } else {
        const created = await api.post<ItemCardapio>('/api/cardapio', payload)

        if (imageFile) {
          await uploadImagem(created.id, imageFile)
        }

        setSuccess('Item criado com sucesso!')
      }

      // Reset de estado
      setFormData(formInitialState)
      if (imagePreview) URL.revokeObjectURL(imagePreview)
      setImageFile(null)
      setImagePreview(null)
      setEditingItem(null)

      fetchItems()
    } catch (err: any) {
      setError(err?.response?.data?.message || 'Falha ao salvar o item.')
    } finally {
      setLoading(false)
      setTimeout(clearFeedback, 3000)
    }
  }

  const handleEdit = (item: ItemCardapio) => {
    setEditingItem(item)
    setFormData({
      nome: item.nome,
      descricao: item.descricao,
      preco: item.preco.toString()
    })
    setImageFile(null)
    setImagePreview(item.imagemUrl || null)
    window.scrollTo(0, 0)
  }

  const handleDelete = async (id: string) => {
    if (!window.confirm('Tem certeza que deseja deletar este item?')) return
    clearFeedback()

    try {
      await api.delete(`/api/cardapio/${id}`)
      setSuccess('Item deletado com sucesso!')
      fetchItems()
    } catch (err: any) {
      setError(err?.response?.data?.message || 'Falha ao deletar o item.')
    } finally {
      setTimeout(clearFeedback, 3000)
    }
  }

  const cancelEdit = () => {
    setEditingItem(null)
    setFormData(formInitialState)
    if (imagePreview) URL.revokeObjectURL(imagePreview)
    setImageFile(null)
    setImagePreview(null)
    clearFeedback()
  }

  return (
    <div className="bg-[#f4f7f6] min-h-screen p-8 text-zinc-800 pt-24">
      <header className="mb-8">
        <h1 className="text-4xl font-bold text-gray-800">Gerenciar Cardápio</h1>
      </header>

      <main className="grid grid-cols-1 lg:grid-cols-3 gap-8">
        <div className="lg:col-span-1 bg-white rounded-xl shadow-lg p-6 h-fit">
          <h2 className="text-2xl font-semibold mb-4 text-gray-700">
            {editingItem ? 'Editar Item' : 'Adicionar Novo Item'}
          </h2>

          <form onSubmit={handleSubmit} className="space-y-4">
            <div>
              <label className="block mb-1 font-medium">Nome</label>
              <input
                type="text"
                value={formData.nome}
                onChange={e => setFormData({ ...formData, nome: e.target.value })}
                required
                className="w-full p-2 border rounded-lg"
              />
            </div>

            <div>
              <label className="block mb-1 font-medium">Descrição</label>
              <input
                type="text"
                value={formData.descricao}
                onChange={e => setFormData({ ...formData, descricao: e.target.value })}
                className="w-full p-2 border rounded-lg"
              />
            </div>

            <div>
              <label className="block mb-1 font-medium">Preço (ex: 25.50)</label>
              <input
                type="number"
                step="0.01"
                value={formData.preco}
                onChange={e => setFormData({ ...formData, preco: e.target.value })}
                required
                className="w-full p-2 border rounded-lg"
              />
            </div>

            {/* BOTÃO PARA ADICIONAR IMAGEM */}
            <button
              type="button"
              onClick={() => fileInputRef.current?.click()}
              className="px-3 py-1 bg-yellow-400 font-semibold rounded-lg text-sm hover:bg-yellow-500 transition"
            >
              📸 Adicionar Imagem
            </button>

            <input
              type="file"
              accept="image/*"
              ref={fileInputRef}
              onChange={handleFileChange}
              className="hidden"
            />

            {/* PREVIEW */}
            {imagePreview && (
              <img
                src={imagePreview}
                alt="Pré-visualização da imagem"
                className="w-24 h-24 object-cover rounded-lg border mt-2"
              />
            )}

            {error && <p className="text-sm text-red-600">{error}</p>}
            {success && <p className="text-sm text-green-600">{success}</p>}

            <div className="flex gap-2">
              {editingItem && (
                <button
                  type="button"
                  onClick={cancelEdit}
                  className="w-full bg-gray-500 text-white py-2 rounded-lg hover:bg-gray-600"
                >
                  Cancelar
                </button>
              )}
              <button
                type="submit"
                disabled={loading}
                className="w-full bg-indigo-600 text-white py-2 rounded-lg hover:bg-indigo-700 disabled:bg-gray-400"
              >
                {loading ? 'Aguarde...' : (editingItem ? 'Atualizar Item' : 'Adicionar Item')}
              </button>
            </div>
          </form>
        </div>

        {/* LISTAGEM */}
        <div className="lg:col-span-2 bg-white rounded-xl shadow-lg p-6">
          <h2 className="text-2xl font-semibold mb-4 text-gray-700">Itens Atuais</h2>

          <div className="space-y-3">
            {items.length > 0 ? (
              items.map(item => (
                <div key={item.id} className="flex justify-between items-center p-3 border rounded-lg bg-gray-50">
                  <div className="flex items-center gap-3">
                    <div className="w-20 h-16 bg-white border rounded overflow-hidden">
                      {item.imagemUrl ? (
                        <img src={withBackendBase(item.imagemUrl)} alt={item.nome} className="w-full h-full object-cover" />
                      ) : (
                        <div className="w-full h-full grid place-items-center text-xs text-gray-400">
                          Sem imagem
                        </div>
                      )}
                    </div>

                    <div>
                      <p className="font-bold">{item.nome}</p>
                      <p className="text-sm text-gray-600">{item.descricao}</p>
                      <p className="text-sm font-semibold text-indigo-600">
                        R$ {item.preco.toFixed(2)}
                      </p>
                    </div>
                  </div>

                  <div className="flex gap-2">
                    <button
                      onClick={() => handleEdit(item)}
                      className="text-blue-500 font-semibold hover:text-blue-700"
                    >
                      Editar
                    </button>
                    <button
                      onClick={() => handleDelete(item.id)}
                      className="text-red-500 font-semibold hover:text-red-700"
                    >
                      Deletar
                    </button>
                  </div>
                </div>
              ))
            ) : (
              <p className="text-gray-500">Nenhum item cadastrado.</p>
            )}
          </div>
        </div>
      </main>
    </div>
  )
}