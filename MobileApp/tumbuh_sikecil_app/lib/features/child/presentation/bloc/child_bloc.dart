import 'dart:async';

import 'package:flutter_bloc/flutter_bloc.dart';
import 'package:tumbuh_sikecil_app/features/child/domain/usecase/get_children_usecase.dart';
import 'package:tumbuh_sikecil_app/features/child/domain/usecase/register_child_usecase.dart';
import 'package:tumbuh_sikecil_app/features/child/presentation/bloc/child_event.dart';
import 'package:tumbuh_sikecil_app/features/child/presentation/bloc/child_state.dart';

class ChildBloc extends Bloc<ChildEvent, ChildState> {
  final GetChildrenUseCase getChildrenUseCase;
  final RegisterChildUseCase registerChildUseCase;

  ChildBloc({
    required this.getChildrenUseCase,
    required this.registerChildUseCase,
  }) : super(ChildInitial()) {
    on<FetchChildrenEvent>(_onFetchChildren);
    on<CreateChildSubmittedEvent>(_onCreateChildSubmitted);
  }

  FutureOr<void> _onFetchChildren(
    FetchChildrenEvent event,
    Emitter<ChildState> emit,
  ) async {
    emit(ChildLoading());
    final result = await getChildrenUseCase.execute();
    result.fold(
      (failure) => emit(ChildFailure(failure.message)),
      (children) => emit(ChildLoaded(children)),
    );
  }

  FutureOr<void> _onCreateChildSubmitted(
    CreateChildSubmittedEvent event,
    Emitter<ChildState> emit,
  ) async {
    emit(ChildLoading());

    final result = await registerChildUseCase.execute(
      name: event.name,
      gender: event.gender,
      dateOfBirth: event.dateOfBirth,
      photoUrl: event.photoUrl,
    );
    result.fold((failure) => emit(ChildFailure(failure.message)), (child) {
      emit(ChildCreatedSuccess(child));

      // Refresh daftar anak setelah berhasil membuat anak baru
      add(FetchChildrenEvent());
    });
  }
}
