package com.example.honbap.ui.logInPage

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LocalRippleConfiguration
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.ui.unit.dp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.userProfileChangeRequest
import com.example.honbap.ui.components.HonbapLottie
import com.example.honbap.ui.theme.HonbapTheme
import androidx.compose.ui.tooling.preview.Preview
import com.example.honbap.R
import com.example.honbap.ui.theme.BgColor
import com.example.honbap.ui.theme.BgSurface
import com.example.honbap.ui.theme.BorderDef
import com.example.honbap.ui.theme.HonbapShapes
import com.example.honbap.ui.theme.HonbapTextStyles
import com.example.honbap.ui.theme.Mint
import com.example.honbap.ui.theme.TextSecondary
import com.example.honbap.ui.theme.TextTernary
import com.example.honbap.ui.theme.TextPrimiry
import com.example.honbap.ui.theme.HonbapRadius


// onResult: 성공이면 null, 실패면 사용자에게 보여줄 메시지
// shortcut: Firebase 호출을 화면 파일에 둠, 소셜 로그인 등이 늘면 AuthRepository로 분리
fun HandleRegister(name: String, email: String, password: String, onResult: (String?) -> Unit) {
    if (name.isBlank() || email.isBlank() || password.isBlank()) {
        onResult("모든 항목을 입력해주세요.")
        return
    }
    FirebaseAuth.getInstance().createUserWithEmailAndPassword(email.trim(), password)
        .addOnCompleteListener { task ->
            if (!task.isSuccessful) {
                onResult(authErrorMessage(task.exception))
                return@addOnCompleteListener
            }
            // 이름 저장 실패는 가입 자체를 막지 않음
            val request = userProfileChangeRequest { displayName = name.trim() }
            task.result.user?.updateProfile(request)?.addOnCompleteListener { onResult(null) }
                ?: onResult(null)
        }
}

fun HandleLogin(email: String, password: String, onResult: (String?) -> Unit) {
    if (email.isBlank() || password.isBlank()) {
        onResult("이메일과 비밀번호를 입력해주세요.")
        return
    }
    FirebaseAuth.getInstance().signInWithEmailAndPassword(email.trim(), password)
        .addOnCompleteListener { onResult(if (it.isSuccessful) null else authErrorMessage(it.exception)) }
}

// 이메일 열거 보호가 켜져 있으면 가입되지 않은 이메일이어도 성공으로 응답함
fun HandlePasswordReset(email: String, onResult: (String?) -> Unit) {
    if (email.isBlank()) {
        onResult("비밀번호를 재설정할 이메일을 입력해주세요.")
        return
    }
    val auth = FirebaseAuth.getInstance()
    auth.setLanguageCode("ko")
    auth.sendPasswordResetEmail(email.trim())
        .addOnCompleteListener { onResult(if (it.isSuccessful) null else authErrorMessage(it.exception)) }
}

private fun authErrorMessage(e: Exception?): String = when ((e as? FirebaseAuthException)?.errorCode) {
    "ERROR_INVALID_EMAIL" -> "이메일 형식이 올바르지 않아요."
    "ERROR_WEAK_PASSWORD" -> "비밀번호는 6자 이상이어야 해요."
    "ERROR_EMAIL_ALREADY_IN_USE" -> "이미 가입된 이메일이에요."
    "ERROR_INVALID_CREDENTIAL", "ERROR_WRONG_PASSWORD", "ERROR_USER_NOT_FOUND" -> "이메일 또는 비밀번호가 올바르지 않아요."
    else -> "오류가 발생했어요. 네트워크를 확인하고 다시 시도해주세요."
}


