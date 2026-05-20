import 'package:cozinhaconecta_mobile/models/pedido.dart';
import 'package:cozinhaconecta_mobile/services/api.dart';
import 'package:flutter/material.dart';

class PedidosPorMesaScreen extends StatefulWidget {
  const PedidosPorMesaScreen({super.key});

  @override
  State<PedidosPorMesaScreen> createState() => _PedidosPorMesaScreenState();
}

class _PedidosPorMesaScreenState extends State<PedidosPorMesaScreen> {
  bool _loading = false;
  String? _error;
  Map<String, List<Pedido>> _porMesa = {};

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
      final data = await api.getJson('/api/pedidos/por-mesa');
      final map = <String, List<Pedido>>{};
      data.forEach((k, v) {
        final list = (v as List<dynamic>)
            .map((e) => Pedido.fromJson(e as Map<String, dynamic>))
            .toList();
        map[k] = list;
      });
      setState(() {
        _porMesa = map;
      });
    } catch (e) {
      setState(() {
        _error = 'Falha ao carregar pedidos por mesa.';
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
      child: ListView(
        padding: const EdgeInsets.all(12),
        children: _porMesa.entries.map((entry) {
          return Card(
            child: ExpansionTile(
              title: Text('Mesa ${entry.key}'),
              children: entry.value.map((p) {
                return ListTile(
                    title: Text('#${p.id} • ${p.nomeCliente} • ${p.status}'),
                    subtitle: Text(
                      p.itens
                          .map((i) => '${i.nome} x${i.quantidade}')
                          .join(', '),
                    ));
              }).toList(),
            ),
          );
        }).toList(),
      ),
    );
  }
}
