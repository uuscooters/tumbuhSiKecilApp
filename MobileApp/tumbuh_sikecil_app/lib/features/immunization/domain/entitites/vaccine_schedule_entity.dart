import 'package:equatable/equatable.dart';

class VaccineScheduleEntity extends Equatable {
  final String id;
  final String childId;
  final String vaccineName;
  final int recommendedAgeInMonth;
  final DateTime dueDate;
  final DateTime? administeredDate;
  final String status;
  final String? clinicName;
  final String? batchNumber;
  final String? notes;

  const VaccineScheduleEntity({
    required this.id,
    required this.childId,
    required this.vaccineName,
    required this.recommendedAgeInMonth,
    required this.dueDate,
    this.administeredDate,
    required this.status,
    this.clinicName,
    this.batchNumber,
    this.notes,
  });

  bool get isComplete => status == 'COMPLETED';
  bool get isOverdue => status == 'OVERDUE';
  bool get isUpcoming => status == 'UPCOMING';

  @override
  List<Object?> get props => [
    id,
    childId,
    vaccineName,
    recommendedAgeInMonth,
    dueDate,
    administeredDate,
    status,
    clinicName,
    batchNumber,
    notes,
  ];
}
