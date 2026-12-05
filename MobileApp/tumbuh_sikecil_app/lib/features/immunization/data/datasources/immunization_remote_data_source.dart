import 'package:intl/intl.dart';
import 'package:tumbuh_sikecil_app/core/constants/api_endpoint.dart';
import 'package:tumbuh_sikecil_app/core/network/dio_client.dart';
import 'package:tumbuh_sikecil_app/features/immunization/data/models/vaccine_schedule_model.dart';

abstract class ImmunizationRemoteDataSource {
  Future<List<VaccineScheduleModel>> getChildVaccines(String childId);
  Future<VaccineScheduleModel> completeVaccine({
    required String scheduleId,
    required DateTime administeredDate,
    required String clinicName,
    String? batchNumber,
    String? notes,
  });
}

class ImmunizationRemoteDataSourceImpl implements ImmunizationRemoteDataSource {
  final DioClient dioClient;

  ImmunizationRemoteDataSourceImpl(this.dioClient);

  @override
  Future<VaccineScheduleModel> completeVaccine({
    required String scheduleId,
    required DateTime administeredDate,
    required String clinicName,
    String? batchNumber,
    String? notes,
  }) async {
    final formattedDate = DateFormat('yyyy-MM-dd').format(administeredDate);

    final response = await dioClient.dio.patch(
      ApiEndpoint.completeVaccine(scheduleId),
      data: {
        'administeredDate': formattedDate,
        'clinicName': clinicName,
        'batchNumber': batchNumber,
        'notes': notes,
      },
    );

    final data = response.data['data'] as Map<String, dynamic>;
    return VaccineScheduleModel.fromJson(data);
  }

  @override
  Future<List<VaccineScheduleModel>> getChildVaccines(String childId) async {
    final response = await dioClient.dio.get(
      ApiEndpoint.childVaccines(childId),
    );

    final List data = response.data['data'] as List;
    return data
        .map((e) => VaccineScheduleModel.fromJson(e as Map<String, dynamic>))
        .toList();
  }
}
