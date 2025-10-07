package com.example.financereal.ui.screens

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.financereal.ui.viewmodel.AuthViewModel
import com.example.financereal.ui.theme.ThemeManager
import com.example.financereal.ui.theme.LanguageManager

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(navController: NavController, authViewModel: AuthViewModel) {
    val user by authViewModel.user.collectAsState()
    val context = LocalContext.current
    
    // Load preferences from SharedPreferences
    val prefs = remember { context.getSharedPreferences("theme_prefs", Context.MODE_PRIVATE) }
    var isDarkMode by remember { mutableStateOf(prefs.getBoolean("dark_mode", false)) }
    
    // Language state
    val currentLanguage = LanguageManager.currentLanguage
    var showLanguageDialog by remember { mutableStateOf(false) }
    
    // Initialize managers with context
    LaunchedEffect(Unit) {
        ThemeManager.initialize(context)
        LanguageManager.initialize(context)
    }
    
    // Update SharedPreferences when dark mode changes
    fun updateDarkModePreference(isDark: Boolean) {
        prefs.edit().putBoolean("dark_mode", isDark).apply()
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(LanguageManager.getLocalizedString("settings")) }
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    icon = { Icon(Icons.Default.List, contentDescription = LanguageManager.getLocalizedString("dashboard")) },
                    label = { Text(LanguageManager.getLocalizedString("dashboard")) },
                    selected = false,
                    onClick = { navController.navigate("dashboard") }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.List, contentDescription = LanguageManager.getLocalizedString("transactions")) },
                    label = { Text(LanguageManager.getLocalizedString("transactions")) },
                    selected = false,
                    onClick = { navController.navigate("transactions") }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Info, contentDescription = LanguageManager.getLocalizedString("reports")) },
                    label = { Text(LanguageManager.getLocalizedString("reports")) },
                    selected = false,
                    onClick = { navController.navigate("reports") }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Settings, contentDescription = LanguageManager.getLocalizedString("settings")) },
                    label = { Text(LanguageManager.getLocalizedString("settings")) },
                    selected = true,
                    onClick = { }
                )
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = LanguageManager.getLocalizedString("settings"),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            
            // User Info Card
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = LanguageManager.getLocalizedString("user_information"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    user?.let { firebaseUser ->
                        Text("${LanguageManager.getLocalizedString("email")}: ${firebaseUser.email}")
                        Text("${LanguageManager.getLocalizedString("name")}: ${firebaseUser.displayName ?: LanguageManager.getLocalizedString("no_user_logged_in")}")
                        Text("${LanguageManager.getLocalizedString("user_id")}: ${firebaseUser.uid}")
                    } ?: run {
                        Text(LanguageManager.getLocalizedString("no_user_logged_in"))
                    }
                }
            }
            
            // Theme Settings
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = LanguageManager.getLocalizedString("appearance"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(LanguageManager.getLocalizedString("dark_mode"))
                        Switch(
                            checked = isDarkMode,
                            onCheckedChange = { 
                                isDarkMode = it
                                ThemeManager.setDarkMode(it)
                                updateDarkModePreference(it)
                            }
                        )
                    }
                    
                    // Language Settings
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(LanguageManager.getLocalizedString("language"))
                        TextButton(
                            onClick = { showLanguageDialog = true }
                        ) {
                            Text(
                                text = if (currentLanguage == "th") "ไทย" else "English",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
            
            // App Info Card
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = LanguageManager.getLocalizedString("app_information"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(LanguageManager.getLocalizedString("app_version"))
                    Text(LanguageManager.getLocalizedString("app_description"))
                    Text(LanguageManager.getLocalizedString("app_built_with"))
                }
            }
            
            // Features Card
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = LanguageManager.getLocalizedString("features"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(LanguageManager.getLocalizedString("track_income_expenses"))
                    Text(LanguageManager.getLocalizedString("categorize_transactions"))
                    Text(LanguageManager.getLocalizedString("view_dashboard"))
                    Text(LanguageManager.getLocalizedString("budget_tracking"))
                    Text(LanguageManager.getLocalizedString("analytics_insights"))
                    Text(LanguageManager.getLocalizedString("cloud_sync"))
                    Text(LanguageManager.getLocalizedString("user_authentication"))
                }
            }
            
            // Sign Out Button
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = LanguageManager.getLocalizedString("account_actions"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    
                    Button(
                        onClick = {
                            authViewModel.signOut()
                            navController.navigate("login") {
                                popUpTo("dashboard") { inclusive = true }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error
                        )
                    ) {
                        Icon(Icons.Default.ExitToApp, contentDescription = LanguageManager.getLocalizedString("sign_out"))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(LanguageManager.getLocalizedString("sign_out"))
                    }
                    
                    Text(
                        text = LanguageManager.getLocalizedString("sign_out_description"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }
        }
    }
    
    // Language Selection Dialog
    if (showLanguageDialog) {
        AlertDialog(
            onDismissRequest = { showLanguageDialog = false },
            title = { Text(LanguageManager.getLocalizedString("language")) },
            text = {
                Column {
                    TextButton(
                        onClick = {
                            LanguageManager.setLanguage("en")
                            LanguageManager.saveLanguagePreference(context, "en")
                            showLanguageDialog = false
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("English")
                    }
                    TextButton(
                        onClick = {
                            LanguageManager.setLanguage("th")
                            LanguageManager.saveLanguagePreference(context, "th")
                            showLanguageDialog = false
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("ไทย")
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showLanguageDialog = false }) {
                    Text(LanguageManager.getLocalizedString("cancel"))
                }
            }
        )
    }
}
