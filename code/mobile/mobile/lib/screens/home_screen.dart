import 'package:cozinhaconecta_mobile/services/auth.dart';
import 'package:flutter/material.dart';
import 'package:go_router/go_router.dart';

class HomeScreen extends StatelessWidget {
  const HomeScreen({super.key});

  Future<void> _logout(BuildContext context) async {
    try {
      await AuthStore.logout();
    } finally {
      if (context.mounted) {
        context.go('/login');
      }
    }
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: const Text('Cozinha Conecta'),
      ),
      body: SafeArea(
        child: Padding(
          padding: const EdgeInsets.all(16),
          child: Center(
            child: ConstrainedBox(
              constraints: const BoxConstraints(maxWidth: 420),
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.stretch,
                children: [
                  const Text(
                    'Menu principal',
                    style: TextStyle(fontSize: 18, fontWeight: FontWeight.w600),
                  ),
                  const SizedBox(height: 16),

                  // Pedidos por mesa (rota já existente no projeto)
                  SizedBox(
                    width: double.infinity,
                    child: ElevatedButton.icon(
                      icon: const Icon(Icons.table_bar),
                      label: const Text('Pedidos por Mesa'),
                      onPressed: () => context.go('/por-mesa'),
                    ),
                  ),
                  const SizedBox(height: 12),

                  // Histórico de pedidos (rota já existente no projeto)
                  SizedBox(
                    width: double.infinity,
                    child: ElevatedButton.icon(
                      icon: const Icon(Icons.history),
                      label: const Text('Histórico de Pedidos'),
                      onPressed: () => context.go('/historico'),
                    ),
                  ),
                  const SizedBox(height: 24),

                  const Divider(),
                  const SizedBox(height: 12),

                  const Text(
                    'Comunicação',
                    style: TextStyle(fontSize: 16, fontWeight: FontWeight.w600),
                  ),
                  const SizedBox(height: 12),

                  // NOVO: Comunicação Cozinha
                  SizedBox(
                    width: double.infinity,
                    child: ElevatedButton.icon(
                      icon: const Icon(Icons.kitchen),
                      label: const Text('Comunicação: Cozinha'),
                      onPressed: () => context.go('/chat/cozinha'),
                    ),
                  ),
                  const SizedBox(height: 12),

                  // NOVO: Comunicação Salão
                  SizedBox(
                    width: double.infinity,
                    child: ElevatedButton.icon(
                      icon: const Icon(Icons.restaurant),
                      label: const Text('Comunicação: Salão'),
                      onPressed: () => context.go('/chat/salao'),
                    ),
                  ),

                  const Spacer(),
                  const SizedBox(height: 12),
                  TextButton.icon(
                    onPressed: () => _logout(context),
                    icon: const Icon(Icons.logout),
                    label: const Text('Sair'),
                  ),
                ],
              ),
            ),
          ),
        ),
      ),
    );
  }
}
