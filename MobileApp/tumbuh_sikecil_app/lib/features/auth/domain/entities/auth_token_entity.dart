import 'package:equatable/equatable.dart';

class AuthTokenEntity extends Equatable {
  final String token;
  final String refreshToken;
  final String tokenType;
  final int expiresInSeconds;
  final String userId;
  final String email;
  final String fullName;
  final bool isPremium;

  const AuthTokenEntity({
    required this.token,
    this.refreshToken = '',
    this.tokenType = 'Bearer',
    this.expiresInSeconds = 900,
    required this.userId,
    required this.email,
    required this.fullName,
    this.isPremium = false,
  });

  String get accessToken => token;

  @override
  List<Object?> get props => [
    token,
    refreshToken,
    tokenType,
    expiresInSeconds,
    userId,
    email,
    fullName,
    isPremium,
  ];
}
