import 'package:cozinhaconecta_mobile/models/pedido.dart';
import 'package:cozinhaconecta_mobile/services/api.dart';
import 'package:flutter/material.dart';

class HistoricoPedidosScreen extends StatefulWidget {
  const HistoricoPedidosScreen({super.key});

  @override
  State<HistoricoPedidosScreen> createState() => _HistoricoPedidosScreenState();
}

class _HistoricoPedidosScreenState extends State<HistoricoPedidosScreen> {
  bool _loading = false;
  String? _error;
  List<Pedido> _pedidos = [];

  @override
  void initState() {
    super.initState();
    _fetch();
  }

  Future<void> _fetch() async {
    setState(() {
      _loading = true;
      _error = null;
    });
    try {
      final api = Api();
      final list = await api.getList('/api/pedidos');
      setState(() {
        _pedidos = list
            .map((e) => Pedido.fromJson(e as Map<String, dynamic>))
            .toList();
      });
    } catch (e) {
      setState(() {
        _error = 'Falha ao carregar histórico.';
      });
    } finally {
      setState(() {
        _loading = false;
      });
    }
  }

  @override
  Widget build(BuildContext context) {
    if (_loading) return const Center(child: CircularProgressIndicator());
    if (_error != null) return Center(child: Text(_error!));

    return RefreshIndicator(
      onRefresh: _fetch,
      child: ListView.builder(
        padding: const EdgeInsets.all(12),
        itemCount: _pedidos.length,
        itemBuilder: (_, i) {
          final p = _pedidos[i];
          return Card(
            child: ListTile(
              title: Text('Mesa ${p.mesa} • ${p.status}'),
              subtitle: Text(
                  p.itens.map((i) => '${i.nome} x${i.quantidade}').join(', ')),
              trailing: Text('#${p.id}'),
            ),
          );
        },
      ),
    );
  }
}
