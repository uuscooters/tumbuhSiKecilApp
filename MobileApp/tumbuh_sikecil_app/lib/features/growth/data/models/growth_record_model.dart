import 'package:tumbuh_sikecil_app/features/growth/domain/entities/growth_record_entity.dart';

class GrowthRecordModel extends GrowthRecordEntity {
  const GrowthRecordModel({
    required super.id,
    required super.childId,
    required super.measurementDate,
    required super.ageInMonths,
    required super.weightKg,
    required super.heightCm,
    super.headCircumferenceCm,
    required super.weightForAgeZScore,
    required super.weightForAgeStatus,
    required super.heightForAgeZScore,
    required super.heightForAgeStatus,
    super.notes,
  });

  factory GrowthRecordModel.fromJson(Map<String, dynamic> json) {
    return GrowthRecordModel(
      id: json['id'] as String,
      childId: json['childId'] as String,
      measurementDate: DateTime.parse(json['measurementDate'] as String),
      ageInMonths: json['ageInMonths'] as int? ?? 0,
      weightKg: (json['weightKg'] as num).toDouble(),
      heightCm: (json['heightCm'] as num).toDouble(),
      headCircumferenceCm: json['headCircumferenceCm'] != null
          ? (json['headCircumferenceCm'] as num).toDouble()
          : null,
      weightForAgeZScore: (json['weightForAgeZScore'] as num).toDouble(),
      weightForAgeStatus: json['weightForAgeStatus'] as String? ?? 'Normal',
      heightForAgeZScore: (json['heightForAgeZScore'] as num).toDouble(),
      heightForAgeStatus: json['heightForAgeStatus'] as String? ?? 'Normal',
      notes: json['notes'] as String?,
    );
  }
}
