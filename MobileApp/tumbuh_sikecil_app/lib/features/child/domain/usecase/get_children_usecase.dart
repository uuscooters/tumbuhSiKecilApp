import 'package:fpdart/fpdart.dart';
import 'package:tumbuh_sikecil_app/core/error/failures.dart';
import 'package:tumbuh_sikecil_app/features/child/domain/entities/child_entity.dart';
import 'package:tumbuh_sikecil_app/features/child/domain/repositories/child_repository.dart';

class GetChildrenUseCase {
  final ChildRepository repository;
  GetChildrenUseCase(this.repository);

  Future<Either<Failure, List<ChildEntity>>> execute() async {
    return await repository.getChildren();
  }
}
