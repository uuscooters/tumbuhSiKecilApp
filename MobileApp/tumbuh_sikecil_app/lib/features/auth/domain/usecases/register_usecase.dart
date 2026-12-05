import 'package:fpdart/fpdart.dart';
import 'package:tumbuh_sikecil_app/core/error/failures.dart';
import 'package:tumbuh_sikecil_app/features/auth/domain/entities/auth_token_entity.dart';
import 'package:tumbuh_sikecil_app/features/auth/domain/repositories/auth_repository.dart';

class RegisterUseCase {
  final AuthRepository repository;
  RegisterUseCase(this.repository);

  Future<Either<Failure, AuthTokenEntity>> execute({
    required String email,
    required String password,
    required String fullName,
  }) async {
    return await repository.register(
      email: email,
      password: password,
      fullName: fullName,
    );
  }
}
