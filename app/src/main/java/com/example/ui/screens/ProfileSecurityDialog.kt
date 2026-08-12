package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.EmeraldSuccess3D
import com.example.ui.theme.PrimaryBlue3D
import com.example.util.LanguageManager
import com.example.util.SecurityHelper
import com.example.util.UserProfileManager

@Composable
fun ProfileSecurityDialog(
    onDismiss: () -> Unit
) {
    val context = LocalContext.current

    var name by remember { mutableStateOf(UserProfileManager.getUserName(context)) }
    var phone by remember { mutableStateOf(UserProfileManager.getUserPhone(context)) }
    var organization by remember { mutableStateOf(UserProfileManager.getOrganization(context)) }
    var enableSignature by remember { mutableStateOf(UserProfileManager.isAppendSignatureEnabled(context)) }
    var newPin by remember { mutableStateOf("") }
    var isSecurityEnabled by remember { mutableStateOf(UserProfileManager.isSecurityEnabled(context)) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Shield, contentDescription = null, tint = PrimaryBlue3D, modifier = Modifier.size(24.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = LanguageManager.getString("Sender Identity & Anti-Hack Settings", "هوية المرسل وإعدادات الأمان ضد الاختراق"),
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp,
                    color = Color.White
                )
            }
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    color = EmeraldSuccess3D.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, EmeraldSuccess3D.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            text = LanguageManager.getString("Registered Sender Mobile:", "رقم الهاتف المحمول المسجل للمرسل:"),
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = phone,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp,
                            color = EmeraldSuccess3D
                        )
                    }
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(LanguageManager.getString("Sender Name", "اسم المرسل")) },
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = organization,
                    onValueChange = { organization = it },
                    label = { Text(LanguageManager.getString("Organization / Brand", "اسم المؤسسة / العلامة التجارية")) },
                    leadingIcon = { Icon(Icons.Default.Business, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = LanguageManager.getString("Attach Sender Signature", "إرفاق توقيع الرقم والاسم بالرسائل"),
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = Color.White
                        )
                        Text(
                            text = LanguageManager.getString("Include name & mobile number in messages", "تضمين الاسم ورقم الهاتف بالرسائل"),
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

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = LanguageManager.getString("Anti-Hack Security Lock (PIN)", "قفل الأمان لحماية الحساب (رمز PIN)"),
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = Color.Yellow
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = LanguageManager.getString("Enable App PIN Lock", "تفعيل قفل التطبيق برمز PIN"),
                        fontSize = 12.sp,
                        color = Color.White
                    )
                    Switch(
                        checked = isSecurityEnabled,
                        onCheckedChange = { isSecurityEnabled = it }
                    )
                }

                if (isSecurityEnabled) {
                    OutlinedTextField(
                        value = newPin,
                        onValueChange = { if (it.length <= 4 && it.all { char -> char.isDigit() }) newPin = it },
                        label = { Text(LanguageManager.getString("New 4-Digit Security PIN", "رمز PIN جديد (4 أرقام)")) },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = Color.Yellow) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    UserProfileManager.saveRegistration(
                        context = context,
                        name = name,
                        phone = phone,
                        organization = organization,
                        countryCode = UserProfileManager.getCountryCode(context)
                    )
                    UserProfileManager.setAppendSignatureEnabled(context, enableSignature)

                    if (isSecurityEnabled && newPin.isNotBlank()) {
                        if (newPin.length == 4) {
                            UserProfileManager.setSecurityPin(context, newPin, true)
                        } else {
                            Toast.makeText(context, "PIN must be 4 digits", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                    } else if (!isSecurityEnabled) {
                        UserProfileManager.setSecurityPin(context, "", false)
                    }

                    Toast.makeText(context, LanguageManager.getString("Profile & Security Saved", "تم حفظ بيانات الحساب والأمان بنجاح"), Toast.LENGTH_SHORT).show()
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue3D),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(LanguageManager.getString("Save Changes", "حفظ التغييرات"), fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(LanguageManager.getString("Cancel", "إلغاء"), color = Color.White)
            }
        }
    )
}
