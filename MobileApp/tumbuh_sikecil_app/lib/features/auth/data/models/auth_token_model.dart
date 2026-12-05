import 'package:tumbuh_sikecil_app/features/auth/domain/entities/auth_token_entity.dart';

class AuthTokenModel extends AuthTokenEntity {
  const AuthTokenModel({
    required super.token,
    required super.tokenType,
    required super.userId,
    required super.email,
    required super.fullName,
  });

  factory AuthTokenModel.fromJson(Map<String, dynamic> json) {
    return AuthTokenModel(
      token: json['token'] as String,
      tokenType: json['tokenType'] as String? ?? 'Bearer',
      userId: json['userId'] as String,
      email: json['email'] as String,
      fullName: json['fullName'] as String,
    );
  }
}
