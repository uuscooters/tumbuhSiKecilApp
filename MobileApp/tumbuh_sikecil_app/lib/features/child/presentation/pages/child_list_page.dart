import 'package:flutter/material.dart';
import 'package:flutter_bloc/flutter_bloc.dart';
import 'package:intl/intl.dart';
import 'package:tumbuh_sikecil_app/core/storage/token_storage.dart';
import 'package:tumbuh_sikecil_app/features/auth/presentation/widgets/premium_upgrade_modal.dart';
import 'package:tumbuh_sikecil_app/injection_container.dart' as di;
import 'package:tumbuh_sikecil_app/core/constants/app_colors.dart';
import 'package:tumbuh_sikecil_app/features/auth/domain/entities/auth_token_entity.dart';
import 'package:tumbuh_sikecil_app/features/auth/presentation/bloc/auth_bloc.dart';
import 'package:tumbuh_sikecil_app/features/auth/presentation/bloc/auth_event.dart';
import 'package:tumbuh_sikecil_app/features/child/domain/entities/child_entity.dart';
import 'package:tumbuh_sikecil_app/features/child/presentation/bloc/child_bloc.dart';
import 'package:tumbuh_sikecil_app/features/child/presentation/bloc/child_event.dart';
import 'package:tumbuh_sikecil_app/features/child/presentation/bloc/child_state.dart';
import 'package:tumbuh_sikecil_app/features/child/presentation/pages/add_child_page.dart';
import 'package:tumbuh_sikecil_app/features/growth/presentation/pages/growth_dashboard_page.dart';

class ChildListPage extends StatefulWidget {
  final AuthTokenEntity user;

  const ChildListPage({super.key, required this.user});

  @override
  State<ChildListPage> createState() => _ChildListPageState();
}

