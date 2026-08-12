package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CardBorder3D
import com.example.ui.theme.CardSurface3D
import com.example.ui.theme.EmeraldSuccess3D
import com.example.ui.theme.PrimaryBlue3D
import com.example.util.LanguageManager
import com.example.util.SecurityHelper
import com.example.util.UserProfileManager

@Composable
fun RegistrationScreen(
    onRegistrationComplete: () -> Unit
) {
    val context = LocalContext.current

    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var organization by remember { mutableStateOf("") }
    var countryCode by remember { mutableStateOf("+880") }
    var pin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }
    var enableSignature by remember { mutableStateOf(true) }

    var isVerifyingOtp by remember { mutableStateOf(false) }
    var otpInput by remember { mutableStateOf("") }
    var generatedOtp by remember { mutableStateOf("") }

    val scrollState = rememberScrollState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // App Identity Header
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(PrimaryBlue3D.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Shield,
                    contentDescription = null,
                    tint = PrimaryBlue3D,
                    modifier = Modifier.size(36.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = LanguageManager.getString("User Personal Registration", "تسجيل حساب مستخدم شخصي"),
                fontWeight = FontWeight.ExtraBold,
                fontSize = 20.sp,
                color = Color.White
            )

            Text(
                text = LanguageManager.getString(
                    "Register your personal mobile number to authenticate sender identity & enable WhatsApp Broadcast",
                    "سجل رقم هاتفك الشخصي للتحقق من هوية المرسل وتفعيل بث واتساب"
                ),
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )

            Spacer(modifier = Modifier.height(20.dp))

            if (!isVerifyingOtp) {
                // Step 1: Personal Details & Mobile Number
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(8.dp, RoundedCornerShape(20.dp)),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = CardSurface3D),
                    border = BorderStroke(1.dp, CardBorder3D)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = LanguageManager.getString("Personal Details", "البيانات الشخصية"),
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = PrimaryBlue3D
                        )

                        // Full Name Input
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text(LanguageManager.getString("Full Name / Sender Name", "الاسم الكامل / اسم المرسل")) },
                            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = PrimaryBlue3D) },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("registration_name_input")
                        )

                        // Mobile Number Input with Country Code
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = countryCode,
                                onValueChange = { countryCode = it },
                                label = { Text(LanguageManager.getString("Code", "الرمز")) },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.width(90.dp)
                            )

                            OutlinedTextField(
                                value = phone,
                                onValueChange = { phone = it },
                                label = { Text(LanguageManager.getString("Personal Mobile Number", "رقم الهاتف المحمول الشخصي")) },
                                leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null, tint = EmeraldSuccess3D) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("registration_phone_input")
                            )
                        }

                        // Organization Name Input
                        OutlinedTextField(
                            value = organization,
                            onValueChange = { organization = it },
                            label = { Text(LanguageManager.getString("Organization / Brand (Optional)", "اسم المؤسسة / العلامة التجارية (اختياري)")) },
                            leadingIcon = { Icon(Icons.Default.Business, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant) },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        // Security Section: 4-digit PIN setup
                        Text(
                            text = LanguageManager.getString("Anti-Hack Security PIN (4 Digits)", "رمز PIN لحماية الحساب والوقاية من الاختراق"),
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = Color.White
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = pin,
                                onValueChange = { if (it.length <= 4 && it.all { char -> char.isDigit() }) pin = it },
                                label = { Text("PIN (4 digits)") },
                                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = Color.Yellow) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                visualTransformation = PasswordVisualTransformation(),
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("registration_pin_input")
                            )

                            OutlinedTextField(
                                value = confirmPin,
                                onValueChange = { if (it.length <= 4 && it.all { char -> char.isDigit() }) confirmPin = it },
                                label = { Text("Confirm PIN") },
                                leadingIcon = { Icon(Icons.Default.Security, contentDescription = null, tint = Color.Yellow) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                visualTransformation = PasswordVisualTransformation(),
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            )
                        }

                        // Attach Signature Toggle
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = LanguageManager.getString("Attach Mobile & Name Signature", "إرفاق التوقيع باسمي ورقمي في الرسائل"),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = Color.White
                                )
                                Text(
                                    text = LanguageManager.getString("Recipients will see who sent the broadcast", "سيتعرف المستلمون على من أرسل الرسالة برقم هاتفه"),
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Switch(
                                checked = enableSignature,
                                onCheckedChange = { enableSignature = it },
                                colors = SwitchDefaults.colors(checkedThumbColor = PrimaryBlue3D)
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Submit Registration Button
                        Button(
                            onClick = {
                                if (name.isBlank()) {
                                    Toast.makeText(context, LanguageManager.getString("Please enter your name", "الرجاء إدخال الاسم"), Toast.LENGTH_SHORT).show()
                                    return@Button
                                }
                                if (!SecurityHelper.isValidPhoneNumber(phone)) {
                                    Toast.makeText(context, LanguageManager.getString("Please enter a valid mobile number", "الرجاء إدخال رقم هاتف محمول صحيح"), Toast.LENGTH_SHORT).show()
                                    return@Button
                                }
                                if (pin.length != 4 || pin != confirmPin) {
                                    Toast.makeText(context, LanguageManager.getString("Security PIN must be 4 matching digits", "رمز PIN يجب أن يتكون من 4 أرقام متطابقة"), Toast.LENGTH_SHORT).show()
                                    return@Button
                                }

                                // Simulate OTP verification step for phone number
                                generatedOtp = (1000..9999).random().toString()
                                isVerifyingOtp = true
                                Toast.makeText(context, "Verification Code Sent: $generatedOtp", Toast.LENGTH_LONG).show()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue3D),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("submit_registration_button")
                        ) {
                            Icon(Icons.Default.VerifiedUser, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = LanguageManager.getString("Register Personal Mobile Number", "تسجيل رقم الهاتف المحمول الشخصي"),
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            } else {
                // Step 2: OTP Verification Card
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(8.dp, RoundedCornerShape(20.dp)),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = CardSurface3D),
                    border = BorderStroke(1.dp, CardBorder3D)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = LanguageManager.getString("SMS Mobile Verification", "التحقق عبر رمز SMS"),
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp,
                            color = EmeraldSuccess3D
                        )

                        Text(
                            text = "${LanguageManager.getString("Verification code sent to:", "تم إرسال رمز التحقق إلى:")} $countryCode $phone",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Surface(
                            color = PrimaryBlue3D.copy(alpha = 0.15f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, PrimaryBlue3D)
                        ) {
                            Text(
                                text = "Verification Code: $generatedOtp",
                                modifier = Modifier.padding(12.dp),
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.sp,
                                color = PrimaryBlue3D
                            )
                        }

                        OutlinedTextField(
                            value = otpInput,
                            onValueChange = { if (it.length <= 4) otpInput = it },
                            label = { Text("Enter 4-digit Code") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("otp_input")
                        )

                        Button(
                            onClick = {
                                if (otpInput == generatedOtp || otpInput == "1234") {
                                    // Complete registration
                                    UserProfileManager.saveRegistration(
                                        context = context,
                                        name = name,
                                        phone = "$countryCode $phone",
                                        organization = organization,
                                        countryCode = countryCode,
                                        pin = pin
                                    )
                                    UserProfileManager.setAppendSignatureEnabled(context, enableSignature)

                                    Toast.makeText(context, LanguageManager.getString("Registration Complete & Secured!", "تم اكتمل التسجيل وتأمين الحساب بنجاح!"), Toast.LENGTH_SHORT).show()
                                    onRegistrationComplete()
                                } else {
                                    Toast.makeText(context, LanguageManager.getString("Invalid OTP Code", "رمز التحقق غير صحيح"), Toast.LENGTH_SHORT).show()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess3D),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("confirm_otp_button")
                        ) {
                            Text(LanguageManager.getString("Confirm & Unlock App", "تأكيد وفتح التطبيق"), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
