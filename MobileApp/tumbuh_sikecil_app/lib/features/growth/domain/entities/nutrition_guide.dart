enum NutritionFocus { catchUpWeight, catchUpHeight, weightControl, optimal }

class NutritionGuide {
  final String agePhaseTitle;
  final String textureAndFrequency;
  final String focusLabel;
  final NutritionFocus focusType;
  final String mainAdvice;
  final List<String> localFoodRecommendations;

  const NutritionGuide({
    required this.agePhaseTitle,
    required this.textureAndFrequency,
    required this.focusLabel,
    required this.focusType,
    required this.mainAdvice,
    required this.localFoodRecommendations,
  });

  // Menghasilkan panduan Nutrisi IDAI berdasarkan Usia
  factory NutritionGuide.fromGrowthData({
    required int ageInMonths,
    required double weightZScore,
    required double heightZScore,
  }) {
    // Tentukan fase usia
    late final String agePhaseTitle;
    late final String textureAndFrequency;

    if (ageInMonths < 6) {
      agePhaseTitle = 'Usia 0-5 Bulan (Fase ASI Eksklusif)';
      textureAndFrequency = 'ASI eksklusif semau bayi (8-12 kali/hari), tanpa tambahan makanan atau minuman lain.';
    } else if (ageInMonths <= 8) {
      agePhaseTitle = 'Usia 6-8 Bulan (Fase MPASI Awal)';
      textureAndFrequency = 'MPASI diberikan 2-3 kali/hari dengan tekstur lembut dan halus, ditambah ASI sesuai kebutuhan.';
    } else if (ageInMonths <= 11) {
      agePhaseTitle = 'Usia 9-11 Bulan (Fase MPASI Lanjutan)';
      textureAndFrequency = 'Tekstur cincang halus/kasar & finger food. Frekuensi 3-4x makan utama (½ - ¾ mangkok) + 1-2x selingan.';
    } else if (ageInMonths <= 23) {
      agePhaseTitle = 'Usia 12-23 Bulan (Makan Keluarga)';
      textureAndFrequency = 'Makanan keluarga yang dihaluskan seperlunya. Frekuensi: 3-4x makan utama (¾–1 mangkok) + 2x selingan pada gizi + lanjutkan ASI.';
    } else {
      agePhaseTitle = 'Usia 2-5 Tahun (Balita / Isi Piringku)';
      textureAndFrequency = 'Menu keluarga gizi seimbang 3x makan utama + 2x selingan sehat. Batasi gula, garam berlebih, dan makanan ultra-proses.';
    }

    // Tentukan fokus intervensi Gizi berdasarkan Z-Score WHO
    if (weightZScore < -1.0) {
      return NutritionGuide(
        agePhaseTitle: agePhaseTitle,
        textureAndFrequency: textureAndFrequency,
        focusLabel: 'Fokus Kejar Berat Badan (Weight Catch-Up)',
        focusType: NutritionFocus.catchUpHeight,
        mainAdvice: ageInMonths < 6
            ? 'Berat badan anak cendrung di bawah kurva ideal. Evaluasi pelekatan menyusui, pastikan bayi menyusu hingga payudara terasa kosong (hindmilk kaya lemak), dan konsultasikan ke dokter/konselor laktasi'
            : 'Berat badan anak butuh dorongan ekstra. Terapkan prinsip MPASI padat kalori: prioritaskan Protein Hewani di setiap suapan dan wajib tambahkan Lemak Tambahan.',
        localFoodRecommendations: ageInMonths < 6
            ? const [
                'Susui lebih kering (tiap 2 jam sekali, termasuk malam hari).',
                'Pastikan ibu mengkonsumsi makanan tinggi protein & cukup cairan.',
                'Jadwalkan evaluasi ulang berat badan dalam 2 minggu di Posyandu atau dokter anak.',
              ]
            : const [
                'Double Protein Hewani: Telur ayam/puyuh, hati ayam, ikan kembung, daing sapi giling.',
                'Lemak Tambahan Wajib: Santan segar, minyak kelapa, minyak zaitun atau mentega tawar.',
                'Menu tinggi Zat Besi: Hati ayam/sapi untuk mencegah anemia pemicu BB seret.',
              ],
      );
    }

    if (heightZScore < -2.0) {
      return NutritionGuide(
        agePhaseTitle: agePhaseTitle,
        textureAndFrequency: textureAndFrequency,
        focusLabel: 'Fokus Kejar Tinggi Badan (Cegah Stunting)',
        focusType: NutritionFocus.catchUpHeight,
        mainAdvice: ageInMonths < 6
            ? 'Panjang badan anak berada di bawah standar -2 SD. Pastikan kebutuhan ASI terpenuhi optimal dan segera evaluasi bersama Dokter anak.'
            : 'Pertumbuhan linier (tinggi badan) membutuhkan asupan Asam Amino Esensial lengkap dari protein hewani setiap hari serta tidur cukup untuk hormon pertumbuhan.',
        localFoodRecommendations: ageInMonths < 6
            ? const [
                'Evaluasi riwayat frekuensi berulang (Seperti ISPA atau diare) ke Dokter.',
                'Optimalkan frekuensi menyusui langsung.',
              ]
            : const [
                '1 Butir Telur Setiap Hari: Terbukti klinis membantu mencegah & mengejar stunting (rekomendasi IDAI).',
                'Ikan Berlemak & Kalsium: Ikan kembung, lele, teri nasi, serta keju/yogurt pasteurisasi.',
                'Tidur Berkualitas: Pastikan anak tidur malam lebih awal (hormon pertumbuhan aktif saat tidur nyenyak).',
              ],
      );
    }

    if (weightZScore > 1.0) {
      return NutritionGuide(
        agePhaseTitle: agePhaseTitle,
        textureAndFrequency: textureAndFrequency,
        focusLabel: 'Jaga Keseimbangan Kalori',
        focusType: NutritionFocus.weightControl,
        mainAdvice: 'Berat badan anak di atas kurva normal. Jangan lakukan diet ketat pada anak, cukup atur pola makan bergizi seimbang dan perbanyak aktivitas fisik bermain aktif.',
        localFoodRecommendations: const [
          'Ganti camilan manis/kemasan dengan buah potong segar atau sayur kukus.',
          'Hindari minuman berpemanis (teh manis, sirup, susu kental manis).',
          'Ajak anak bermain aktif di luar ruangan minimal 60 menit/hari.',
        ],
      );
    }

    return NutritionGuide(
      agePhaseTitle: agePhaseTitle,
      textureAndFrequency: textureAndFrequency,
      focusLabel: 'Pertahankan Gizi Optimal',
      focusType: NutritionFocus.optimal,
      mainAdvice: ageInMonths < 6
          ? 'Pertumbuhan si kecil berada pada jalur hijau yang sangat baik! Pertahankan pemberian ASI eksklusif dan pantau berat badan rutin setiap bulan.'
          : 'Pertumbuhan si kecil sangat baik dan proporsional! Terus pertahankan variasi menu bergizi seimbang agar daya tahan tubuh dan otaknya berkembang optimal.',
      localFoodRecommendations: ageInMonths < 6
          ? const [
              'Lanjutkan ASI eksklusif hingga genap usia 6 bulan.',
              'Rutin lakukan stimulasi motorik dan pijat bayi.',
            ]
          : const [
              'Variasi Protein Hewani: Telur, ikan laut/tawar lokal, ayam, dan daging secara bergantian.',
              'karbohidrat & Sayur: Nasi/kentan/ubi ditambah bayam, wortel, atau brokoli secukupnya.',
              'Terapkan Feeding Rules: Jadwal makan teratur, tidak sambil menonton gadget, durasi maks 30 menit.',
            ],
    );
  }
}
