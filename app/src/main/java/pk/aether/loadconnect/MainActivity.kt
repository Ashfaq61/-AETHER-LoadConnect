package pk.aether.loadconnect

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import java.text.NumberFormat
import java.util.Locale

private enum class AppTab(val label: String) { BOOK("Book"), EMPTY("Empty"), OWNER("My vehicle") }
private data class VehicleType(val name: String, val detail: String)
private val vehicleTypes = listOf(
    VehicleType("Suzuki Loader", "Small local loads"), VehicleType("Shahzore", "Light commercial"),
    VehicleType("Mazda", "Medium cargo"), VehicleType("Heavy Truck", "Large cargo"),
    VehicleType("Dumper", "Construction material"), VehicleType("Trailer", "Heavy / long cargo"),
    VehicleType("JCB / Backhoe", "Construction machinery"), VehicleType("Excavator", "Earthmoving"),
    VehicleType("Crane", "Lifting equipment")
)
private data class EmptyTrip(val from: String, val to: String, val vehicle: String, val capacity: Int, val rate: Int)
private val Ink = Color(0xFF10243A)
private val Green = Color(0xFF16A477)
private val Canvas = Color(0xFFF4F7F8)
private val Muted = Color(0xFF718096)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { LoadConnectApp() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LoadConnectApp() {
    var selected by remember { mutableStateOf(AppTab.BOOK) }
    val colors = lightColorScheme(primary = Ink, onPrimary = Color.White, secondary = Green,
        onSecondary = Color.White, background = Canvas, surface = Color.White, onSurface = Ink,
        surfaceVariant = Color(0xFFEAF0F2))
    MaterialTheme(colorScheme = colors) {
        Scaffold(containerColor = Canvas,
            topBar = {
                CenterAlignedTopAppBar(title = {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                        Surface(color = Green, shape = RoundedCornerShape(11.dp)) {
                            Icon(Icons.Default.LocalShipping, null, tint = Color.White, modifier = Modifier.padding(7.dp))
                        }
                        Column {
                            Text("LoadConnect", fontWeight = FontWeight.ExtraBold, color = Ink)
                            Text("AETHER  •  PUNJAB", style = MaterialTheme.typography.labelSmall, color = Muted)
                        }
                    }
                }, colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Canvas))
            },
            bottomBar = {
                NavigationBar(containerColor = Color.White) {
                    AppTab.entries.forEach { tab ->
                        val icon = when (tab) {
                            AppTab.BOOK -> Icons.Default.Home
                            AppTab.EMPTY -> Icons.Default.Search
                            AppTab.OWNER -> Icons.Default.Person
                        }
                        NavigationBarItem(selected == tab, { selected = tab },
                            icon = { Icon(icon, contentDescription = tab.label) },
                            label = { Text(tab.label) },
                            colors = NavigationBarItemDefaults.colors(selectedIconColor = Green,
                                indicatorColor = Color(0xFFE5F5EF), selectedTextColor = Ink))
                    }
                }
            }
        ) { padding ->
            when (selected) {
                AppTab.BOOK -> BookingScreen(Modifier.padding(padding))
                AppTab.EMPTY -> EmptyVehiclesScreen(Modifier.padding(padding))
                AppTab.OWNER -> OwnerScreen(Modifier.padding(padding))
            }
        }
    }
}

