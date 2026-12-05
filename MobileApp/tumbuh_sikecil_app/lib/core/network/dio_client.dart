import 'package:dio/dio.dart';
import 'package:tumbuh_sikecil_app/core/constants/api_endpoint.dart';
import 'package:tumbuh_sikecil_app/core/storage/token_storage.dart';

class DioClient {
  final Dio dio;
  final TokenStorage tokenStorage;

  DioClient({required this.tokenStorage})
    : dio = Dio(
        BaseOptions(
          baseUrl: ApiEndpoint.baseUrl,
          connectTimeout: const Duration(seconds: 10),
          receiveTimeout: const Duration(seconds: 10),
          headers: {'Content-Type': 'application/json'},
        ),
      ) {
    dio.interceptors.add(
      InterceptorsWrapper(
        onRequest: (options, handler) async {
          // otomatis menambahkan token JWT jika sudah login
          final token = await tokenStorage.getToken();
          if (token != null && token.isNotEmpty) {
            options.headers['Authorization'] = 'Bearer $token';
          }
          return handler.next(options);
        },
        onError: (DioException e, handler) {
          // tangani error di sini jika diperlukan
          return handler.next(e);
        },
      ),
    );
  }
}
