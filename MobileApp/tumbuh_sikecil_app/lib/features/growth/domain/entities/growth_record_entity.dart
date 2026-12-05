import 'dart:core';

import 'package:equatable/equatable.dart';

class GrowthRecordEntity extends Equatable {
  final String id;
  final String childId;
  final DateTime measurementDate;
  final int ageInMonths;
  final double weightKg;
  final double heightCm;
  final double? headCircumferenceCm;
  final double weightForAgeZScore;
  final String weightForAgeStatus;
  final double heightForAgeZScore;
  final String heightForAgeStatus;
  final String? notes;

  const GrowthRecordEntity({
    required this.id,
    required this.childId,
    required this.measurementDate,
    required this.ageInMonths,
    required this.weightKg,
    required this.heightCm,
    this.headCircumferenceCm,
    required this.weightForAgeZScore,
    required this.weightForAgeStatus,
    required this.heightForAgeZScore,
    required this.heightForAgeStatus,
    this.notes,
  });

  @override
  List<Object?> get props => [
    id,
    childId,
    measurementDate,
    ageInMonths,
    weightKg,
    heightCm,
  ];
}
