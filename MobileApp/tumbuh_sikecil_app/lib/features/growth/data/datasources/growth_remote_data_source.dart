import 'package:tumbuh_sikecil_app/core/constants/api_endpoint.dart';
import 'package:tumbuh_sikecil_app/core/network/dio_client.dart';
import 'package:tumbuh_sikecil_app/features/growth/data/models/growth_record_model.dart';

abstract class GrowthRemoteDataSource {
  Future<List<GrowthRecordModel>> getGrowthHistory(String childId);
  Future<GrowthRecordModel> recordGrowth(Map<String, dynamic> payload);
}

class GrowthRemoteDataSourceImpl implements GrowthRemoteDataSource {
  final DioClient dioClient;

  GrowthRemoteDataSourceImpl(this.dioClient);

  @override
  Future<List<GrowthRecordModel>> getGrowthHistory(String childId) async {
    final response = await dioClient.dio.get(
      ApiEndpoint.growthHistory(childId),
    );
    final List list = response.data['data'] as List;
    return list
        .map((item) => GrowthRecordModel.fromJson(item as Map<String, dynamic>))
        .toList();
  }

  @override
  Future<GrowthRecordModel> recordGrowth(Map<String, dynamic> payload) async {
    final response = await dioClient.dio.post(
      ApiEndpoint.growth,
      data: payload,
    );
    return GrowthRecordModel.fromJson(response.data['data']);
  }
}
