import 'package:dio/dio.dart';
import 'package:fpdart/fpdart.dart';
import 'package:tumbuh_sikecil_app/core/error/failures.dart';
import 'package:tumbuh_sikecil_app/features/immunization/data/datasources/immunization_remote_data_source.dart';
import 'package:tumbuh_sikecil_app/features/immunization/domain/entitites/vaccine_schedule_entity.dart';
import 'package:tumbuh_sikecil_app/features/immunization/domain/repositories/immunization_repository.dart';

class ImmunizationRepositoryImpl implements ImmunizationRepository {
  final ImmunizationRemoteDataSource remoteDataSource;

  ImmunizationRepositoryImpl({required this.remoteDataSource});

  @override
  Future<Either<Failure, VaccineScheduleEntity>> completeVaccine({
    required String scheduleId,
    required DateTime administeredDate,
    required String clinicName,
    String? batchNumber,
    String? notes,
  }) async {
    try {
      final result = await remoteDataSource.completeVaccine(
        scheduleId: scheduleId,
        administeredDate: administeredDate,
        clinicName: clinicName,
        batchNumber: batchNumber,
        notes: notes,
      );

      return Right(result);
    } on DioException catch (e) {
      final message =
          e.response?.data?['message'] ?? 'Gagal memperbarui status vaksin';
      return Left(ServerFailure(message.toString()));
    } catch (e) {
      return Left(ServerFailure(e.toString()));
    }
  }

  @override
  Future<Either<Failure, List<VaccineScheduleEntity>>> getChildVaccines(
    String childId,
  ) async {
    try {
      final result = await remoteDataSource.getChildVaccines(childId);
      return Right(result);
    } on DioException catch (e) {
      final message =
          e.response?.data?['message'] ?? 'Gagal mengambil jadwal vaksin';
      return Left(ServerFailure(message.toString()));
    } catch (e) {
      return Left(ServerFailure(e.toString()));
    }
  }
}
