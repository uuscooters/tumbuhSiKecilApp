import 'package:tumbuh_sikecil_app/features/auth/domain/entities/auth_token_entity.dart';

class AuthTokenModel extends AuthTokenEntity {
  const AuthTokenModel({
    required super.token,
    super.refreshToken,
    super.tokenType,
    super.expiresInSeconds,
    required super.userId,
    required super.email,
    required super.fullName,
    super.isPremium,
  });

  factory AuthTokenModel.fromJson(Map<String, dynamic> json) {
    final resolvedAccessToken =
        (json['accessToken'] as String?) ?? (json['token'] as String? ?? '');
    return AuthTokenModel(
      token: resolvedAccessToken,
      refreshToken: (json['refreshToken'] as String?) ?? '',
      tokenType: (json['tokenType'] as String?) ?? 'Bearer',
      expiresInSeconds: (json['expiresInSeconds'] as num?)?.toInt() ?? 900,
      userId: json['userId'] as String,
      email: json['email'] as String,
      fullName: json['fullName'] as String,
      isPremium: (json['isPremium'] as bool?) ?? false,
    );
  }
}
