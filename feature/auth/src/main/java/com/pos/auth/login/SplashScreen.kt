package com.pos.auth.login

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import com.pos.ui.R
import com.pos.ui.theme.PosBody
import com.pos.utils.AppData.BUILD_DATE
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable


@Serializable
data object SplashScreenRoute

@Composable
fun SplashScreen(versionName: String, navigate: () -> Unit) {

    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        coroutineScope.launch {
            delay(2000)
            navigate()
        }
    }

    ConstraintLayout(
        modifier = Modifier
            .fillMaxSize()
            .background(PosBody)
    ) {

        val (logo, version) = createRefs()

        Image(
            modifier = Modifier.constrainAs(logo) {
                top.linkTo(parent.top)
                bottom.linkTo(parent.bottom)
                start.linkTo(parent.start)
                end.linkTo(parent.end)
            },
            painter = painterResource(R.drawable.logo_bongaon_municipalty),
            contentDescription = "Splash_Screen"
        )

        Text(modifier = Modifier.constrainAs(version) {
            bottom.linkTo(parent.bottom, margin = 20.dp)
            start.linkTo(parent.start)
            end.linkTo(parent.end)
        }, text = "Version: $versionName"+"_"+BUILD_DATE)

    }
}