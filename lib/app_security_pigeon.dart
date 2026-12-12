import 'package:flutter/foundation.dart';

import 'app_security_platform_interface.dart';
import 'src/messages.g.dart';

/// An implementation of [AppSecurityPlatform] that uses Pigeon, for
/// non-web platforms.
class PigeonAppSecurity extends AppSecurityPlatform {
  /// Creates a new plugin implementation instance.
  PigeonAppSecurity({@visibleForTesting AppSecurityPluginApi? api})
    : _hostApi = api ?? AppSecurityPluginApi();

  final AppSecurityPluginApi _hostApi;

  @override
  Future<String?> getPlatformVersion() async {
    return _hostApi.getPlatformVersion();
  }
}
