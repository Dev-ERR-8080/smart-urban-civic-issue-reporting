import 'package:flutter/material.dart';
import 'package:firebase_auth/firebase_auth.dart';
import 'dart:async'; // Needed for Timer

class PhoneVerificationPage extends StatefulWidget {
  final String phoneNumber;
  // Callback function to handle the successful token back on the login page
  final Function(String idToken) onVerificationSuccess;

  const PhoneVerificationPage({
    super.key,
    required this.phoneNumber,
    required this.onVerificationSuccess,
  });

  @override
  State<PhoneVerificationPage> createState() => _PhoneVerificationPageState();
}

class _PhoneVerificationPageState extends State<PhoneVerificationPage> {
  final TextEditingController _otpController = TextEditingController();
  final FirebaseAuth _auth = FirebaseAuth.instance;

  String? _verificationId;
  int _resendToken = 0;
  String _errorMessage = '';
  bool _isCodeSent = false;
  bool _isVerifying = false;
  bool _isLoading = false;

  @override
  void initState() {
    super.initState();
    // Start verification immediately when the page loads
    _startPhoneNumberVerification();
  }

  // --- 1. Initiate Phone Number Verification ---
  void _startPhoneNumberVerification() async {
    setState(() {
      _errorMessage = '';
      _isCodeSent = false;
      _isLoading = true;
    });

    // NOTE: For physical devices, Firebase requires the phone number to be in the E.164 format (+CountryCode PhoneNumber)
    await _auth.verifyPhoneNumber(
      phoneNumber: widget.phoneNumber,
      timeout: const Duration(seconds: 60),

      // Auto-retrieval on Android (instant verification)
      verificationCompleted: (PhoneAuthCredential credential) async {
        await _signInWithCredential(credential);
      },

      // Verification failed (e.g., invalid phone number, quota exceeded)
      verificationFailed: (FirebaseAuthException e) {
        setState(() {
          _errorMessage = e.message ?? "Verification failed.";
          _isLoading = false;
        });
      },

      // Code has been successfully sent via SMS
      codeSent: (String verificationId, int? resendToken) {
        setState(() {
          _verificationId = verificationId;
          _resendToken = resendToken ?? 0;
          _isCodeSent = true;
          _isLoading = false;
          _errorMessage = "Verification code sent to ${widget.phoneNumber}";
        });
      },

      // Code auto-retrieval timed out (user must enter manually)
      codeAutoRetrievalTimeout: (String verificationId) {
        // UI logic should handle this, but the codeSent callback is sufficient for getting the ID.
      },
    );
  }

  // --- 2. Handle OTP Submission ---
  void _submitOtp() async {
    if (_otpController.text.length != 6 || _verificationId == null) {
      setState(() {
        _errorMessage = "Please enter the 6-digit code.";
      });
      return;
    }

    setState(() {
      _isVerifying = true;
      _errorMessage = '';
    });

    try {
      // Create a credential using the verification ID and the user-provided SMS code
      final PhoneAuthCredential credential = PhoneAuthProvider.credential(
        verificationId: _verificationId!,
        smsCode: _otpController.text,
      );

      await _signInWithCredential(credential);

    } catch (e) {
      setState(() {
        _errorMessage = "Invalid SMS code. Please try again.";
        _isVerifying = false;
      });
    }
  }

  // --- 3. Final Sign-in and Token Exchange ---
  Future<void> _signInWithCredential(PhoneAuthCredential credential) async {
    try {
      final UserCredential userCredential = await _auth.signInWithCredential(credential);
      final User? user = userCredential.user;

      if (user != null) {
        String? idToken = await user.getIdToken();
        if (idToken != null) {
          // Success: Call the callback on the LoginScreen to authenticate with Django
          widget.onVerificationSuccess(idToken);
        } else {
          throw Exception("Authentication failed after verification.");
        }
      }
    } on FirebaseAuthException catch (e) {
      setState(() {
        _errorMessage = "Sign-in error: ${e.message}";
        _isVerifying = false;
      });
    }
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text('Verify Phone')),
      body: SingleChildScrollView(
        padding: const EdgeInsets.all(32.0),
        child: Column(
          mainAxisAlignment: MainAxisAlignment.center,
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [
            // Loading/Status Message
            Text(
              _isLoading ? 'Sending code to ${widget.phoneNumber}...' :
              _isCodeSent ? 'Enter 6-digit code' :
              _errorMessage,
              textAlign: TextAlign.center,
              style: TextStyle(fontSize: 16, color: _errorMessage.contains('failed') ? Colors.red : Colors.black),
            ),

            const SizedBox(height: 30),

            if (_isLoading)
              const Center(child: CircularProgressIndicator()),

            if (_isCodeSent)
              Column(
                children: [
                  TextFormField(
                    controller: _otpController,
                    keyboardType: TextInputType.number,
                    maxLength: 6,
                    textAlign: TextAlign.center,
                    style: const TextStyle(fontSize: 24, fontWeight: FontWeight.bold),
                    decoration: const InputDecoration(
                      hintText: '******',
                      border: OutlineInputBorder(),
                      counterText: '', // Hide the character counter
                    ),
                  ),

                  const SizedBox(height: 20),

                  ElevatedButton(
                    onPressed: _isCodeSent && !_isVerifying ? _submitOtp : null,
                    style: ElevatedButton.styleFrom(padding: const EdgeInsets.symmetric(vertical: 15)),
                    child: _isVerifying
                        ? const SizedBox(width: 20, height: 20, child: CircularProgressIndicator(color: Colors.white, strokeWidth: 2))
                        : const Text('Verify Code'),
                  ),

                  // Resend Code Button
                  TextButton(
                    onPressed: _resendToken != 0 && !_isVerifying ? _startPhoneNumberVerification : null,
                    child: const Text('Resend Code'),
                  ),
                ],
              ),
          ],
        ),
      ),
    );
  }
}
