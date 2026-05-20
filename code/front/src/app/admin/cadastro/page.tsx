"use client";

import { useState, FormEvent } from "react";
import { useAuth } from "@/contexts/AuthContext";
import { useRouter } from "next/navigation";

// Define o tipo de cada cargo
interface UserRole {
  value: string;
  label: string;
}

// Lista de cargos possíveis
const userRoles: UserRole[] = [
  { value: "OWNER", label: "Dono" },
  { value: "MANAGER", label: "Gerente" },
  { value: "CHEF", label: "Cozinheiro" },
  { value: "WAITER", label: "Garçom" },
];

export default function CadastroPage() {
  const { user, loading } = useAuth();
  const router = useRouter();

  // Estados do formulário
  const [name, setName] = useState("");
  const [lastName, setLastName] = useState("");
  const [birthDate, setBirthDate] = useState("");
  const [username, setUsername] = useState("");
  const [password, setPassword] = useState("");
  const [role, setRole] = useState("");

  const [error, setError] = useState<string | null>(null);
  const [success, setSuccess] = useState<string | null>(null);
  const [formLoading, setFormLoading] = useState(false);

  // Exibe loading enquanto verifica o usuário
  if (loading) {
    return (
      <main className="min-h-screen w-full bg-primary flex justify-center items-center">
        <p className="text-white text-xl">A carregar...</p>
      </main>
    );
  }

  // Acesso negado para determinados usuários
  if (!user || user.role === "WAITER" || user.role === "CHEF") {
    return (
      <main className="min-h-screen w-full bg-primary flex justify-center md:items-center p-0 md:p-4">
        <div className="w-full min-h-screen bg-white p-8 shadow-lg text-primary-foreground space-y-8 md:min-h-0 md:max-w-2xl md:rounded-sm">
          <h1 className="text-3xl font-bold text-center">Acesso Negado</h1>
          <p className="text-center text-lg">
            Você não possui permissão para acessar a página de cadastro.
          </p>
        </div>
      </main>
    );
  }

  // Define os cargos disponíveis com tipo explícito
  let availableRoles: UserRole[] = [];
  if (user.role === "OWNER") {
    availableRoles = userRoles;
  } else if (user.role === "MANAGER") {
    availableRoles = userRoles.filter(
      (r) => r.value === "WAITER" || r.value === "CHEF"
    );
  }

  // Função de submissão do formulário
  const handleSubmit = async (event: FormEvent) => {
    event.preventDefault();
    setFormLoading(true);
    setError(null);
    setSuccess(null);

    if (!role) {
      setError("Por favor, selecione um cargo para o usuário.");
      setFormLoading(false);
      return;
    }

    try {
      const response = await fetch("http://localhost:9090/auth/register", {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
        },
        credentials: "include",
        body: JSON.stringify({
          name,
          lastName,
          birthDate,
          username,
          password,
          userRole: role,
        }),
      });

      if (!response.ok) {
        const errorData = await response.json();
        throw new Error(errorData.message || "Falha ao cadastrar usuário.");
      }

      setSuccess("Usuário cadastrado com sucesso!");
      setName("");
      setLastName("");
      setBirthDate("");
      setUsername("");
      setPassword("");
      setRole("");
    } catch (err: unknown) {
      if (err instanceof TypeError && err.message === "Failed to fetch") {
        setError("Não foi possível se conectar ao servidor.");
      } else if (err instanceof Error) {
        setError(err.message);
      } else {
        setError("Erro desconhecido ao cadastrar usuário.");
      }
    } finally {
      setFormLoading(false);
    }
  };

  return (
    <main className="min-h-screen w-full bg-gray-50 flex justify-center md:items-center p-0 md:p-4">
      <div className="w-full min-h-screen bg-white p-8 shadow-lg text-primary-foreground space-y-8 md:min-h-0 md:max-w-2xl md:rounded-xl">
        <h1 className="text-3xl font-bold text-center">Cadastro de Usuários</h1>

        <form onSubmit={handleSubmit} className="space-y-6">
          <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
            <div>
              <label htmlFor="name" className="block text-lg font-medium">
                Nome
              </label>
              <input
                id="name"
                type="text"
                required
                value={name}
                onChange={(e) => setName(e.target.value)}
                className="mt-1 block w-full px-3 py-2 bg-white border border-gray-300 rounded-sm shadow-sm focus:outline-none focus:ring-primary focus:border-primary"
              />
            </div>
            <div>
              <label htmlFor="lastName" className="block text-lg font-medium">
                Sobrenome
              </label>
              <input
                id="lastName"
                type="text"
                required
                value={lastName}
                onChange={(e) => setLastName(e.target.value)}
                className="mt-1 block w-full px-3 py-2 bg-white border border-gray-300 rounded-sm shadow-sm focus:outline-none focus:ring-primary focus:border-primary"
              />
            </div>
          </div>

          <div>
            <label htmlFor="birthDate" className="block text-lg font-medium">
              Data de Nascimento
            </label>
            <input
              id="birthDate"
              type="date"
              required
              value={birthDate}
              onChange={(e) => setBirthDate(e.target.value)}
              className="mt-1 block w-full px-3 py-2 bg-white border border-gray-300 rounded-sm shadow-sm focus:outline-none focus:ring-primary focus:border-primary"
            />
          </div>

          <div>
            <label htmlFor="username" className="block text-lg font-medium">
              Nome de Usuário
            </label>
            <input
              id="username"
              type="text"
              required
              value={username}
              onChange={(e) => setUsername(e.target.value)}
              className="mt-1 block w-full px-3 py-2 bg-white border border-gray-300 rounded-sm shadow-sm focus:outline-none focus:ring-primary focus:border-primary"
            />
          </div>

          <div>
            <label htmlFor="password" className="block text-lg font-medium">
              Senha
            </label>
            <input
              id="password"
              type="password"
              required
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              className="mt-1 block w-full px-3 py-2 bg-white border border-gray-300 rounded-sm shadow-sm focus:outline-none focus:ring-primary focus:border-primary"
            />
          </div>

          {availableRoles.length > 0 && (
            <div>
              <label htmlFor="role" className="block text-lg font-medium">
                Cargo
              </label>
              <select
                id="role"
                required
                value={role}
                onChange={(e) => setRole(e.target.value)}
                className="mt-1 block w-full px-3 py-3 bg-white border border-gray-300 rounded-sm shadow-sm focus:outline-none focus:ring-primary focus:border-primary"
              >
                <option value="" disabled>
                  Selecione um cargo
                </option>
                {availableRoles.map((roleOption) => (
                  <option key={roleOption.value} value={roleOption.value}>
                    {roleOption.label}
                  </option>
                ))}
              </select>
            </div>
          )}

          {error && <p className="text-sm text-red-600 text-center">{error}</p>}
          {success && (
            <p className="text-sm text-green-600 text-center">{success}</p>
          )}

          <div className="flex justify-center pt-4">
            <button
              type="submit"
              disabled={formLoading}
              className="w-full flex justify-center py-2 px-4 border border-transparent shadow-sm rounded-xl text-xl font-medium text-white bg-indigo-600 hover:bg-indigo-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-primary disabled:bg-gray-400 disabled:cursor-not-allowed"
            >
              {formLoading ? "Cadastrando..." : "Cadastrar"}
            </button>
          </div>
        </form>
      </div>
    </main>
  );
}
