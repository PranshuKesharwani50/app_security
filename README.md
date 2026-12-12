AppSecure (Flow Integrity)

AppSecure is a Flutter security plugin that collects device and application information, runs platform-specific security checks, encrypts the collected report, and submits it to the AppSecure registration service before forwarding a verification token to your application’s backend.

The public Flutter API is designed to stay simple while Android and iOS use their respective native implementations.

Release note: Review and test the complete registration and verification flow on both Android and iOS with your own project credentials and backend before using this package to make production access decisions. Local security checks are indicators, not proof that a device is compromised or safe.

Features

The current implementation includes the following collectors and checks, subject to platform availability:

* Device and hardware information
* Operating system information
* Application information
* Basic application-integrity indicators
* Root detection on Android and jailbreak indicators on iOS
* Emulator detection on Android and simulator detection on iOS
* Debugger detection
* Developer-options information where supported
* Instrumentation indicators
* Network connection information
* Advertising identifier information where available and permitted
* Encrypted security-report registration
* Secure storage for the returned device ID
* Verification-token forwarding to your backend
* Runtime security monitoring where implemented and supported

A check that is unavailable on a platform may be reported as unsupported. Do not interpret an unsupported result as a clean security result.

Installation

Add the package to your Flutter application:

flutter pub add app_security

Or add it to pubspec.yaml:

dependencies:
  app_security: ^1.0.0

Then fetch dependencies:

flutter pub get

Use the version published on pub.dev if it differs from the example version above.

Initialization

Import the package:

import 'package:app_security/app_security.dart';

Initialize AppSecure before allowing access to protected parts of your application:

await AppSecure.initialize(
  route: 'https://your-domain.com/api/app-secure/verify-device',
  onVerificationDone: (response) {
    // The response returned by your verification endpoint.
    debugPrint('AppSecure verification response: $response');
  },
  onError: (error) {
    // Initialization, collection, registration, or verification error.
    debugPrint('AppSecure error: $error');
  },
);

API

AppSecure.initialize({
  required String route,
  required OnVerificationDone onVerificationDone,
  OnError? onError,
});

* route: Your application’s HTTPS endpoint that receives the one-time verification token.
* onVerificationDone: Called when the native initialization and verification flow returns successfully.
* onError: Called when initialization throws an error. If omitted, the error is rethrown.

The verification route must use HTTPS. Your backend should validate the token server-side and apply your application’s own device and account policies.

Platform Configuration

Android

Add your AppSecure project credentials to the <application> element in your app’s android/app/src/main/AndroidManifest.xml:

<application
    ...>
    <meta-data
        android:name="com.app_security.API_KEY"
        android:value="YOUR_APPSECURE_API_KEY" />
    <meta-data
        android:name="com.app_security.PROJECT_ID"
        android:value="YOUR_APPSECURE_PROJECT_ID" />
</application>

Ensure the application has Internet permission. If it is not already provided by the merged manifests, add this outside the <application> element:

<uses-permission android:name="android.permission.INTERNET" />

iOS

Add the credentials to your Runner application’s ios/Runner/Info.plist:

<key>APP_SECURITY_API_KEY</key>
<string>YOUR_APPSECURE_API_KEY</string>
<key>APP_SECURITY_PROJECT_ID</key>
<string>YOUR_APPSECURE_PROJECT_ID</string>

The iOS implementation currently declares iOS 15.0 as its minimum platform version.

After changing native configuration, rebuild the application:

flutter clean
flutter pub get
flutter run

Verification Flow

At a high level, initialization follows this sequence:

1. Flutter calls AppSecure.initialize().
2. The native implementation collects the available device, application, and security information.
3. The report is encrypted before registration.
4. The encrypted report is submitted to the AppSecure registration service using the application’s project credentials.
5. The registration service returns a device ID and a temporary verification token.
6. The device ID is stored using platform secure storage.
7. The temporary token is sent to the HTTPS route supplied by the application.
8. The verification endpoint’s response is returned through onVerificationDone.

The temporary token is intended for verification and should be validated by your backend. Do not treat a client-side callback or locally collected report as a substitute for server-side validation.

Security and Privacy Considerations

* Collect only information needed for your security requirements and disclose relevant collection in your app’s privacy disclosures.
* Advertising identifiers may be unavailable unless platform requirements and user authorization permit access.
* iOS does not expose public APIs for every security signal available on Android. Such checks should be reported as unsupported or unavailable rather than assumed safe.
* Simulator and emulator environments can produce different hardware, filesystem, and integrity signals from physical devices.
* Jailbreak and root checks use indicators and can produce false positives or false negatives.
* Local checks can be bypassed on a compromised device. Treat the report as untrusted client input unless corroborated by server-verifiable attestation.
* Keep API credentials protected as far as practical. Values embedded in a mobile application can be extracted; do not use a client API key as the only authorization control.
* Make the final allow/deny decision on your backend.
* Secure storage is not an absolute guarantee that an identifier survives every reinstall, device reset, or user action.

Platform Differences and Limitations

Android and iOS do not expose identical security APIs. The plugin uses native platform-specific implementations, so the availability and meaning of individual fields can differ.

In particular:

* iOS Developer Mode and developer-options state are not available through a general public API in the same way as Android developer options.
* iOS simulator hardware information can describe the simulator host rather than a physical iPhone.
* Advertising ID access is subject to platform privacy authorization.
* Detection results are signals for risk assessment, not definitive proof of compromise.

Error Handling

Always provide onError during integration so your application can handle failures explicitly:

await AppSecure.initialize(
  route: 'https://your-domain.com/api/app-secure/verify-device',
  onVerificationDone: (response) {
    // Continue according to your backend's verification response.
  },
  onError: (error) {
    // Apply your application's retry, restricted-access, or fallback policy.
    debugPrint('AppSecure initialization failed: $error');
  },
);

Choose and document your application’s behavior for network outages, timeouts, failed verification, and retry attempts. Do not assume that every application should use the same fail-open or fail-closed policy.

Compatibility

Platform	Native implementation	Minimum version
Android	Kotlin	See the package’s Android Gradle configuration
iOS	Swift	iOS 15.0

Troubleshooting

Initialization Does Not Complete

* Confirm that the route is a valid HTTPS URL.
* Confirm that the API key and project ID are configured using the platform-specific keys shown above.
* Confirm that the device has network connectivity.
* Check the native Android or Xcode console for platform errors.
* Check your registration service logs to determine whether the registration request reaches the server.
* Confirm that the registration service returns the response fields expected by the SDK.
* Confirm that your verification endpoint accepts the token payload and returns a JSON response supported by the client.

Registration Request Is Not Visible on the Server

Check the native logs before and after report collection, encryption, and the registration request. A report being successfully collected does not prove that encryption or network registration succeeded.

Roadmap

AppSecure will be improved incrementally. Potential future improvements include:

* Stronger root and jailbreak detection
* Stronger application-integrity validation
* Runtime tampering detection
* Reverse-engineering and instrumentation detection improvements
* Automation and scraping indicators
* Platform attestation integrations
* Expanded runtime monitoring and reporting

The availability of each capability will depend on platform APIs, privacy restrictions, and implementation validation.

License

Add the license and copyright details applicable to your package before publishing.

Support

For issues, feature requests, and integration questions, use the project’s issue tracker or the support channel published with the package.