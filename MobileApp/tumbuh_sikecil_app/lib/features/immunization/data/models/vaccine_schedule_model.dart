import 'package:tumbuh_sikecil_app/features/immunization/domain/entitites/vaccine_schedule_entity.dart';

class VaccineScheduleModel extends VaccineScheduleEntity {
  const VaccineScheduleModel({
    required super.id,
    required super.childId,
    required super.vaccineName,
    required super.recommendedAgeInMonth,
    required super.dueDate,
    super.administeredDate,
    required super.status,
    super.clinicName,
    super.batchNumber,
    super.notes,
  });

  factory VaccineScheduleModel.fromJson(Map<String, dynamic> json) {
    return VaccineScheduleModel(
      id: json['id'] as String,
      childId: json['childId'] as String,
      vaccineName: json['vaccineName'] as String,
      recommendedAgeInMonth: (json['recommendedAgeInMonth'] as num).toInt(),
      dueDate: DateTime.parse(json['dueDate'] as String),
      administeredDate: json['administeredDate'] != null
          ? DateTime.parse(json['administeredDate'] as String)
          : null,
      status: json['status'] as String,
      clinicName: json['clinicName'] as String?,
      batchNumber: json['batchNumber'] as String?,
      notes: json['notes'] as String?,
    );
  }

  Map<String, dynamic> toJson() {
    return {
      'id': id,
      'childId': childId,
      'vaccineName': vaccineName,
      'recommendedAgeInMonth': recommendedAgeInMonth,
      'dueDate': dueDate.toIso8601String().substring(0, 10),
      'administeredDate': administeredDate?.toIso8601String().substring(0, 10),
      'status': status,
      'clinicName': clinicName,
      'batchNumber': batchNumber,
      'notes': notes,
    };
  }
}
