class LoginResponse {
  final String name;
  final String username;
  final String role;

  LoginResponse({
    required this.name,
    required this.username,
    required this.role,
  });

  factory LoginResponse.fromJson(Map<String, dynamic> json) => LoginResponse(
        name: (json['name'] ?? '').toString(),
        username: (json['username'] ?? '').toString(),
        role: (json['role'] ?? '').toString(),
      );
}
