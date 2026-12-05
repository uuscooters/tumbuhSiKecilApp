import 'package:fpdart/fpdart.dart';
import 'package:tumbuh_sikecil_app/core/error/failures.dart';
import 'package:tumbuh_sikecil_app/features/child/domain/entities/child_entity.dart';
import 'package:tumbuh_sikecil_app/features/child/domain/repositories/child_repository.dart';

class RegisterChildUseCase {
  final ChildRepository repository;
  RegisterChildUseCase(this.repository);

  Future<Either<Failure, ChildEntity>> execute({
    required String name,
    required String gender,
    required DateTime dateOfBirth,
    String? photoUrl,
  }) async {
    return await repository.registerChild(
      name: name,
      gender: gender,
      dateOfBirth: dateOfBirth,
    );
  }
}
