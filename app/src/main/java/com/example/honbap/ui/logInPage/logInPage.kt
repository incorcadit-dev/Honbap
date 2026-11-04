package com.example.honbap.ui.logInPage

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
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


fun HandleRegister(name: String, email: String, password: String){
    println("name: $name, email: $email, password: $password")
}


@Composable
fun LogInPage(startWithRegister: Boolean = false) {
    val logInState = remember { mutableStateOf(!startWithRegister) }
    val registerState = remember { mutableStateOf(startWithRegister) }
    val nameState = remember { mutableStateOf("") }
    val emailState = remember { mutableStateOf("") }
    val passwordState = remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgColor),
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
                .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                .background(color = BgSurface)
                .padding(24.dp)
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
                            }
                        ) {
                            Text(
                                text = "로그인",
                                style = HonbapTextStyles.button,
                                color = if (logInState.value) Color.Black else TextSecondary,
                            )
                        }
                        HorizontalDivider(
                            thickness = if (logInState.value) 3.dp else 1.dp,
                            color = if (logInState.value) Mint else Color(0xFFE5E5E5)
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
                            }
                        ) {
                            Text(
                                text = "회원가입",
                                style = HonbapTextStyles.button,
                                color = if (registerState.value) Color.Black else TextSecondary,
                            )
                        }
                        HorizontalDivider(
                            thickness = if (registerState.value) 3.dp else 1.dp,
                            color = if (registerState.value) Mint else Color(0xFFE5E5E5)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.padding(top = 24.dp)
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
                        shape = HonbapShapes.xl,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Mint,
                            unfocusedBorderColor = BorderDef
                        )
                    )
                }

                TextButton(
                    onClick = {},
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text(
                        text = "비밀번호를 잊으셨나요?",
                        style = HonbapTextStyles.captionBold,
                        color = TextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                Button(
                    onClick = {
                        HandleRegister(nameState.value, emailState.value, passwordState.value)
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
                        color = Color.Black,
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
                            } else {
                                logInState.value = false
                                registerState.value = true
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
