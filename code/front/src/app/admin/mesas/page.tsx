'use client';

import { useState, useEffect, FormEvent } from 'react';
import { useAuth } from '@/contexts/AuthContext';
import { api } from '@/lib/api';

// Interface para definir a estrutura de um objeto Mesa
interface Mesa {
  id: string;
  numero: string;
  nome: string;
  status: string;
  capacidade: number;
}

// Estado inicial do formulário
const formInitialState = {
  numero: '',
  nome: '',
  capacidade: '',
  status: 'LIVRE',
};

export default function Mesas() {
  const { user, loading: authLoading } = useAuth();

  // Estados do componente
  const [mesas, setMesas] = useState<Mesa[]>([]);
  const [editingMesa, setEditingMesa] = useState<Mesa | null>(null);
  const [formData, setFormData] = useState(formInitialState);
  
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [success, setSuccess] = useState<string | null>(null);

  // Função para buscar as mesas da API
  const fetchMesas = async () => {
    try {
      setLoading(true);
      const data = await api.get<Mesa[]>('/api/mesas');
      setMesas(data);
    } catch (err) {
      setError('Falha ao carregar as mesas.');
    } finally {
      setLoading(false);
    }
  };

  // Efeito para buscar as mesas quando o usuário for autenticado
  useEffect(() => {
    if (!authLoading && user) {
      fetchMesas();
    }
  }, [authLoading, user]);

  // Função para limpar as mensagens de feedback (erro/sucesso)
  const clearFeedback = () => {
    setError(null);
    setSuccess(null);
  };

  // Função para submeter o formulário (criar ou atualizar)
  const handleSubmit = async (event: FormEvent) => {
    event.preventDefault();
    clearFeedback();
    setLoading(true);

    if (!formData.numero || !formData.nome || !formData.capacidade) {
      setError('Por favor, preencha todos os campos obrigatórios.');
      setLoading(false);
      return;
    }

    const capacidadeNum = parseInt(formData.capacidade, 10);
    if (isNaN(capacidadeNum) || capacidadeNum <= 0) {
      setError('A capacidade deve ser um número maior que zero.');
      setLoading(false);
      return;
    }

    const payload = {
      numero: formData.numero,
      nome: formData.nome,
      capacidade: capacidadeNum,
      status: formData.status,
    };

    try {
      if (editingMesa) {
        // Atualiza a mesa existente
        await api.put(`/api/mesas/${editingMesa.id}`, payload);
        setSuccess('Mesa atualizada com sucesso!');
      } else {
        // Cria uma nova mesa
        await api.post('/api/mesas', payload);
        setSuccess('Mesa cadastrada com sucesso!');
      }
      
      setFormData(formInitialState);
      setEditingMesa(null);
      fetchMesas(); // Re-busca as mesas para atualizar a lista
    } catch (err: any) {
      setError(err.response?.data?.message || `Falha ao ${editingMesa ? 'atualizar' : 'cadastrar'} a mesa.`);
    } finally {
      setLoading(false);
      setTimeout(clearFeedback, 3000); // Limpa a mensagem após 3 segundos
    }
  };

  // Função para preparar o formulário para edição
  const handleEdit = (mesa: Mesa) => {
    setEditingMesa(mesa);
    setFormData({
      numero: mesa.numero,
      nome: mesa.nome,
      capacidade: mesa.capacidade.toString(),
      status: mesa.status,
    });
    window.scrollTo(0, 0); // Rola a página para o topo
  };

  // Função para deletar uma mesa
  const handleDelete = async (id: string) => {
    if (!window.confirm('Tem certeza que deseja deletar esta mesa?')) return;

    clearFeedback();
    try {
      await api.delete(`/api/mesas/${id}`);
      setSuccess('Mesa deletada com sucesso!');
      fetchMesas();
    } catch (err: any) {
      setError(err.response?.data?.message || 'Falha ao deletar a mesa.');
    } finally {
      setTimeout(clearFeedback, 3000);
    }
  };

  // Função para cancelar a edição
  const cancelEdit = () => {
    setEditingMesa(null);
    setFormData(formInitialState);
    clearFeedback();
  };
  
  if (authLoading) {
    return (
      <main className="min-h-screen w-full bg-primary flex justify-center items-center">
        <p className="text-white text-xl">A carregar...</p>
      </main>
    );
  }

  if (!user || (user.role !== 'OWNER' && user.role !== 'MANAGER')) {
    return (
      <main className="min-h-screen w-full bg-primary flex justify-center items-center">
        <div className="bg-white p-8 shadow-lg text-primary-foreground rounded-md">
          <h1 className="text-3xl font-bold text-center">Acesso Negado</h1>
          <p className="text-center text-lg">
            Você não possui permissão para gerenciar mesas.
          </p>
        </div>
      </main>
    );
  }


  return (
    <div className="bg-gray-100 min-h-screen p-8 pt-24">
      <header className="mb-8">
        <h1 className="text-4xl font-bold text-gray-800">Gerenciar Mesas</h1>
      </header>

      <main className="grid grid-cols-1 lg:grid-cols-3 gap-8">
        <div className="lg:col-span-1 bg-white rounded-xl shadow-lg p-6 h-fit">
          <h2 className="text-2xl font-semibold mb-4 text-gray-700">
            {editingMesa ? 'Editar Mesa' : 'Adicionar Nova Mesa'}
          </h2>
          <form onSubmit={handleSubmit} className="space-y-4">
            <div>
              <label htmlFor="numero" className="block text-lg font-medium text-gray-700">Número da Mesa</label>
              <input
                id="numero" type="text" required value={formData.numero}
                onChange={(e) => setFormData({...formData, numero: e.target.value})}
                className="mt-1 block w-full px-4 py-2 bg-white border border-gray-300 rounded-md shadow-sm focus:outline-none focus:ring-indigo-500 focus:border-indigo-500"
              />
            </div>

            <div>
              <label htmlFor="nome" className="block text-lg font-medium text-gray-700">Nome/Descrição</label>
              <input
                id="nome" type="text" required value={formData.nome}
                onChange={(e) => setFormData({...formData, nome: e.target.value})}
                className="mt-1 block w-full px-4 py-2 bg-white border border-gray-300 rounded-md shadow-sm focus:outline-none focus:ring-indigo-500 focus:border-indigo-500"
              />
            </div>

            <div>
              <label htmlFor="capacidade" className="block text-lg font-medium text-gray-700">Capacidade</label>
              <input
                id="capacidade" type="number" required min="1" value={formData.capacidade}
                onChange={(e) => setFormData({...formData, capacidade: e.target.value})}
                className="mt-1 block w-full px-4 py-2 bg-white border border-gray-300 rounded-md shadow-sm focus:outline-none focus:ring-indigo-500 focus:border-indigo-500"
              />
            </div>

            {error && <p className="text-sm text-red-600 text-center bg-red-100 p-2 rounded-md">{error}</p>}
            {success && <p className="text-sm text-green-600 text-center bg-green-100 p-2 rounded-md">{success}</p>}

            <div className="flex gap-2 pt-2">
              {editingMesa && (
                  <button type="button" onClick={cancelEdit} className="w-full py-3 px-4 bg-gray-500 hover:bg-gray-600 text-white rounded-lg font-medium transition-colors duration-300">
                      Cancelar
                  </button>
              )}
              <button type="submit" disabled={loading} className="w-full py-3 px-4 bg-indigo-600 hover:bg-indigo-700 text-white rounded-lg font-medium disabled:bg-gray-400 disabled:cursor-not-allowed transition-colors duration-300">
                {loading ? 'A guardar...' : (editingMesa ? 'Atualizar Mesa' : 'Cadastrar Mesa')}
              </button>
            </div>
          </form>
        </div>
        
        <div className="lg:col-span-2 bg-white rounded-xl shadow-lg p-6">
          <h2 className="text-2xl font-semibold mb-4 text-gray-800">Mesas Atuais</h2>
          {loading && mesas.length === 0 ? (
            <p className="text-center text-gray-500">A carregar mesas...</p>
          ) : mesas.length === 0 ? (
            <p className="text-center text-gray-500">Nenhuma mesa cadastrada.</p>
          ) : (
            <ul className="space-y-3">
              {mesas.map((mesa) => (
                <li key={mesa.id} className="p-4 border rounded-lg flex flex-col sm:flex-row justify-between items-start sm:items-center bg-gray-50 gap-3">
                  <div className='flex-grow'>
                    <span className="font-semibold text-gray-700">Mesa {mesa.numero} ({mesa.nome})</span>
                    <span className="text-gray-500 text-sm ml-2">(Capacidade: {mesa.capacidade})</span>
                  </div>
                  <div className="flex items-center gap-4 w-full sm:w-auto">
                    <span className={`font-semibold px-3 py-1 text-sm rounded-full ${
                      mesa.status.toUpperCase() === 'LIVRE' ? 'text-green-800 bg-green-200' : 'text-red-800 bg-red-200'
                    }`}>
                      {mesa.status.toUpperCase()}
                    </span>
                    <div className="flex gap-2 ml-auto">
                       <button onClick={() => handleEdit(mesa)} className="text-blue-500 hover:text-blue-700 font-semibold">Editar</button>
                       <button onClick={() => handleDelete(mesa.id)} className="text-red-500 hover:text-red-700 font-semibold">Deletar</button>
                    </div>
                  </div>
                </li>
              ))}
            </ul>
          )}
        </div>
      </main>
    </div>
  );
}