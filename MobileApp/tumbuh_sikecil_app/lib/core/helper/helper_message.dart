String extractErrorMessage(dynamic data, String fallback) {
  if (data is Map) {
    final message = data['message'];
    if (message is String && message.trim().isNotEmpty) {
      return message;
    } else if (message is List && message.isNotEmpty) {
      return message.join(', ');
    }
    final error = data['error'];
    if (error is String && error.trim().isNotEmpty) {
      return error;
    }
  } else if (data is String && data.trim().isNotEmpty) {
    if (!data.trim().startsWith('<')) {
      return data;
    }
  }
  return fallback;
}
