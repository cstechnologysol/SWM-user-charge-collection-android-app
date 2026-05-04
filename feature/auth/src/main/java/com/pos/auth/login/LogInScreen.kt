package com.pos.auth.login

import android.content.pm.PackageManager
import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.SoftwareKeyboardController
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pos.ui.component.CircularLoader
import com.pos.ui.component.GlobalAlertDialog
import com.pos.ui.component.GlobalButton
import com.pos.ui.component.activityLauncher
import com.pos.ui.component.permissionLauncher
import com.pos.ui.contextutils.Common.haveInternetConnection
import com.pos.ui.contextutils.Common.showShortToast
import com.pos.ui.contextutils.transactions.WLTransaction
import com.pos.ui.theme.PosBody
import com.pos.ui.theme.PosPrimary
import com.pos.utils.AlertMessage
import com.pos.utils.Network
import kotlinx.serialization.Serializable

@Serializable
data object LogInScreenRoute


@Composable
fun LogInScreen(
    viewModel: LogInViewModel = hiltViewModel(),
    onLogInClick: () -> Unit = {}
) {
    val context = LocalContext.current
    val uiState by viewModel.loginUiState.collectAsStateWithLifecycle()
    var openLoginDialog by remember { mutableStateOf(false) }
    var openWLPAYDialog by remember { mutableStateOf(false) }
    var isNetworkSetting by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var userId by remember { mutableStateOf("") } //9564231782
    var password by remember { mutableStateOf("") }
    var passwordToggle by remember { mutableStateOf(true) }
    val wlTransaction = WLTransaction(context)
    val keyboardController: SoftwareKeyboardController? = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current

    val launcher = activityLauncher(
        onFailed = {
            if (!isNetworkSetting) {
                isLoading = false
                openLoginDialog = true
            }
        },
        onSuccess = {
            if (!isNetworkSetting) {
                isLoading = false
                viewModel.saveUserId(userId)
                onLogInClick()
            }
        }
    )

    val permissionLauncher = permissionLauncher { isGranted -> }


    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val permission = android.Manifest.permission.POST_NOTIFICATIONS
            if (ContextCompat.checkSelfPermission(
                    context,
                    permission
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                permissionLauncher.launch(permission)
            }
        }
    }

    LaunchedEffect(uiState) {
        if (uiState.success) {

            when (uiState.value.status) {
                Network.SUCCESS -> {
                    //wlTransaction.checkMIDTIDConfig(launcher) { openWLPAYDialog = true }
                    isLoading = false
                    onLogInClick()

                }

                Network.FAILED -> {
                    isLoading = false
                    context.showShortToast(uiState.value.message)
                }
            }
        }

        uiState.failureResult?.let {
            isLoading = false
            if (it.isNetworkError)
                context.showShortToast(AlertMessage.POOR_INTERNET)
            else
                context.showShortToast("${AlertMessage.SOMETHING_WRONG} ${it.errorCode}")
        }
    }


    ConstraintLayout(
        modifier = Modifier
            .fillMaxSize()
    ) {
        if (openLoginDialog)
            GlobalAlertDialog(
                title = "Login Failed",
                text = "Login unsuccessful.${AlertMessage.INSTALL_WLPAY}",
                icon = Icons.Filled.Close
            ) { openLoginDialog = false }

        if (openWLPAYDialog)
            GlobalAlertDialog(
                title = AlertMessage.WLPAY_ERROR,
                text = AlertMessage.INSTALL_WLPAY,
                icon = Icons.Filled.Close
            ) { openWLPAYDialog = false }


        val (buttonConfigure) = createRefs()
        Column(
            modifier = Modifier
                .pointerInput(Unit) {
                    detectTapGestures(onTap = {
                        keyboardController?.hide()
                        focusManager.clearFocus()
                    })
                }
                .fillMaxSize()
                .background(color = PosBody)
                .imePadding(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Field Staff Login",
                fontSize = 24.sp,
                fontWeight = FontWeight.SemiBold,
                color = PosPrimary
            )

            OutlinedTextField(
                modifier = Modifier.padding(top = 20.dp),
                value = userId,
                readOnly = uiState.loading,
                onValueChange = { userId = it },
                textStyle = TextStyle(fontSize = 18.sp),
                colors = OutlinedTextFieldDefaults.colors()
                    .copy(
                        focusedIndicatorColor = PosPrimary,
                        unfocusedIndicatorColor = Color.Black
                    ),
                singleLine = true,
                label = {
                    Text(
                        text = "User Id",
                        style = TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = false))
                    )
                }
            )

            OutlinedTextField(
                modifier = Modifier.padding(top = 10.dp),
                value = password,
                onValueChange = { password = it },
                visualTransformation = if (passwordToggle) PasswordVisualTransformation() else VisualTransformation.None,
                textStyle = TextStyle(fontSize = 18.sp),
                colors = OutlinedTextFieldDefaults.colors()
                    .copy(
                        focusedIndicatorColor = PosPrimary,
                        unfocusedIndicatorColor = Color.Black
                    ),
                trailingIcon = {
                    IconButton(onClick = { passwordToggle = !passwordToggle }) {
                        Icon(
                            imageVector = if (passwordToggle) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                            contentDescription = "Password Toggle",
                            tint = Color.Black
                        )
                    }
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                singleLine = true,
                label = { Text(text = "Password") }
            )

            if (isLoading) {
                CircularLoader(
                    modifier = Modifier
                        .padding(top = 23.dp)
                        .size(45.dp)
                )
            } else {

                GlobalButton(
                    modifier = Modifier
                        .padding(top = 20.dp)
                        .width(280.dp),
                    text = "Log In",
                    enabled = password.isNotBlank() && userId.isNotBlank()
                ) {
                    isNetworkSetting = false
                    if (haveInternetConnection(context)) {
                        isLoading = true
                        viewModel.userLogin(userId, password)
                    }
                }
            }
        }

        ElevatedButton(
            modifier = Modifier.constrainAs(buttonConfigure) {
                end.linkTo(parent.end, margin = 5.dp)
                top.linkTo(parent.top, margin = 5.dp)
            },
            onClick = {
                viewModel.saveUserId(userId)
                /*isNetworkSetting = true
                wlTransaction.changeNetwork(launcher) { openWLPAYDialog = true }*/
            },
            shape = RoundedCornerShape(3.dp),
            colors = ButtonDefaults.elevatedButtonColors().copy(containerColor = PosBody)
        ) {
            Text(text = "Network Settings")
        }
    }
}
