import 'package:flutter/material.dart';
import 'package:flutter_bloc/flutter_bloc.dart';
import 'package:intl/intl.dart';
import 'package:tumbuh_sikecil_app/core/notification/notification_service.dart';
import 'package:tumbuh_sikecil_app/injection_container.dart' as di;
import 'package:tumbuh_sikecil_app/core/constants/app_colors.dart';
import 'package:tumbuh_sikecil_app/features/child/domain/entities/child_entity.dart';
import 'package:tumbuh_sikecil_app/features/immunization/domain/entitites/vaccine_schedule_entity.dart';
import 'package:tumbuh_sikecil_app/features/immunization/presentation/bloc/immunization_bloc.dart';
import 'package:tumbuh_sikecil_app/features/immunization/presentation/bloc/immunization_event.dart';
import 'package:tumbuh_sikecil_app/features/immunization/presentation/bloc/immunization_state.dart';
import 'package:tumbuh_sikecil_app/features/immunization/presentation/widgets/complete_vaccine_dialog.dart';

class ImmunizationSchedulePage extends StatefulWidget {
  final ChildEntity child;
  const ImmunizationSchedulePage({super.key, required this.child});

  @override
  State<ImmunizationSchedulePage> createState() =>
      _ImmunizationSchedulePageState();
}

