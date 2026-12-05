import 'package:flutter/material.dart';
import 'package:flutter_bloc/flutter_bloc.dart';
import 'package:intl/intl.dart';
import 'package:tumbuh_sikecil_app/core/storage/token_storage.dart';
import 'package:tumbuh_sikecil_app/features/auth/presentation/widgets/premium_upgrade_modal.dart';
import 'package:tumbuh_sikecil_app/features/growth/presentation/widget/kia_pdf_report_generator.dart';
import 'package:tumbuh_sikecil_app/features/growth/presentation/widget/nutrition_education_card.dart';
import 'package:tumbuh_sikecil_app/features/immunization/domain/entitites/vaccine_schedule_entity.dart';
import 'package:tumbuh_sikecil_app/features/immunization/presentation/bloc/immunization_bloc.dart';
import 'package:tumbuh_sikecil_app/features/immunization/presentation/bloc/immunization_event.dart';
import 'package:tumbuh_sikecil_app/features/immunization/presentation/bloc/immunization_state.dart';
import 'package:tumbuh_sikecil_app/injection_container.dart' as di;
import 'package:tumbuh_sikecil_app/core/constants/app_colors.dart';
import 'package:tumbuh_sikecil_app/features/child/domain/entities/child_entity.dart';
import 'package:tumbuh_sikecil_app/features/growth/domain/entities/growth_record_entity.dart';
import 'package:tumbuh_sikecil_app/features/growth/presentation/bloc/growth_bloc.dart';
import 'package:tumbuh_sikecil_app/features/growth/presentation/bloc/growth_event.dart';
import 'package:tumbuh_sikecil_app/features/growth/presentation/bloc/growth_state.dart';
import 'package:tumbuh_sikecil_app/features/growth/presentation/widget/add_measurement_dialog.dart';
import 'package:tumbuh_sikecil_app/features/growth/presentation/widget/share_card_modal.dart';
import 'package:tumbuh_sikecil_app/features/growth/presentation/widget/who_growth_chart.dart';
import 'package:tumbuh_sikecil_app/features/immunization/presentation/pages/immunization_schedule_page.dart';

class GrowthDashboardPage extends StatefulWidget {
  final ChildEntity child;

  const GrowthDashboardPage({super.key, required this.child});

  @override
  State<GrowthDashboardPage> createState() => _GrowthDashboardPageState();
}

class _GrowthDashboardPageState extends State<GrowthDashboardPage> {
  @override
  void initState() {
    super.initState();
    context.read<GrowthBloc>().add(FetchGrowthHistoryEvent(widget.child.id));
    context.read<ImmunizationBloc>().add(FetchVaccinesEvent(widget.child.id));
  }

  void _openAddMeasurementModal() {
    showModalBottomSheet(
      context: context,
      isScrollControlled: true,
      shape: const RoundedRectangleBorder(
        borderRadius: BorderRadius.vertical(top: Radius.circular(20)),
      ),
      builder: (_) => AddMeasurementDialog(childId: widget.child.id),
    );
  }

