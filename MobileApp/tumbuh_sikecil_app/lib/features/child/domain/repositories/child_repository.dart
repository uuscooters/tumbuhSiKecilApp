import 'package:fpdart/fpdart.dart';
import 'package:tumbuh_sikecil_app/core/error/failures.dart';
import 'package:tumbuh_sikecil_app/features/child/domain/entities/child_entity.dart';

abstract class ChildRepository {
  Future<Either<Failure, List<ChildEntity>>> getChildren();
  Future<Either<Failure, ChildEntity>> registerChild({
    required String name,
    required String gender,
    required DateTime dateOfBirth,
    String? photoUrl,
  });
}
