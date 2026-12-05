import 'package:fpdart/fpdart.dart';
import 'package:tumbuh_sikecil_app/core/error/failures.dart';
import 'package:tumbuh_sikecil_app/features/immunization/domain/entitites/vaccine_schedule_entity.dart';

abstract class ImmunizationRepository {
  Future<Either<Failure, List<VaccineScheduleEntity>>> getChildVaccines(
    String childId,
  );

  Future<Either<Failure, VaccineScheduleEntity>> completeVaccine({
    required String scheduleId,
    required DateTime administeredDate,
    required String clinicName,
    String? batchNumber,
    String? notes,
  });
}