class _ImmunizationSchedulePageState extends State<ImmunizationSchedulePage>
    with SingleTickerProviderStateMixin {
  late TabController _tabController;

  @override
  void initState() {
    super.initState();
    _tabController = TabController(length: 3, vsync: this);
    context.read<ImmunizationBloc>().add(FetchVaccinesEvent(widget.child.id));
  }

  @override
  void dispose() {
    _tabController.dispose();
    super.dispose();
  }

  void _openCompleteDialog(VaccineScheduleEntity schedule) {
    showModalBottomSheet(
      context: context,
      isScrollControlled: true,
      useSafeArea: true,
      builder: (_) => CompleteVaccineDialog(
        childId: widget.child.id,
        schedule: schedule,
        onSubmit:
            ({
              required administeredDate,
              required clinicName,
              batchNumber,
              notes,
            }) {
              context.read<ImmunizationBloc>().add(
                CompleteVaccineSubmittedEvent(
                  childId: widget.child.id,
                  scheduleId: schedule.id,
                  administeredDate: administeredDate,
                  clinicName: clinicName,
                  batchNumber: batchNumber,
                  notes: notes,
                ),
              );
            },
      ),
    );
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      backgroundColor: AppColors.background,
      appBar: AppBar(
        title: Text('Buku Imunisasi ${widget.child.name}'),
        backgroundColor: Colors.white,
        foregroundColor: AppColors.textDark,
        elevation: 0,
      ),
      body: BlocConsumer<ImmunizationBloc, ImmunizationState>(
        listener: (context, state) {
          if (state is ImmunizationActionSuccess) {
            ScaffoldMessenger.of(context).showSnackBar(
              SnackBar(
                content: Text(state.message),
                backgroundColor: AppColors.success,
              ),
            );
          } else if (state is ImmunizationError) {
            ScaffoldMessenger.of(context).showSnackBar(
              SnackBar(
                content: Text(state.message),
                backgroundColor: AppColors.danger,
              ),
            );
          }
        },
        builder: (context, state) {
          if (state is ImmunizationLoading) {
            return const Center(
              child: CircularProgressIndicator(color: AppColors.primary),
            );
          }

          if (state is ImmunizationLoaded) {
            for (final vaccine in state.upcomingVaccines) {
              di.sl<NotificationService>().scheduleVaccineReminder(
                id: vaccine.id.hashCode,
                childName: widget.child.name,
                vaccineName: vaccine.vaccineName,
                dueDate: vaccine.dueDate,
              );

              di.sl<NotificationService>().scheduleMonthlyPosyanduReminder(
                id: widget.child.id.hashCode,
                childName: widget.child.name,
                dayOfMonth: 10,
              );
            }

            return Column(
              children: [
                _buildProgressHeader(state),

                Container(
                  color: Colors.white,
                  child: TabBar(
                    controller: _tabController,
                    indicatorColor: AppColors.primary,
                    labelColor: AppColors.primary,
                    unselectedLabelColor: AppColors.textMuted,
                    labelStyle: const TextStyle(fontWeight: FontWeight.bold),
                    tabs: [
                      Tab(
                        text: 'Akan Datang (${state.upcomingVaccines.length})',
                      ),
                      Tab(text: 'Terlewat (${state.overdueVaccines.length})'),
                      Tab(text: 'Selesai (${state.completedVaccines.length})'),
                    ],
                  ),
                ),

                Expanded(
                  child: TabBarView(
                    controller: _tabController,
                    children: [
                      _buildVaccineList(
                        state.upcomingVaccines,
                        'Tidak ada vaksin yang akan datang.',
                      ),
                      _buildVaccineList(
                        state.overdueVaccines,
                        'Hebat! Tidak ada vaksin yang terlewat.',
                      ),
                      _buildVaccineList(
                        state.completedVaccines,
                        'Belum ada vaksin yang ditandai selesai.',
                      ),
                    ],
                  ),
                ),
              ],
            );
          } else if (state is ImmunizationActionSuccess) {
            ScaffoldMessenger.of(context).showSnackBar(
              SnackBar(
                content: Text(state.message),
                backgroundColor: AppColors.success,
              ),
            );
          }
          return SizedBox.shrink();
        },
      ),
    );
  }

  Widget _buildProgressHeader(ImmunizationLoaded state) {
    return Container(
      padding: const EdgeInsets.all(16),
      margin: const EdgeInsets.all(16),
      decoration: BoxDecoration(
        color: Colors.white,
        borderRadius: BorderRadius.circular(16),
        boxShadow: [
          BoxShadow(
            color: Colors.black.withValues(alpha: 0.04),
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
              const Text(
                'Kelengkapan Imunisasi Dasar IDAI',
                style: TextStyle(fontWeight: FontWeight.bold, fontSize: 14),
              ),
              Text(
                '${(state.completionRate * 100).toInt()}%',
                style: const TextStyle(
                  fontWeight: FontWeight.bold,
                  fontSize: 16,
                  color: AppColors.primary,
                ),
              ),
            ],
          ),
          const SizedBox(height: 8),
          ClipRRect(
            borderRadius: BorderRadiusGeometry.circular(8),
            child: LinearProgressIndicator(
              value: state.completionRate,
              minHeight: 10,
              backgroundColor: Colors.grey.shade200,
              valueColor: const AlwaysStoppedAnimation<Color>(
                AppColors.primary,
              ),
            ),
          ),
          const SizedBox(height: 6),
          Text(
            '${state.completedCount} dari ${state.totalCount} imunisasi telah diterima',
            style: const TextStyle(fontSize: 12, color: AppColors.textMuted),
          ),
        ],
      ),
    );
  }

  Widget _buildVaccineList(
    List<VaccineScheduleEntity> items,
    String emptyMessage,
  ) {
    if (items.isEmpty) {
      return Center(
        child: Padding(
          padding: const EdgeInsets.all(32),
          child: Column(
            mainAxisAlignment: MainAxisAlignment.center,
            children: [
              Icon(
                Icons.check_circle_outline,
                size: 64,
                color: Colors.grey.shade400,
              ),
              const SizedBox(height: 12),
              Text(
                emptyMessage,
                textAlign: TextAlign.center,
                style: const TextStyle(color: AppColors.textMuted),
              ),
            ],
          ),
        ),
      );
    }

    return ListView.separated(
      padding: const EdgeInsets.all(16),
      itemBuilder: (context, index) {
        final item = items[index];
        return _buildVaccineCard(item);
      },
      separatorBuilder: (_, _) => const SizedBox(height: 12),
      itemCount: items.length,
    );
  }

  Widget _buildVaccineCard(VaccineScheduleEntity item) {
    final dateFormat = DateFormat('dd MMM yyyy');
    Color badgeColor;
    String badgeLabel;

    if (item.isComplete) {
      badgeColor = AppColors.success;
      badgeLabel = 'Selesai';
    } else if (item.isOverdue) {
      badgeColor = AppColors.danger;
      badgeLabel = 'Terlewat';
    } else {
      badgeColor = Colors.orange;
      badgeLabel = 'Akan Datang';
    }

    return Card(
      elevation: 0,
      shape: RoundedRectangleBorder(
        borderRadius: BorderRadiusGeometry.circular(14),
        side: BorderSide(color: Colors.grey.shade200),
      ),
      child: Padding(
        padding: const EdgeInsets.all(14),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Row(
              children: [
                Expanded(
                  child: Text(
                    item.vaccineName,
                    style: const TextStyle(
                      fontWeight: FontWeight.bold,
                      fontSize: 16,
                    ),
                  ),
                ),
                Container(
                  padding: const EdgeInsets.symmetric(
                    horizontal: 10,
                    vertical: 4,
                  ),
                  decoration: BoxDecoration(
                    color: badgeColor.withValues(alpha: 0.12),
                    borderRadius: BorderRadius.circular(20),
                  ),
                  child: Text(
                    badgeLabel,
                    style: TextStyle(
                      color: badgeColor,
                      fontWeight: FontWeight.bold,
                      fontSize: 11,
                    ),
                  ),
                ),
              ],
            ),
            const SizedBox(height: 6),

            Text(
              'Rekomendasi IDAI: Usia ${item.recommendedAgeInMonth} Bulan',
              style: const TextStyle(fontSize: 12, color: AppColors.textMuted),
            ),
            const SizedBox(height: 4),
            Text(
              'Jatuh Tempo: ${dateFormat.format(item.dueDate)}',
              style: const TextStyle(fontSize: 12, color: AppColors.textDark),
            ),

            if (item.isComplete) ...[
              const Divider(height: 16),
              Row(
                children: [
                  const Icon(
                    Icons.verified,
                    size: 16,
                    color: AppColors.success,
                  ),
                  const SizedBox(width: 6),
                  Expanded(
                    child: Text(
                      'Disuntik: ${item.administeredDate != null ? dateFormat.format(item.administeredDate!) : "-"} di ${item.clinicName ?? "-"}',
                      style: const TextStyle(
                        fontSize: 12,
                        color: AppColors.textDark,
                      ),
                    ),
                  ),
                ],
              ),
              if (item.batchNumber != null && item.batchNumber!.isNotEmpty)
                Padding(
                  padding: const EdgeInsetsGeometry.only(top: 2, left: 22),
                  child: Text(
                    'No. Batch: ${item.batchNumber}',
                    style: const TextStyle(
                      fontSize: 11,
                      color: AppColors.textMuted,
                    ),
                  ),
                ),
              if (item.notes != null && item.notes!.isNotEmpty)
                Padding(
                  padding: const EdgeInsetsGeometry.only(top: 2, left: 22),
                  child: Text(
                    'Catatan: ${item.notes}',
                    style: const TextStyle(
                      fontSize: 11,
                      color: AppColors.textMuted,
                    ),
                  ),
                ),
            ] else ...[
              const SizedBox(height: 10),
              Align(
                alignment: Alignment.centerRight,
                child: OutlinedButton.icon(
                  style: OutlinedButton.styleFrom(
                    foregroundColor: AppColors.primary,
                    side: const BorderSide(color: AppColors.primary),
                    shape: RoundedRectangleBorder(
                      borderRadius: BorderRadiusGeometry.circular(10),
                    ),
                    padding: const EdgeInsets.symmetric(
                      horizontal: 14,
                      vertical: 8,
                    ),
                  ),
                  onPressed: () => _openCompleteDialog(item),
                  icon: const Icon(Icons.edit_calendar, size: 16),
                  label: const Text(
                    'Catat vaksinasi',
                    style: TextStyle(fontSize: 12),
                  ),
                ),
              ),
            ],
          ],
        ),
      ),
    );
  }
}
