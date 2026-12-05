import 'package:fpdart/fpdart.dart';
import 'package:tumbuh_sikecil_app/core/error/failures.dart';
import 'package:tumbuh_sikecil_app/features/growth/domain/entities/growth_record_entity.dart';

abstract class GrowthRepository {
  Future<Either<Failure, List<GrowthRecordEntity>>> getGrowthHistory(
    String childId,
  );
  Future<Either<Failure, GrowthRecordEntity>> recordGrowth({
    required String childId,
    required DateTime measurementDate,
    required double weightKg,
    required double heightCm,
    double? headCircumferenceCm,
    String? notes,
  });
}
