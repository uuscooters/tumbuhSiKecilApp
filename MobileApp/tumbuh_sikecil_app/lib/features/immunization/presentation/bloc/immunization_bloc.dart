import 'package:flutter_bloc/flutter_bloc.dart';
import 'package:tumbuh_sikecil_app/features/immunization/domain/usecase/complete_vaccine_usecase.dart';
import 'package:tumbuh_sikecil_app/features/immunization/domain/usecase/get_child_vaccines_usecase.dart';
import 'package:tumbuh_sikecil_app/features/immunization/presentation/bloc/immunization_event.dart';
import 'package:tumbuh_sikecil_app/features/immunization/presentation/bloc/immunization_state.dart';

class ImmunizationBloc extends Bloc<ImmunizationEvent, ImmunizationState> {
  final GetChildVaccinesUseCase getChildVaccinesUseCase;
  final CompleteVaccineUseCase completeVaccineUseCase;

  ImmunizationBloc({
    required this.getChildVaccinesUseCase,
    required this.completeVaccineUseCase,
  }) : super(ImmunizationInitial()) {
    on<FetchVaccinesEvent>(_onFetchVaccines);
    on<CompleteVaccineSubmittedEvent>(_onCompleteVaccine);
  }

  Future<void> _onFetchVaccines(
    FetchVaccinesEvent event,
    Emitter<ImmunizationState> emit,
  ) async {
    emit(ImmunizationLoading());
    final result = await getChildVaccinesUseCase.execute(event.childId);

    result.fold(
      (failure) => emit(ImmunizationError(failure.message)),
      (vaccines) => emit(ImmunizationLoaded(vaccines)),
    );
  }

  Future<void> _onCompleteVaccine(
    CompleteVaccineSubmittedEvent event,
    Emitter<ImmunizationState> emit,
  ) async {
    final params = CompleteVaccineParams(
      scheduleId: event.scheduleId,
      administeredDate: event.administeredDate,
      clinicName: event.clinicName,
      batchNumber: event.batchNumber,
      notes: event.notes,
    );

    final result = await completeVaccineUseCase.execute(params);

    result.fold((failure) => emit(ImmunizationError(failure.message)), (
      updateVaccine,
    ) {
      emit(
        ImmunizationActionSuccess(
          message: 'Vaksin ${updateVaccine.vaccineName} berhasil dicatat!',
          updateVaccine: updateVaccine,
        ),
      );

      add(FetchVaccinesEvent(event.childId));
    });
  }
}
