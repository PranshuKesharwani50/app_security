import 'package:flutter_test/flutter_test.dart';
import 'package:shukwani_app_security/app_security.dart';

void main() {
  TestWidgetsFlutterBinding.ensureInitialized();

  test('initialize rejects invalid route', () async {
    expect(
      () => AppSecure.initialize(
        route: 'invalid-url',
        onVerificationDone: (response) {},
      ),
      throwsArgumentError,
    );
  });

  test('initialize rejects unsupported URL scheme', () async {
    expect(
      () => AppSecure.initialize(
        route: 'ftp://example.com/api/verify',
        onVerificationDone: (response) {},
      ),
      throwsArgumentError,
    );
  });
}
