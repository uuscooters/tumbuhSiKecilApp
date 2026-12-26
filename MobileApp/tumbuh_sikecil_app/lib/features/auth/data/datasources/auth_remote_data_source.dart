import 'package:tumbuh_sikecil_app/core/constants/api_endpoint.dart';
import 'package:tumbuh_sikecil_app/core/network/dio_client.dart';
import 'package:tumbuh_sikecil_app/features/auth/data/models/auth_token_model.dart';

abstract class AuthRemoteDataSource {
  Future<AuthTokenModel> login(String email, String password);
  Future<AuthTokenModel> register(
    String email,
    String password,
    String fullName,
  );
  Future<void> logout(String refreshToken);
}

class AuthRemoteDataSourceImpl implements AuthRemoteDataSource {
  final DioClient dioClient;

  AuthRemoteDataSourceImpl(this.dioClient);

  @override
  Future<AuthTokenModel> login(String email, String password) async {
    final response = await dioClient.dio.post(
      ApiEndpoint.login,
      data: {'email': email, 'password': password},
    );
    return AuthTokenModel.fromJson(response.data['data']);
  }

  @override
  Future<AuthTokenModel> register(
    String email,
    String password,
    String fullName,
  ) async {
    final response = await dioClient.dio.post(
      ApiEndpoint.register,
      data: {'email': email, 'password': password, 'fullName': fullName},
    );
    return AuthTokenModel.fromJson(response.data['data']);
  }

  @override
  Future<void> logout(String refreshToken) async {
    await dioClient.dio.post(
      ApiEndpoint.logout,
      data: {'refreshToken': refreshToken},
    );
  }
}
