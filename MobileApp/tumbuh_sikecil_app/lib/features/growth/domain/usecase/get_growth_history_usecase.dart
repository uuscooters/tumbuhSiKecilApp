import 'package:fpdart/fpdart.dart';
import 'package:tumbuh_sikecil_app/core/error/failures.dart';
import 'package:tumbuh_sikecil_app/features/growth/domain/entities/growth_record_entity.dart';
import 'package:tumbuh_sikecil_app/features/growth/domain/repositories/growth_repository.dart';

class GetGrowthHistoryUseCase {
  final GrowthRepository repository;
  GetGrowthHistoryUseCase(this.repository);

  Future<Either<Failure, List<GrowthRecordEntity>>> execute(
    String childId,
  ) async {
    return await repository.getGrowthHistory(childId);
  }
}
