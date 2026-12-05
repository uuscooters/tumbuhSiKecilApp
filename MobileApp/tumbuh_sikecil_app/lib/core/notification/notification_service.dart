import 'package:flutter/material.dart';
import 'package:flutter_local_notifications/flutter_local_notifications.dart';
import 'package:timezone/data/latest_all.dart' as tz;
import 'package:timezone/timezone.dart' as tz;

class NotificationService {
  final FlutterLocalNotificationsPlugin _notificationsPlugin =
      FlutterLocalNotificationsPlugin();

  Future<void> init() async {
    // init zona waktu WIB / lokal
    tz.initializeTimeZones();
    try {
      tz.setLocalLocation(tz.getLocation('Asia/Jakarta'));
    } catch (_) {}

    // pengaturan android
    const AndroidInitializationSettings androidSettings =
        AndroidInitializationSettings('@mipmap/ic_launcher');

    // pengaturan ios
    const DarwinInitializationSettings iosSettings =
        DarwinInitializationSettings(
          requestAlertPermission: true,
          requestBadgePermission: true,
          requestSoundPermission: true,
        );

    const InitializationSettings initSettings = InitializationSettings(
      android: androidSettings,
      iOS: iosSettings,
    );

    await _notificationsPlugin.initialize(
      settings: initSettings,
      onDidReceiveNotificationResponse: (details) {
        debugPrint('Notifikasi diklik: ${details.payload}');
      },
    );

    // Minta izin notifikasi untuk android 13+
    await requestPermission();
  }

  Future<void> requestPermission() async {
    final androidImpl = _notificationsPlugin
        .resolvePlatformSpecificImplementation<
          AndroidFlutterLocalNotificationsPlugin
        >();
    if (androidImpl != null) {
      await androidImpl.requestNotificationsPermission();
      await androidImpl.requestExactAlarmsPermission();
    }
  }

  Future<void> showInstantNotification({
    required int id,
    required String title,
    required String body,
    String? payload,
  }) async {
    const androidDetails = AndroidNotificationDetails(
      'tumbuh_sikecil_general',
      'Informasi Umum',
      channelDescription: 'Notifikasi umum aplikasi Tumbuh si Kecil',
      importance: Importance.max,
      priority: Priority.high,
    );

    const notificationDetails = NotificationDetails(
      android: androidDetails,
      iOS: DarwinNotificationDetails(),
    );

    await _notificationsPlugin.show(
      id: id,
      title: title,
      body: body,
      notificationDetails: notificationDetails,
      payload: payload,
    );
  }

  // Jadwalkan pengingat Vaksi IDAI (misal: H-2 jam 8 pagi)
  Future<void> scheduleVaccineReminder({
    required int id,
    required String childName,
    required String vaccineName,
    required DateTime dueDate,
  }) async {
    final reminderDate = dueDate.subtract(const Duration(days: 2));
    final scheduledDate = tz.TZDateTime(
      tz.local,
      reminderDate.year,
      reminderDate.month,
      reminderDate.day,
      8,
      0,
    );

    // Jangan jadwalkan jika waktu sudah lewat
    if (scheduledDate.isBefore(tz.TZDateTime.now(tz.local))) return;

    const androidDetails = AndroidNotificationDetails(
      'vaccine_reminders',
      'Pengingat Imunisasi',
      channelDescription: 'Pengingat jadwal vaksinasi anak sesuai IDAI',
      importance: Importance.max,
      priority: Priority.high,
    );

    await _notificationsPlugin.zonedSchedule(
      id: id,
      scheduledDate: scheduledDate,
      notificationDetails: const NotificationDetails(android: androidDetails),
      androidScheduleMode: AndroidScheduleMode.exactAllowWhileIdle,
      title: '💉 Pengingat Vaksin: $vaccineName',
      body:
          'Halo ayah dan bunda, 2 hari lagi adalah jadwal vaksin $vaccineName untuk $childName. Jangan lupa kunjungi faskes yaa!',
    );
  }

  // Jadwalkan pengingat posyandu bulanan
  Future<void> scheduleMonthlyPosyanduReminder({
    required int id,
    required String childName,
    required int dayOfMonth,
  }) async {
    final now = tz.TZDateTime.now(tz.local);
    var scheduledDate = tz.TZDateTime(
      tz.local,
      now.year,
      now.month,
      dayOfMonth,
      8,
      30,
    );

    if (scheduledDate.isBefore(now)) {
      scheduledDate = tz.TZDateTime(
        tz.local,
        now.year,
        now.month + 1,
        dayOfMonth,
        8,
        30,
      );
    }

    const androidDetails = AndroidNotificationDetails(
      'posyandu_reminders',
      'Pengingat Posyandu',
      channelDescription: 'Pengingat penimbangan bulanan di Posyandu',
      importance: Importance.max,
      priority: Priority.high,
    );

    await _notificationsPlugin.zonedSchedule(
      id: id,
      title: 'Waktunya ke Posyandu',
      body:
          'Hari ini ada jadwal penimbangan dan pengukuran tinggi badan untuk $childName di Posyandu',
      scheduledDate: scheduledDate,
      notificationDetails: const NotificationDetails(android: androidDetails),
      androidScheduleMode: AndroidScheduleMode.exactAllowWhileIdle,
      matchDateTimeComponents: DateTimeComponents.dayOfMonthAndTime,
    );
  }
}
