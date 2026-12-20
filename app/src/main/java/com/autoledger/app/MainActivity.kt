package com.autoledger.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import com.autoledger.app.ui.LedgerViewModel
import com.autoledger.app.ui.MainScreen
import com.autoledger.app.ui.screens.OnboardingScreen
import com.autoledger.app.ui.theme.AutoLedgerTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs = getSharedPreferences("autoledger", MODE_PRIVATE)

        setContent {
            AutoLedgerTheme {
                var onboarded by remember {
                    mutableStateOf(prefs.getBoolean("onboarded", false))
                }

                if (!onboarded) {
                    OnboardingScreen(
                        onFinish = {
                            prefs.edit().putBoolean("onboarded", true).apply()
                            onboarded = true
                        }
                    )
                } else {
                    val vm: LedgerViewModel = viewModel(factory = LedgerViewModel.Factory(this@MainActivity))
                    MainScreen(vm)
                }
            }
        }
    }
}