@Composable
private fun SectionHeading(title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold, color = Ink)
        Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = Muted)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BookingScreen(modifier: Modifier = Modifier) {
    var pickup by remember { mutableStateOf("") }
    var destination by remember { mutableStateOf("") }
    var vehicle by remember { mutableStateOf(vehicleTypes.first().name) }
    var weight by remember { mutableStateOf("1") }
    var distance by remember { mutableStateOf("50") }
    var rate by remember { mutableStateOf("100") }
    var quote by remember { mutableStateOf<Int?>(null) }
    var expanded by remember { mutableStateOf(false) }

    LazyColumn(modifier.fillMaxSize(), contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(15.dp)) {
        item {
            Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
                .background(Brush.linearGradient(listOf(Ink, Color(0xFF1D5260)))).padding(20.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("MOVE LOADS.\nMOVE FORWARD.", style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Black, color = Color.White)
                    Text("Reliable transport across Punjab starts here.", color = Color(0xFFD5E7E8))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CheckCircle, null, tint = Color(0xFF7CE0B5), modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Driver / operator included", color = Color.White, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
        item { SectionHeading("Book a vehicle", "Tell us what you need to move.") }
        item {
            Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(pickup, { pickup = it; quote = null }, modifier = Modifier.fillMaxWidth(),
                        label = { Text("Pickup city / area") }, leadingIcon = { Icon(Icons.Default.LocationOn, null) },
                        singleLine = true, shape = RoundedCornerShape(14.dp))
                    OutlinedTextField(destination, { destination = it; quote = null }, modifier = Modifier.fillMaxWidth(),
                        label = { Text("Destination city / area") }, leadingIcon = { Icon(Icons.Default.ArrowForward, null) },
                        singleLine = true, shape = RoundedCornerShape(14.dp))
                    ExposedDropdownMenuBox(expanded, { expanded = !expanded }) {
                        OutlinedTextField(vehicle, {}, readOnly = true, modifier = Modifier.menuAnchor().fillMaxWidth(),
                            label = { Text("Vehicle / machinery") }, leadingIcon = { Icon(Icons.Default.LocalShipping, null) },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) }, shape = RoundedCornerShape(14.dp))
                        ExposedDropdownMenu(expanded, { expanded = false }) {
                            vehicleTypes.forEach { type ->
                                DropdownMenuItem(text = { Column {
                                    Text(type.name, fontWeight = FontWeight.SemiBold)
                                    Text(type.detail, style = MaterialTheme.typography.labelSmall, color = Muted)
                                } }, onClick = { vehicle = type.name; expanded = false })
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(weight, { weight = it.filter { c -> c.isDigit() || c == '.' }; quote = null },
                            modifier = Modifier.weight(1f), label = { Text("Weight (tons)") },
                            leadingIcon = { Icon(Icons.Default.Scale, null) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true, shape = RoundedCornerShape(14.dp))
                        OutlinedTextField(distance, { distance = it.filter(Char::isDigit); quote = null },
                            modifier = Modifier.weight(1f), label = { Text("Distance (km)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true, shape = RoundedCornerShape(14.dp))
                    }
                    OutlinedTextField(rate, { rate = it.filter(Char::isDigit); quote = null },
                        modifier = Modifier.fillMaxWidth(), label = { Text("Example owner rate (PKR / km)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true, shape = RoundedCornerShape(14.dp))
                    Button(onClick = {
                        val km = distance.toIntOrNull() ?: 0
                        val perKm = rate.toIntOrNull() ?: 0
                        quote = if (pickup.isNotBlank() && destination.isNotBlank() && km > 0 &&
                            perKm > 0 && (weight.toDoubleOrNull() ?: 0.0) > 0) km * perKm else null
                    }, modifier = Modifier.fillMaxWidth().height(54.dp), shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Green)) {
                        Icon(Icons.Default.Search, null); Spacer(Modifier.width(8.dp))
                        Text("Find vehicles & estimate fare", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        quote?.let { amount ->
            item {
                Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFE5F5EF)), shape = RoundedCornerShape(20.dp)) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Indicative fare", color = Green, fontWeight = FontWeight.Bold)
                        Text("PKR " + NumberFormat.getNumberInstance(Locale.US).format(amount),
                            style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold, color = Ink)
                        Text("Demo estimate only. Owner must confirm final rate, capacity and availability.",
                            color = Muted, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.CheckCircle, null, tint = Green)
                Spacer(Modifier.width(8.dp))
                Text("Every booking includes a driver / operator.", style = MaterialTheme.typography.bodySmall, color = Muted)
            }
        }
    }
}

@Composable
private fun EmptyVehiclesScreen(modifier: Modifier = Modifier) {
    val demos = listOf(EmptyTrip("Lahore", "Sargodha", "Mazda", 5, 9000),
        EmptyTrip("Faisalabad", "Lahore", "Shahzore", 3, 6500))
    var route by remember { mutableStateOf("") }
    LazyColumn(modifier.fillMaxSize(), contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { SectionHeading("Empty return trips", "Book a vehicle already returning on your route.") }
        item {
            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(route, { route = it }, modifier = Modifier.fillMaxWidth(),
                        label = { Text("Search city or route") }, leadingIcon = { Icon(Icons.Default.Search, null) },
                        singleLine = true, shape = RoundedCornerShape(14.dp))
                    Text("Date, vehicle type and capacity filters will use live listings after backend setup.",
                        color = Muted, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        item { Text("Sample listings", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Ink) }
        items(demos.filter { route.isBlank() || it.from.contains(route, true) || it.to.contains(route, true) }) { trip ->
            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(color = Color(0xFFE5F5EF), shape = RoundedCornerShape(10.dp)) {
                            Icon(Icons.Default.LocalShipping, null, tint = Green, modifier = Modifier.padding(9.dp))
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(trip.from + "  →  " + trip.to, style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold, color = Ink)
                            Text("Returning empty • Demo listing", style = MaterialTheme.typography.labelSmall, color = Muted)
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AssistChip(onClick = {}, label = { Text(trip.vehicle) }, leadingIcon = { Icon(Icons.Default.DirectionsCar, null) })
                        AssistChip(onClick = {}, label = { Text(trip.capacity.toString() + " ton capacity") },
                            leadingIcon = { Icon(Icons.Default.Scale, null) })
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Example rate", style = MaterialTheme.typography.labelSmall, color = Muted)
                            Text("PKR " + NumberFormat.getNumberInstance(Locale.US).format(trip.rate),
                                fontWeight = FontWeight.ExtraBold, color = Green, style = MaterialTheme.typography.titleLarge)
                        }
                        Text("Contact unavailable in demo", style = MaterialTheme.typography.labelSmall, color = Muted)
                    }
                }
            }
        }
        item { Text("Live driver listings, consent-based phone visibility and automatic expiry need backend integration.",
            color = Muted, style = MaterialTheme.typography.bodySmall) }
    }
}

@Composable
private fun OwnerScreen(modifier: Modifier = Modifier) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("+92") }
    var vehicle by remember { mutableStateOf("") }
    var capacity by remember { mutableStateOf("") }
    var rate by remember { mutableStateOf("") }
    LazyColumn(modifier.fillMaxSize(), contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { SectionHeading("Drive with LoadConnect", "List your vehicle and receive load enquiries.") }
        item {
            Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(name, { name = it }, modifier = Modifier.fillMaxWidth(),
                        label = { Text("Owner / driver name") }, singleLine = true, shape = RoundedCornerShape(14.dp))
                    OutlinedTextField(phone, { phone = it }, modifier = Modifier.fillMaxWidth(),
                        label = { Text("Pakistan mobile number") }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), shape = RoundedCornerShape(14.dp))
                    OutlinedTextField(vehicle, { vehicle = it }, modifier = Modifier.fillMaxWidth(),
                        label = { Text("Vehicle / machinery type") }, singleLine = true, shape = RoundedCornerShape(14.dp))
                    OutlinedTextField(capacity, { capacity = it.filter { c -> c.isDigit() || c == '.' } },
                        modifier = Modifier.fillMaxWidth(), label = { Text("Maximum capacity (tons)") },
                        singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), shape = RoundedCornerShape(14.dp))
                    OutlinedTextField(rate, { rate = it.filter(Char::isDigit) }, modifier = Modifier.fillMaxWidth(),
                        label = { Text("Your rate (PKR)") }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), shape = RoundedCornerShape(14.dp))
                    Button(onClick = {}, enabled = false, modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(15.dp)) {
                        Icon(Icons.Default.Add, null); Spacer(Modifier.width(8.dp)); Text("Submit for verification")
                    }
                }
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFEAF0F2)), shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Documents needed", fontWeight = FontWeight.Bold, color = Ink)
                    Text("• Vehicle registration and clear photos\n• Verified load capacity evidence\n• Driver / operator licence",
                        color = Muted, style = MaterialTheme.typography.bodySmall)
                    Text("Listings go live only after admin approval. Registration is a preview until secure backend setup.",
                        color = Muted, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}
