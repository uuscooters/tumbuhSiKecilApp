import 'package:flutter_test/flutter_test.dart';
import 'package:tumbuh_sikecil_app/features/immunization/domain/entitites/vaccine_schedule_entity.dart';

void main() {
  group('VaccineScheduleEntity', () {
    test('Getter status mengembalikan nilai boolean yang sesuai', () {
      final completed = VaccineScheduleEntity(
        id: '1',
        childId: 'C1',
        vaccineName: 'BCG',
        recommendedAgeInMonth: 1,
        dueDate: DateTime(2026, 2, 1),
        status: 'COMPLETED',
      );

      final overdue = VaccineScheduleEntity(
        id: '2',
        childId: 'C1',
        vaccineName: 'Polio 1',
        recommendedAgeInMonth: 1,
        dueDate: DateTime(2026, 2, 1),
        status: 'OVERDUE',
      );

      expect(completed.isComplete, isTrue);
      expect(overdue.isOverdue, isTrue);
      expect(overdue.isUpcoming, isFalse);
      expect(overdue.isComplete, isFalse);
    });
  });
}
