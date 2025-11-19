import 'package:flutter/material.dart';
import 'package:firebase_auth/firebase_auth.dart';
import 'package:google_sign_in/google_sign_in.dart'; // REQUIRED for Google Auth
import 'package:http/http.dart' as http;
import 'dart:convert';
import 'PhoneVerificationPage.dart';

// import 'phone_verification_page.dart';
// ---  This imports your custom widget file of phone number ---
class LoginScreen extends StatefulWidget {
  const LoginScreen({super.key});

  @override
  State<LoginScreen> createState() => _LoginScreenState();
}

class _LoginScreenState extends State<LoginScreen> {
  // --- Controllers & State ---
  final TextEditingController _emailController = TextEditingController();
  final TextEditingController _passwordController = TextEditingController();
  final GlobalKey<FormState> _formKey = GlobalKey<FormState>();
  bool _isPasswordVisible = false;

  // NOTE: Use your verified host IP for the physical device.
  final String djangoApiUrl = 'http://192.168.1.115:8000/api/auth/login/';

  // Google Sign-In Instance
  final GoogleSignIn _googleSignIn = GoogleSignIn();


  // --- UTILITIES ---
  void _showErrorDialog(String title, String message) {
    showDialog(
      context: context,
      builder: (ctx) => AlertDialog(
        title: Text(title),
        content: Text(message),
        actions: [
          TextButton(
            child: const Text('Okay'),
            onPressed: () => Navigator.of(ctx).pop(),
          )
        ],
      ),
    );
  }

  void _showSuccessDialog(String title, String message) {
    showDialog(
      context: context,
      builder: (ctx) => AlertDialog(
        title: Text(title),
        content: Text(message),
        actions: [
          TextButton(
            child: const Text('Continue'),
            onPressed: () => Navigator.of(ctx).pop(),
          )
        ],
      ),
    );
  }

  // --- API / DJANGO HANDLER ---
  // This is the core success handler for ALL auth methods (Email, Google, Phone)
  Future<void> _authenticateWithDjango(String idToken) async {
    final response = await http.post(
      Uri.parse(djangoApiUrl),
      headers: <String, String>{
        'Content-Type': 'application/json; charset=UTF-8',
        'Authorization': 'Bearer $idToken', // Django's custom auth needs this header
      },
      body: jsonEncode({}),
    );

    if (response.statusCode == 200) {
      print("Django token exchange successful!");
      _showSuccessDialog("Login Success", "Authenticated with Django backend!");
      // TODO: Navigate to Home Screen!
    } else {
      print("Django Response Body: ${response.body}"); // Log error details
      throw Exception('Django API verification failed. Status: ${response.statusCode}');
    }
  }


  // --- 1. EMAIL/PASSWORD SIGN IN ---
  Future<void> _signInWithEmail() async {
    if (!_formKey.currentState!.validate()) return;

    try {
      UserCredential userCredential = await FirebaseAuth.instance
          .signInWithEmailAndPassword(
        email: _emailController.text.trim(),
        password: _passwordController.text.trim(),
      );

      User? user = userCredential.user;
      if (user != null) {
        String? idToken = await user.getIdToken();
        if (idToken != null) await _authenticateWithDjango(idToken);
      }
    } on FirebaseAuthException catch (e) {
      _showErrorDialog("Authentication Failed", e.message ?? "An unknown error occurred.");
    } catch (e) {
      _showErrorDialog("Login Error", e.toString());
    }
  }

  // --- 2. GOOGLE SIGN-IN IMPLEMENTATION ---
  Future<void> _signInWithGoogle() async {
    try {
      // 1. Trigger the Google Sign-In flow
      final GoogleSignInAccount? googleUser = await _googleSignIn.signIn();
      if (googleUser == null) return; // User cancelled

      // 2. Obtain Google Auth details and create Firebase Credential
      final GoogleSignInAuthentication googleAuth = await googleUser.authentication;

      final AuthCredential credential = GoogleAuthProvider.credential(
        accessToken: googleAuth.accessToken,
        idToken: googleAuth.idToken,
      );

      // 3. Sign in to Firebase with the Google credential
      final UserCredential userCredential = await FirebaseAuth.instance.signInWithCredential(credential);
      User? user = userCredential.user;

      // 4. Get the Firebase ID Token and send to Django
      if (user != null) {
        String? firebaseIdToken = await user.getIdToken();
        if (firebaseIdToken != null) {
          await _authenticateWithDjango(firebaseIdToken);
        } else {
          throw Exception("Could not retrieve Firebase ID Token.");
        }
      }

    } on FirebaseAuthException catch (e) {
      _showErrorDialog("Google Auth Failed", e.message ?? "Firebase error.");
    } catch (e) {
      _showErrorDialog("Login Error", "Failed to sign in with Google: $e");
    }
  }



