import 'dart:async';
import 'dart:convert';
import 'dart:typed_data';

import 'package:dio/dio.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:tumbuh_sikecil_app/core/constants/api_endpoint.dart';
import 'package:tumbuh_sikecil_app/core/network/dio_client.dart';
import 'package:tumbuh_sikecil_app/core/storage/token_storage.dart';
import 'package:tumbuh_sikecil_app/features/auth/data/datasources/auth_remote_data_source.dart';
import 'package:tumbuh_sikecil_app/features/auth/data/models/auth_token_model.dart';
import 'package:tumbuh_sikecil_app/features/auth/data/repositories/auth_repository_impl.dart';
import 'package:tumbuh_sikecil_app/features/auth/domain/usecases/login_usecase.dart';
import 'package:tumbuh_sikecil_app/features/auth/domain/usecases/register_usecase.dart';
import 'package:tumbuh_sikecil_app/features/auth/presentation/bloc/auth_bloc.dart';
import 'package:tumbuh_sikecil_app/features/auth/presentation/bloc/auth_event.dart';
import 'package:tumbuh_sikecil_app/features/auth/presentation/bloc/auth_state.dart';

class InMemoryTokenStorage extends TokenStorage {
  final Map<String, String> _store = {};

  @override
  Future<void> writeRaw(String key, String value) async {
    _store[key] = value;
  }

  @override
  Future<String?> readRaw(String key) async {
    return _store[key];
  }

  @override
  Future<void> deleteRaw(String key) async {
    _store.remove(key);
  }
}

class RecordingHttpAdapter implements HttpClientAdapter {
  final Future<ResponseBody> Function(RequestOptions options, String bodyText)
  handler;
  final List<RequestOptions> requests = [];
  final List<String> requestBodies = [];

  RecordingHttpAdapter(this.handler);

  @override
  Future<ResponseBody> fetch(
    RequestOptions options,
    Stream<Uint8List>? requestStream,
    Future<void>? cancelFuture,
  ) async {
    final chunks = <int>[];
    if (requestStream != null) {
      await for (final chunk in requestStream) {
        chunks.addAll(chunk);
      }
    }
    final bodyText = utf8.decode(chunks);
    requests.add(options);
    requestBodies.add(bodyText);
    return handler(options, bodyText);
  }

  @override
  void close({bool force = false}) {}
}

ResponseBody jsonBody(int statusCode, Map<String, dynamic> body) {
  return ResponseBody.fromString(
    jsonEncode(body),
    statusCode,
    headers: {
      Headers.contentTypeHeader: [Headers.jsonContentType],
    },
  );
}

