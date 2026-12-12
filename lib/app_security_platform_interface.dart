import 'package:plugin_platform_interface/plugin_platform_interface.dart';

import 'app_security_pigeon.dart';

abstract class AppSecurityPlatform extends PlatformInterface {
  /// Constructs a AppSecurityPlatform.
  AppSecurityPlatform() : super(token: _token);

  static final Object _token = Object();

  static AppSecurityPlatform _instance = PigeonAppSecurity();

  /// The instance of [AppSecurityPlatform] to use.
  ///
  /// Defaults to [PigeonAppSecurity].
  static AppSecurityPlatform get instance => _instance;

  /// Platform-specific implementations should set this with their own
  /// platform-specific class that extends [AppSecurityPlatform] when
  /// they register themselves.
  static set instance(AppSecurityPlatform instance) {
    PlatformInterface.verifyToken(instance, _token);
    _instance = instance;
  }

  Future<String?> getPlatformVersion() {
    throw UnimplementedError('platformVersion() has not been implemented.');
  }
}
