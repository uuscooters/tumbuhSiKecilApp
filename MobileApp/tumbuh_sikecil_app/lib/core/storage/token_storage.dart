import 'package:flutter_secure_storage/flutter_secure_storage.dart';
import 'package:tumbuh_sikecil_app/features/auth/domain/entities/auth_token_entity.dart';

class TokenStorage {
  final FlutterSecureStorage _secureStorage;

  static const String _accessTokenKey = 'jwt_token';
  static const String _refreshTokenKey = 'refresh_token';
  static const String _keyUserId = 'user_id';
  static const String _keyEmail = 'user_email';
  static const String _keyFullName = 'user_full_name';
  static const String _keyIsPremium = 'is_premium';

  TokenStorage({FlutterSecureStorage? secureStorage})
    : _secureStorage = secureStorage ?? const FlutterSecureStorage();

  Future<void> writeRaw(String key, String value) =>
      _secureStorage.write(key: key, value: value);

  Future<String?> readRaw(String key) => _secureStorage.read(key: key);

  Future<void> deleteRaw(String key) => _secureStorage.delete(key: key);

  Future<void> saveAuthData(AuthTokenEntity user) async {
    await writeRaw(_accessTokenKey, user.accessToken);
    if (user.refreshToken.isNotEmpty) {
      await writeRaw(_refreshTokenKey, user.refreshToken);
    }
    await writeRaw(_keyUserId, user.userId);
    await writeRaw(_keyEmail, user.email);
    await writeRaw(_keyFullName, user.fullName);
    await writeRaw(_keyIsPremium, user.isPremium.toString());
  }

  Future<void> saveTokens({
    required String accessToken,
    required String refreshToken,
    bool? isPremium,
  }) async {
    await writeRaw(_accessTokenKey, accessToken);
    await writeRaw(_refreshTokenKey, refreshToken);
    if (isPremium != null) {
      await writeRaw(_keyIsPremium, isPremium.toString());
    }
  }

  Future<String?> getToken() => getAccessToken();

  Future<String?> getAccessToken() => readRaw(_accessTokenKey);

  Future<String?> getRefreshToken() => readRaw(_refreshTokenKey);

  Future<AuthTokenEntity?> getUser() async {
    final token = await readRaw(_accessTokenKey);
    final refreshToken = await readRaw(_refreshTokenKey);
    final userId = await readRaw(_keyUserId);
    final email = await readRaw(_keyEmail) ?? await readRaw('email');
    final fullName =
        await readRaw(_keyFullName) ?? await readRaw('full_name');
    final isPremium = await isUserPremium();

    if (token != null &&
        token.isNotEmpty &&
        userId != null &&
        email != null &&
        fullName != null) {
      return AuthTokenEntity(
        token: token,
        refreshToken: refreshToken ?? '',
        tokenType: 'Bearer',
        userId: userId,
        email: email,
        fullName: fullName,
        isPremium: isPremium,
      );
    }
    return null;
  }

  Future<void> clearAuthData() async {
    await deleteRaw(_accessTokenKey);
    await deleteRaw(_refreshTokenKey);
    await deleteRaw(_keyUserId);
    await deleteRaw(_keyEmail);
    await deleteRaw(_keyFullName);
    await deleteRaw(_keyIsPremium);
    await deleteRaw('email');
    await deleteRaw('full_name');
  }

  Future<void> saveUser({
    required String id,
    required String fullName,
    required String email,
    required bool isPremium,
  }) async {
    await writeRaw(_keyUserId, id);
    await writeRaw(_keyFullName, fullName);
    await writeRaw(_keyEmail, email);
    await writeRaw(_keyIsPremium, isPremium.toString());
  }

  Future<bool> isUserPremium() async {
    final val = await readRaw(_keyIsPremium);
    return val == 'true';
  }

  Future<void> setPremiumStatus(bool isPremium) async {
    await writeRaw(_keyIsPremium, isPremium.toString());
  }
}
