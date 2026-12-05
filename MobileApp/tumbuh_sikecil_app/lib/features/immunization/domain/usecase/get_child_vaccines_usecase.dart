import 'package:fpdart/fpdart.dart';
import 'package:tumbuh_sikecil_app/core/error/failures.dart';
import 'package:tumbuh_sikecil_app/features/immunization/domain/entitites/vaccine_schedule_entity.dart';
import 'package:tumbuh_sikecil_app/features/immunization/domain/repositories/immunization_repository.dart';

class GetChildVaccinesUseCase {
  final ImmunizationRepository repository;

  GetChildVaccinesUseCase(this.repository);

  Future<Either<Failure, List<VaccineScheduleEntity>>> execute(String childId) {
    return repository.getChildVaccines(childId);
  }
}
