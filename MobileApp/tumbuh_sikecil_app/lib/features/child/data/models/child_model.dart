import 'package:tumbuh_sikecil_app/features/child/domain/entities/child_entity.dart';

class ChildModel extends ChildEntity {
  const ChildModel({
    required super.id,
    required super.userId,
    required super.name,
    required super.gender,
    required super.dateOfBirth,
    required super.ageInMonths,
    super.photoUrl,
  });

  factory ChildModel.fromJson(Map<String, dynamic> json) {
    return ChildModel(
      id: json['id'] as String,
      userId: json['userId'] as String,
      name: json['name'] as String,
      gender: json['gender'] as String,
      dateOfBirth: DateTime.parse(json['dateOfBirth'] as String),
      ageInMonths: json['ageInMonths'] as int? ?? 0,
      photoUrl: json['photoUrl'] as String?,
    );
  }

  Map<String, dynamic> toJson() {
    return {
      'name': name,
      'gender': gender,
      'dateOfBirth': dateOfBirth
          .toIso8601String()
          .split('T')
          .first, // YYYY-MM-DD
      'photoUrl': photoUrl,
    };
  }
}
