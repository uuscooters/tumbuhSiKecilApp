import 'package:fl_chart/fl_chart.dart';
import 'package:flutter/material.dart';
import 'package:tumbuh_sikecil_app/core/constants/app_colors.dart';
import 'package:tumbuh_sikecil_app/features/growth/domain/entities/growth_record_entity.dart';

class WhoGrowthChart extends StatefulWidget {
  final List<GrowthRecordEntity> records;
  final bool isBoy;

  const WhoGrowthChart({super.key, required this.records, required this.isBoy});

  @override
  State<WhoGrowthChart> createState() => _WhoGrowthChartState();
}

class _WhoGrowthChartState extends State<WhoGrowthChart> {
  // mode : 0 = bayi (0-24 bulan), 1 = Balita (24-60 bulan)
  int _selectedPhase = 0;

  @override
  Widget build(BuildContext context) {
    if (widget.records.isEmpty) {
      return Container(
        height: 200,
        decoration: BoxDecoration(
          color: Colors.white,
          borderRadius: BorderRadius.circular(16),
          border: Border.all(color: Colors.grey.shade200),
        ),
        alignment: Alignment.center,
        child: const Text(
          'Belum ada data penimbangan untuk anak ini',
          style: TextStyle(color: AppColors.textMuted),
        ),
      );
    }

    final isPhaseBaby = _selectedPhase == 0;

    // fiter data anak berdasarkan rentang usia yang dipilih
    final filteredRecords = widget.records.where((r) {
      return isPhaseBaby
          ? (r.ageInMonths <= 24)
          : (r.ageInMonths >= 24 && r.ageInMonths <= 60);
    }).toList();

    // titik pengukuran aktual anak (X : Usia bulan, Y : Berat badan Kg)
    final childSpots = filteredRecords.map((r) {
      return FlSpot(r.ageInMonths.toDouble(), r.weightKg);
    }).toList();

    final whoMedianSpots = isPhaseBaby
        ? (widget.isBoy
              ? const [
                  FlSpot(0, 3.3),
                  FlSpot(2, 5.6),
                  FlSpot(4, 7.0),
                  FlSpot(6, 7.9),
                  FlSpot(9, 8.9),
                  FlSpot(12, 9.6),
                  FlSpot(18, 10.9),
                  FlSpot(24, 12.2),
                ]
              : const [
                  FlSpot(0, 3.2),
                  FlSpot(2, 5.1),
                  FlSpot(4, 6.4),
                  FlSpot(6, 7.3),
                  FlSpot(9, 8.2),
                  FlSpot(12, 8.9),
                  FlSpot(18, 10.2),
                  FlSpot(24, 11.5),
                ])
        : (widget.isBoy
              ? const [
                  FlSpot(24, 12.2),
                  FlSpot(36, 14.3),
                  FlSpot(48, 16.3),
                  FlSpot(60, 18.3),
                ]
              : const [
                  FlSpot(24, 11.5),
                  FlSpot(36, 13.9),
                  FlSpot(48, 16.1),
                  FlSpot(60, 18.2),
                ]);

    // Garis batas bawah -2 SD (Resiko gizi buruk)
    final whoMinus2SdSpots = isPhaseBaby
        ? (widget.isBoy
              ? const [
                  FlSpot(0, 2.5),
                  FlSpot(2, 4.3),
                  FlSpot(4, 5.6),
                  FlSpot(6, 6.4),
                  FlSpot(9, 7.1),
                  FlSpot(12, 7.7),
                  FlSpot(18, 8.8),
                  FlSpot(24, 9.7),
                ]
              : const [
                  FlSpot(0, 2.4),
                  FlSpot(2, 3.9),
                  FlSpot(4, 5.0),
                  FlSpot(6, 5.7),
                  FlSpot(9, 6.5),
                  FlSpot(12, 7.0),
                  FlSpot(18, 8.1),
                  FlSpot(24, 9.0),
                ])
        : (widget.isBoy
              ? const [
                  FlSpot(24, 9.7),
                  FlSpot(36, 11.3),
                  FlSpot(48, 12.7),
                  FlSpot(60, 14.1),
                ]
              : const [
                  FlSpot(24, 9.0),
                  FlSpot(36, 10.0),
                  FlSpot(48, 12.3),
                  FlSpot(60, 13.7),
                ]);

    // Batas Sumbu X dan Y
    final double minX = isPhaseBaby ? 0 : 24;
    final double maxX = isPhaseBaby ? 24 : 60;
    final double minY = isPhaseBaby ? 2 : 8;
    final double maxY = isPhaseBaby ? 16 : 26;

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
          Row(
            mainAxisAlignment: MainAxisAlignment.spaceBetween,
            children: [
              const Expanded(
                child: Text(
                  'Kurva Berat Badan (WHO)',
                  style: TextStyle(fontWeight: FontWeight.bold, fontSize: 15),
                ),
              ),
              const SizedBox(width: 8),
              // segment Button toggle Usia
              Container(
                decoration: BoxDecoration(
                  color: Colors.grey.shade100,
                  borderRadius: BorderRadius.circular(8),
                ),
                child: Row(
                  children: [
                    _toggleButton('0 - 24 bulan', 0),
                    _toggleButton('2 - 5 Tahun', 1),
                  ],
                ),
              ),
            ],
          ),
          const SizedBox(height: 12),

          Row(
            children: [
              _legendDot(AppColors.primary, 'Anak'),
              const SizedBox(width: 8),
              _legendDot(AppColors.success, 'Median Standart'),
              const SizedBox(width: 8),
              _legendDot(AppColors.danger, '-2 SD (Gizi Kurang)'),
            ],
          ),
          const SizedBox(height: 16),

          // render LineChart
          SizedBox(
            height: 200,
            child: LineChart(
              LineChartData(
                minX: minX,
                maxX: maxX,
                minY: minY,
                maxY: maxY,
                gridData: FlGridData(
                  show: true,
                  drawVerticalLine: false,
                  getDrawingHorizontalLine: (value) => FlLine(
                    color: Colors.grey.withValues(alpha: 0.12),
                    strokeWidth: 1,
                  ),
                ),
                titlesData: FlTitlesData(
                  rightTitles: const AxisTitles(
                    sideTitles: SideTitles(showTitles: false),
                  ),
                  topTitles: const AxisTitles(
                    sideTitles: SideTitles(showTitles: false),
                  ),
                  bottomTitles: AxisTitles(
                    axisNameWidget: const Text(
                      'Usia (Bulan)',
                      style: TextStyle(
                        fontSize: 10,
                        color: AppColors.textMuted,
                      ),
                    ),
                    sideTitles: SideTitles(
                      showTitles: true,
                      interval: isPhaseBaby ? 6 : 12,
                      getTitlesWidget: (val, meta) => Text(
                        '${val.toInt()} bln',
                        style: const TextStyle(fontSize: 10),
                      ),
                    ),
                  ),
                  leftTitles: AxisTitles(
                    axisNameWidget: const Text(
                      'Berat (Kg)',
                      style: TextStyle(
                        fontSize: 10,
                        color: AppColors.textMuted,
                      ),
                    ),
                    sideTitles: SideTitles(
                      showTitles: true,
                      interval: 3,
                      getTitlesWidget: (value, meta) => Text(
                        '${value.toInt()}',
                        style: const TextStyle(fontSize: 10),
                      ),
                    ),
                  ),
                ),
                borderData: FlBorderData(show: false),
                lineBarsData: [
                  // Garis Pertumbuhan aktual anak (Ungu solid dengan linkaran titik)
                  LineChartBarData(
                    spots: childSpots,
                    isCurved: true,
                    color: AppColors.primary,
                    barWidth: 3,
                    dotData: const FlDotData(show: true),
                  ),
                  // Garis median WHO (Hijau putus-putus)
                  LineChartBarData(
                    spots: whoMedianSpots,
                    isCurved: true,
                    color: AppColors.success.withValues(alpha: 0.7),
                    barWidth: 1.5,
                    dashArray: [5, 5],
                    dotData: const FlDotData(show: false),
                  ),
                  // Garis Batas bawah -2 SD (Metah putus-putus)
                  LineChartBarData(
                    spots: whoMinus2SdSpots,
                    isCurved: true,
                    color: AppColors.danger.withValues(alpha: 0.6),
                    barWidth: 1.5,
                    dashArray: [4, 4],
                    dotData: const FlDotData(show: false),
                  ),
                ],
              ),
            ),
          ),
        ],
      ),
    );
  }

  Widget _legendDot(Color color, String label) {
    return Row(
      children: [
        Container(
          width: 8,
          height: 8,
          decoration: BoxDecoration(color: color, shape: BoxShape.circle),
        ),
        const SizedBox(width: 4),
        Text(
          label,
          style: const TextStyle(fontSize: 10, color: AppColors.textMuted),
        ),
      ],
    );
  }

  Widget _toggleButton(String title, int index) {
    final isSelected = _selectedPhase == index;
    return GestureDetector(
      onTap: () => setState(() => _selectedPhase = index),
      child: Container(
        padding: const EdgeInsets.symmetric(horizontal: 10, vertical: 4),
        decoration: BoxDecoration(
          color: isSelected ? AppColors.primary : Colors.transparent,
          borderRadius: BorderRadius.circular(8),
        ),
        child: Text(
          title,
          style: TextStyle(
            fontSize: 11,
            fontWeight: isSelected ? FontWeight.bold : FontWeight.normal,
            color: isSelected ? Colors.white : AppColors.textMuted,
          ),
        ),
      ),
    );
  }
}
