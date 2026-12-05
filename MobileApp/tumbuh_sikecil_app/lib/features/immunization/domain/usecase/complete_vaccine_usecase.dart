import 'package:fpdart/fpdart.dart';
import 'package:tumbuh_sikecil_app/core/error/failures.dart';
import 'package:tumbuh_sikecil_app/features/immunization/domain/entitites/vaccine_schedule_entity.dart';
import 'package:tumbuh_sikecil_app/features/immunization/domain/repositories/immunization_repository.dart';

class CompleteVaccineParams {
  final String scheduleId;
  final DateTime administeredDate;
  final String clinicName;
  final String? batchNumber;
  final String? notes;

  const CompleteVaccineParams({
    required this.scheduleId,
    required this.administeredDate,
    required this.clinicName,
    this.batchNumber,
    this.notes,
  });
}

class CompleteVaccineUseCase {
  final ImmunizationRepository repository;

  CompleteVaccineUseCase(this.repository);

  Future<Either<Failure, VaccineScheduleEntity>> execute(
    CompleteVaccineParams params,
  ) {
    return repository.completeVaccine(
      scheduleId: params.scheduleId,
      administeredDate: params.administeredDate,
      clinicName: params.clinicName,
      batchNumber: params.batchNumber,
      notes: params.notes,
    );
  }
}