void main() {
  group('Slice 1: Environment baseUrl, dual-token storage, and Bearer header', () {
    test(
      'ApiEndpoint defaults to local emulator URL and normalizes trailing slash',
      () {
        expect(ApiEndpoint.baseUrl, 'http://10.0.2.2:8080/api/v1/');
        expect(
          ApiEndpoint.normalizeBaseUrl('https://api.tumbuhsikecil.id/api/v1'),
          'https://api.tumbuhsikecil.id/api/v1/',
        );
        expect(
          ApiEndpoint.normalizeBaseUrl('https://api.tumbuhsikecil.id/api/v1/'),
          'https://api.tumbuhsikecil.id/api/v1/',
        );
      },
    );

    test(
      'AuthTokenModel and TokenStorage persist accessToken, refreshToken, and isPremium, and DioClient injects Bearer header',
      () async {
        final storage = InMemoryTokenStorage();
        final model = AuthTokenModel.fromJson({
          'accessToken': 'access-123',
          'refreshToken': 'refresh-456',
          'token': 'access-123',
          'tokenType': 'Bearer',
          'expiresInSeconds': 900,
          'userId': '11111111-1111-1111-1111-111111111111',
          'email': 'ibu@example.com',
          'fullName': 'Ibu Siti',
          'isPremium': true,
        });

        await storage.saveAuthData(model);

        expect(await storage.getAccessToken(), 'access-123');
        expect(await storage.getRefreshToken(), 'refresh-456');
        expect(await storage.isUserPremium(), isTrue);
        final restored = await storage.getUser();
        expect(restored?.accessToken, 'access-123');
        expect(restored?.refreshToken, 'refresh-456');
        expect(restored?.isPremium, isTrue);

        final adapter = RecordingHttpAdapter((options, _) async {
          return jsonBody(200, {'status': 'success', 'data': []});
        });

        final client = DioClient(
          tokenStorage: storage,
          baseUrl: 'https://api.tumbuhsikecil.id/api/v1',
          httpClientAdapter: adapter,
        );

        await client.dio.get(ApiEndpoint.children);

        expect(adapter.requests, hasLength(1));
        expect(
          adapter.requests.single.uri.toString(),
          'https://api.tumbuhsikecil.id/api/v1/children',
        );
        expect(
          adapter.requests.single.headers['Authorization'],
          'Bearer access-123',
        );
      },
    );
  });

  group('Slice 2: 401 single-flight auto-refresh, skip /auth/*, session expiry, and server logout', () {
    test(
      'Concurrent 401 responses coalesce into a single refresh call, save rotated tokens, and retry both requests',
      () async {
        final storage = InMemoryTokenStorage();
        await storage.saveAuthData(
          const AuthTokenModel(
            token: 'expired-access',
            refreshToken: 'valid-refresh-1',
            userId: 'u-1',
            email: 'ibu@example.com',
            fullName: 'Ibu Siti',
            isPremium: false,
          ),
        );

        var refreshCalls = 0;
        final adapter = RecordingHttpAdapter((options, bodyText) async {
          if (options.uri.path.endsWith('/auth/refresh')) {
            refreshCalls++;
            await Future<void>.delayed(const Duration(milliseconds: 25));
            final decoded = jsonDecode(bodyText) as Map<String, dynamic>;
            expect(decoded['refreshToken'], 'valid-refresh-1');
            return jsonBody(200, {
              'status': 'success',
              'data': {
                'accessToken': 'fresh-access-2',
                'refreshToken': 'rotated-refresh-2',
                'token': 'fresh-access-2',
                'tokenType': 'Bearer',
                'expiresInSeconds': 900,
                'userId': 'u-1',
                'email': 'ibu@example.com',
                'fullName': 'Ibu Siti',
                'isPremium': true,
              },
            });
          }

          if (options.headers['Authorization'] == 'Bearer expired-access') {
            return jsonBody(401, {
              'status': 'error',
              'message': 'Unauthorized',
            });
          }

          expect(options.headers['Authorization'], 'Bearer fresh-access-2');
          return jsonBody(200, {
            'status': 'success',
            'data': {'path': options.uri.path},
          });
        });

        final client = DioClient(
          tokenStorage: storage,
          httpClientAdapter: adapter,
        );

        final results = await Future.wait([
          client.dio.get(ApiEndpoint.children),
          client.dio.get(ApiEndpoint.growthHistory('c-1')),
        ]);

        expect(refreshCalls, 1);
        expect(results[0].statusCode, 200);
        expect(results[1].statusCode, 200);
        expect(await storage.getAccessToken(), 'fresh-access-2');
        expect(await storage.getRefreshToken(), 'rotated-refresh-2');
        expect(await storage.isUserPremium(), isTrue);
      },
    );

    test(
      '401 on /auth/* endpoints or already-retried requests skips auto-refresh without infinite loops',
      () async {
        final storage = InMemoryTokenStorage();
        await storage.saveTokens(
          accessToken: 'expired-access',
          refreshToken: 'valid-refresh-1',
        );

        var refreshCalls = 0;
        final adapter = RecordingHttpAdapter((options, _) async {
          if (options.uri.path.endsWith('/auth/refresh')) {
            refreshCalls++;
          }
          return jsonBody(401, {
            'status': 'error',
            'message': 'Email atau kata sandi salah',
          });
        });

        final client = DioClient(
          tokenStorage: storage,
          httpClientAdapter: adapter,
        );

        await expectLater(
          client.dio.post(
            ApiEndpoint.login,
            data: {'email': 'a@b.com', 'password': 'wrongpassword'},
          ),
          throwsA(isA<DioException>()),
        );

        expect(refreshCalls, 0);
      },
    );

    test(
      'Failed refresh clears stored credentials and transitions AuthBloc to UnauthenticatedState',
      () async {
        final storage = InMemoryTokenStorage();
        const initialUser = AuthTokenModel(
          token: 'expired-access',
          refreshToken: 'revoked-refresh',
          userId: 'u-1',
          email: 'ibu@example.com',
          fullName: 'Ibu Siti',
          isPremium: true,
        );
        await storage.saveAuthData(initialUser);

        final sessionExpiredController = StreamController<void>.broadcast();
        final adapter = RecordingHttpAdapter((options, _) async {
          return jsonBody(401, {
            'status': 'error',
            'message': 'Refresh token tidak valid',
          });
        });

        final client = DioClient(
          tokenStorage: storage,
          httpClientAdapter: adapter,
          onSessionExpired: () => sessionExpiredController.add(null),
        );
        final remote = AuthRemoteDataSourceImpl(client);
        final repo = AuthRepositoryImpl(
          remoteDataSource: remote,
          tokenStorage: storage,
        );
        final bloc = AuthBloc(
          loginUseCase: LoginUseCase(repo),
          registerUseCase: RegisterUseCase(repo),
          authRepository: repo,
          sessionExpiredStream: sessionExpiredController.stream,
        )..add(CheckAuthStatusEvent());

        await expectLater(
          bloc.stream,
          emitsThrough(isA<AuthenticatedState>()),
        );

        final stateFuture = expectLater(
          bloc.stream,
          emits(isA<UnauthenticatedState>()),
        );

        await expectLater(
          client.dio.get(ApiEndpoint.children),
          throwsA(isA<DioException>()),
        );

        await stateFuture;
        expect(await storage.getAccessToken(), isNull);
        expect(await storage.getRefreshToken(), isNull);
        expect(await storage.getUser(), isNull);

        await bloc.close();
        await sessionExpiredController.close();
      },
    );

    test(
      'Logout sends refreshToken to backend /auth/logout and still clears local storage even when offline',
      () async {
        final storage = InMemoryTokenStorage();
        await storage.saveAuthData(
          const AuthTokenModel(
            token: 'access-1',
            refreshToken: 'refresh-logout-1',
            userId: 'u-1',
            email: 'ibu@example.com',
            fullName: 'Ibu Siti',
          ),
        );

        String? capturedLogoutBody;
        var failNetwork = false;
        final adapter = RecordingHttpAdapter((options, bodyText) async {
          if (options.uri.path.endsWith('/auth/logout')) {
            capturedLogoutBody = bodyText;
            if (failNetwork) {
              throw DioException.connectionError(
                requestOptions: options,
                reason: 'Offline',
              );
            }
            return jsonBody(200, {'status': 'success', 'data': null});
          }
          return jsonBody(404, {'status': 'error'});
        });

        final client = DioClient(
          tokenStorage: storage,
          httpClientAdapter: adapter,
        );
        final repo = AuthRepositoryImpl(
          remoteDataSource: AuthRemoteDataSourceImpl(client),
          tokenStorage: storage,
        );

        final firstResult = await repo.logout();
        expect(firstResult.isRight(), isTrue);
        expect(
          jsonDecode(capturedLogoutBody!)['refreshToken'],
          'refresh-logout-1',
        );
        expect(await storage.getAccessToken(), isNull);
        expect(await storage.getRefreshToken(), isNull);

        // Even when network throws offline error, local storage MUST be cleared
        await storage.saveAuthData(
          const AuthTokenModel(
            token: 'access-2',
            refreshToken: 'refresh-logout-2',
            userId: 'u-1',
            email: 'ibu@example.com',
            fullName: 'Ibu Siti',
          ),
        );
        failNetwork = true;

        final offlineResult = await repo.logout();
        expect(offlineResult.isRight(), isTrue);
        expect(await storage.getAccessToken(), isNull);
        expect(await storage.getRefreshToken(), isNull);
      },
    );
  });
}
