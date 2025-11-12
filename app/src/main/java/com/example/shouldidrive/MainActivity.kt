package com.example.shouldidrive

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.shouldidrive.ui.theme.ShouldIDriveTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ShouldIDriveTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    SafeRideCheckApp()
                }
            }
        }
    }
}

@Composable
fun SafeRideCheckApp() {
    var drinksConsumed by remember { mutableStateOf("") }
    val smokingOptions = listOf(
        "Within the last 4 hours",
        "4-12 hours ago",
        "More than 12 hours ago",
        "Not today"
    )
    var selectedSmokingOption by remember { mutableStateOf<String?>(null) }
    var drugsConsumed by remember { mutableStateOf(false) }
    var showAdvice by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        Text(
            text = "WARNING: This tool is designed to encourage safe choices and provide information. It is NOT a legal or medical assessment of your ability to drive. Always prioritize safety.",
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        // --- Drinks Question ---
        Text(
            text = "How many alcoholic drinks have you consumed tonight?",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        OutlinedTextField(
            value = drinksConsumed,
            onValueChange = { newValue ->
                drinksConsumed = newValue.filter { it.isDigit() }
            },
            label = { Text("Number of drinks") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        // --- Smoking Question ---
        Text(
            text = "When was the last time you smoked anything (e.g., cannabis, vape)?",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        Column {
            smokingOptions.forEach { option ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clickable { selectedSmokingOption = option },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = (selectedSmokingOption == option),
                        onClick = { selectedSmokingOption = option }
                    )
                    Text(
                        text = option,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // --- Drugs Question ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Have you consumed any recreational drugs today?",
                style = MaterialTheme.typography.titleMedium
            )
            Switch(
                checked = drugsConsumed,
                onCheckedChange = { drugsConsumed = it }
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = { showAdvice = true },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Check My Ride Safety")
        }

        if (showAdvice) {
            Spacer(modifier = Modifier.height(24.dp))
            val drinks = drinksConsumed.toIntOrNull() ?: 0
            val hasSmoked = selectedSmokingOption == smokingOptions[0] || selectedSmokingOption == smokingOptions[1]
            AdviceSection(
                drinks = drinks,
                hasSmoked = hasSmoked,
                hasUsedDrugs = drugsConsumed
            )
        }
    }
}

@Composable
fun AdviceSection(drinks: Int, hasSmoked: Boolean, hasUsedDrugs: Boolean) {
    val hasConsumed = drinks > 0 || hasSmoked || hasUsedDrugs
    val context = LocalContext.current // Get the current context

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.Start
    ) {
        if (hasConsumed) {
            val drinkText = when {
                drinks >= 5 -> "You have consumed a high amount of alcohol. Driving is extremely dangerous and illegal. Your safety and the safety of others are at risk."
                drinks in 2..4 -> "Driving is not a safe option. Please do not get behind the wheel."
                drinks == 1 -> "Even one drink can impair your judgment and reaction time. The safest choice is always to not drive."
                else -> ""
            }
            val substanceText = if (hasSmoked || hasUsedDrugs) "Additionally, other substances can severely impair your ability to drive safely." else ""

            Text(
                text = "$drinkText $substanceText".trim(),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(bottom = 16.dp)
            )
        } else {
            Text(
                text = "Thank you for being responsible. Even if you feel fine, it's always good to plan for safe transportation.",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(bottom = 16.dp)
            )
        }

        Text(
            text = "Comprehensive Safe Driving Alternatives:",
            style = MaterialTheme.typography.titleSmall,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        Text(
            text = "• Ask the establishment: Many bars and restaurants partner with taxi services or offer discounted rides.",
            modifier = Modifier.padding(bottom = 4.dp)
        )
        Text(
            text = "• Use a ride-sharing app: Open Uber or Lyft on your phone to quickly get a ride.",
            modifier = Modifier.padding(bottom = 4.dp)
        )
        Text(
            text = "• Call a trusted friend or family member: Reach out to someone you trust for a ride.",
            modifier = Modifier.padding(bottom = 4.dp)
        )
        Text(
            text = "• Public Transportation: Check for local bus or train schedules if available.",
            modifier = Modifier.padding(bottom = 4.dp)
        )
        Text(
            text = "• Stay put: If possible, consider staying where you are until you are completely sober.",
            modifier = Modifier.padding(bottom = 16.dp) // Increased padding
        )
                    Text(
                        text = "• Need help? For support with drinking, you can search for your local Alcoholics Anonymous (AA) chapter or call the A.A. General Service Office at (212) 870-3400 for information.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary, // Set text color to primary theme color
                        modifier = Modifier
                            .padding(bottom = 4.dp)
                            .clickable {
                                val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:2128703400"))
                                context.startActivity(intent)
                            }
                    )    }
}

@Preview(showBackground = true)
@Composable
fun SafeRideCheckAppPreview() {
    ShouldIDriveTheme {
        SafeRideCheckApp()
    }
}