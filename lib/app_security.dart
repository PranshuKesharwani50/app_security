import 'src/messages.g.dart';

typedef OnVerificationDone = void Function(String response);
typedef OnError = void Function(Object error);

class AppSecure {
  AppSecure._();

  static final AppSecurityPluginApi _api = AppSecurityPluginApi();

  static Future<String> getPlatformVersion() async {
    return await _api.getPlatformVersion();
  }

  static Future<void> initialize({
    required String route,
    required OnVerificationDone onVerificationDone,
    OnError? onError,
  }) async {
    try {
      final String response = await _api.initialize(route);
      onVerificationDone(response);
    } catch (e) {
      if (onError != null) {
        onError(e);
      } else {
        rethrow;
      }
    }
  }
}
