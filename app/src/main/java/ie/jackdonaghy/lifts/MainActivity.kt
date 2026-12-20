package ie.jackdonaghy.lifts

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.math.BigDecimal
import java.math.RoundingMode

private val forest = Color(0xFF164A3A)
private val paper = Color(0xFFF4F6F1)
private val ink = Color(0xFF172E26)
private val colors = lightColorScheme(
    primary = forest, onPrimary = Color.White, primaryContainer = Color(0xFFD8EBD9),
    onPrimaryContainer = ink, background = paper, onBackground = ink,
    surface = Color.White, onSurface = ink, surfaceVariant = Color(0xFFE7ECE5),
    onSurfaceVariant = Color(0xFF4F6259), outline = Color(0xFF829387)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { MaterialTheme(colorScheme = colors) { LiftsScreen() } }
    }
}

private fun money(cents: Long) = "€" + BigDecimal.valueOf(cents, 2).toPlainString()
private fun quantity(n: BigDecimal) = n.setScale(2, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString()
private fun decimal(s: String) = s.trim().replace(',', '.').toBigDecimalOrNull()
private fun TripCost.shareDescription(): String =
    if (higherShares == 0) money(baseShareCents) + " each"
    else "${higherShares} × ${money(baseShareCents + 1)} and ${payers - higherShares} × ${money(baseShareCents)}"

@Composable
private fun LiftsScreen() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("lift_settings", Context.MODE_PRIVATE) }
    var distance by rememberSaveable { mutableStateOf("") }
    var roundTrip by rememberSaveable { mutableStateOf(false) }
    var economy by rememberSaveable { mutableStateOf(prefs.getString("economy", "6.5") ?: "6.5") }
    var price by rememberSaveable { mutableStateOf(prefs.getString("price", "1.75") ?: "1.75") }
    var extras by rememberSaveable { mutableStateOf("") }
    var passengers by rememberSaveable { mutableIntStateOf(1) }
    var includeDriver by rememberSaveable { mutableStateOf(true) }
    var showExtras by rememberSaveable { mutableStateOf(false) }
    val result = runCatching {
        TripCalculator.calculate(decimal(distance) ?: error("Distance"), roundTrip,
            decimal(economy) ?: error("Economy"), decimal(price) ?: error("Price"),
            if (extras.isBlank()) BigDecimal.ZERO else decimal(extras) ?: error("Extras"),
            passengers, includeDriver)
    }.getOrNull()
    val errorMessage = when {
        passengers == 0 && !includeDriver -> "Add a passenger or include the driver."
        distance.isBlank() -> "Enter a journey distance to calculate."
        result == null -> "Check the distance, fuel settings and extra costs."
        else -> null
    }
    LaunchedEffect(economy, price) {
        prefs.edit().apply {
            decimal(economy)?.takeIf { it > BigDecimal.ZERO && it <= BigDecimal("100") }?.let { putString("economy", economy) }
            decimal(price)?.takeIf { it > BigDecimal.ZERO && it <= BigDecimal("100") }?.let { putString("price", price) }
        }.apply()
    }
    Scaffold(containerColor = paper) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).imePadding()
                .verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Lifts", fontSize = 34.sp, fontWeight = FontWeight.Bold, color = forest)
                TextButton(onClick = { distance = ""; roundTrip = false; extras = ""; passengers = 1; includeDriver = true; showExtras = false }) { Text("New trip") }
            }
            Surface(color = forest, shape = MaterialTheme.shapes.extraLarge, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Estimated cost per person", color = Color(0xFFD8EBD9), style = MaterialTheme.typography.labelLarge)
                    Text(result?.let {
                        if (it.higherShares == 0) money(it.baseShareCents)
                        else money(it.baseShareCents) + "–" + money(it.baseShareCents + 1)
                    } ?: "—", color = Color.White, fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.displaySmall)
                    if (result != null) {
                        Text(result.shareDescription(), color = Color(0xFFD8EBD9))
                        HorizontalDivider(color = Color(0xFF497564), modifier = Modifier.padding(vertical = 5.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column { Text("Total journey", color = Color(0xFFD8EBD9)); Text(money(result.totalCents), color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 22.sp) }
                            Column(horizontalAlignment = Alignment.End) { Text("Paying", color = Color(0xFFD8EBD9)); Text("${result.payers} people", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 22.sp) }
                        }
                    } else Text(errorMessage.orEmpty(), color = Color(0xFFD8EBD9))
                }
            }
            Section("Journey") {
                NumberField("One-way distance", distance, { distance = it }, "km", "80")
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    FilterChip(selected = !roundTrip, onClick = { roundTrip = false }, label = { Text("One way") }, modifier = Modifier.weight(1f))
                    FilterChip(selected = roundTrip, onClick = { roundTrip = true }, label = { Text("Return trip") }, modifier = Modifier.weight(1f))
                }
                if (roundTrip && decimal(distance) != null) Text("Total distance: ${quantity(decimal(distance)!! * BigDecimal("2"))} km", style = MaterialTheme.typography.bodySmall)
            }
            Section("People") {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Passengers", fontWeight = FontWeight.SemiBold)
                        Text("Not including the driver", style = MaterialTheme.typography.bodySmall)
                    }
                    OutlinedButton(onClick = { passengers-- }, enabled = passengers > 0, contentPadding = PaddingValues(0.dp), modifier = Modifier.size(48.dp)) { Text("−", fontSize = 24.sp) }
                    Text(passengers.toString(), modifier = Modifier.padding(horizontal = 16.dp), fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
                    OutlinedButton(onClick = { passengers++ }, enabled = passengers < 99, contentPadding = PaddingValues(0.dp), modifier = Modifier.size(48.dp)) { Text("+", fontSize = 24.sp) }
                }
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Driver pays a share", fontWeight = FontWeight.SemiBold)
                        Text(if (includeDriver) "Split between everyone" else "Passengers cover the full cost", style = MaterialTheme.typography.bodySmall)
                    }
                    Switch(checked = includeDriver, onCheckedChange = { includeDriver = it })
                }
            }
            Section("Vehicle & costs") {
                NumberField("Fuel economy", economy, { economy = it }, "L/100 km", "6.5")
                NumberField("Fuel price", price, { price = it }, "€/L", "1.75")
                Text("Your fuel settings are remembered. Replace the example values with your own.", style = MaterialTheme.typography.bodySmall)
                TextButton(onClick = { showExtras = !showExtras }) { Text(if (showExtras) "Hide extra costs" else if (extras.isNotBlank()) "Edit extra costs" else "+ Add tolls or parking") }
                if (showExtras) NumberField("Extra costs (entire trip)", extras, { extras = it }, "€", "0.00")
                if (result != null) {
                    HorizontalDivider()
                    Breakdown("Fuel used", "${quantity(result.litres)} L")
                    Breakdown("Fuel cost", money(result.fuelCents))
                    Breakdown("Extra costs", money(result.extrasCents))
                }
            }
            Button(enabled = result != null, onClick = {
                result?.let {
                    val message = "Lift costs\n${quantity(it.distanceKm)} km · ${it.payers} paying\nFuel: ${money(it.fuelCents)}\nExtras: ${money(it.extrasCents)}\nTotal: ${money(it.totalCents)}\nSplit: ${it.shareDescription()}"
                    context.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply { type = "text/plain"; putExtra(Intent.EXTRA_TEXT, message) }, "Share lift costs"))
                }
            }, modifier = Modifier.fillMaxWidth().height(54.dp)) { Text("Share cost breakdown", fontWeight = FontWeight.SemiBold) }
            Text("Fuel and entered extras only. This is an estimate, not the full cost of owning a car.", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(bottom = 16.dp))
        }
    }
}

@Composable
private fun Section(title: String, content: @Composable ColumnScope.() -> Unit) {
    Surface(color = Color.White, shape = MaterialTheme.shapes.large, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = forest)
            content()
        }
    }
}

@Composable
private fun NumberField(label: String, value: String, onChange: (String) -> Unit, unit: String, hint: String) {
    OutlinedTextField(value = value, onValueChange = { input ->
        if (input.length <= 12 && input.matches(Regex("[0-9]*[.,]?[0-9]*"))) onChange(input)
    }, label = { Text(label) }, placeholder = { Text(hint) }, suffix = { Text(unit) },
        singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())
}

@Composable
private fun Breakdown(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, fontWeight = FontWeight.Medium)
    }
}
