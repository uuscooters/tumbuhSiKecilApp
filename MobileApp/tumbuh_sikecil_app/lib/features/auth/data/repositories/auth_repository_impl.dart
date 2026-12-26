import 'package:dio/dio.dart';
import 'package:fpdart/fpdart.dart';
import 'package:tumbuh_sikecil_app/core/error/failures.dart';
import 'package:tumbuh_sikecil_app/core/helper/helper_message.dart';
import 'package:tumbuh_sikecil_app/core/storage/token_storage.dart';
import 'package:tumbuh_sikecil_app/features/auth/data/datasources/auth_remote_data_source.dart';
import 'package:tumbuh_sikecil_app/features/auth/domain/entities/auth_token_entity.dart';
import 'package:tumbuh_sikecil_app/features/auth/domain/repositories/auth_repository.dart';

class AuthRepositoryImpl implements AuthRepository {
  final AuthRemoteDataSource remoteDataSource;
  final TokenStorage tokenStorage;

  AuthRepositoryImpl({
    required this.remoteDataSource,
    required this.tokenStorage,
  });

  @override
  Future<Either<Failure, AuthTokenEntity>> login({
    required String email,
    required String password,
  }) async {
    try {
      final model = await remoteDataSource.login(email, password);
      await tokenStorage.saveAuthData(model);
      return Right(model);
    } on DioException catch (e) {
      if (e.type == DioExceptionType.connectionTimeout ||
          e.type == DioExceptionType.receiveTimeout ||
          e.type == DioExceptionType.connectionError) {
        return const Left(NetworkFailure('Gagal terhubung ke server backend'));
      }
      final msg = extractErrorMessage(
        e.response?.data,
        'Login gagal, periksa email & password Anda',
      );
      return Left(ServerFailure(msg));
    } catch (e) {
      return Left(ServerFailure(e.toString().replaceAll('Exception: ', '')));
    }
  }

  @override
  Future<Either<Failure, void>> logout() async {
    try {
      final refreshToken = await tokenStorage.getRefreshToken();
      if (refreshToken != null && refreshToken.isNotEmpty) {
        try {
          await remoteDataSource.logout(refreshToken);
        } catch (_) {
          // Offline or server error must not block local credential wipe
        }
      }
      await tokenStorage.clearAuthData();
      return const Right(null);
    } catch (_) {
      return const Left(ServerFailure('Gagal keluar dari sesi'));
    }
  }

  @override
  Future<Either<Failure, AuthTokenEntity>> register({
    required String email,
    required String password,
    required String fullName,
  }) async {
    try {
      final model = await remoteDataSource.register(email, password, fullName);
      await tokenStorage.saveAuthData(model);
      return Right(model);
    } on DioException catch (e) {
      if (e.type == DioExceptionType.connectionTimeout ||
          e.type == DioExceptionType.receiveTimeout ||
          e.type == DioExceptionType.connectionError) {
        return const Left(NetworkFailure('Gagal terhubung ke server backend'));
      }
      final msg = extractErrorMessage(e.response?.data, 'Pendaftaran gagal');
      return Left(ServerFailure(msg));
    } catch (e) {
      return Left(ServerFailure(e.toString().replaceAll('Exception: ', '')));
    }
  }

  @override
  Future<AuthTokenEntity?> getCurrentUser() async {
    return await tokenStorage.getUser();
  }
}
