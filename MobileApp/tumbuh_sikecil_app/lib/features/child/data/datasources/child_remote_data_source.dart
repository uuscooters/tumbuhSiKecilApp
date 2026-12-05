import 'package:tumbuh_sikecil_app/core/constants/api_endpoint.dart';
import 'package:tumbuh_sikecil_app/core/network/dio_client.dart';
import 'package:tumbuh_sikecil_app/features/child/data/models/child_model.dart';

abstract class ChildRemoteDataSource {
  Future<List<ChildModel>> getChildren();
  Future<ChildModel> registerChild(Map<String, dynamic> payload);
}

class ChildRemoteDataSourceImpl implements ChildRemoteDataSource {
  final DioClient dioClient;

  ChildRemoteDataSourceImpl(this.dioClient);

  @override
  Future<List<ChildModel>> getChildren() async {
    final response = await dioClient.dio.get(ApiEndpoint.children);
    final List list = response.data['data'] as List;
    return list
        .map((item) => ChildModel.fromJson(item as Map<String, dynamic>))
        .toList();
  }

  @override
  Future<ChildModel> registerChild(Map<String, dynamic> payload) async {
    final response = await dioClient.dio.post(
      ApiEndpoint.children,
      data: payload,
    );
    return ChildModel.fromJson(response.data['data']);
  }
}
