import 'package:fpdart/fpdart.dart';
import 'package:tumbuh_sikecil_app/core/error/failures.dart';
import 'package:tumbuh_sikecil_app/features/auth/domain/entities/auth_token_entity.dart';

abstract class AuthRepository {
  Future<Either<Failure, AuthTokenEntity>> login({
    required String email,
    required String password,
  });
  Future<Either<Failure, AuthTokenEntity>> register({
    required String email,
    required String password,
    required String fullName,
  });
  Future<Either<Failure, void>> logout();
  Future<AuthTokenEntity?> getCurrentUser();
}
