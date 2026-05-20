import 'package:shared_preferences/shared_preferences.dart';

class AuthStore {
  static const _kTokenKey = 'auth_token';
  static const _kRefreshKey = 'auth_refresh_cookie';
  static const _kRoleKey = 'auth_role';
  static const _kUserKey = 'auth_username';
  static const _kNameKey = 'auth_name';

  static Future<void> save({
    required String token,
    required String refreshCookie,
    required String username,
    required String role,
    String? name,
  }) async {
    final p = await SharedPreferences.getInstance();
    await p.setString(_kTokenKey, token);
    await p.setString(_kRefreshKey, refreshCookie);
    await p.setString(_kRoleKey, role);
    await p.setString(_kUserKey, username);
    if (name != null) await p.setString(_kNameKey, name);
  }

  static Future<String?> token() async =>
      (await SharedPreferences.getInstance()).getString(_kTokenKey);

  static Future<String?> refreshCookie() async =>
      (await SharedPreferences.getInstance()).getString(_kRefreshKey);

  static Future<String?> username() async =>
      (await SharedPreferences.getInstance()).getString(_kUserKey);

  static Future<String?> role() async =>
      (await SharedPreferences.getInstance()).getString(_kRoleKey);

  static Future<void> clear() async {
    final p = await SharedPreferences.getInstance();
    await p.remove(_kTokenKey);
    await p.remove(_kRefreshKey);
    await p.remove(_kRoleKey);
    await p.remove(_kUserKey);
    await p.remove(_kNameKey);
  }
}
