
import 'package:material_ui/material_ui.dart';
import 'package:shukwani_app_security/app_security.dart';

void main() {
  runApp(const MyApp());
}

class MyApp extends StatefulWidget {
  const MyApp({super.key});

  @override
  State<MyApp> createState() => _MyAppState();
}

class _MyAppState extends State<MyApp> {

  String state = 'Verifying...';

  void fetchInformations() async{
    await AppSecure.initialize(
      route: 'https://your-domain/api/verify-device', 
      onVerificationDone: (response){
        setState(() {
          state = 'Verified';
        });
        debugPrint('DEVICE RESPONSE: $response');
      },
      onError: (error) {
        setState(() {
          state = 'Failed'; 
        });
        debugPrint('DEVICE ERROR: $error');
      },
    );
  }

  @override
  void initState() {
    super.initState();
    fetchInformations();
  }

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      home: Scaffold(
        appBar: AppBar(title: const Text('App security app')),
        body: Center(
          child: Text(state),
        ),
      ),
    );
  }
}
