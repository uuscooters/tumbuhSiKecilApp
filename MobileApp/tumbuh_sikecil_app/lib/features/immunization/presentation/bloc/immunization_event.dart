import 'package:equatable/equatable.dart';

abstract class ImmunizationEvent extends Equatable {
  const ImmunizationEvent();

  @override
  List<Object?> get props => [];
}

class FetchVaccinesEvent extends ImmunizationEvent {
  final String childId;

  const FetchVaccinesEvent(this.childId);

  @override
  List<Object?> get props => [childId];
}

class CompleteVaccineSubmittedEvent extends ImmunizationEvent {
  final String childId;
  final String scheduleId;
  final DateTime administeredDate;
  final String clinicName;
  final String? batchNumber;
  final String? notes;

  const CompleteVaccineSubmittedEvent({
    required this.childId,
    required this.scheduleId,
    required this.administeredDate,
    required this.clinicName,
    this.batchNumber,
    this.notes,
  });

  @override
  List<Object?> get props => [
    childId,
    scheduleId,
    administeredDate,
    clinicName,
    batchNumber,
    notes,
  ];
}
