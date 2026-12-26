import 'dart:async';

import 'package:dio/dio.dart';
import 'package:tumbuh_sikecil_app/core/constants/api_endpoint.dart';
import 'package:tumbuh_sikecil_app/core/storage/token_storage.dart';
import 'package:tumbuh_sikecil_app/features/auth/data/models/auth_token_model.dart';

class DioClient {
  static const List<String> _authSkipSuffixes = [
    'auth/login',
    'auth/register',
    'auth/refresh',
    'auth/logout',
  ];

  final Dio dio;
  final Dio _refreshDio;
  final TokenStorage tokenStorage;
  final void Function()? onSessionExpired;
  final StreamController<void> _sessionExpiredController =
      StreamController<void>.broadcast();

  Future<String?>? _refreshFuture;

  Stream<void> get sessionExpiredStream => _sessionExpiredController.stream;

  DioClient({
    required this.tokenStorage,
    String? baseUrl,
    HttpClientAdapter? httpClientAdapter,
    this.onSessionExpired,
  }) : dio = Dio(
         BaseOptions(
           baseUrl: ApiEndpoint.normalizeBaseUrl(
             baseUrl ?? ApiEndpoint.baseUrl,
           ),
           connectTimeout: const Duration(seconds: 10),
           receiveTimeout: const Duration(seconds: 10),
           headers: {'Content-Type': 'application/json'},
         ),
       ),
       _refreshDio = Dio(
         BaseOptions(
           baseUrl: ApiEndpoint.normalizeBaseUrl(
             baseUrl ?? ApiEndpoint.baseUrl,
           ),
           connectTimeout: const Duration(seconds: 10),
           receiveTimeout: const Duration(seconds: 10),
           headers: {'Content-Type': 'application/json'},
         ),
       ) {
    if (httpClientAdapter != null) {
      dio.httpClientAdapter = httpClientAdapter;
      _refreshDio.httpClientAdapter = httpClientAdapter;
    }

    dio.interceptors.add(
      InterceptorsWrapper(
        onRequest: (options, handler) async {
          final token = await tokenStorage.getAccessToken();
          if (token != null && token.isNotEmpty) {
            options.headers['Authorization'] = 'Bearer $token';
          }
          return handler.next(options);
        },
        onError: (DioException error, handler) async {
          if (error.response?.statusCode != 401 ||
              _shouldSkipRefresh(error.requestOptions)) {
            return handler.next(error);
          }

          _refreshFuture ??= _refreshAccessToken().whenComplete(() {
            _refreshFuture = null;
          });
          final newAccessToken = await _refreshFuture;

          if (newAccessToken == null || newAccessToken.isEmpty) {
            return handler.next(error);
          }

          final retryOptions = error.requestOptions;
          retryOptions.headers['Authorization'] = 'Bearer $newAccessToken';
          retryOptions.extra['retried'] = true;

          try {
            final retryResponse = await dio.fetch(retryOptions);
            return handler.resolve(retryResponse);
          } on DioException catch (retryError) {
            return handler.next(retryError);
          }
        },
      ),
    );
  }

  bool _shouldSkipRefresh(RequestOptions options) {
    if (options.extra['retried'] == true) {
      return true;
    }
    final normalizedPath = options.uri.path.toLowerCase();
    return _authSkipSuffixes.any(
      (suffix) =>
          normalizedPath == suffix || normalizedPath.endsWith('/$suffix'),
    );
  }

  Future<String?> _refreshAccessToken() async {
    final refreshToken = await tokenStorage.getRefreshToken();
    if (refreshToken == null || refreshToken.isEmpty) {
      await _expireSession();
      return null;
    }

    try {
      final response = await _refreshDio.post(
        ApiEndpoint.refresh,
        data: {'refreshToken': refreshToken},
      );
      final payload = response.data;
      if (payload is! Map<String, dynamic>) {
        await _expireSession();
        return null;
      }
      final data = payload['data'];
      if (data is! Map<String, dynamic>) {
        await _expireSession();
        return null;
      }

      final tokens = AuthTokenModel.fromJson(data);
      if (tokens.accessToken.isEmpty || tokens.refreshToken.isEmpty) {
        await _expireSession();
        return null;
      }

      await tokenStorage.saveAuthData(tokens);
      return tokens.accessToken;
    } catch (_) {
      await _expireSession();
      return null;
    }
  }

  Future<void> _expireSession() async {
    await tokenStorage.clearAuthData();
    onSessionExpired?.call();
    if (!_sessionExpiredController.isClosed) {
      _sessionExpiredController.add(null);
    }
  }
}
