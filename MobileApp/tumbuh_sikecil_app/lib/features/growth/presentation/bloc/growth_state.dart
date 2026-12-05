import 'package:equatable/equatable.dart';
import 'package:tumbuh_sikecil_app/features/growth/domain/entities/growth_record_entity.dart';

abstract class GrowthState extends Equatable {
  const GrowthState();

  @override
  List<Object?> get props => [];
}

class GrowthInitial extends GrowthState {}

class GrowthLoading extends GrowthState {}

class GrowthLoaded extends GrowthState {
  final List<GrowthRecordEntity> records;
  const GrowthLoaded(this.records);

  @override
  List<Object?> get props => [records];
}

class GrowthMeasurementAddedSuccess extends GrowthState {
  final GrowthRecordEntity record;
  const GrowthMeasurementAddedSuccess(this.record);

  @override
  List<Object?> get props => [record];
}

class GrowthFailure extends GrowthState {
  final String message;
  const GrowthFailure(this.message);

  @override
  List<Object?> get props => [message];
}