  @override
  Widget build(BuildContext context) {
    final isBoy = widget.child.gender == 'BOY';

    return Scaffold(
      backgroundColor: AppColors.background,
      appBar: AppBar(
        title: Text(widget.child.name),
        backgroundColor: Colors.white,
        elevation: 0,
        foregroundColor: AppColors.textDark,
        actions: [
          BlocBuilder<GrowthBloc, GrowthState>(
            builder: (context, state) {
              if (state is GrowthLoaded && state.records.isNotEmpty) {
                return IconButton(
                  tooltip: 'Bagikan Kartu Tumbuh Kembang',
                  onPressed: () {
                    showModalBottomSheet(
                      context: context,
                      isScrollControlled: true,
                      backgroundColor: Colors.transparent,
                      builder: (_) => ShareCardModal(
                        child: widget.child,
                        latestRecord: state.records.last,
                      ),
                    );
                  },
                  icon: const Icon(
                    Icons.share_outlined,
                    color: AppColors.primary,
                  ),
                );
              }
              return const SizedBox.shrink();
            },
          ),

          IconButton(
            tooltip: 'Buku Vaksin IDAI',
            onPressed: () {
              Navigator.push(
                context,
                MaterialPageRoute(
                  builder: (_) => ImmunizationSchedulePage(child: widget.child),
                ),
              );
            },
            icon: const Icon(Icons.vaccines_outlined, color: AppColors.primary),
          ),

          IconButton(
            tooltip: 'Cetak Laporan PDF Buku KIA',
            icon: const Icon(
              Icons.picture_as_pdf_outlined,
              color: AppColors.primary,
            ),
            onPressed: () async {
              final isPremium = await di.sl<TokenStorage>().isUserPremium();

              if (!isPremium) {
                if (context.mounted) {
                  showModalBottomSheet(
                    context: context,
                    isScrollControlled: true,
                    shape: const RoundedRectangleBorder(
                      borderRadius: BorderRadius.vertical(
                        top: Radius.circular(28),
                      ),
                    ),
                    builder: (_) => PremiumUpgradeModal(
                      onUpgradeSuccess: () async {
                        await di.sl<TokenStorage>().setPremiumStatus(true);
                        if (!context.mounted) return;
                        ScaffoldMessenger.of(context).showSnackBar(
                          const SnackBar(
                            content: Text(
                              'Selamat! Akses VIP Aktif. Anda bebas mencetak Laporan PDF KIA',
                            ),
                            backgroundColor: AppColors.success,
                          ),
                        );
                      },
                    ),
                  );
                }
                return;
              }

              // Jika User VIP, Generate PDF Buku KIA Medis
              final growthRecords =
                  context.read<GrowthBloc>().state is GrowthLoaded
                  ? (context.read<GrowthBloc>().state as GrowthLoaded).records
                  : <GrowthRecordEntity>[];

              final vaccineSchedules =
                  context.read<ImmunizationBloc>().state is ImmunizationLoaded
                  ? (context.read<ImmunizationBloc>().state
                            as ImmunizationLoaded)
                        .allVaccines
                  : <VaccineScheduleEntity>[];

              await KiaPdfReportGenerator.generateAndPrint(
                child: widget.child,
                growthRecord: growthRecords,
                vaccineSchedules: vaccineSchedules,
              );
            },
          ),
        ],
      ),
      body: BlocConsumer<GrowthBloc, GrowthState>(
        listener: (context, state) {
          if (state is GrowthMeasurementAddedSuccess) {
            ScaffoldMessenger.of(context).showSnackBar(
              SnackBar(
                content: Text(
                  'Status Gizi Terhitung: ${state.record.weightForAgeStatus}',
                ),
                backgroundColor: AppColors.success,
              ),
            );
          } else if (state is GrowthFailure) {
            ScaffoldMessenger.of(context).showSnackBar(
              SnackBar(
                content: Text(state.message),
                backgroundColor: AppColors.danger,
              ),
            );
          }
        },
        builder: (context, state) {
          if (state is GrowthLoading) {
            return const Center(
              child: CircularProgressIndicator(color: AppColors.primary),
            );
          }

          if (state is GrowthLoaded) {
            final records = state.records;
            final latest = records.isNotEmpty ? records.last : null;

            return RefreshIndicator(
              onRefresh: () async {
                context.read<GrowthBloc>().add(
                  FetchGrowthHistoryEvent(widget.child.id),
                );
              },
              child: SingleChildScrollView(
                physics: const AlwaysScrollableScrollPhysics(),
                padding: const EdgeInsets.all(20),
                child: Column(
                  children: [
                    // Kartu ringkasan Status Gizi terkini
                    if (latest != null) ...[
                      _summaryCard(latest),
                      const SizedBox(height: 16),
                    ],

                    // Grafik kurva WHO
                    WhoGrowthChart(records: records, isBoy: isBoy),
                    const SizedBox(height: 24),

                    // Kartu Panduan Nutrisi & MPASI Cerdas
                    if (latest != null) ...[
                      NutritionEducationCard(latestRecord: latest),
                      const SizedBox(height: 24),
                    ] else
                      const SizedBox(height: 8),

                    // Riwayat timbangan
                    const Text(
                      'Riwayat Timbangan',
                      style: TextStyle(
                        fontWeight: FontWeight.bold,
                        fontSize: 16,
                      ),
                    ),
                    const SizedBox(height: 12),

                    if (records.isEmpty)
                      const Center(
                        child: Padding(
                          padding: EdgeInsets.all(24),
                          child: Text(
                            'Belum ada Catatan timbang',
                            style: TextStyle(color: AppColors.textMuted),
                          ),
                        ),
                      )
                    else
                      ListView.separated(
                        shrinkWrap: true,
                        physics: const NeverScrollableScrollPhysics(),
                        separatorBuilder: (_, _) => const SizedBox(height: 10),
                        itemCount: records.length,
                        itemBuilder: (context, index) {
                          // Tampilkan dari yang paling baru
                          final item = records[records.length - 1 - index];
                          final isNormal =
                              item.weightForAgeZScore >= -2.0 &&
                              item.weightForAgeZScore <= 1.0;

                          return Container(
                            padding: const EdgeInsets.all(14),
                            decoration: BoxDecoration(
                              color: Colors.white,
                              borderRadius: BorderRadius.circular(12),
                              border: Border.all(color: Colors.grey.shade200),
                            ),
                            child: Row(
                              children: [
                                Container(
                                  padding: const EdgeInsets.all(10),
                                  decoration: BoxDecoration(
                                    color:
                                        (isNormal
                                                ? AppColors.success
                                                : AppColors.danger)
                                            .withValues(alpha: 0.12),
                                    shape: BoxShape.circle,
                                  ),
                                  child: Icon(
                                    isNormal
                                        ? Icons.check_circle
                                        : Icons.warning_amber_rounded,
                                    color: isNormal
                                        ? AppColors.success
                                        : AppColors.danger,
                                    size: 20,
                                  ),
                                ),
                                const SizedBox(width: 14),
                                Expanded(
                                  child: Column(
                                    crossAxisAlignment:
                                        CrossAxisAlignment.start,
                                    children: [
                                      Text(
                                        'Usia ${item.ageInMonths} Bulan - ${item.weightKg} Kg / ${item.heightCm} cm',
                                        style: const TextStyle(
                                          fontWeight: FontWeight.bold,
                                          fontSize: 14,
                                        ),
                                      ),
                                      const SizedBox(height: 2),
                                      Text(
                                        '${item.weightForAgeStatus} (Z-Score: ${item.weightForAgeZScore})',
                                        style: TextStyle(
                                          color: isNormal
                                              ? AppColors.success
                                              : AppColors.danger,
                                          fontSize: 12,
                                        ),
                                      ),
                                    ],
                                  ),
                                ),
                                Text(
                                  DateFormat('dd MMM yyyy')
                                      .format(item.measurementDate),
                                  style: const TextStyle(
                                    color: AppColors.textMuted,
                                    fontSize: 12,
                                  ),
                                ),
                              ],
                            ),
                          );
                        },
                      ),
                  ],
                ),
              ),
            );
          }
          return const SizedBox.shrink();
        },
      ),
      floatingActionButton: FloatingActionButton.extended(
        backgroundColor: AppColors.primary,
        onPressed: _openAddMeasurementModal,
        icon: const Icon(Icons.add, color: Colors.white),
        label: const Text(
          'Input Timbangan Anak',
          style: TextStyle(color: Colors.white),
        ),
      ),
    );
  }

