class ApiEndpoint {
  // Gunakan 10.0.2.2 jika menggunakan emulator Android,
  // gunakan localhost jika di iOS Simulator
  // Gunakan IP address komputer jika menggunakan perangkat fisik
  static const String baseUrl = 'http://10.0.2.2:8080/api/v1/';

  // Auth
  static const String register = 'auth/register';
  static const String login = 'auth/login';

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
