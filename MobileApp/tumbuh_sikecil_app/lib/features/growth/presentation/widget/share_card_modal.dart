import 'package:flutter/material.dart';
import 'package:tumbuh_sikecil_app/core/constants/app_colors.dart';
import 'package:tumbuh_sikecil_app/core/utils/image_share_helper.dart';
import 'package:tumbuh_sikecil_app/features/child/domain/entities/child_entity.dart';
import 'package:tumbuh_sikecil_app/features/growth/domain/entities/growth_record_entity.dart';
import 'package:tumbuh_sikecil_app/features/growth/presentation/widget/growth_share_card.dart';

class ShareCardModal extends StatefulWidget {
  final ChildEntity child;
  final GrowthRecordEntity latestRecord;

  const ShareCardModal({
    super.key,
    required this.child,
    required this.latestRecord,
  });

  @override
  State<ShareCardModal> createState() => _ShareCardModalState();
}

class _ShareCardModalState extends State<ShareCardModal> {
  final GlobalKey _cardKey = GlobalKey();
  bool _isSharing = false;

  Future<void> _share() async {
    setState(() => _isSharing = true);
    try {
      await ImageShareHelper.captureAndShare(
        _cardKey,
        shareText:
            'Kartu catatan tumbuh kembang ${widget.child.name} di usia ${widget.latestRecord.ageInMonths} bulan! Dicatat lewat aplikasi Tumbuh si Kecil',
      );
    } catch (e) {
      if (mounted) {
        ScaffoldMessenger.of(context).showSnackBar(
          SnackBar(
            content: Text('Gagal membagi kartu: $e'),
            backgroundColor: AppColors.danger,
          ),
        );
      }
    } finally {
      if (mounted) setState(() => _isSharing = false);
    }
  }

  @override
  Widget build(BuildContext context) {
    return Container(
      padding: const EdgeInsets.symmetric(horizontal: 20, vertical: 24),
      decoration: const BoxDecoration(
        color: Colors.white,
        borderRadius: BorderRadius.vertical(top: Radius.circular(24)),
      ),
      child: Column(
        mainAxisSize: MainAxisSize.min,
        children: [
          Row(
            mainAxisAlignment: MainAxisAlignment.spaceBetween,
            children: [
              const Text(
                'Bagikan Kartu Tumbuh Kembang',
                style: TextStyle(fontWeight: FontWeight.bold, fontSize: 16),
              ),
              IconButton(
                onPressed: () => Navigator.pop(context),
                icon: const Icon(Icons.close),
              ),
            ],
          ),
          const SizedBox(height: 14),

          // RepaintBoundary membungkus kartu yang akan di capture
          RepaintBoundary(
            key: _cardKey,
            child: GrowthShareCard(
              child: widget.child,
              latestRecord: widget.latestRecord,
            ),
          ),
          const SizedBox(height: 20),

          // Tombol Share ke WhatsApp / Instagram dll
          SizedBox(
            width: double.infinity,
            height: 48,
            child: ElevatedButton.icon(
              onPressed: _isSharing ? null : _share,
              icon: _isSharing
                  ? const SizedBox(
                      width: 18,
                      height: 18,
                      child: CircularProgressIndicator(
                        color: Colors.white,
                        strokeWidth: 2,
                      ),
                    )
                  : const Icon(Icons.share_rounded),
              label: Text(
                _isSharing
                    ? 'Menyiapkan Gambar ...'
                    : 'Bagikan ke Media Sosial',
                style: const TextStyle(fontWeight: FontWeight.bold),
              ),
            ),
          ),
        ],
      ),
    );
  }
}
