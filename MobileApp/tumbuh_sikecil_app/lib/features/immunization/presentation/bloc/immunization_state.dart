import 'package:equatable/equatable.dart';
import 'package:tumbuh_sikecil_app/features/immunization/domain/entitites/vaccine_schedule_entity.dart';

abstract class ImmunizationState extends Equatable {
  const ImmunizationState();

  @override
  List<Object?> get props => [];
}

class ImmunizationInitial extends ImmunizationState {}

class ImmunizationLoading extends ImmunizationState {}

class ImmunizationLoaded extends ImmunizationState {
  final List<VaccineScheduleEntity> allVaccines;

  const ImmunizationLoaded(this.allVaccines);

  List<VaccineScheduleEntity> get upcomingVaccines =>
      allVaccines.where((v) => v.status == 'UPCOMING').toList();

  List<VaccineScheduleEntity> get overdueVaccines =>
      allVaccines.where((v) => v.status == 'OVERDUE').toList();

  List<VaccineScheduleEntity> get completedVaccines =>
      allVaccines.where((v) => v.status == 'COMPLETED').toList();

  int get totalCount => allVaccines.length;
  int get completedCount => completedVaccines.length;
  double get completionRate =>
      totalCount == 0 ? 0.0 : (completedCount / totalCount);

  @override
  List<Object?> get props => [allVaccines];
}

class ImmunizationActionSuccess extends ImmunizationState {
  final String message;
  final VaccineScheduleEntity updateVaccine;

  const ImmunizationActionSuccess({
    required this.message,
    required this.updateVaccine,
  });

  @override
  List<Object?> get props => [message, updateVaccine];
}

class ImmunizationError extends ImmunizationState {
  final String message;

  const ImmunizationError(this.message);

  @override
  List<Object?> get props => [message];
}