@Composable
fun LogInPage(startWithRegister: Boolean = false, onAuthSuccess: () -> Unit = {}) {
    val context = LocalContext.current
    val loading = remember { mutableStateOf(false) }
    val errorState = remember { mutableStateOf<String?>(null) }
    val logInState = remember { mutableStateOf(!startWithRegister) }
    val registerState = remember { mutableStateOf(startWithRegister) }
    val nameState = remember { mutableStateOf("") }
    val emailState = remember { mutableStateOf("") }
    val passwordState = remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgColor)
            .statusBarsPadding()
            // 키보드가 올라오면 화면을 줄여 입력칸과 버튼이 가려지지 않게 함
            .imePadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        HonbapLottie(
            res = R.raw.screen_05,
            modifier = Modifier
                .size(160.dp)
                .padding(vertical = 8.dp)
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight()
                .clip(RoundedCornerShape(topStart = HonbapRadius.xxl, topEnd = HonbapRadius.xxl))
                .background(color = BgSurface)
                .padding(24.dp)
                .navigationBarsPadding()
        ) {
            CompositionLocalProvider(LocalRippleConfiguration provides null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {

                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        TextButton(
                            onClick = {
                                logInState.value = true
                                registerState.value = false
                                errorState.value = null
                            }
                        ) {
                            Text(
                                text = "로그인",
                                style = HonbapTextStyles.button,
                                color = if (logInState.value) TextPrimiry else TextSecondary,
                            )
                        }
                        HorizontalDivider(
                            thickness = if (logInState.value) 3.dp else 1.dp,
                            color = if (logInState.value) Mint else BorderDef
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        TextButton(
                            onClick = {
                                logInState.value = false
                                registerState.value = true
                                errorState.value = null
                            }
                        ) {
                            Text(
                                text = "회원가입",
                                style = HonbapTextStyles.button,
                                color = if (registerState.value) TextPrimiry else TextSecondary,
                            )
                        }
                        HorizontalDivider(
                            thickness = if (registerState.value) 3.dp else 1.dp,
                            color = if (registerState.value) Mint else BorderDef
                        )
                    }
                }
            }

            // 입력칸 영역만 스크롤되고 로그인 버튼은 항상 아래에 보이도록 함
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(top = 24.dp)
            ) {
                if (registerState.value) {
                    Column {
                        Text(
                            text = "이름",
                            style = HonbapTextStyles.caption,
                            modifier = Modifier.padding(bottom = 6.dp)
                        )

                        OutlinedTextField(
                            value = nameState.value,
                            onValueChange = { nameState.value = it },
                            placeholder = { Text("이름을 입력해주세요", color = TextTernary) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                            shape = HonbapShapes.xl,
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Mint,
                                unfocusedBorderColor = BorderDef
                            )
                        )
                    }

                    Spacer(
                        modifier = Modifier.height(16.dp)
                    )
                }

                Column {
                    Text(
                        text = "이메일 주소",
                        style = HonbapTextStyles.caption,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )

                    OutlinedTextField(
                        value = emailState.value,
                        onValueChange = { emailState.value = it },
                        placeholder = { Text("이메일을 입력해주세요", color = TextTernary) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Next
                        ),
                        shape = HonbapShapes.xl,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Mint,
                            unfocusedBorderColor = BorderDef
                        )
                    )
                }

                Spacer(
                    modifier = Modifier.height(16.dp)
                )

                Column {
                    Text(
                        text = "비밀번호",
                        style = HonbapTextStyles.caption,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                    OutlinedTextField(
                        value = passwordState.value,
                        onValueChange = { passwordState.value = it },
                        placeholder = { Text("비밀번호를 입력해주세요", color = TextTernary) },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Done
                        ),
                        shape = HonbapShapes.xl,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Mint,
                            unfocusedBorderColor = BorderDef
                        )
                    )
                }

                errorState.value?.let {
                    Text(
                        text = it,
                        style = HonbapTextStyles.caption,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(top = 12.dp)
                    )
                }

                if (logInState.value) {
                    TextButton(
                        enabled = !loading.value,
                        onClick = {
                            loading.value = true
                            errorState.value = null
                            HandlePasswordReset(emailState.value) { error ->
                                loading.value = false
                                errorState.value = error
                                if (error == null) {
                                    Toast.makeText(context, "비밀번호 재설정 메일을 보냈어요. 메일함을 확인해주세요.", Toast.LENGTH_LONG).show()
                                }
                            }
                        },
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Text(
                            text = "비밀번호를 잊으셨나요?",
                            style = HonbapTextStyles.captionBold,
                            color = TextSecondary
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp)
            ) {
                Button(
                    enabled = !loading.value,
                    onClick = {
                        loading.value = true
                        errorState.value = null
                        val onResult = { error: String? ->
                            loading.value = false
                            errorState.value = error
                            if (error == null) {
                                Toast.makeText(context, if (registerState.value) "가입 완료!" else "로그인 완료!", Toast.LENGTH_SHORT).show()
                                onAuthSuccess()
                            }
                        }
                        if (registerState.value) {
                            HandleRegister(nameState.value, emailState.value, passwordState.value, onResult)
                        } else {
                            HandleLogin(emailState.value, passwordState.value, onResult)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Mint
                    ),
                    shape = HonbapShapes.full,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                ) {
                    Text(
                        text = if (registerState.value) "계정 만들기" else "로그인",
                        color = TextPrimiry,
                        style = HonbapTextStyles.button
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (registerState.value) "이미 계정이 있으신가요?" else "계정이 없으신가요?",
                        style = HonbapTextStyles.caption,
                        modifier = Modifier.padding(end = 2.dp)
                    )

                    TextButton(
                        onClick = {
                            if (registerState.value) {
                                logInState.value = true
                                registerState.value = false
                                errorState.value = null
                            } else {
                                logInState.value = false
                                registerState.value = true
                                errorState.value = null
                            }
                        },
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text(
                            text = if (registerState.value) "로그인" else "회원가입",
                            style = HonbapTextStyles.captionBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}
@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun LogInPagePreview() {
    HonbapTheme {
        LogInPage()
    }
}
