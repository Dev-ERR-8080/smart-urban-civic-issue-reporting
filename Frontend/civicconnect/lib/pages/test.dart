// import 'package:flutter/material.dart';
// import 'package:firebase_auth/firebase_auth.dart';
// import 'package:google_sign_in/google_sign_in.dart';
// import 'package:http/http.dart' as http;
// import 'dart:convert';
// import 'PhoneVerificationPage.dart';
//
// // --- MINIMALIST DESIGN PALETTE ---
// const Color kSaffron = Color(0xFFFF9933);    // Primary Action (Saffron)
// const Color kTealAccent = Color(0xFF006666); // Icon Accent (Deep Teal)
// const Color kTextColor = Color(0xFF1E1E1E);  // Near-Black text
// const Color kWhiteBackground = Color(0xFFFFFFFF);
// const Color kLightGrey = Color(0xFFEEEEEE);  // Subtle background
// const Color kSecondaryTextColor = Color(0xFF1E1E1E);
// class LoginScreen extends StatefulWidget {
//   const LoginScreen({super.key});
//
//   @override
//   State<LoginScreen> createState() => _LoginScreenState();
// }
//
// class _LoginScreenState extends State<LoginScreen> {
//   // --- Controllers & State ---
//   final TextEditingController _emailController = TextEditingController();
//   final TextEditingController _passwordController = TextEditingController();
//   final GlobalKey<FormState> _formKey = GlobalKey<FormState>();
//   bool _isPasswordVisible = false;
//
//   final String djangoApiUrl = 'http://192.168.1.63:8000/api/auth/login/';
//   final GoogleSignIn _googleSignIn = GoogleSignIn();
//
//
//   // --- AUTHENTICATION & UTILITIES (Logic Unchanged from previous successful steps) ---
//
//   Future<void> _authenticateWithDjango(String idToken) async {
//     final response = await http.post(
//       Uri.parse(djangoApiUrl),
//       headers: <String, String>{
//         'Content-Type': 'application/json; charset=UTF-8',
//         'Authorization': 'Bearer $idToken',
//       },
//       body: jsonEncode({}),
//     );
//
//     if (response.statusCode == 200) {
//       print("Django token exchange successful!");
//       _showSuccessDialog("Login Success", "Authenticated with Django backend!");
//     } else {
//       print("Django Response Body: ${response.body}");
//       throw Exception('Django API verification failed. Status: ${response.statusCode}');
//     }
//   }
//
//   Future<void> _signInWithEmail() async {
//     if (!_formKey.currentState!.validate()) return;
//     try {
//       UserCredential userCredential = await FirebaseAuth.instance
//           .signInWithEmailAndPassword(
//         email: _emailController.text.trim(),
//         password: _passwordController.text.trim(),
//       );
//       if (userCredential.user != null) {
//         String? idToken = await userCredential.user!.getIdToken();
//         if (idToken != null) await _authenticateWithDjango(idToken);
//       }
//     } on FirebaseAuthException catch (e) {
//       _showErrorDialog("Authentication Failed", e.message ?? "An unknown error occurred.");
//     } catch (e) {
//       _showErrorDialog("Login Error", e.toString());
//     }
//   }
//
//   Future<void> _signInWithGoogle() async {
//     try {
//       final GoogleSignInAccount? googleUser = await _googleSignIn.signIn();
//       if (googleUser == null) return;
//       final GoogleSignInAuthentication googleAuth = await googleUser.authentication;
//       final AuthCredential credential = GoogleAuthProvider.credential(
//         accessToken: googleAuth.accessToken,
//         idToken: googleAuth.idToken,
//       );
//       final UserCredential userCredential = await FirebaseAuth.instance.signInWithCredential(credential);
//       if (userCredential.user != null) {
//         String? firebaseIdToken = await userCredential.user!.getIdToken();
//         if (firebaseIdToken != null) {
//           await _authenticateWithDjango(firebaseIdToken);
//         } else {
//           throw Exception("Could not retrieve Firebase ID Token.");
//         }
//       }
//     } on FirebaseAuthException catch (e) {
//       _showErrorDialog("Google Auth Failed", e.message ?? "Firebase error.");
//     } catch (e) {
//       _showErrorDialog("Login Error", "Failed to sign in with Google: $e");
//     }
//   }
//
//   void _startPhoneSignIn() {
//     // ... (Phone Sign-in Dialog and Navigation logic remains the same)
//     showDialog(
//       context: context,
//       builder: (BuildContext context) {
//         final TextEditingController phoneController = TextEditingController();
//         return AlertDialog(
//           title: const Text('Enter Phone Number'),
//           content: TextField(
//             controller: phoneController,
//             keyboardType: TextInputType.phone,
//             decoration: const InputDecoration(hintText: '+1 555-555-5555 (E.164 format)'),
//           ),
//           actions: [
//             TextButton(
//               child: const Text('Next'),
//               onPressed: () {
//                 Navigator.of(context).pop();
//                 if (phoneController.text.isNotEmpty) {
//                   Navigator.of(context).push(MaterialPageRoute(
//                     builder: (context) => PhoneVerificationPage(
//                       phoneNumber: phoneController.text.trim(),
//                       onVerificationSuccess: (idToken) {
//                         Navigator.of(context).pop();
//                         _authenticateWithDjango(idToken);
//                       },
//                     ),
//                   ));
//                 } else {
//                   _showErrorDialog("Input Error", "Phone number cannot be empty.");
//                 }
//               },
//             ),
//           ],
//         );
//       },
//     );
//   }
//
//   void _showErrorDialog(String title, String message) {
//     showDialog(
//       context: context,
//       builder: (ctx) => AlertDialog(
//         title: Text(title),
//         content: Text(message),
//         actions: [
//           TextButton(child: const Text('Okay'), onPressed: () => Navigator.of(ctx).pop()),
//         ],
//       ),
//     );
//   }
//
//   void _showSuccessDialog(String title, String message) {
//     showDialog(
//       context: context,
//       builder: (ctx) => AlertDialog(
//         title: Text(title),
//         content: Text(message),
//         actions: [
//           TextButton(child: const Text('Continue'), onPressed: () => Navigator.of(ctx).pop()),
//         ],
//       ),
//     );
//   }
//   // --- END AUTHENTICATION & UTILITIES ---
//
//
//   @override
//   Widget build(BuildContext context) {
//     return Scaffold(
//       backgroundColor: kLightGrey, // Subtle light gray background
//       appBar: AppBar(
//         title: const Text('Sign In', style: TextStyle(color: kTextColor)),
//         backgroundColor: kWhiteBackground,
//         elevation: 0,
//       ),
//       body: Center(
//         child: SingleChildScrollView(
//           padding: const EdgeInsets.symmetric(horizontal: 24.0, vertical: 30.0),
//           child: Column(
//             crossAxisAlignment: CrossAxisAlignment.stretch,
//             children: [
//               // --- APP TITLE & LOGO ---
//               Text(
//                 'CivicConnect',
//                 style: TextStyle(
//                   fontSize: 38,
//                   fontWeight: FontWeight.w900,
//                   color: kTealAccent, // Accent color for the title
//                   letterSpacing: -0.5,
//                 ),
//                 textAlign: TextAlign.center,
//               ),
//               const SizedBox(height: 8),
//               const Text(
//                 'Report Issues. Get Solutions.',
//                 style: TextStyle(fontSize: 14, color: kSecondaryTextColor),
//                 textAlign: TextAlign.center,
//               ),
//               const SizedBox(height: 50),
//
//               // --- FORM AREA CARD ---
//               Card(
//                 elevation: 10,
//                 shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(20)),
//                 color: kWhiteBackground,
//                 child: Padding(
//                   padding: const EdgeInsets.all(28.0),
//                   child: Form(
//                     key: _formKey,
//                     child: Column(
//                       crossAxisAlignment: CrossAxisAlignment.stretch,
//                       mainAxisSize: MainAxisSize.min,
//                       children: <Widget>[
//                         // Email Field
//                         TextFormField(
//                           controller: _emailController,
//                           keyboardType: TextInputType.emailAddress,
//                           decoration: InputDecoration(
//                             labelText: 'Email Address',
//                             labelStyle: TextStyle(color: kSecondaryTextColor.withOpacity(0.7)),
//                             prefixIcon: Icon(Icons.email, color: kSaffron), // Saffron icon
//                             border: OutlineInputBorder(borderRadius: BorderRadius.circular(10), borderSide: BorderSide.none),
//                             filled: true,
//                             fillColor: kLightGrey,
//                           ),
//                           validator: (value) {
//                             if (value == null || !value.contains('@')) return 'Enter a valid email';
//                             return null;
//                           },
//                         ),
//                         const SizedBox(height: 18),
//
//                         // Password Field
//                         TextFormField(
//                           controller: _passwordController,
//                           obscureText: !_isPasswordVisible,
//                           decoration: InputDecoration(
//                             labelText: 'Password',
//                             labelStyle: TextStyle(color: kSecondaryTextColor.withOpacity(0.7)),
//                             prefixIcon: Icon(Icons.lock, color: kSaffron), // Saffron icon
//                             border: OutlineInputBorder(borderRadius: BorderRadius.circular(10), borderSide: BorderSide.none),
//                             filled: true,
//                             fillColor: kLightGrey,
//                             suffixIcon: IconButton(
//                               icon: Icon(
//                                 _isPasswordVisible ? Icons.visibility : Icons.visibility_off,
//                                 color: kSecondaryTextColor,
//                               ),
//                               onPressed: () {
//                                 setState(() {
//                                   _isPasswordVisible = !_isPasswordVisible;
//                                 });
//                               },
//                             ),
//                           ),
//                           validator: (value) {
//                             if (value == null || value.length < 6) return 'Password must be at least 6 characters';
//                             return null;
//                           },
//                         ),
//                         const SizedBox(height: 30),
//
//                         // --- PRIMARY LOGIN BUTTON ---
//                         ElevatedButton(
//                           onPressed: _signInWithEmail,
//                           style: ElevatedButton.styleFrom(
//                             backgroundColor: kTealAccent, // Deep Teal primary action color
//                             padding: const EdgeInsets.symmetric(vertical: 18),
//                             shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(12)),
//                             elevation: 5,
//                           ),
//                           child: const Text(
//                             'Sign In',
//                             style: TextStyle(fontSize: 18, color: kWhiteBackground, fontWeight: FontWeight.bold),
//                           ),
//                         ),
//                         const SizedBox(height: 40),
//
//                         // --- OR Divider ---
//                         const Row(
//                           children: [
//                             Expanded(child: Divider(thickness: 1, color: kLightGrey)),
//                             Padding(
//                               padding: EdgeInsets.symmetric(horizontal: 10.0),
//                               child: Text("OR CONTINUE WITH", style: TextStyle(color: kSecondaryTextColor, fontSize: 12)),
//                             ),
//                             Expanded(child: Divider(thickness: 1, color: kLightGrey)),
//                           ],
//                         ),
//                         const SizedBox(height: 20),
//
//                         // --- Social Login Buttons ---
//
//                         // Google Button (Minimalist Outlined Style)
//                         OutlinedButton.icon(
//                           icon: const Icon(Icons.public, color: kSaffron), // Saffron icon
//                           label: const Text(
//                             'Google',
//                             style: TextStyle(color: kTextColor, fontSize: 16),
//                           ),
//                           onPressed: _signInWithGoogle,
//                           style: OutlinedButton.styleFrom(
//                             padding: const EdgeInsets.symmetric(vertical: 18),
//                             shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(12)),
//                             side: const BorderSide(color: kSaffron, width: 1.5),
//                           ),
//                         ),
//                         const SizedBox(height: 16),
//
//                         // Phone Button (Minimalist Outlined Style)
//                         OutlinedButton.icon(
//                           icon: const Icon(Icons.phone_android, color: kTealAccent), // Teal icon
//                           label: const Text(
//                             'Phone OTP',
//                             style: TextStyle(color: kTextColor, fontSize: 16),
//                           ),
//                           onPressed: _startPhoneSignIn,
//                           style: OutlinedButton.styleFrom(
//                             padding: const EdgeInsets.symmetric(vertical: 18),
//                             shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(12)),
//                             side: const BorderSide(color: kTealAccent, width: 1.5),
//                           ),
//                         ),
//                       ],
//                     ),
//                   ),
//                 ),
//               ),
//             ],
//           ),
//         ),
//       ),
//     );
//   }
// }
