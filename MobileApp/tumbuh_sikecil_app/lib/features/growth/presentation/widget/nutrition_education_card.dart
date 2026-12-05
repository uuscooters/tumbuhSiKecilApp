import 'package:flutter/material.dart';
import 'package:tumbuh_sikecil_app/core/constants/app_colors.dart';
import 'package:tumbuh_sikecil_app/features/growth/domain/entities/growth_record_entity.dart';
import 'package:tumbuh_sikecil_app/features/growth/domain/entities/nutrition_guide.dart';

class NutritionEducationCard extends StatelessWidget {
  final GrowthRecordEntity latestRecord;

  const NutritionEducationCard({super.key, required this.latestRecord});

  @override
  Widget build(BuildContext context) {
    final Color statusColor;
    final IconData statusIcon;

    final guide = NutritionGuide.fromGrowthData(
      ageInMonths: latestRecord.ageInMonths,
      weightZScore: latestRecord.weightForAgeZScore,
      heightZScore: latestRecord.heightForAgeZScore,
    );

    switch (guide.focusType) {
      case NutritionFocus.catchUpWeight:
      case NutritionFocus.catchUpHeight:
        statusColor = Colors.orange.shade700;
        statusIcon = Icons.trending_up_rounded;
      case NutritionFocus.weightControl:
        statusColor = Colors.amber.shade800;
        statusIcon = Icons.balance_rounded;
      case NutritionFocus.optimal:
        statusColor = AppColors.success;
        statusIcon = Icons.verified_rounded;
        break;
    }

    return Container(
      padding: const EdgeInsets.all(16),
      decoration: BoxDecoration(
        color: Colors.white,
        borderRadius: BorderRadius.circular(16),
        boxShadow: [
          BoxShadow(
            color: Colors.black.withValues(alpha: 0.03),
            blurRadius: 10,
            offset: const Offset(0, 4),
          ),
        ],
      ),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          // Header
          Row(
            children: [
              Container(
                padding: const EdgeInsets.all(8),
                decoration: BoxDecoration(
                  color: AppColors.primary.withValues(alpha: 0.1),
                  borderRadius: BorderRadius.circular(10),
                ),
                child: const Icon(
                  Icons.restaurant_menu_rounded,
                  color: AppColors.primary,
                  size: 20,
                ),
              ),
              const SizedBox(width: 10),
              const Expanded(
                child: Text(
                  'Panduan Nutrisi & MPASI (IDAI)',
                  style: TextStyle(fontWeight: FontWeight.bold, fontSize: 15),
                ),
              ),
            ],
          ),
          const SizedBox(width: 12),

          // Baner Fokus status Gizi
          Container(
            padding: const EdgeInsetsDirectional.symmetric(
              horizontal: 12,
              vertical: 8,
            ),
            decoration: BoxDecoration(
              color: statusColor.withValues(alpha: 0.1),
              borderRadius: BorderRadiusDirectional.circular(10),
            ),
            child: Row(
              children: [
                Icon(statusIcon, size: 10, color: statusColor),
                const SizedBox(width: 8),
                Expanded(
                  child: Text(
                    guide.focusLabel,
                    style: TextStyle(
                      fontWeight: FontWeight.bold,
                      fontSize: 12,
                      color: statusColor,
                    ),
                  ),
                ),
              ],
            ),
          ),
          const SizedBox(height: 12),

          // Fase Usia & Teksture
          Text(
            guide.agePhaseTitle,
            style: const TextStyle(
              fontWeight: FontWeight.bold,
              fontSize: 13,
              color: AppColors.textDark,
            ),
          ),
          const SizedBox(height: 4),
          Text(
            guide.textureAndFrequency,
            style: const TextStyle(
              fontSize: 12,
              color: AppColors.textMuted,
              height: 1.4,
            ),
          ),
          const Divider(height: 12),

          // Saran Utama
          Text(
            guide.mainAdvice,
            style: const TextStyle(
              fontSize: 12.5,
              color: AppColors.textDark,
              height: 1.45,
            ),
          ),
          const SizedBox(height: 12),

          // rekomendasi bahan pangan lokal
          const Text(
            'Rekomendasi Bahan Pangan Lokal:',
            style: TextStyle(
              fontWeight: FontWeight.bold,
              fontSize: 12,
              color: AppColors.primary,
            ),
          ),
          const SizedBox(height: 6),

          ...guide.localFoodRecommendations.map(
            (item) => Padding(
              padding: const EdgeInsets.only(bottom: 6),
              child: Row(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  const Padding(
                    padding: EdgeInsets.only(top: 2),
                    child: Icon(
                      Icons.check_circle_outline_rounded,
                      size: 15,
                      color: AppColors.success,
                    ),
                  ),
                  const SizedBox(width: 8),
                  Expanded(
                    child: Text(
                      item,
                      style: const TextStyle(
                        fontSize: 12,
                        color: AppColors.textDark,
                        height: 1.35,
                      ),
                    ),
                  ),
                ],
              ),
            ),
          ),
          const SizedBox(height: 8),

          // Disclamer medis
          Container(
            padding: const EdgeInsets.all(10),
            decoration: BoxDecoration(
              color: Colors.grey.shade50,
              borderRadius: BorderRadius.circular(8),
              border: Border.all(color: Colors.grey.shade200),
            ),
            child: const Row(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Icon(Icons.info_outline, size: 14, color: AppColors.textMuted),
                SizedBox(width: 6),
                Expanded(
                  child: Text(
                    'Panduan ini bersifat edukatif mengacu pada standar IDAI & Kemenkes RI. Konsultasikan ke Dokter Anak/Ahli Gizi untuk kondisi medis khusus.',
                    style: TextStyle(
                      fontSize: 10.5,
                      color: AppColors.textMuted,
                      height: 1.3,
                    ),
                  ),
                ),
              ],
            ),
          ),
        ],
      ),
    );
  }
}
