import 'package:pigeon/pigeon.dart';

@ConfigurePigeon(
  PigeonOptions(
    dartOut: 'lib/src/messages.g.dart',
    kotlinOut: 'android/src/main/kotlin/com/example/app_security/Messages.g.kt',
    kotlinOptions: KotlinOptions(
      package: 'com.example.app_security',
    ),
  ),
)
@HostApi()
abstract class AppSecurityPluginApi {
  String getPlatformVersion();
  @async
  String initialize(String route);
}