class Pedido {
  final String id;
  final String? nomeCliente;
  final String mesa;
  final List<Item> itens;
  final String status;
  final DateTime? dataHora;
  final bool? entregaConfirmada;

  Pedido({
    required this.id,
    required this.mesa,
    required this.itens,
    required this.status,
    this.nomeCliente,
    this.dataHora,
    this.entregaConfirmada,
  });

  factory Pedido.fromJson(Map<String, dynamic> j) => Pedido(
        id: (j['id'] ?? j['_id'] ?? '').toString(),
        mesa: (j['mesa'] ?? '').toString(),
        status: (j['status'] ?? '').toString(),
        nomeCliente: (j['nomeCliente'] ?? j['cliente'])?.toString(),
        dataHora: j['dataHora'] != null ? DateTime.tryParse(j['dataHora'].toString()) : null,
        entregaConfirmada: j['entregaConfirmada'] as bool?,
        itens: ((j['itens'] as List?) ?? [])
            .map((e) => Item.fromJson(e as Map<String, dynamic>))
            .toList(),
      );
}

class Item {
  final String nome;
  final int quantidade;
  final String? observacao;
  final List<String> modificadores;

  Item({
    required this.nome,
    required this.quantidade,
    this.observacao,
    this.modificadores = const [],
  });

  factory Item.fromJson(Map<String, dynamic> j) => Item(
        nome: (j['nome'] ?? '').toString(),
        quantidade: (j['quantidade'] ?? 0) as int,
        observacao: j['observacao']?.toString(),
        modificadores: ((j['modificadores'] as List?) ?? []).map((e) => e.toString()).toList(),
      );
}