class _ChildListPageState extends State<ChildListPage> {
  @override
  void initState() {
    super.initState();
    context.read<ChildBloc>().add(FetchChildrenEvent());
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      backgroundColor: AppColors.background,
      appBar: AppBar(
        title: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            const Text(
              'Tumbuh si Kecil',
              style: TextStyle(fontSize: 10, fontWeight: FontWeight.bold),
            ),
            Text(
              'Akun: ${widget.user.fullName}',
              style: const TextStyle(fontSize: 12, color: AppColors.textMuted),
            ),
          ],
        ),
        backgroundColor: Colors.white,
        elevation: 0,
        foregroundColor: AppColors.textDark,
        actions: [
          IconButton(
            tooltip: 'Keluar Akun',
            onPressed: () {
              context.read<AuthBloc>().add(LogoutEvent());
            },
            icon: const Icon(Icons.logout, color: AppColors.danger),
          ),
        ],
      ),
      body: BlocBuilder<ChildBloc, ChildState>(
        builder: (context, state) {
          if (state is ChildLoading) {
            return const Center(
              child: CircularProgressIndicator(color: AppColors.primary),
            );
          }

          if (state is ChildFailure) {
            return Center(
              child: Padding(
                padding: const EdgeInsetsGeometry.all(24),
                child: Column(
                  children: [
                    const Icon(
                      Icons.error_outline,
                      size: 64,
                      color: AppColors.danger,
                    ),
                    const SizedBox(height: 12),
                    Text(state.message, textAlign: TextAlign.center),
                    const SizedBox(height: 16),
                    ElevatedButton(
                      onPressed: () =>
                          context.read<ChildBloc>().add(FetchChildrenEvent()),
                      child: const Text('Coba Lagi'),
                    ),
                  ],
                ),
              ),
            );
          }

          if (state is ChildLoaded) {
            final children = state.children;

            if (children.isEmpty) {
              return _emptyState(context);
            }

            return RefreshIndicator(
              onRefresh: () async =>
                  context.read<ChildBloc>().add(FetchChildrenEvent()),
              child: ListView.separated(
                padding: const EdgeInsets.all(20),
                separatorBuilder: (_, _) => const SizedBox(height: 16),
                itemCount: children.length,
                itemBuilder: (context, index) {
                  final child = children[index];
                  return _childCard(context, child);
                },
              ),
            );
          }

          return const SizedBox.shrink();
        },
      ),
      floatingActionButton: FloatingActionButton.extended(
        backgroundColor: AppColors.primary,
        onPressed: () async {
          final isPremium = await di.sl<TokenStorage>().isUserPremium();
          final curentChildrenCount =
              context.read<ChildBloc>().state is ChildLoaded
              ? (context.read<ChildBloc>().state as ChildLoaded).children.length
              : 0;

          if (!isPremium && curentChildrenCount >= 1) {
            if (context.mounted) {
              showModalBottomSheet(
                context: context,
                isScrollControlled: true,
                shape: const RoundedRectangleBorder(
                  borderRadius: BorderRadiusGeometry.vertical(
                    top: Radius.circular(28),
                  ),
                ),
                builder: (_) => PremiumUpgradeModal(
                  onUpgradeSuccess: () async {
                    await di.sl<TokenStorage>().saveUser(
                      id: widget.user.userId,
                      fullName: widget.user.fullName,
                      email: widget.user.email,
                      isPremium: true,
                    );
                    ScaffoldMessenger.of(context).showSnackBar(
                      const SnackBar(
                        content: Text(
                          'Selamat! AKun VIP aktif. Anda bebas menambahkan profil anak,',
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

          if (context.mounted) {
            Navigator.push(
              context,
              MaterialPageRoute(builder: (_) => const AddChildPage()),
            );
          }

          if (!context.mounted) return;
        },
        icon: const Icon(Icons.add, color: Colors.white),
        label: const Text('Tambah Anak', style: TextStyle(color: Colors.white)),
      ),
    );
  }

  Widget _emptyState(BuildContext context) {
    return Center(
      child: Padding(
        padding: const EdgeInsets.all(32),
        child: Column(
          children: [
            Container(
              padding: const EdgeInsets.all(24),
              decoration: BoxDecoration(
                color: AppColors.primary.withValues(alpha: 0.08),
                shape: BoxShape.circle,
              ),
              child: const Icon(
                Icons.child_care_outlined,
                size: 80,
                color: AppColors.primary,
              ),
            ),
            const SizedBox(height: 8),
            const Text(
              'Daftarkan buah hati tercinta untuk mulai memantau kurva berat badan & jadwal vaksinnya',
              textAlign: TextAlign.center,
              style: TextStyle(color: AppColors.textMuted, height: 1.4),
            ),
            const SizedBox(height: 24),
            ElevatedButton.icon(
              style: ElevatedButton.styleFrom(
                backgroundColor: AppColors.primary,
                foregroundColor: Colors.white,
                shape: RoundedRectangleBorder(
                  borderRadius: BorderRadius.circular(12),
                ),
                padding: const EdgeInsets.symmetric(
                  horizontal: 24,
                  vertical: 12,
                ),
              ),
              onPressed: () {
                Navigator.push(
                  context,
                  MaterialPageRoute(builder: (_) => const AddChildPage()),
                );
              },
              label: const Text('Daftarkan Sekarang'),
              icon: const Icon(Icons.add),
            ),
          ],
        ),
      ),
    );
  }

  Widget _childCard(BuildContext context, ChildEntity child) {
    final isBoy = child.gender == 'BOY';
    final cardColor = isBoy ? Colors.blue : Colors.pink;

    return Card(
      elevation: 0,
      shape: RoundedRectangleBorder(
        borderRadius: BorderRadiusGeometry.circular(16),
        side: BorderSide(color: Colors.grey.shade200),
      ),
      child: InkWell(
        borderRadius: BorderRadius.circular(16),
        onTap: () {
          Navigator.push(
            context,
            MaterialPageRoute(
              builder: (_) => GrowthDashboardPage(child: child),
            ),
          );
        },
        child: Padding(
          padding: const EdgeInsets.all(16),
          child: Row(
            children: [
              Container(
                width: 56,
                height: 56,
                decoration: BoxDecoration(
                  color: cardColor.withValues(alpha: 0.12),
                  shape: BoxShape.circle,
                ),
                child: Icon(
                  isBoy ? Icons.boy_rounded : Icons.girl_rounded,
                  size: 36,
                  color: cardColor,
                ),
              ),
              const SizedBox(width: 16),

              Expanded(
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Text(
                      child.name,
                      style: const TextStyle(
                        fontSize: 16,
                        fontWeight: FontWeight.bold,
                      ),
                    ),
                    const SizedBox(height: 4),
                    Text(
                      'Usia: ${child.ageInMonths} Bulan (${isBoy ? "Laki-Laki" : "Perempuan"})',
                      style: TextStyle(
                        color: Colors.grey.shade600,
                        fontSize: 13,
                      ),
                    ),
                    const SizedBox(height: 2),
                    Text(
                      'Lahir: ${DateFormat('dd MMM yyyy').format(child.dateOfBirth)}',
                      style: const TextStyle(
                        color: AppColors.textMuted,
                        fontSize: 12,
                      ),
                    ),
                  ],
                ),
              ),

              const Icon(Icons.chevron_right, color: Colors.grey),
            ],
          ),
        ),
      ),
    );
  }
}
