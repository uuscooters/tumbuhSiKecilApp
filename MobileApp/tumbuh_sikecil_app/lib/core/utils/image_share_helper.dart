import 'dart:io';
import 'dart:ui' as ui;

import 'package:flutter/material.dart';
import 'package:flutter/rendering.dart';
import 'package:path_provider/path_provider.dart';
import 'package:share_plus/share_plus.dart';

class ImageShareHelper {
  // Mengambil screenshot dari RenderRepaintBoundary dan membagikannya ke medsos
  static Future<void> captureAndShare(
    GlobalKey repaintKey, {
    required String shareText,
  }) async {
    try {
      final boundary =
          repaintKey.currentContext?.findRenderObject()
              as RenderRepaintBoundary?;
      if (boundary == null) return;

      // Pixel ratio 3.0 agar gambar tajam dan tidak pecah di medsos
      final ui.Image image = await boundary.toImage(pixelRatio: 3.0);
      final byteData = await image.toByteData(format: ui.ImageByteFormat.png);
      if (byteData == null) return;

      final pngBytes = byteData.buffer.asUint8List();

      // Simpan sementara di direktory temporary HP
      final tempDir = await getTemporaryDirectory();
      final file = await File(
        '${tempDir.path}/kartu_tumbuh_kembang_${DateTime.now().millisecondsSinceEpoch}.png',
      ).create();
      await file.writeAsBytes(pngBytes);

      // Munculkan share sheet bawaan OS
      await SharePlus.instance.share(
        ShareParams(files: [XFile(file.path)], text: shareText),
      );
    } catch (e) {
      debugPrint('Error saat capture & share image: $e');
      rethrow;
    }
  }
}
