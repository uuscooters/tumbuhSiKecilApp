import 'package:flutter_bloc/flutter_bloc.dart';
import 'package:tumbuh_sikecil_app/features/growth/domain/usecase/get_growth_history_usecase.dart';
import 'package:tumbuh_sikecil_app/features/growth/domain/usecase/record_growth_usecase.dart';
import 'package:tumbuh_sikecil_app/features/growth/presentation/bloc/growth_event.dart';
import 'package:tumbuh_sikecil_app/features/growth/presentation/bloc/growth_state.dart';

class GrowthBloc extends Bloc<GrowthEvent, GrowthState> {
  final GetGrowthHistoryUseCase getGrowthHistoryUseCase;
  final RecordGrowthUseCase recordGrowthUseCase;

  GrowthBloc({
    required this.getGrowthHistoryUseCase,
    required this.recordGrowthUseCase,
  }) : super(GrowthInitial()) {
    on<FetchGrowthHistoryEvent>(_onFetchGrowthMeasurement);
    on<AddGrowthMeasurementEvent>(_onAddGrowthMeasurement);
  }

  Future<void> _onFetchGrowthMeasurement(
    FetchGrowthHistoryEvent event,
    Emitter<GrowthState> emit,
  ) async {
    emit(GrowthLoading());

    final result = await getGrowthHistoryUseCase.execute(event.childId);
    result.fold(
      (failure) => emit(GrowthFailure(failure.message)),
      (records) => emit(GrowthLoaded(records)),
    );
  }

  Future<void> _onAddGrowthMeasurement(
    AddGrowthMeasurementEvent event,
    Emitter<GrowthState> emit,
  ) async {
    emit(GrowthLoading());

    final result = await recordGrowthUseCase.execute(
      childId: event.childId,
      measurementDate: event.measurementDate,
      weightKg: event.weightKg,
      heightCm: event.heightCm,
      headCircumferenceCm: event.headCircumferenceCm,
      notes: event.notes,
    );

    result.fold((failure) => emit(GrowthFailure(failure.message)), (record) {
      emit(GrowthMeasurementAddedSuccess(record));

      add(FetchGrowthHistoryEvent(event.childId));
    });
  }
}
