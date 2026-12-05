import 'package:intl/intl.dart';
import 'package:pdf/pdf.dart';
import 'package:printing/printing.dart';
import 'package:tumbuh_sikecil_app/features/child/domain/entities/child_entity.dart';
import 'package:pdf/widgets.dart' as pw;
import 'package:tumbuh_sikecil_app/features/growth/domain/entities/growth_record_entity.dart';
import 'package:tumbuh_sikecil_app/features/immunization/domain/entitites/vaccine_schedule_entity.dart';

class KiaPdfReportGenerator {
  static Future<void> generateAndPrint({
    required ChildEntity child,
    required List<GrowthRecordEntity> growthRecord,
    required List<VaccineScheduleEntity> vaccineSchedules,
  }) async {
    final pdf = pw.Document();
    final dateFormat = DateFormat('dd MMMM yyyy');

    pdf.addPage(
      pw.MultiPage(
        pageFormat: PdfPageFormat.a4,
        margin: const pw.EdgeInsets.all(32),
        build: (pw.Context context) {
          return [
            // Kop Surat laporan
            pw.Row(
              mainAxisAlignment: pw.MainAxisAlignment.spaceBetween,
              children: [
                pw.Column(
                  crossAxisAlignment: pw.CrossAxisAlignment.start,
                  children: [
                    pw.Text(
                      'Tumbuh si Kecil',
                      style: pw.TextStyle(
                        fontSize: 20,
                        fontWeight: pw.FontWeight.bold,
                        color: PdfColors.blue800,
                      ),
                    ),
                    pw.Text(
                      'Buku Pemantau Tumbuh Kembang & Imunisasi Anak (Standar WHO & IDAI)',
                      style: const pw.TextStyle(
                        fontSize: 10,
                        color: PdfColors.grey700,
                      ),
                    ),
                  ],
                ),
                pw.Text(
                  'DOKUMEN MEDIS',
                  style: pw.TextStyle(
                    fontSize: 10,
                    fontWeight: pw.FontWeight.bold,
                    color: PdfColors.grey500,
                  ),
                ),
              ],
            ),
            pw.Divider(thickness: 1.5, color: PdfColors.blue800),
            pw.SizedBox(height: 10),

            // Data Identitas Anak
            pw.Container(
              padding: const pw.EdgeInsets.all(12),
              decoration: pw.BoxDecoration(
                color: PdfColors.grey100,
                borderRadius: pw.BorderRadius.circular(8),
              ),
              child: pw.Row(
                mainAxisAlignment: pw.MainAxisAlignment.spaceBetween,
                children: [
                  pw.Column(
                    crossAxisAlignment: pw.CrossAxisAlignment.start,
                    children: [
                      pw.Text(
                        'Nama Anak : ${child.name}',
                        style: pw.TextStyle(
                          fontWeight: pw.FontWeight.bold,
                          fontSize: 13,
                        ),
                      ),
                      pw.Text(
                        'Jenis Kelamin : ${child.gender == "BOY" ? "Laki-Laki" : "Perempuan"}',
                        style: const pw.TextStyle(fontSize: 11),
                      ),
                    ],
                  ),
                  pw.Column(
                    crossAxisAlignment: pw.CrossAxisAlignment.start,
                    children: [
                      pw.Text(
                        'Tanggal Lahir : ${dateFormat.format(child.dateOfBirth)}',
                        style: const pw.TextStyle(fontSize: 11),
                      ),
                      pw.Text(
                        'Tanggal Cetak : ${dateFormat.format(DateTime.now())}',
                        style: const pw.TextStyle(fontSize: 11),
                      ),
                    ],
                  ),
                ],
              ),
            ),
            pw.SizedBox(height: 16),

            // Riwayat Penimbangan (GROWTH)
            pw.Text(
              '1. Riwayat Pertumbuhan & Status Gizi (WHO LMS)',
              style: pw.TextStyle(fontSize: 13, fontWeight: pw.FontWeight.bold),
            ),
            pw.SizedBox(height: 4),
            if (growthRecord.isEmpty)
              pw.Text(
                'Belum ada Catatan Penimbangan.',
                style: const pw.TextStyle(
                  fontSize: 10,
                  color: PdfColors.grey600,
                ),
              )
            else
              pw.TableHelper.fromTextArray(
                headers: [
                  'Tanggal',
                  'Usia',
                  'BB (kg)',
                  'TB (cm)',
                  'Status BB (WHO)',
                  'Status TB (Stunting)',
                ],
                data: growthRecord
                    .map(
                      (r) => [
                        dateFormat.format(r.measurementDate),
                        '${r.ageInMonths} Bln',
                        '${r.weightKg}',
                        '${r.heightCm}',
                        r.weightForAgeStatus,
                        r.heightForAgeStatus,
                      ],
                    )
                    .toList(),
                headerStyle: pw.TextStyle(
                  fontWeight: pw.FontWeight.bold,
                  fontSize: 9,
                  color: PdfColors.white,
                ),
                headerDecoration: const pw.BoxDecoration(
                  color: PdfColors.blue700,
                ),
                cellStyle: const pw.TextStyle(fontSize: 9),
                cellAlignment: pw.Alignment.centerLeft,
              ),
            pw.SizedBox(height: 18),

            // Jadwal vaksin IDAI
            pw.Text(
              '2. Buku Catatan Imunisasi Anak (Rekomendasi IDAI)',
              style: pw.TextStyle(fontSize: 13, fontWeight: pw.FontWeight.bold),
            ),
            pw.SizedBox(height: 6),
            if (vaccineSchedules.isEmpty)
              pw.Text(
                'Tidak ada jadwal imunisasi',
                style: const pw.TextStyle(
                  fontSize: 10,
                  color: PdfColors.grey600,
                ),
              )
            else
              pw.TableHelper.fromTextArray(
                headers: [
                  'Nama Vaksin',
                  'Usia',
                  'Jatuh Tempo',
                  'Tgl Suntik',
                  'Faskes / Klinik',
                  'Status',
                ],
                data: vaccineSchedules
                    .map(
                      (v) => [
                        v.vaccineName,
                        '${v.recommendedAgeInMonth} Bln',
                        dateFormat.format(v.dueDate),
                        v.administeredDate != null
                            ? dateFormat.format(v.administeredDate!)
                            : '-',
                        v.clinicName ?? '-',
                        v.status,
                      ],
                    )
                    .toList(),
                headerStyle: pw.TextStyle(
                  fontWeight: pw.FontWeight.bold,
                  fontSize: 9,
                  color: PdfColors.white,
                ),
                headerDecoration: const pw.BoxDecoration(
                  color: PdfColors.green700,
                ),
                cellStyle: const pw.TextStyle(fontSize: 8.5),
                cellAlignment: pw.Alignment.centerLeft,
              ),

            pw.SizedBox(height: 24),
            pw.Row(
              mainAxisAlignment: pw.MainAxisAlignment.spaceBetween,
              children: [
                pw.Text(
                  'Tanda Tangan Orang Tua\n\n\n( ...................... )',
                  style: const pw.TextStyle(fontSize: 10),
                  textAlign: pw.TextAlign.center,
                ),
                pw.Text(
                  'Paraf Dokter / Petugas Medis\n\n\n( ...................... )',
                  style: const pw.TextStyle(fontSize: 10),
                  textAlign: pw.TextAlign.center,
                ),
              ],
            ),
          ];
        },
      ),
    );

    await Printing.layoutPdf(
      onLayout: (PdfPageFormat format) async => pdf.save(),
      name: 'Laporan_KIA_${child.name}.pdf',
    );
  }
}
