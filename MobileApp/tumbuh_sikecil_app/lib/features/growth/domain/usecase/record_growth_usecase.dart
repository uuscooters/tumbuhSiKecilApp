import 'package:fpdart/fpdart.dart';
import 'package:tumbuh_sikecil_app/core/error/failures.dart';
import 'package:tumbuh_sikecil_app/features/growth/domain/entities/growth_record_entity.dart';
import 'package:tumbuh_sikecil_app/features/growth/domain/repositories/growth_repository.dart';

class RecordGrowthUseCase {
  final GrowthRepository repository;
  RecordGrowthUseCase(this.repository);

  Future<Either<Failure, GrowthRecordEntity>> execute({
    required String childId,
    required DateTime measurementDate,
    required double weightKg,
    required double heightCm,
    double? headCircumferenceCm,
    String? notes,
  }) async {
    return await repository.recordGrowth(
      childId: childId,
      measurementDate: measurementDate,
      weightKg: weightKg,
      heightCm: heightCm,
      headCircumferenceCm: headCircumferenceCm,
      notes: notes,
    );
  }
}
