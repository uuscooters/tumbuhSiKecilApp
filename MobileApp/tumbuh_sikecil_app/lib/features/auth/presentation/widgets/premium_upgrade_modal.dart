import 'package:flutter/material.dart';
import 'package:tumbuh_sikecil_app/core/constants/api_endpoint.dart';
import 'package:tumbuh_sikecil_app/core/constants/app_colors.dart';
import 'package:tumbuh_sikecil_app/core/network/dio_client.dart';
import 'package:tumbuh_sikecil_app/injection_container.dart' as di;
import 'package:url_launcher/url_launcher.dart';

class PremiumUpgradeModal extends StatefulWidget {
  final VoidCallback onUpgradeSuccess;
  const PremiumUpgradeModal({super.key, required this.onUpgradeSuccess});

  @override
  State<PremiumUpgradeModal> createState() => _PremiumUpgradeModalState();
}

class _PremiumUpgradeModalState extends State<PremiumUpgradeModal> {
  bool _isLoading = false;

  @override
  Widget build(BuildContext context) {
    return Container(
      padding: const EdgeInsets.all(24),
      decoration: const BoxDecoration(
        color: Colors.white,
        borderRadius: BorderRadius.vertical(top: Radius.circular(28)),
      ),
      child: Column(
        mainAxisSize: MainAxisSize.min,
        children: [
          Container(
            padding: const EdgeInsets.all(20),
            decoration: BoxDecoration(
              color: Colors.amber.shade50,
              shape: BoxShape.circle,
            ),
            child: const Icon(
              Icons.workspace_premium_rounded,
              size: 48,
              color: Colors.amber,
            ),
          ),
          const SizedBox(height: 16),
          const Text(
            'Upgrade ke Tumbuh si Kecil VIP',
            textAlign: TextAlign.center,
            style: TextStyle(fontSize: 20, fontWeight: FontWeight.bold),
          ),
          const SizedBox(height: 8),
          const Text(
            'Dapatkan fitur eksklusif untuk pantauan tumbuh kembang maksimal buah hati Anda.',
            textAlign: TextAlign.center,
            style: TextStyle(color: AppColors.textMuted, fontSize: 13),
          ),
          const SizedBox(height: 20),

          // Benefit List
          _benefitRow(
            Icons.family_restroom,
            'Pantau Banyak Anak Tanpa Batas (Multi-Child)',
          ),
          _benefitRow(
            Icons.picture_as_pdf,
            'Ekspor Laporan PDF Medis Buku KIA untuk Dokter',
          ),
          _benefitRow(
            Icons.restaurant_menu,
            'Rekomendasi Menu Booster MPASI & Nutrisi',
          ),
          _benefitRow(
            Icons.notifications_active,
            'Pengingat Otomatis Vaksin IDAI & Posyandu',
          ),
          const SizedBox(height: 24),

          // Paket Harga Promo
          Container(
            padding: const EdgeInsets.all(16),
            decoration: BoxDecoration(
              color: AppColors.primary.withValues(alpha: 0.08),
              borderRadius: BorderRadius.circular(16),
              border: Border.all(color: AppColors.primary),
            ),
            child: Row(
              mainAxisAlignment: MainAxisAlignment.spaceBetween,
              children: [
                Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: const [
                    Text(
                      'Akses VIP Tahunan',
                      style: TextStyle(
                        fontWeight: FontWeight.bold,
                        fontSize: 15,
                      ),
                    ),
                    Text(
                      'Hemat 68% untuk keluarga.',
                      style: TextStyle(
                        fontSize: 12,
                        color: AppColors.textMuted,
                      ),
                    ),
                  ],
                ),
                Column(
                  crossAxisAlignment: CrossAxisAlignment.end,
                  children: [
                    Text(
                      'Rp. 99.000',
                      style: TextStyle(
                        fontWeight: FontWeight.bold,
                        fontSize: 15,
                        color: AppColors.primary,
                      ),
                    ),
                    Text(
                      '/Tahun',
                      style: TextStyle(
                        fontSize: 11,
                        color: AppColors.textMuted,
                      ),
                    ),
                  ],
                ),
                const SizedBox(height: 20),

                SizedBox(
                  width: double.infinity,
                  height: 50,
                  child: ElevatedButton(
                    style: ElevatedButton.styleFrom(
                      backgroundColor: AppColors.primary,
                      foregroundColor: Colors.white,
                      shape: RoundedRectangleBorder(
                        borderRadius: BorderRadiusGeometry.circular(14),
                      ),
                    ),
                    onPressed: _isLoading
                        ? null
                        : () async {
                            setState(() => _isLoading = true);
                            try {
                              // mambuat transaksi snap
                              final response = await di
                                  .sl<DioClient>()
                                  .dio
                                  .post(ApiEndpoint.createPayment);
                              final data = response.data['data'];
                              final redirectUrl = data['redirectUrl'] as String;

                              final url = Uri.parse(redirectUrl);
                              if (await canLaunchUrl(url)) {
                                await launchUrl(
                                  url,
                                  mode: LaunchMode.externalApplication,
                                );
                              }

                              if (context.mounted) {
                                Navigator.pop(context);
                                _showWaitingPaymentDialog(context);
                              }
                            } catch (e) {
                              if (context.mounted) {
                                ScaffoldMessenger.of(context).showSnackBar(
                                  SnackBar(
                                    content: Text(
                                      'Gagal memulai pembayaran: $e',
                                    ),
                                    backgroundColor: AppColors.danger,
                                  ),
                                );
                              }
                            } finally {
                              if (mounted) setState(() => _isLoading = false);
                            }
                          },
                    child: _isLoading
                        ? const CircularProgressIndicator(color: Colors.white)
                        : const Text(
                            'Langganan VIP Sekarang (Rp. 99.000)',
                            style: TextStyle(
                              fontWeight: FontWeight.bold,
                              fontSize: 15,
                            ),
                          ),
                  ),
                ),
                const SizedBox(height: 10),
                TextButton(
                  onPressed: () => Navigator.pop(context),
                  child: const Text(
                    'Nanti Saja',
                    style: TextStyle(color: AppColors.textMuted),
                  ),
                ),
              ],
            ),
          ),
        ],
      ),
    );
  }

  Widget _benefitRow(IconData icon, String text) {
    return Padding(
      padding: const EdgeInsetsGeometry.symmetric(vertical: 6),
      child: Row(
        children: [
          Icon(icon, size: 20, color: AppColors.success),
          const SizedBox(width: 12),
          Expanded(child: Text(text, style: const TextStyle(fontSize: 13))),
        ],
      ),
    );
  }

  void _showWaitingPaymentDialog(BuildContext context) {
    showDialog(
      context: context,
      builder: (dialogContext) => AlertDialog(
        title: const Text('Menunggu Pembayaran'),
        content: const Text(
          'Silahkan selesaikan pembayaran di halaman Midtrans yang terbuka (QRIS / E-Wallet / Transfer Bank). Setelah selesai, status VIP Anda akan otomatis aktif.',
        ),
        actions: [
          ElevatedButton(
            onPressed: () {
              Navigator.pop(context);
              widget.onUpgradeSuccess();
            },
            child: const Text('Saya Sudah Bayar'),
          ),
        ],
      ),
    );
  }
}
