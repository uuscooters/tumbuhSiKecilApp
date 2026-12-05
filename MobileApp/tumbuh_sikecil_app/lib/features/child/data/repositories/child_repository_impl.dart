import 'package:dio/dio.dart';
import 'package:fpdart/fpdart.dart';
import 'package:tumbuh_sikecil_app/core/error/failures.dart';
import 'package:tumbuh_sikecil_app/core/helper/helper_message.dart';
import 'package:tumbuh_sikecil_app/features/child/data/datasources/child_remote_data_source.dart';
import 'package:tumbuh_sikecil_app/features/child/domain/entities/child_entity.dart';
import 'package:tumbuh_sikecil_app/features/child/domain/repositories/child_repository.dart';

class ChildRepositoryImpl implements ChildRepository {
  final ChildRemoteDataSource remoteDataSource;

  ChildRepositoryImpl({required this.remoteDataSource});

  @override
  Future<Either<Failure, List<ChildEntity>>> getChildren() async {
    try {
      final models = await remoteDataSource.getChildren();
      return Right(models);
    } on DioException catch (e) {
      if (e.type == DioExceptionType.connectionError ||
          e.type == DioExceptionType.connectionTimeout) {
        return const Left(NetworkFailure('Gagal terhubung ke Server'));
      }
      final msg = extractErrorMessage(
        e.response?.data,
        'Gagal mengambil data anak',
      );
      return Left(ServerFailure(msg));
    } catch (e) {
      return Left(ServerFailure(e.toString()));
    }
  }

  @override
  Future<Either<Failure, ChildEntity>> registerChild({
    required String name,
    required String gender,
    required DateTime dateOfBirth,
    String? photoUrl,
  }) async {
    try {
      final payload = {
        'name': name,
        'gender': gender,
        'dateOfBirth': dateOfBirth.toIso8601String().split('T').first,
        'photoUrl': photoUrl,
      };

      final model = await remoteDataSource.registerChild(payload);
      return Right(model);
    } on DioException catch (e) {
      if (e.type == DioExceptionType.connectionError ||
          e.type == DioExceptionType.connectionTimeout) {
        return const Left(NetworkFailure('Gagal terhubung ke Server'));
      }
      final msg = extractErrorMessage(
        e.response?.data,
        'Gagal mendaftarkan anak',
      );
      return Left(ServerFailure(msg));
    } catch (e) {
      return Left(ServerFailure(e.toString()));
    }
  }
}
