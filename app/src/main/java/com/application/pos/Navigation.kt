package com.application.pos

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.pos.auth.login.LogInScreen
import com.pos.auth.login.LogInScreenRoute
import com.pos.auth.login.SplashScreen
import com.pos.auth.login.SplashScreenRoute
import com.pos.data.models.EnuDetailsDataModel
import com.pos.feesdetails.CustomerDetailsScreen
import com.pos.feesdetails.CustomerDetailsScreenRoute
import com.pos.feesdetails.FeesDetails
import com.pos.feesdetails.FeesDetailsRoute
import com.pos.feesdetails.MenuScreen
import com.pos.feesdetails.MenuScreenRoute
import com.pos.payment.PaymentScreen
import com.pos.payment.PaymentScreenRoute
import kotlin.reflect.typeOf


@Composable
fun Navigation() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = SplashScreenRoute,
        enterTransition = {
            slideIntoContainer(
                AnimatedContentTransitionScope.SlideDirection.Left,
                animationSpec = tween(700)
            )
        },
        exitTransition = {
            slideOutOfContainer(
                AnimatedContentTransitionScope.SlideDirection.Left,
                animationSpec = tween(700)
            )
        },
        popEnterTransition = {
            slideIntoContainer(
                AnimatedContentTransitionScope.SlideDirection.Right,
                animationSpec = tween(700)
            )
        },
        popExitTransition = {
            slideOutOfContainer(
                AnimatedContentTransitionScope.SlideDirection.Right,
                animationSpec = tween(700)
            )
        }) {

        composable<SplashScreenRoute> {
            SplashScreen(BuildConfig.VERSION_NAME) {
                navController.navigate(LogInScreenRoute) {
                    popUpTo(SplashScreenRoute) {
                        inclusive = true
                    }
                }
            }
        }

        composable<LogInScreenRoute> {
            LogInScreen {
                navController.navigate(MenuScreenRoute) {
                    popUpTo(LogInScreenRoute) {
                        inclusive = true
                    }
                }
            }
        }

        composable<MenuScreenRoute> {
            MenuScreen {
                navController.navigate(CustomerDetailsScreenRoute)
            }
        }
        composable<CustomerDetailsScreenRoute> {
            CustomerDetailsScreen(onButtonClick = { customerDetails, dueDetails ->
                navController.navigate(
                    FeesDetailsRoute(
                        customerDetails = customerDetails,
                        dueDetails = dueDetails
                    )
                )
            }
            ) { navController.popBackStack() }
        }
        composable<FeesDetailsRoute>(typeMap = mapOf(typeOf<List<EnuDetailsDataModel.DueDetail>>() to CustomNavType.EnuDetailsType)) {
            val args = it.toRoute<FeesDetailsRoute>()

            FeesDetails(
                customerDetails = args.customerDetails,
                dueDetails = args.dueDetails,
                onPayClick = { amount, customerDetails, checkedFees ->
                    navController.navigate(
                        PaymentScreenRoute(
                            amount = amount,
                            customerDetails = customerDetails,
                            checkedFees = checkedFees
                        )
                    )
                }) { navController.popBackStack() }
        }
        composable<PaymentScreenRoute>(
            typeMap = mapOf(
                typeOf<List<EnuDetailsDataModel.DueDetail>>() to CustomNavType.EnuDetailsType,
                typeOf<Map<String, String>>() to CustomNavType.CheckedFeesType
            )
        ) {
            val args = it.toRoute<PaymentScreenRoute>()
            PaymentScreen(
                amount = args.amount,
                customerDetails = args.customerDetails,
                checkedFees = args.checkedFees,
                onPaymentSuccess = {
                    navController.navigate(CustomerDetailsScreenRoute) {
                        popUpTo(CustomerDetailsScreenRoute) {
                            inclusive = true
                        }
                    }
                }) {
                navController.popBackStack()
            }
        }
    }
}