  // --- 3. PHONE SIGN-IN STARTER (Placeholder logic) ---
  void _startPhoneSignIn() {
    showDialog(
      context: context,
      builder: (BuildContext context) {
        final TextEditingController phoneController = TextEditingController();
        return AlertDialog(
          title: const Text('Enter Phone Number'),
          content: TextField(
            controller: phoneController,
            keyboardType: TextInputType.phone,
            decoration: const InputDecoration(hintText: '+1 555-555-5555'),
          ),
          actions: [
            TextButton(
              child: const Text('Next'),
              onPressed: () {
                Navigator.of(context).pop();
                // Navigate to the verification page
                if (phoneController.text.isNotEmpty) {
                  Navigator.of(context).push(MaterialPageRoute(
                    builder: (context) => PhoneVerificationPage(
                      phoneNumber: phoneController.text.trim(),
                      onVerificationSuccess: (idToken) {
                        Navigator.of(context).pop();
                        _authenticateWithDjango(idToken);
                      },
                    ),
                  ));
                } else {
                  _showErrorDialog("Input Error", "Phone number cannot be empty.");
                }
              },
            ),
          ],
        );
      },
    );
  }


  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text('Smart Civic Login')),
      body: SingleChildScrollView(
        padding: const EdgeInsets.all(16.0),
        child: Form(
          key: _formKey,
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: <Widget>[
              // --- UI Elements ---
              const Text(
                'Welcome Back',
                style: TextStyle(fontSize: 28, fontWeight: FontWeight.bold),
                textAlign: TextAlign.center,
              ),
              const SizedBox(height: 32),

              // Email Field
              TextFormField(
                controller: _emailController,
                keyboardType: TextInputType.emailAddress,
                decoration: const InputDecoration(
                    labelText: 'Email', border: OutlineInputBorder()),
                validator: (value) {
                  if (value == null || !value.contains('@')) return 'Please enter a valid email';
                  return null;
                },
              ),
              const SizedBox(height: 16),

              // Password Field (with toggle visibility)
              TextFormField(
                controller: _passwordController,
                obscureText: !_isPasswordVisible,
                decoration: InputDecoration(
                  labelText: 'Password',
                  border: const OutlineInputBorder(),
                  suffixIcon: IconButton(
                    icon: Icon(
                      _isPasswordVisible ? Icons.visibility : Icons.visibility_off,
                    ),
                    onPressed: () {
                      setState(() {
                        _isPasswordVisible = !_isPasswordVisible;
                      });
                    },
                  ),
                ),
                validator: (value) {
                  if (value == null || value.length < 6) return 'Password must be at least 6 characters';
                  return null;
                },
              ),
              const SizedBox(height: 24),

              // --- Login Button ---
              ElevatedButton(
                onPressed: _signInWithEmail,
                style: ElevatedButton.styleFrom(
                  padding: const EdgeInsets.symmetric(vertical: 16),
                ),
                child: const Text('Login with Email/Password'),
              ),
              const SizedBox(height: 32),

              const Divider(thickness: 1, height: 40),

              // --- Social Login Buttons ---

              // Google Button (Calls the new logic)
              OutlinedButton.icon(
                icon: const Icon(Icons.public),
                label: const Text('Sign in with Google'),
                onPressed: _signInWithGoogle,
                style: OutlinedButton.styleFrom(
                  padding: const EdgeInsets.symmetric(vertical: 16),
                ),
              ),
              const SizedBox(height: 16),

              // Phone Button (Calls starter logic)
              OutlinedButton.icon(
                icon: const Icon(Icons.phone),
                label: const Text('Sign in with Phone'),
                onPressed: _startPhoneSignIn,
                style: OutlinedButton.styleFrom(
                  padding: const EdgeInsets.symmetric(vertical: 16),
                ),
              ),
            ],
          ),
        ),
      ),
    );
  }
}
