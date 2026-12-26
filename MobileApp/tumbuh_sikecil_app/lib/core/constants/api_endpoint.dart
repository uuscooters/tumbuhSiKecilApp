class ApiEndpoint {
  static const String _envBaseUrl = String.fromEnvironment(
    'API_BASE_URL',
    defaultValue: 'http://10.0.2.2:8080/api/v1/',
  );

  static String get baseUrl => normalizeBaseUrl(_envBaseUrl);

  static String normalizeBaseUrl(String rawBaseUrl) {
    final trimmed = rawBaseUrl.trim();
    if (trimmed.isEmpty) {
      return 'http://10.0.2.2:8080/api/v1/';
    }
    return trimmed.endsWith('/') ? trimmed : '$trimmed/';
  }

  // Auth
  static const String register = 'auth/register';
  static const String login = 'auth/login';
  static const String refresh = 'auth/refresh';
  static const String logout = 'auth/logout';

  // Children
  static const String children = 'children';

  // Growth
  static const String growth = 'growth';
  static String growthHistory(String childId) => 'growth/child/$childId';

  // Immunization
  static String childVaccines(String childId) => 'immunizations/child/$childId';
  static String completeVaccine(String scheduleId) =>
      'immunizations/$scheduleId/complete';

  // Payments
  static const String createPayment = 'payments/create-transaction';
}