  Widget _summaryCard(GrowthRecordEntity latest) {
    return Container(
      padding: const EdgeInsets.all(16),
      decoration: BoxDecoration(
        color: AppColors.primaryLight.withValues(alpha: 0.15),
        borderRadius: BorderRadius.circular(16),
        border: Border.all(
          color: AppColors.primaryLight.withValues(alpha: 0.3),
        ),
      ),
      child: Row(
        children: [
          Container(
            padding: const EdgeInsets.all(12),
            decoration: const BoxDecoration(
              color: AppColors.primary,
              shape: BoxShape.circle,
            ),
            child: const Icon(
              Icons.monitor_weight_outlined,
              color: Colors.white,
              size: 28,
            ),
          ),
          const SizedBox(width: 14),
          Expanded(
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                const Text(
                  'Status Gizi Terkini',
                  style: TextStyle(color: AppColors.textMuted, fontSize: 12),
                ),
                Text(
                  latest.weightForAgeStatus,
                  style: const TextStyle(
                    fontWeight: FontWeight.bold,
                    fontSize: 16,
                    color: AppColors.textDark,
                  ),
                ),
                Text(
                  '${latest.weightKg} Kg - ${latest.heightCm} Cm - Z-score: ${latest.weightForAgeZScore}',
                  style: const TextStyle(
                    fontSize: 12,
                    color: AppColors.textMuted,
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
