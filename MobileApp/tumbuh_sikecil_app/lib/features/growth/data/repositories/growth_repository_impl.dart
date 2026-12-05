import 'package:dio/dio.dart';
import 'package:fpdart/fpdart.dart';
import 'package:tumbuh_sikecil_app/core/error/failures.dart';
import 'package:tumbuh_sikecil_app/core/helper/helper_message.dart';
import 'package:tumbuh_sikecil_app/features/growth/data/datasources/growth_remote_data_source.dart';
import 'package:tumbuh_sikecil_app/features/growth/domain/entities/growth_record_entity.dart';
import 'package:tumbuh_sikecil_app/features/growth/domain/repositories/growth_repository.dart';

class GrowthRepositoryImpl implements GrowthRepository {
  final GrowthRemoteDataSource remoteDataSource;

  GrowthRepositoryImpl({required this.remoteDataSource});

  @override
  Future<Either<Failure, List<GrowthRecordEntity>>> getGrowthHistory(
    String childId,
  ) async {
    try {
      final record = await remoteDataSource.getGrowthHistory(childId);
      return Right(record);
    } on DioException catch (e) {
      if (e.type == DioExceptionType.connectionTimeout ||
          e.type == DioExceptionType.connectionError) {
        return const Left(NetworkFailure('Gagal terhubung ke Server'));
      }
      final msg = extractErrorMessage(
        e.response?.data,
        'Gagal mengambil riwayat pertumbuhan',
      );
      return Left(ServerFailure(msg.toString()));
    } catch (e) {
      return Left(ServerFailure(e.toString()));
    }
  }

  @override
  Future<Either<Failure, GrowthRecordEntity>> recordGrowth({
    required String childId,
    required DateTime measurementDate,
    required double weightKg,
    required double heightCm,
    double? headCircumferenceCm,
    String? notes,
  }) async {
    try {
      final payload = {
        'childId': childId,
        'measurementDate': measurementDate.toIso8601String().split('T').first,
        'weightKg': weightKg,
        'heightCm': heightCm,
        'headCircumferenceCm': headCircumferenceCm,
        'notes': notes,
      };

      final record = await remoteDataSource.recordGrowth(payload);
      return Right(record);
    } on DioException catch (e) {
      if (e.type == DioExceptionType.connectionTimeout ||
          e.type == DioExceptionType.connectionError) {
        return const Left(NetworkFailure('Gagal terhubung ke Server'));
      }
      final msg = extractErrorMessage(
        e.response?.data,
        'Gagal mencatat data pertumbuhan',
      );
      return Left(ServerFailure(msg.toString()));
    } catch (e) {
      return Left(ServerFailure(e.toString()));
    }
  }
}
