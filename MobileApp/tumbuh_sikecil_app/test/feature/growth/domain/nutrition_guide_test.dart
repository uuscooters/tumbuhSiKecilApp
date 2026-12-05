import 'package:flutter_test/flutter_test.dart';
import 'package:tumbuh_sikecil_app/features/growth/domain/entities/nutrition_guide.dart';

void main() {
  group('NutritionGuide.fromGrowthData', () {
    test('Usia < 6 bulan & Z-Score normal harus merekomendasikan ASI Eksklusif & status optimal', () {
      final guide = NutritionGuide.fromGrowthData(
        ageInMonths: 3,
        weightZScore: 0.2,
        heightZScore: 0.1,
      );

      expect(guide.focusType, NutritionFocus.optimal);
      expect(guide.agePhaseTitle, contains('ASI Eksklusif'));
    });

    test('Usia 7 bulan dengan BB kurang (Z < -1.0) harus memicu fokus Weight Catch-Up', () {
      final guide = NutritionGuide.fromGrowthData(
        ageInMonths: 7,
        weightZScore: -1.5,
        heightZScore: 0.0,
      );

      expect(guide.focusType, NutritionFocus.catchUpHeight);
      expect(guide.agePhaseTitle, contains('6-8 Bulan'));
      expect(
        guide.localFoodRecommendations.join(' '),
        contains('Double Protein Hewani'),
      );
    });

    test(
      'Usia 30 bulan dengan TB < -2.0 SD harus memicu fokus Cegah Stunting',
      () {
        final guide = NutritionGuide.fromGrowthData(
          ageInMonths: 30,
          weightZScore: 0.0,
          heightZScore: -2.4,
        );

        expect(guide.focusType, NutritionFocus.catchUpHeight);
        expect(guide.agePhaseTitle, contains('2-5 Tahun'));
        expect(
          guide.localFoodRecommendations.join(' '),
          contains('1 Butir Telur Setiap Hari'),
        );
      },
    );

    test('Z-Score BB > 1.0 harus memicu fokus Jaga Keseimbangan Kalori', () {
      final guide = NutritionGuide.fromGrowthData(
        ageInMonths: 14,
        weightZScore: 1.8,
        heightZScore: 0.5,
      );

      expect(guide.focusType, NutritionFocus.weightControl);
    });
  });
}
