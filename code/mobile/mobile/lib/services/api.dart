import 'dart:convert';

import 'package:cozinhaconecta_mobile/services/auth.dart';
import 'package:http/http.dart' as http;

/// Emulador Android usa 10.0.2.2 para localhost.
/// Produção/dev: passe com --dart-define, ex:
/// flutter run --dart-define=API_URL=http://10.0.2.2:9090
const String kBaseUrl =
    String.fromEnvironment('API_URL', defaultValue: 'http://10.0.2.2:9090');

class Api {
  final http.Client _client;
  Api({http.Client? client}) : _client = client ?? http.Client();

  /// Faz login e popula token (Authorization: Bearer) a partir do refresh.
  Future<void> login(String username, String password) async {
    final uri = Uri.parse('$kBaseUrl/auth/login');
    final res = await _client.post(
      uri,
      headers: {'Content-Type': 'application/json'},
      body: jsonEncode({'username': username, 'password': password}),
    );

    if (res.statusCode < 200 || res.statusCode >= 300) {
      throw Exception('Login falhou (${res.statusCode}) ${res.body}');
    }

    // Cookies HttpOnly (accessToken/refreshToken) vêm no Set-Cookie
    final setCookie = res.headers['set-cookie'] ?? '';
    final refreshCookie = _extractCookie(setCookie, 'refreshToken');
    final accessCookie = _extractCookie(setCookie, 'accessToken'); // pode vir

    // Dados do usuário (LoginResponseDTO: name, username, role)
    Map<String, dynamic> userJson = {};
    try {
      if (res.body.isNotEmpty) userJson = jsonDecode(res.body);
    } catch (_) {}

    // Se já veio accessToken no cookie, podemos usá-lo como Bearer.
    String token = accessCookie ?? '';

    // Se não temos token ainda, pede /auth/refresh-token usando o refreshCookie.
    if (token.isEmpty) {
      token = await _refreshWithCookie(refreshCookie);
    }

    await AuthStore.save(
      token: token,
      refreshCookie: refreshCookie ?? '',
      username: (userJson['username'] ?? username).toString(),
      role: (userJson['role'] ?? '').toString(),
      name: (userJson['name'] ?? '').toString(),
    );
  }

  /// Tenta refresh com o cookie salvo (ou informado).
  Future<String> _refreshWithCookie([String? cookie]) async {
    final refresh = cookie ?? await AuthStore.refreshCookie();
    if (refresh == null || refresh.isEmpty) {
      throw Exception('Refresh cookie ausente');
    }
    final uri = Uri.parse('$kBaseUrl/auth/refresh-token');
    final res = await _client.post(
      uri,
      headers: {
        'Content-Type': 'application/json',
        'Cookie': 'refreshToken=$refresh',
      },
    );
    if (res.statusCode != 200) {
      throw Exception('Refresh falhou (${res.statusCode}) ${res.body}');
    }
    final data = jsonDecode(res.body) as Map<String, dynamic>;
    final token = (data['token'] ?? '').toString();
    if (token.isEmpty) throw Exception('Token vazio no refresh');
    return token;
  }

  Future<void> logout() async {
    final uri = Uri.parse('$kBaseUrl/auth/logout');
    final refresh = await AuthStore.refreshCookie();
    await _client.post(uri, headers: {
      'Content-Type': 'application/json',
      if (refresh != null && refresh.isNotEmpty)
        'Cookie': 'refreshToken=$refresh',
    });
    await AuthStore.clear();
  }

  Future<Map<String, String>> _authHeaders() async {
    final token = await AuthStore.token();
    return {
      'Content-Type': 'application/json',
      if (token != null && token.isNotEmpty) 'Authorization': 'Bearer $token',
    };
  }

  Future<http.Response> _send(
    String method,
    String path, {
    Map<String, dynamic>? body,
  }) async {
    final uri = Uri.parse('$kBaseUrl$path');
    final headers = await _authHeaders();

    http.Response res;
    switch (method) {
      case 'GET':
        res = await _client.get(uri, headers: headers);
        break;
      case 'POST':
        res = await _client.post(uri,
            headers: headers, body: jsonEncode(body ?? {}));
        break;
      case 'PUT':
        res = await _client.put(uri,
            headers: headers, body: jsonEncode(body ?? {}));
        break;
      case 'PATCH':
        res = await _client.patch(uri,
            headers: headers, body: jsonEncode(body ?? {}));
        break;
      case 'DELETE':
        res = await _client.delete(uri, headers: headers);
        break;
      default:
        throw Exception('Método não suportado: $method');
    }

    if (res.statusCode == 401) {
      try {
        final newToken = await _refreshWithCookie();
        await AuthStore.save(
          token: newToken,
          refreshCookie: (await AuthStore.refreshCookie()) ?? '',
          username: (await AuthStore.username()) ?? '',
          role: (await AuthStore.role()) ?? '',
        );
        final headers2 = await _authHeaders();
        switch (method) {
          case 'GET':
            res = await _client.get(uri, headers: headers2);
            break;
          case 'POST':
            res = await _client.post(uri,
                headers: headers2, body: jsonEncode(body ?? {}));
            break;
          case 'PUT':
            res = await _client.put(uri,
                headers: headers2, body: jsonEncode(body ?? {}));
            break;
          case 'PATCH':
            res = await _client.patch(uri,
                headers: headers2, body: jsonEncode(body ?? {}));
            break;
          case 'DELETE':
            res = await _client.delete(uri, headers: headers2);
            break;
        }
      } catch (_) {}
    }

    return res;
  }

  Future<T> getJson<T>(String path) async {
    final res = await _send('GET', path);
    if (res.statusCode >= 200 && res.statusCode < 300) {
      return jsonDecode(res.body) as T;
    }
    throw Exception('GET $path falhou (${res.statusCode}) ${res.body}');
  }

  Future<T> postJson<T>(String path, Map<String, dynamic> body) async {
    final res = await _send('POST', path, body: body);
    if (res.statusCode >= 200 && res.statusCode < 300) {
      return jsonDecode(res.body) as T;
    }
    throw Exception('POST $path falhou (${res.statusCode}) ${res.body}');
  }

  Future<List<dynamic>> listarPedidosHistorico() =>
      getJson<List<dynamic>>('/api/pedidos');

  Future<List<dynamic>> listarPedidosPorMesa(String numeroMesa) =>
      getJson<List<dynamic>>('/api/mesas/$numeroMesa/pedidos');

  Future<Map<String, dynamic>> fecharMesa(String mesaId) =>
      postJson<Map<String, dynamic>>('/pagamentos/fechar-mesa/$mesaId', {});

  Future<List<dynamic>> listarCardapio() =>
      getJson<List<dynamic>>('/api/cardapio');

  String? _extractCookie(String setCookieHeader, String key) {
    // Ex.: "accessToken=abc.xyz; Path=/; HttpOnly; Secure"
    final idx = setCookieHeader.indexOf('$key=');
    if (idx < 0) return null;
    final sub = setCookieHeader.substring(idx + key.length + 1);
    final semi = sub.indexOf(';');
    return semi >= 0 ? sub.substring(0, semi) : sub;
  }

  Future getList(String s) async {}
}
