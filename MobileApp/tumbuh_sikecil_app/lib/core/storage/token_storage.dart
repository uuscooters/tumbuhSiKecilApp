import 'package:flutter_secure_storage/flutter_secure_storage.dart';
import 'package:tumbuh_sikecil_app/features/auth/domain/entities/auth_token_entity.dart';

class TokenStorage {
  final FlutterSecureStorage _secureStorage;

  static const String _tokenKey = 'jwt_token';
  static const String _keyUserId = 'user_id';
  static const String _keyEmail = 'user_email';
  static const String _keyFullName = 'user_full_name';

  TokenStorage({FlutterSecureStorage? secureStorage})
    : _secureStorage = secureStorage ?? const FlutterSecureStorage();

  // Future<void> saveToken(String token) async {
  //   await _secureStorage.write(key: _tokenKey, value: token);
  // }

  Future<void> saveAuthData(AuthTokenEntity user) async {
    await _secureStorage.write(key: _tokenKey, value: user.token);
    await _secureStorage.write(key: _keyUserId, value: user.userId);
    await _secureStorage.write(key: _keyEmail, value: user.email);
    await _secureStorage.write(key: _keyFullName, value: user.fullName);
  }

  Future<String?> getToken() async {
    return await _secureStorage.read(key: _tokenKey);
  }

  Future<AuthTokenEntity?> getUser() async {
    final token = await _secureStorage.read(key: _tokenKey);
    final userId = await _secureStorage.read(key: _keyUserId);
    final email = await _secureStorage.read(key: _keyEmail);
    final fullName = await _secureStorage.read(key: _keyFullName);

    if (token != null && userId != null && email != null && fullName != null) {
      return AuthTokenEntity(
        token: token,
        tokenType: 'Bearer',
        userId: userId,
        email: email,
        fullName: fullName,
      );
    }
    return null;
  }

  Future<void> clearAuthData() async {
    await _secureStorage.delete(key: _tokenKey);
    await _secureStorage.delete(key: _keyUserId);
    await _secureStorage.delete(key: _keyEmail);
    await _secureStorage.delete(key: _keyFullName);
  }

  Future<void> saveUser({
    required String id,
    required String fullName,
    required String email,
    required bool isPremium,
  }) async {
    await _secureStorage.write(key: 'user_id', value: id);
    await _secureStorage.write(key: 'full_name', value: fullName);
    await _secureStorage.write(key: 'email', value: email);
    await _secureStorage.write(key: 'is_premium', value: isPremium.toString());
  }

  Future<bool> isUserPremium() async {
    final val = await _secureStorage.read(key: 'is_premium');
    return val == 'true';
  }

  Future<void> setPremiumStatus(bool isPremium) async {
    await _secureStorage.write(key: 'is_premium', value: isPremium.toString());
  }
}
