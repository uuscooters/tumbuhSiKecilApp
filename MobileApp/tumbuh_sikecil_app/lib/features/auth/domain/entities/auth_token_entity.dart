import 'package:equatable/equatable.dart';

class AuthTokenEntity extends Equatable {
  final String token;
  final String tokenType;
  final String userId;
  final String email;
  final String fullName;

  const AuthTokenEntity({
    required this.token,
    required this.tokenType,
    required this.userId,
    required this.email,
    required this.fullName,
  });

  @override
  List<Object?> get props => [token, tokenType, userId, email, fullName];
}
