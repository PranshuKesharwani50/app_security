import 'package:flutter_test/flutter_test.dart';
import 'package:integration_test/integration_test.dart';
import 'package:shukwani_app_security/app_security.dart';

void main() {
  IntegrationTestWidgetsFlutterBinding.ensureInitialized();

  testWidgets('AppSecure validates initialization route', (tester) async {
    expect(
      () => AppSecure.initialize(
        route: 'invalid-url',
        onVerificationDone: (response) {},
      ),
      throwsArgumentError,
    );
  });
}
