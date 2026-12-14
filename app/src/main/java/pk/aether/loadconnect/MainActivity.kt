package pk.aether.loadconnect

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.text.NumberFormat
import java.util.Locale

private enum class Tab(val label: String) { BOOK("Book Vehicle"), EMPTY("Empty Vehicles"), OWNER("Owner / Driver") }
private data class VehicleType(val name: String, val note: String)
private val vehicleTypes = listOf(
    VehicleType("Suzuki Loader", "Small local loads"), VehicleType("Shahzore", "Light commercial"),
    VehicleType("Mazda", "Medium cargo"), VehicleType("Heavy Truck", "Large cargo"),
    VehicleType("Dumper", "Construction material"), VehicleType("Trailer", "Heavy / long cargo"),
    VehicleType("JCB / Backhoe", "Construction machinery"), VehicleType("Excavator", "Earthmoving"),
    VehicleType("Crane", "Lifting equipment")
)
private data class EmptyTrip(val from: String, val to: String, val vehicle: String, val capacity: Int, val sampleRate: Int)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { LoadConnectApp() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LoadConnectApp() {
    var selected by remember { mutableStateOf(Tab.BOOK) }
    MaterialTheme {
        Scaffold(topBar = { TopAppBar(title = { Column {
            Text("AETHER LoadConnect")
            Text("Punjab • Pakistan", style = MaterialTheme.typography.labelSmall)
        } }) }, bottomBar = {
            NavigationBar { Tab.entries.forEach { tab ->
                NavigationBarItem(selected == tab, { selected = tab }, icon = {}, label = { Text(tab.label) })
            } }
        }) { padding ->
            when (selected) {
                Tab.BOOK -> BookingScreen(Modifier.padding(padding))
                Tab.EMPTY -> EmptyVehiclesScreen(Modifier.padding(padding))
                Tab.OWNER -> OwnerScreen(Modifier.padding(padding))
            }
        }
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
    LazyColumn(modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text("Book a vehicle", style = MaterialTheme.typography.headlineSmall) }
        item { OutlinedTextField(pickup, { pickup = it }, label = { Text("Pickup city / area") }, modifier = Modifier.fillMaxWidth()) }
        item { OutlinedTextField(destination, { destination = it }, label = { Text("Destination city / area") }, modifier = Modifier.fillMaxWidth()) }
        item { OutlinedTextField(weight, { weight = it.filter(Char::isDigit) }, label = { Text("Cargo weight (tons)") }, modifier = Modifier.fillMaxWidth()) }
        item {
            var expanded by remember { mutableStateOf(false) }
            ExposedDropdownMenuBox(expanded, { expanded = !expanded }) {
                OutlinedTextField(vehicle, {}, readOnly = true, label = { Text("Vehicle / machinery") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                    modifier = Modifier.menuAnchor().fillMaxWidth())
                ExposedDropdownMenu(expanded, { expanded = false }) {
                    vehicleTypes.forEach { type -> DropdownMenuItem(text = { Text(type.name) }, onClick = { vehicle = type.name; expanded = false }) }
                }
            }
        }
        item { OutlinedTextField(distance, { distance = it.filter(Char::isDigit) }, label = { Text("Estimated distance (km)") }, modifier = Modifier.fillMaxWidth()) }
        item { OutlinedTextField(rate, { rate = it.filter(Char::isDigit) }, label = { Text("Illustrative owner rate (PKR/km)") }, modifier = Modifier.fillMaxWidth()) }
        item { Button(onClick = {
            val km = distance.toIntOrNull() ?: 0
            val perKm = rate.toIntOrNull() ?: 0
            quote = if (pickup.isNotBlank() && destination.isNotBlank() && km > 0 && perKm > 0) km * perKm else null
        }, modifier = Modifier.fillMaxWidth()) { Text("Calculate indicative fare") } }
        quote?.let { amount -> item {
            Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(16.dp)) {
                Text("Indicative fare", style = MaterialTheme.typography.titleMedium)
                Text("PKR ${NumberFormat.getNumberInstance(Locale.US).format(amount)}", style = MaterialTheme.typography.headlineSmall)
                Text("Owner must confirm final price and availability.")
            } }
        } }
        item { Text("A driver/operator is mandatory for every booking.") }
        item { Text("Over-capacity bookings will be blocked after vehicle capacity verification is implemented.", style = MaterialTheme.typography.bodySmall) }
    }
}

@Composable
private fun EmptyVehiclesScreen(modifier: Modifier = Modifier) {
    val demos = listOf(
        EmptyTrip("Lahore", "Sargodha", "Mazda", 5, 9000),
        EmptyTrip("Faisalabad", "Lahore", "Shahzore", 3, 6500)
    )
    LazyColumn(modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text("Empty Vehicles", style = MaterialTheme.typography.headlineSmall) }
        item { Text("Find vehicles returning empty after delivering a load.") }
        item { Text("Search filters planned: route • date • vehicle type • required capacity") }
        items(demos) { trip -> Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("${trip.from} → ${trip.to}", style = MaterialTheme.typography.titleMedium)
                Text("${trip.vehicle} • ${trip.capacity} ton declared capacity")
                Text("DEMO RATE ONLY: PKR ${trip.sampleRate}")
                Text("No live driver/contact information is connected.")
            }
        } }
    }
}

@Composable
private fun OwnerScreen(modifier: Modifier = Modifier) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("+92") }
    var vehicle by remember { mutableStateOf("") }
    var capacity by remember { mutableStateOf("") }
    var rate by remember { mutableStateOf("") }
    LazyColumn(modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text("Owner / Driver registration", style = MaterialTheme.typography.headlineSmall) }
        item { OutlinedTextField(name, { name = it }, label = { Text("Owner name") }, modifier = Modifier.fillMaxWidth()) }
        item { OutlinedTextField(phone, { phone = it }, label = { Text("Pakistan mobile number") }, modifier = Modifier.fillMaxWidth()) }
        item { OutlinedTextField(vehicle, { vehicle = it }, label = { Text("Vehicle / machinery type") }, modifier = Modifier.fillMaxWidth()) }
        item { OutlinedTextField(capacity, { capacity = it }, label = { Text("Verified maximum capacity (tons)") }, modifier = Modifier.fillMaxWidth()) }
        item { OutlinedTextField(rate, { rate = it }, label = { Text("Owner-set rate (PKR)") }, modifier = Modifier.fillMaxWidth()) }
        item { Button(onClick = {}, enabled = false, modifier = Modifier.fillMaxWidth()) { Text("Submit for approval — backend needed") } }
        item { Text("Activation documents: vehicle registration, photos, capacity evidence and driver/operator licence.", style = MaterialTheme.typography.bodySmall) }
    }
}
