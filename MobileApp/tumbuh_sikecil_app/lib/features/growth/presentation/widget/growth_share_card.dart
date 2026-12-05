import 'package:flutter/material.dart';
import 'package:intl/intl.dart';
import 'package:tumbuh_sikecil_app/core/constants/app_colors.dart';
import 'package:tumbuh_sikecil_app/features/child/domain/entities/child_entity.dart';
import 'package:tumbuh_sikecil_app/features/growth/domain/entities/growth_record_entity.dart';

class GrowthShareCard extends StatelessWidget {
  final ChildEntity child;
  final GrowthRecordEntity latestRecord;

  const GrowthShareCard({
    super.key,
    required this.child,
    required this.latestRecord,
  });

  @override
  Widget build(BuildContext context) {
    final isBoy = child.gender == 'BOY';
    final primaryThemeColor = isBoy
        ? const Color(0xFF2563EB)
        : const Color(0xFFDB2777);
    final secondaryThemeColor = isBoy
        ? const Color(0xFF60A5FA)
        : const Color(0xFFF472B6);

    return Container(
      width: 340,
      padding: const EdgeInsets.all(24),
      decoration: BoxDecoration(
        gradient: LinearGradient(
          colors: [primaryThemeColor, secondaryThemeColor],
          begin: Alignment.topLeft,
          end: Alignment.bottomRight,
        ),
        borderRadius: BorderRadius.circular(24),
        boxShadow: [
          BoxShadow(
            color: primaryThemeColor.withValues(alpha: 0.35),
            blurRadius: 20,
            offset: const Offset(0, 10),
          ),
        ],
      ),
      child: Column(
        mainAxisSize: MainAxisSize.min,
        children: [
          // Branding Header
          Row(
            mainAxisAlignment: MainAxisAlignment.spaceBetween,
            children: [
              Row(
                children: [
                  Container(
                    padding: const EdgeInsets.all(6),
                    decoration: const BoxDecoration(
                      color: Colors.white,
                      shape: BoxShape.circle,
                    ),
                    child: Icon(
                      Icons.spa_rounded,
                      size: 18,
                      color: primaryThemeColor,
                    ),
                  ),
                  const SizedBox(width: 8),
                  const Text(
                    'Tumbuh si Kecil',
                    style: TextStyle(
                      color: Colors.white,
                      fontWeight: FontWeight.bold,
                      fontSize: 14,
                      letterSpacing: 0.5,
                    ),
                  ),
                ],
              ),
              Container(
                padding: const EdgeInsets.symmetric(
                  horizontal: 10,
                  vertical: 4,
                ),
                decoration: BoxDecoration(
                  color: Colors.white.withValues(alpha: 0.2),
                  borderRadius: BorderRadius.circular(20),
                ),
                child: const Text(
                  'Kartu Pantau Posyandu',
                  style: TextStyle(
                    color: Colors.white,
                    fontSize: 10,
                    fontWeight: FontWeight.w600,
                  ),
                ),
              ),
            ],
          ),
          const SizedBox(height: 20),

          // Avatar & Nama Anak
          Container(
            padding: const EdgeInsets.all(4),
            decoration: const BoxDecoration(
              color: Colors.white,
              shape: BoxShape.circle,
            ),
            child: CircleAvatar(
              radius: 36,
              backgroundColor: isBoy
                  ? Colors.blue.shade50
                  : Colors.pink.shade50,
              child: Icon(
                isBoy ? Icons.boy_rounded : Icons.girl_rounded,
                size: 46,
                color: primaryThemeColor,
              ),
            ),
          ),
          const SizedBox(height: 12),
          Text(
            child.name,
            textAlign: TextAlign.center,
            style: const TextStyle(
              color: Colors.white,
              fontSize: 20,
              fontWeight: FontWeight.bold,
            ),
          ),
          const SizedBox(height: 4),
          Text(
            'Usia ${latestRecord.ageInMonths} Bulan (${DateFormat('dd MMMM yyyy').format(latestRecord.measurementDate)})',
            style: TextStyle(
              color: Colors.white.withValues(alpha: 0.9),
              fontSize: 12,
            ),
          ),
          const SizedBox(height: 20),

          // Card putih Isi Pengukuran
          Container(
            padding: const EdgeInsets.all(16),
            decoration: BoxDecoration(
              color: Colors.white,
              borderRadius: BorderRadius.circular(18),
            ),
            child: Column(
              children: [
                Row(
                  mainAxisAlignment: MainAxisAlignment.spaceAround,
                  children: [
                    _metricColumn(
                      icon: Icons.monitor_weight_outlined,
                      label: 'Berat Badan',
                      value: '${latestRecord.weightKg} kg',
                      color: Colors.blue.shade700,
                    ),
                    Container(
                      height: 40,
                      width: 1,
                      color: Colors.grey.shade200,
                    ),
                    _metricColumn(
                      icon: Icons.height_outlined,
                      label: 'Tinggi Badan',
                      value: '${latestRecord.heightCm} cm',
                      color: Colors.purple.shade700,
                    ),
                  ],
                ),
                const Divider(height: 24),

                // Status Gizi & Stunting
                Row(
                  mainAxisAlignment: MainAxisAlignment.spaceBetween,
                  children: [
                    const Text(
                      'Status Gizi (WHO):',
                      style: TextStyle(
                        fontSize: 11,
                        color: AppColors.textMuted,
                      ),
                    ),
                    Container(
                      padding: const EdgeInsets.symmetric(
                        horizontal: 8,
                        vertical: 4,
                      ),
                      decoration: BoxDecoration(
                        color: Colors.green.shade50,
                        borderRadius: BorderRadius.circular(8),
                      ),
                      child: Text(
                        latestRecord.weightForAgeStatus,
                        style: TextStyle(
                          color: Colors.green.shade700,
                          fontWeight: FontWeight.bold,
                          fontSize: 11,
                        ),
                      ),
                    ),
                  ],
                ),
                const SizedBox(height: 8),
                Row(
                  mainAxisAlignment: MainAxisAlignment.spaceBetween,
                  children: [
                    const Text(
                      'Tinggi menurut Usia:',
                      style: TextStyle(
                        fontSize: 11,
                        color: AppColors.textMuted,
                      ),
                    ),
                    Container(
                      padding: const EdgeInsets.symmetric(
                        horizontal: 8,
                        vertical: 4,
                      ),
                      decoration: BoxDecoration(
                        color: Colors.blue.shade50,
                        borderRadius: BorderRadius.circular(8),
                      ),
                      child: Text(
                        latestRecord.heightForAgeStatus,
                        style: TextStyle(
                          color: Colors.blue.shade700,
                          fontWeight: FontWeight.bold,
                          fontSize: 11,
                        ),
                      ),
                    ),
                  ],
                ),
              ],
            ),
          ),
          const SizedBox(height: 18),

          // footer Quote
          Text(
            '"Tumbuh sehat, ceria, dan optimal bersama Ayah & Bunda ❤️"',
            textAlign: TextAlign.center,
            style: TextStyle(
              color: Colors.white.withValues(alpha: 0.95),
              fontSize: 11,
              fontStyle: FontStyle.italic,
            ),
          ),
        ],
      ),
    );
  }

  Widget _metricColumn({
    required IconData icon,
    required String label,
    required String value,
    required Color color,
  }) {
    return Column(
      children: [
        Icon(icon, size: 22, color: color),
        const SizedBox(height: 4),
        Text(
          value,
          style: TextStyle(
            fontWeight: FontWeight.bold,
            fontSize: 16,
            color: color,
          ),
        ),
        Text(
          label,
          style: const TextStyle(fontSize: 10, color: AppColors.textMuted),
        ),
      ],
    );
  }
}
