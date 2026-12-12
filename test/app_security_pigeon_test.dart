import 'package:flutter/services.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:shukwani_app_security/src/messages.g.dart';

void main() {
  TestWidgetsFlutterBinding.ensureInitialized();

  test('getPlatformVersion', () async {
    final api = FakeAppSecurityPluginApi();
    expect(await api.getPlatformVersion(), '42');
  });

  test('initialize', () async {
    final api = FakeAppSecurityPluginApi();
    expect(
      await api.initialize('https://example.com/api/verify'),
      '{"success":true}',
    );
  });
}

class FakeAppSecurityPluginApi implements AppSecurityPluginApi {
  @override
  Future<String> getPlatformVersion() async => '42';

  @override
  Future<String> initialize(String route) async => '{"success":true}';

  @override
  BinaryMessenger? get pigeonVar_binaryMessenger => null;

  @override
  String get pigeonVar_messageChannelSuffix => '';
}
