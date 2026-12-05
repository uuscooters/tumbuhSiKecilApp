import 'package:equatable/equatable.dart';

abstract class GrowthEvent extends Equatable {
  const GrowthEvent();
  @override
  List<Object?> get props => [];
}

class FetchGrowthHistoryEvent extends GrowthEvent {
  final String childId;
  const FetchGrowthHistoryEvent(this.childId);

  @override
  List<Object?> get props => [childId];
}

class AddGrowthMeasurementEvent extends GrowthEvent {
  final String childId;
  final DateTime measurementDate;
  final double weightKg;
  final double heightCm;
  final double? headCircumferenceCm;
  final String? notes;

  const AddGrowthMeasurementEvent({
    required this.childId,
    required this.measurementDate,
    required this.weightKg,
    required this.heightCm,
    this.headCircumferenceCm,
    this.notes,
  });

  @override
  List<Object?> get props => [childId, measurementDate, weightKg, heightCm];
}
