import 'dart:async';

import 'package:flutter_bloc/flutter_bloc.dart';
import 'package:tumbuh_sikecil_app/features/auth/domain/repositories/auth_repository.dart';
import 'package:tumbuh_sikecil_app/features/auth/domain/usecases/login_usecase.dart';
import 'package:tumbuh_sikecil_app/features/auth/domain/usecases/register_usecase.dart';
import 'package:tumbuh_sikecil_app/features/auth/presentation/bloc/auth_event.dart';
import 'package:tumbuh_sikecil_app/features/auth/presentation/bloc/auth_state.dart';

class AuthBloc extends Bloc<AuthEvent, AuthState> {
  final LoginUseCase loginUseCase;
  final RegisterUseCase registerUseCase;
  final AuthRepository authRepository;
  StreamSubscription<void>? _sessionExpiredSubscription;

  AuthBloc({
    required this.loginUseCase,
    required this.registerUseCase,
    required this.authRepository,
    Stream<void>? sessionExpiredStream,
  }) : super(AuthInitial()) {
    on<CheckAuthStatusEvent>(_onCheckAuthStatus);
    on<LoginSubmittedEvent>(_onLoginSubmitted);
    on<RegisterSubmittedEvent>(_onRegisterSubmitted);
    on<LogoutEvent>(_onLogout);
    on<SessionExpiredEvent>(_onSessionExpired);

    _sessionExpiredSubscription = sessionExpiredStream?.listen((_) {
      add(SessionExpiredEvent());
    });
  }

  Future<void> _onCheckAuthStatus(
    CheckAuthStatusEvent event,
    Emitter<AuthState> emit,
  ) async {
    emit(AuthLoading());

    final currentUser = await authRepository.getCurrentUser();

    if (currentUser != null) {
      emit(AuthenticatedState(currentUser));
    } else {
      emit(UnauthenticatedState());
    }
  }

  Future<void> _onLoginSubmitted(
    LoginSubmittedEvent event,
    Emitter<AuthState> emit,
  ) async {
    emit(AuthLoading());

    final result = await loginUseCase.execute(
      email: event.email,
      password: event.password,
    );

    result.fold(
      (failure) => emit(AuthFailureState(failure.message)),
      (user) => emit(AuthenticatedState(user)),
    );
  }

  Future<void> _onRegisterSubmitted(
    RegisterSubmittedEvent event,
    Emitter<AuthState> emit,
  ) async {
    emit(AuthLoading());

    final result = await registerUseCase.execute(
      email: event.email,
      password: event.password,
      fullName: event.fullName,
    );

    result.fold(
      (failure) => emit(AuthFailureState(failure.message)),
      (user) => emit(AuthenticatedState(user)),
    );
  }

  Future<void> _onLogout(LogoutEvent event, Emitter<AuthState> emit) async {
    emit(AuthLoading());

    final result = await authRepository.logout();

    result.fold(
      (failure) => emit(AuthFailureState(failure.message)),
      (_) => emit(UnauthenticatedState()),
    );
  }

  void _onSessionExpired(SessionExpiredEvent event, Emitter<AuthState> emit) {
    emit(UnauthenticatedState());
  }

  @override
  Future<void> close() async {
    await _sessionExpiredSubscription?.cancel();
    return super.close();
  }
}
