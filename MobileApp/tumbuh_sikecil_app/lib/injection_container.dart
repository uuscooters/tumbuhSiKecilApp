import 'package:get_it/get_it.dart';
import 'package:tumbuh_sikecil_app/core/network/dio_client.dart';
import 'package:tumbuh_sikecil_app/core/notification/notification_service.dart';
import 'package:tumbuh_sikecil_app/core/storage/token_storage.dart';
import 'package:tumbuh_sikecil_app/features/auth/data/datasources/auth_remote_data_source.dart';
import 'package:tumbuh_sikecil_app/features/auth/data/repositories/auth_repository_impl.dart';
import 'package:tumbuh_sikecil_app/features/auth/domain/repositories/auth_repository.dart';
import 'package:tumbuh_sikecil_app/features/auth/domain/usecases/login_usecase.dart';
import 'package:tumbuh_sikecil_app/features/auth/domain/usecases/register_usecase.dart';
import 'package:tumbuh_sikecil_app/features/auth/presentation/bloc/auth_bloc.dart';
import 'package:tumbuh_sikecil_app/features/child/data/datasources/child_remote_data_source.dart';
import 'package:tumbuh_sikecil_app/features/child/data/repositories/child_repository_impl.dart';
import 'package:tumbuh_sikecil_app/features/child/domain/repositories/child_repository.dart';
import 'package:tumbuh_sikecil_app/features/child/domain/usecase/get_children_usecase.dart';
import 'package:tumbuh_sikecil_app/features/child/domain/usecase/register_child_usecase.dart';
import 'package:tumbuh_sikecil_app/features/child/presentation/bloc/child_bloc.dart';
import 'package:tumbuh_sikecil_app/features/growth/data/datasources/growth_remote_data_source.dart';
import 'package:tumbuh_sikecil_app/features/growth/data/repositories/growth_repository_impl.dart';
import 'package:tumbuh_sikecil_app/features/growth/domain/repositories/growth_repository.dart';
import 'package:tumbuh_sikecil_app/features/growth/domain/usecase/get_growth_history_usecase.dart';
import 'package:tumbuh_sikecil_app/features/growth/domain/usecase/record_growth_usecase.dart';
import 'package:tumbuh_sikecil_app/features/growth/presentation/bloc/growth_bloc.dart';
import 'package:tumbuh_sikecil_app/features/immunization/data/datasources/immunization_remote_data_source.dart';
import 'package:tumbuh_sikecil_app/features/immunization/data/repositories/immunization_repository_impl.dart';
import 'package:tumbuh_sikecil_app/features/immunization/domain/repositories/immunization_repository.dart';
import 'package:tumbuh_sikecil_app/features/immunization/domain/usecase/complete_vaccine_usecase.dart';
import 'package:tumbuh_sikecil_app/features/immunization/domain/usecase/get_child_vaccines_usecase.dart';
import 'package:tumbuh_sikecil_app/features/immunization/presentation/bloc/immunization_bloc.dart';

// sl singkatan dari service locator
final sl = GetIt.instance;

Future<void> initDependency() async {
  // 1. core layer (singleton)
  sl.registerLazySingleton<TokenStorage>(() => TokenStorage());
  sl.registerLazySingleton<DioClient>(
    () => DioClient(tokenStorage: sl<TokenStorage>()),
  );

  // feature Auth (DataSource)
  sl.registerLazySingleton<AuthRemoteDataSource>(
    () => AuthRemoteDataSourceImpl(sl<DioClient>()),
  );

  // feature Auth (repository)
  sl.registerLazySingleton<AuthRepository>(
    () => AuthRepositoryImpl(
      remoteDataSource: sl<AuthRemoteDataSource>(),
      tokenStorage: sl<TokenStorage>(),
    ),
  );

  // UseCase
  sl.registerLazySingleton<LoginUseCase>(
    () => LoginUseCase(sl<AuthRepository>()),
  );
  sl.registerLazySingleton<RegisterUseCase>(
    () => RegisterUseCase(sl<AuthRepository>()),
  );

  // Presentation (BLoC) -> menggunakan factory agar instance baru dibuat saat dibutuhkan
  sl.registerFactory<AuthBloc>(
    () => AuthBloc(
      loginUseCase: sl<LoginUseCase>(),
      registerUseCase: sl<RegisterUseCase>(),
      authRepository: sl<AuthRepository>(),
      sessionExpiredStream: sl<DioClient>().sessionExpiredStream,
    ),
  );

  // Child
  sl.registerLazySingleton<ChildRemoteDataSource>(
    () => ChildRemoteDataSourceImpl(sl<DioClient>()),
  );

  sl.registerLazySingleton<ChildRepository>(
    () => ChildRepositoryImpl(remoteDataSource: sl<ChildRemoteDataSource>()),
  );

  sl.registerLazySingleton<GetChildrenUseCase>(
    () => GetChildrenUseCase(sl<ChildRepository>()),
  );

  sl.registerLazySingleton<RegisterChildUseCase>(
    () => RegisterChildUseCase(sl<ChildRepository>()),
  );

  sl.registerFactory<ChildBloc>(
    () => ChildBloc(
      getChildrenUseCase: sl<GetChildrenUseCase>(),
      registerChildUseCase: sl<RegisterChildUseCase>(),
    ),
  );

  // Growth
  sl.registerLazySingleton<GrowthRemoteDataSource>(
    () => GrowthRemoteDataSourceImpl(sl<DioClient>()),
  );

  sl.registerLazySingleton<GrowthRepository>(
    () => GrowthRepositoryImpl(remoteDataSource: sl<GrowthRemoteDataSource>()),
  );

  sl.registerLazySingleton<GetGrowthHistoryUseCase>(
    () => GetGrowthHistoryUseCase(sl<GrowthRepository>()),
  );

  sl.registerLazySingleton<RecordGrowthUseCase>(
    () => RecordGrowthUseCase(sl<GrowthRepository>()),
  );

  sl.registerFactory<GrowthBloc>(
    () => GrowthBloc(
      getGrowthHistoryUseCase: sl<GetGrowthHistoryUseCase>(),
      recordGrowthUseCase: sl<RecordGrowthUseCase>(),
    ),
  );

  // immunization
  sl.registerLazySingleton<ImmunizationRemoteDataSource>(
    () => ImmunizationRemoteDataSourceImpl(sl<DioClient>()),
  );

  sl.registerLazySingleton<ImmunizationRepository>(
    () => ImmunizationRepositoryImpl(
      remoteDataSource: sl<ImmunizationRemoteDataSource>(),
    ),
  );

  sl.registerLazySingleton<GetChildVaccinesUseCase>(
    () => GetChildVaccinesUseCase(sl<ImmunizationRepository>()),
  );

  sl.registerLazySingleton<CompleteVaccineUseCase>(
    () => CompleteVaccineUseCase(sl<ImmunizationRepository>()),
  );

  sl.registerFactory<ImmunizationBloc>(
    () => ImmunizationBloc(
      getChildVaccinesUseCase: sl<GetChildVaccinesUseCase>(),
      completeVaccineUseCase: sl<CompleteVaccineUseCase>(),
    ),
  );

  // Notification service
  sl.registerLazySingleton<NotificationService>(() => NotificationService());
}
