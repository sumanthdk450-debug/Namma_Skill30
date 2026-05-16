package com.namma.skill

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Badge
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import coil.compose.AsyncImage
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.MapView
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.android.gms.maps.model.MarkerOptions
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { NammaSkillAppUi() }
    }
}

private val Primary = Color(0xFF1976D2)
private val Secondary = Color(0xFFFF9800)
private val Success = Color(0xFF2E7D32)
private val Surface = Color(0xFFFAFAFA)

@Composable
fun NammaSkillAppUi(vm: AppViewModel = hiltViewModel()) {
    val nav = rememberNavController()
    val language by vm.language.collectAsStateWithLifecycle()
    val startupRoute by vm.startupRoute.collectAsStateWithLifecycle()
    LaunchedEffect(startupRoute) {
        startupRoute?.let { route ->
            nav.navigate(route) {
                popUpTo("splash") { inclusive = true }
                launchSingleTop = true
            }
        }
    }
    MaterialTheme(
        colorScheme = androidx.compose.material3.lightColorScheme(
            primary = Primary,
            secondary = Secondary,
            background = Surface,
            surface = Color.White,
            tertiary = Success
        )
    ) {
        NavHost(navController = nav, startDestination = "splash") {
            composable("splash") { SplashScreen(language) }
            composable("onboarding") { OnboardingScreen(language) { vm.setOnboardingSeen(); nav.navigate("profileSetup") { popUpTo("onboarding") { inclusive = true } } } }
            composable("profileSetup") { ProfileSetupScreen(nav, vm, true) }
            composable("home") { MainScaffold(nav, vm, "home", language) { padding -> HomeScreen(nav, vm, language, padding) } }
            composable("explore") { MainScaffold(nav, vm, "explore", language) { padding -> ExploreScreen(nav, vm, language, padding) } }
            composable("map") { MainScaffold(nav, vm, "map", language) { padding -> MapScreen(nav, vm, language, padding) } }
            composable("applications") { MainScaffold(nav, vm, "applications", language) { padding -> ApplicationsScreen(nav, vm, language, padding) } }
            composable("profile") { MainScaffold(nav, vm, "profile", language) { padding -> ProfileScreen(nav, vm, language, padding) } }
            composable("course/{courseId}") { CourseDetailScreen(nav, vm, language) }
            composable("center/{centerId}") { backStack ->
                val id = backStack.arguments?.getString("centerId")?.toLongOrNull() ?: 0
                CenterDetailScreen(nav, vm, id, language)
            }
            composable("apply/{courseId}") { backStack ->
                val id = backStack.arguments?.getString("courseId")?.toLongOrNull() ?: 0
                ApplyScreen(nav, vm, id, language)
            }
            composable("application/{appId}") { backStack ->
                val id = backStack.arguments?.getString("appId")?.toLongOrNull() ?: 0
                ApplicationDetailScreen(nav, vm, id, language)
            }
            composable("favorites") { FavoriteTradesScreen(nav, vm, language) }
            composable("stories") { SuccessStoriesScreen(nav, vm, language) }
            composable("story/{storyId}") { backStack ->
                SuccessStoryDetailScreen(nav, vm, backStack.arguments?.getString("storyId")?.toLongOrNull() ?: 0, language)
            }
            composable("settings") { SettingsScreen(nav, vm, language) }
            composable("editProfile") { ProfileSetupScreen(nav, vm, false) }
        }
    }
}

fun tr(lang: String, en: String, kn: String): String = if (lang == "kn") kn else en
fun date(ms: Long): String = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(ms))

@Composable
fun SplashScreen(lang: String) {
    LaunchedEffect(Unit) { delay(1200) }
    Box(
        Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Primary, Color(0xFF0D47A1)))),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Default.School, null, tint = Color.White, modifier = Modifier.size(88.dp))
            Text("Namma-Skill", color = Color.White, fontSize = 34.sp, fontWeight = FontWeight.Bold)
            Text(tr(lang, "Your Bridge to Skilled Employment", "ಕೌಶಲ್ಯ ಉದ್ಯೋಗಕ್ಕೆ ನಿಮ್ಮ ಸೇತುವೆ"), color = Color.White.copy(.9f))
            Spacer(Modifier.height(80.dp))
            Text("Version 1.0.0", color = Color.White.copy(.75f), fontSize = 12.sp)
        }
    }
}

@Composable
fun OnboardingScreen(lang: String, onDone: () -> Unit) {
    var page by remember { mutableIntStateOf(0) }
    val slides = listOf(
        Triple("Discover Training Opportunities", "Find vocational courses in your district with job guarantees", Icons.Default.School),
        Triple("Locate Nearest Centers", "Find government skill centers near you on the map", Icons.Default.Map),
        Triple("Apply with One Click", "Send your profile directly to centers and start your journey", Icons.Default.Send)
    )
    Column(Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) { TextButton(onClick = onDone) { Text(tr(lang, "Skip", "ಬಿಟ್ಟುಬಿಡಿ")) } }
        Spacer(Modifier.height(56.dp))
        Icon(slides[page].third, null, tint = Primary, modifier = Modifier.size(140.dp))
        Spacer(Modifier.height(32.dp))
        Text(slides[page].first, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Text(slides[page].second, Modifier.padding(top = 12.dp), color = Color.Gray, fontSize = 16.sp)
        Spacer(Modifier.weight(1f))
        Row { repeat(3) { Box(Modifier.padding(4.dp).size(if (it == page) 18.dp else 8.dp, 8.dp).clip(RoundedCornerShape(8.dp)).background(if (it == page) Primary else Color.LightGray)) } }
        Button(onClick = { if (page == 2) onDone() else page++ }, Modifier.fillMaxWidth().padding(top = 24.dp)) {
            Text(if (page == 2) tr(lang, "Get Started", "ಪ್ರಾರಂಭಿಸಿ") else tr(lang, "Next", "ಮುಂದೆ"))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScaffold(nav: NavHostController, vm: AppViewModel, selected: String, lang: String, content: @Composable (PaddingValues) -> Unit) {
    var showFilter by remember { mutableStateOf(false) }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Namma-Skill") },
                actions = {
                    IconButton(onClick = vm::toggleLanguage) { Icon(Icons.Default.Language, tr(lang, "Switch language", "ಭಾಷೆ ಬದಲಿಸಿ")) }
                    IconButton(onClick = { showFilter = true }) { Icon(Icons.Default.FilterList, null) }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                listOf(
                    Triple("home", tr(lang, "Home", "ಮುಖಪುಟ"), Icons.Default.Home),
                    Triple("explore", tr(lang, "Explore", "ಹುಡುಕಿ"), Icons.Default.Explore),
                    Triple("map", tr(lang, "Map", "ನಕ್ಷೆ"), Icons.Default.Map),
                    Triple("applications", tr(lang, "Apps", "ಅರ್ಜಿಗಳು"), Icons.Default.Work),
                    Triple("profile", tr(lang, "Profile", "ಪ್ರೊಫೈಲ್"), Icons.Default.Person)
                ).forEach { item ->
                    NavigationBarItem(
                        selected = selected == item.first,
                        onClick = { if (selected != item.first) nav.navigate(item.first) { launchSingleTop = true } },
                        icon = { Icon(item.third, null) },
                        label = { Text(item.second) }
                    )
                }
            }
        },
        content = { padding -> content(padding) }
    )
    if (showFilter) CourseFilterDialog(vm, lang) { showFilter = false }
}

@Composable
fun CourseFilterDialog(vm: AppViewModel, lang: String, onDismiss: () -> Unit) {
    val current by vm.filter.collectAsState()
    var selectedTrades by remember { mutableStateOf(current.tradeCategories.toSet()) }
    var duration by remember { mutableStateOf(current.durationType) }
    var jobOnly by remember { mutableStateOf(current.jobGuaranteeOnly) }
    var seatsOnly by remember { mutableStateOf(current.availableSeatsOnly) }
    var distance by remember { mutableFloatStateOf(current.maxDistance.toFloat()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tr(lang, "Filter Courses", "ಕೋರ್ಸ್ ಫಿಲ್ಟರ್")) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(tr(lang, "Trade Category", "ವೃತ್ತಿ ವರ್ಗ"), fontWeight = FontWeight.Bold)
                Trades.take(7).forEach { trade ->
                    Row(Modifier.fillMaxWidth().clickable { selectedTrades = if (trade in selectedTrades) selectedTrades - trade else selectedTrades + trade }.padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(trade in selectedTrades, { checked -> selectedTrades = if (checked) selectedTrades + trade else selectedTrades - trade })
                        Text(trade)
                    }
                }
                Text(tr(lang, "Duration", "ಅವಧಿ"), fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) { listOf("All", "Short-term", "Long-term").forEach { FilterChip(duration == it, { duration = it }, label = { Text(it) }) } }
                Row(verticalAlignment = Alignment.CenterVertically) { Text(tr(lang, "Job Guarantee Only", "ಉದ್ಯೋಗ ಭರವಸೆ ಮಾತ್ರ"), Modifier.weight(1f)); Switch(jobOnly, { jobOnly = it }) }
                Row(verticalAlignment = Alignment.CenterVertically) { Text(tr(lang, "Only with available seats", "ಲಭ್ಯ ಸೀಟು ಮಾತ್ರ"), Modifier.weight(1f)); Switch(seatsOnly, { seatsOnly = it }) }
                Text("${tr(lang, "Distance", "ದೂರ")}: ${distance.toInt()} km", color = Primary)
                Slider(value = distance, onValueChange = { distance = it }, valueRange = 0f..100f, steps = 19)
            }
        },
        confirmButton = {
            Button(onClick = {
                vm.filter.value = CourseFilter(
                    tradeCategories = selectedTrades.toList(),
                    durationType = duration,
                    jobGuaranteeOnly = jobOnly,
                    availableSeatsOnly = seatsOnly,
                    maxDistance = distance.toInt()
                )
                onDismiss()
            }) { Text(tr(lang, "Apply Filter", "ಫಿಲ್ಟರ್ ಅನ್ವಯಿಸಿ")) }
        },
        dismissButton = {
            TextButton(onClick = {
                vm.filter.value = CourseFilter()
                onDismiss()
            }) { Text(tr(lang, "Reset", "ಮರುಹೊಂದಿಸಿ")) }
        }
    )
}

@Composable
fun HomeScreen(nav: NavHostController, vm: AppViewModel, lang: String, padding: PaddingValues = PaddingValues()) {
    val profile by vm.profile.collectAsStateWithLifecycle()
    val courses by vm.courses.collectAsStateWithLifecycle()
    val stats by vm.stats.collectAsStateWithLifecycle()
    LazyColumn(Modifier.padding(padding).fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Primary)) {
                Column(Modifier.padding(18.dp)) {
                    Text("${tr(lang, "Hello", "ನಮಸ್ಕಾರ")}, ${profile?.fullName ?: tr(lang, "Friend", "ಸ್ನೇಹಿತ")}!", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    Text(tr(lang, "Find your perfect training opportunity", "ನಿಮ್ಮ ಸರಿಯಾದ ತರಬೇತಿ ಅವಕಾಶ ಕಂಡುಕೊಳ್ಳಿ"), color = Color.White.copy(.88f))
                }
            }
        }
        item { StatsRow(stats, lang) }
        item { SectionTitle(tr(lang, "Starting Soon", "ಶೀಘ್ರ ಆರಂಭ")) }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(courses.take(5)) { CourseMiniCard(it) { nav.navigate("course/${it.id}") } }
            }
        }
        item { SectionTitle(tr(lang, "Browse by Trade", "ವೃತ್ತಿ ಪ್ರಕಾರ")) }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item { FilterChip(selected = vm.selectedTrade.collectAsState().value == "All", onClick = { vm.selectedTrade.value = "All" }, label = { Text(tr(lang, "All", "ಎಲ್ಲಾ")) }) }
                items(Trades.take(6)) { trade -> FilterChip(selected = vm.selectedTrade.collectAsState().value == trade, onClick = { vm.selectedTrade.value = trade }, label = { Text(trade) }) }
            }
        }
        item { SectionTitle(tr(lang, "All Courses", "ಎಲ್ಲಾ ಕೋರ್ಸ್‌ಗಳು")) }
        items(courses) { course -> CourseCard(course, lang, onOpen = { nav.navigate("course/${course.id}") }, onApply = { nav.navigate("apply/${course.id}") }) }
    }
}

@Composable
fun StatsRow(stats: DashboardStats, lang: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        StatCard(stats.totalCourses.toString(), tr(lang, "Courses", "ಕೋರ್ಸ್"), Modifier.weight(1f))
        StatCard(stats.myApplications.toString(), tr(lang, "Applied", "ಅರ್ಜಿಗಳು"), Modifier.weight(1f))
        StatCard(stats.nearbyCenters.toString(), tr(lang, "Centers", "ಕೇಂದ್ರಗಳು"), Modifier.weight(1f))
    }
}

@Composable
fun StatCard(value: String, label: String, modifier: Modifier) {
    Card(modifier) { Column(Modifier.padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, color = Primary, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Text(label, fontSize = 12.sp, color = Color.Gray)
    } }
}

@Composable
fun SectionTitle(text: String) = Text(text, fontSize = 19.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 4.dp))

@Composable
fun CourseMiniCard(course: Course, onClick: () -> Unit) {
    Card(Modifier.width(250.dp).clickable(onClick = onClick)) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            AssistChip(onClick = {}, label = { Text(course.tradeCategory) })
            Text(course.courseName, fontWeight = FontWeight.Bold, maxLines = 2)
            Text("${date(course.startDate)} • ${course.seatsAvailable}/${course.totalSeats} seats", color = Color.Gray, fontSize = 12.sp)
            if (course.hasJobGuarantee) Text("Job Guarantee", color = Success, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        }
    }
}

@Composable
fun CourseCard(course: Course, lang: String, onOpen: () -> Unit, onApply: () -> Unit) {
    Card(Modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(2.dp)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AssistChip(onClick = {}, label = { Text(course.tradeCategory) })
                Spacer(Modifier.width(8.dp))
                if (course.hasJobGuarantee) Badge(containerColor = Success) { Text(tr(lang, "Job Guarantee", "ಉದ್ಯೋಗ ಭರವಸೆ"), color = Color.White, modifier = Modifier.padding(4.dp)) }
            }
            Text(course.courseName, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text(course.centerName, color = Color.Gray)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("${course.durationMonths} ${tr(lang, "months", "ತಿಂಗಳು")}", fontSize = 12.sp)
                Text("${tr(lang, "Starts", "ಆರಂಭ")}: ${date(course.startDate)}", fontSize = 12.sp)
                Text("${course.seatsAvailable}/${course.totalSeats} ${tr(lang, "seats", "ಸೀಟು")}", color = Success, fontSize = 12.sp)
            }
            Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(onClick = onOpen) { Text(tr(lang, "View Details", "ವಿವರ")) }
                Spacer(Modifier.width(8.dp))
                Button(onClick = onApply) { Text(tr(lang, "Apply Now", "ಈಗ ಅರ್ಜಿ")) }
            }
        }
    }
}

@Composable
fun ExploreScreen(nav: NavHostController, vm: AppViewModel, lang: String, padding: PaddingValues = PaddingValues()) {
    val courses by vm.courses.collectAsStateWithLifecycle()
    LazyColumn(Modifier.padding(padding).fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { Text(tr(lang, "Explore Courses", "ಕೋರ್ಸ್‌ಗಳನ್ನು ಹುಡುಕಿ"), fontSize = 26.sp, fontWeight = FontWeight.Bold) }
        item {
            OutlinedTextField(
                value = vm.searchQuery.collectAsState().value,
                onValueChange = { vm.searchQuery.value = it },
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = { Icon(Icons.Default.Search, null) },
                label = { Text(tr(lang, "Search courses", "ಕೋರ್ಸ್ ಹುಡುಕಿ")) }
            )
        }
        item { SectionTitle(tr(lang, "Browse by Trade", "ವೃತ್ತಿ ಪ್ರಕಾರ")) }
        item {
            LazyVerticalGrid(columns = GridCells.Fixed(2), modifier = Modifier.height(560.dp), verticalArrangement = Arrangement.spacedBy(10.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(Trades) { trade ->
                    Card(Modifier.height(118.dp).clickable { vm.selectedTrade.value = trade; nav.navigate("home") }) {
                        Column(Modifier.padding(16.dp)) {
                            Icon(Icons.Default.Work, null, tint = Primary)
                            Spacer(Modifier.height(8.dp))
                            Text(trade, fontWeight = FontWeight.Bold)
                            Text("${courses.count { it.tradeCategory == trade }} ${tr(lang, "courses", "ಕೋರ್ಸ್")}", color = Color.Gray, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
        item { SectionTitle(tr(lang, "Popular Courses", "ಜನಪ್ರಿಯ ಕೋರ್ಸ್‌ಗಳು")) }
        items(courses.filter { it.hasJobGuarantee }.take(4)) { CourseCard(it, lang, { nav.navigate("course/${it.id}") }, { nav.navigate("apply/${it.id}") }) }
    }
}

@Composable
fun MapScreen(nav: NavHostController, vm: AppViewModel, lang: String, padding: PaddingValues = PaddingValues()) {
    val centers by vm.centers.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {}
    LaunchedEffect(Unit) { permissionLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)) }
    Column(Modifier.padding(padding).fillMaxSize()) {
        Box(Modifier.fillMaxWidth().weight(0.55f)) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                    MapView(ctx).apply {
                        onCreate(null)
                        onResume()
                        getMapAsync { map ->
                            val first = centers.firstOrNull()
                            val target = LatLng(first?.latitude ?: 13.3422, first?.longitude ?: 77.1010)
                            map.moveCamera(CameraUpdateFactory.newLatLngZoom(target, 10f))
                            centers.forEach { center ->
                                map.addMarker(MarkerOptions().position(LatLng(center.latitude, center.longitude)).title(center.centerName).snippet(center.tradesOffered))
                            }
                        }
                    }
                },
                update = { mapView ->
                    mapView.getMapAsync { map ->
                        map.clear()
                        centers.forEach { center ->
                            map.addMarker(MarkerOptions().position(LatLng(center.latitude, center.longitude)).title(center.centerName).snippet(center.tradesOffered))
                        }
                        if (centers.isNotEmpty()) {
                            val boundsBuilder = LatLngBounds.Builder()
                            centers.forEach { boundsBuilder.include(LatLng(it.latitude, it.longitude)) }
                            val bounds = boundsBuilder.build()
                            map.setOnMapLoadedCallback {
                                runCatching { map.moveCamera(CameraUpdateFactory.newLatLngBounds(bounds, 120)) }
                                    .onFailure {
                                        val first = centers.first()
                                        map.moveCamera(CameraUpdateFactory.newLatLngZoom(LatLng(first.latitude, first.longitude), 10f))
                                    }
                            }
                        }
                    }
                }
            )
            Card(Modifier.align(Alignment.TopCenter).padding(16.dp).fillMaxWidth()) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Search, null)
                    Text(tr(lang, "Search centers and trades", "ಕೇಂದ್ರ ಹಾಗೂ ವೃತ್ತಿ ಹುಡುಕಿ"), Modifier.padding(start = 8.dp), color = Color.Gray)
                }
            }
        }
        Card(Modifier.fillMaxWidth().weight(0.45f)) {
            Column(Modifier.fillMaxSize().padding(12.dp)) {
                Text("${centers.size} ${tr(lang, "Nearby Centers", "ಹತ್ತಿರದ ಕೇಂದ್ರಗಳು")}", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Spacer(Modifier.height(10.dp))
                LazyVerticalGrid(
                    columns = GridCells.Fixed(1),
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(centers) { center ->
                        Card(Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(12.dp)) {
                                Text(center.centerName, fontWeight = FontWeight.Bold)
                                Text(center.address, color = Color.Gray)
                                Text(center.tradesOffered, color = Primary, fontSize = 12.sp)
                                Row {
                                    TextButton(onClick = { nav.navigate("center/${center.id}") }) { Text(tr(lang, "View Details", "ವಿವರ")) }
                                    TextButton(onClick = { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("geo:${center.latitude},${center.longitude}?q=${center.latitude},${center.longitude}(${Uri.encode(center.centerName)})"))) }) { Text(tr(lang, "Directions", "ದಾರಿ")) }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CenterDetailScreen(nav: NavHostController, vm: AppViewModel, centerId: Long, lang: String) {
    val centers by vm.centers.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val center = centers.firstOrNull { it.id == centerId }
    Scaffold(topBar = { BackBar(nav, tr(lang, "Center Details", "ಕೇಂದ್ರ ವಿವರಗಳು")) }) { padding ->
        if (center == null) EmptyState(tr(lang, "Center not found", "ಕೇಂದ್ರ ಕಂಡುಬಂದಿಲ್ಲ"), tr(lang, "Please go back and choose another center", "ದಯವಿಟ್ಟು ಹಿಂದಕ್ಕೆ ಹೋಗಿ ಮತ್ತೊಂದು ಕೇಂದ್ರ ಆರಿಸಿ")) else
            LazyColumn(Modifier.padding(padding), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = Primary)) {
                        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(center.centerName, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                            Text("${center.centerType} • ${center.district}, ${center.state}", color = Color.White.copy(.9f))
                        }
                    }
                }
                item { DetailSection(tr(lang, "Address", "ವಿಳಾಸ"), "${center.address}\n${center.district}, ${center.state} ${center.pincode}") }
                item { DetailSection(tr(lang, "Trades Offered", "ಲಭ್ಯ ವೃತ್ತಿಗಳು"), center.tradesOffered) }
                item { DetailSection(tr(lang, "Facilities", "ಸೌಲಭ್ಯಗಳು"), center.facilities) }
                item { DetailSection(tr(lang, "Contact", "ಸಂಪರ್ಕ"), "${center.contactNumber}\n${center.email}") }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(onClick = { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("geo:${center.latitude},${center.longitude}?q=${center.latitude},${center.longitude}(${Uri.encode(center.centerName)})"))) }, modifier = Modifier.weight(1f)) {
                            Text(tr(lang, "Directions", "ದಾರಿ"))
                        }
                        Button(onClick = { context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${center.contactNumber}"))) }, modifier = Modifier.weight(1f)) {
                            Text(tr(lang, "Call", "ಕರೆ"))
                        }
                    }
                }
            }
    }
}

@Composable
fun ApplicationsScreen(nav: NavHostController, vm: AppViewModel, lang: String, padding: PaddingValues = PaddingValues()) {
    val apps by vm.applications.collectAsStateWithLifecycle()
    var tab by remember { mutableIntStateOf(0) }
    val tabs = listOf("All", "Pending", "Accepted", "Rejected")
    val filtered = if (tab == 0) apps else apps.filter { it.applicationStatus == tabs[tab] }
    Column(Modifier.padding(padding).fillMaxSize()) {
        TabRow(selectedTabIndex = tab) { tabs.forEachIndexed { i, title -> Tab(selected = tab == i, onClick = { tab = i }, text = { Text(title) }) } }
        if (filtered.isEmpty()) EmptyState(tr(lang, "No Applications Yet", "ಇನ್ನೂ ಅರ್ಜಿ ಇಲ್ಲ"), tr(lang, "Start applying for courses to see them here", "ಕೋರ್ಸ್‌ಗೆ ಅರ್ಜಿ ಸಲ್ಲಿಸಿ"))
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(filtered) { app ->
                Card(Modifier.fillMaxWidth().clickable { nav.navigate("application/${app.id}") }) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(app.courseName, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            AssistChip(onClick = {}, label = { Text(app.applicationStatus) })
                        }
                        Text(app.centerName, color = Color.Gray)
                        Text("${tr(lang, "Applied on", "ಅರ್ಜಿದಿನ")}: ${date(app.applicationDate)}", fontSize = 12.sp)
                        Row {
                            TextButton(onClick = { nav.navigate("application/${app.id}") }) { Text(tr(lang, "View Details", "ವಿವರ")) }
                            TextButton(onClick = { vm.deleteApplication(app) }) { Icon(Icons.Default.Delete, null); Text(tr(lang, "Delete", "ಅಳಿಸಿ")) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyState(title: String, body: String) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(32.dp)) {
            Icon(Icons.Default.School, null, tint = Color.LightGray, modifier = Modifier.size(96.dp))
            Text(title, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Text(body, color = Color.Gray)
        }
    }
}

@Composable
fun ProfileScreen(nav: NavHostController, vm: AppViewModel, lang: String, padding: PaddingValues = PaddingValues()) {
    val profile by vm.profile.collectAsStateWithLifecycle()
    val stats by vm.stats.collectAsStateWithLifecycle()
    LazyColumn(Modifier.padding(padding).fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Primary).padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                ProfileImage(profile?.profilePicturePath, 96)
                Spacer(Modifier.height(8.dp))
                Text(profile?.fullName ?: tr(lang, "Create Profile", "ಪ್ರೊಫೈಲ್ ರಚಿಸಿ"), color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Text("${profile?.district ?: "Tumakuru"}, ${profile?.state ?: "Karnataka"}", color = Color.White.copy(.85f))
            }
        }
        item { StatsRow(stats, lang) }
        item { ProfileMenuItem(Icons.Default.Edit, tr(lang, "Edit Profile", "ಪ್ರೊಫೈಲ್ ತಿದ್ದು"), { nav.navigate("editProfile") }) }
        item { ProfileMenuItem(Icons.Default.Star, tr(lang, "Favorite Trades", "ಇಷ್ಟದ ವೃತ್ತಿಗಳು"), { nav.navigate("favorites") }) }
        item { ProfileMenuItem(Icons.Default.CheckCircle, tr(lang, "Success Stories", "ಯಶೋಗಾಥೆಗಳು"), { nav.navigate("stories") }) }
        item { ProfileMenuItem(Icons.Default.Language, tr(lang, "Settings & Language", "ಸೆಟ್ಟಿಂಗ್ ಮತ್ತು ಭಾಷೆ"), { nav.navigate("settings") }) }
        item { Spacer(Modifier.height(8.dp)) }
        item { Text("Version 1.0.0", Modifier.fillMaxWidth().padding(16.dp), color = Color.Gray) }
    }
}

@Composable
fun ProfileMenuItem(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clickable(onClick = onClick).padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = Primary)
        Text(text, Modifier.padding(start = 18.dp), fontSize = 16.sp)
    }
}

@Composable
fun ProfileImage(path: String?, size: Int) {
    if (path.isNullOrBlank()) {
        Box(Modifier.size(size.dp).clip(CircleShape).background(Color.White.copy(.25f)), contentAlignment = Alignment.Center) {
            Icon(Icons.Default.Person, null, tint = Color.White, modifier = Modifier.size((size / 2).dp))
        }
    } else {
        AsyncImage(model = path, contentDescription = null, modifier = Modifier.size(size.dp).clip(CircleShape), contentScale = ContentScale.Crop)
    }
}

@Composable
fun CourseDetailScreen(nav: NavHostController, vm: AppViewModel, lang: String) {
    val courses by vm.courses.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val id = nav.currentBackStackEntry?.arguments?.getString("courseId")?.toLongOrNull()
    val course = courses.firstOrNull { it.id == id }
    Scaffold(topBar = { BackBar(nav, tr(lang, "Course Details", "ಕೋರ್ಸ್ ವಿವರ")) }, floatingActionButton = {
        if (course != null) FloatingActionButton(onClick = { nav.navigate("apply/${course.id}") }) { Icon(Icons.Default.Send, null) }
    }) { padding ->
        if (course == null) EmptyState("Course not found", "Please go back and choose another course") else
            LazyColumn(Modifier.padding(padding), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = Primary)) {
                        Column(Modifier.padding(18.dp)) {
                            Text(course.courseName, color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 8.dp)) {
                                AssistChip(onClick = {}, label = { Text(course.tradeCategory) })
                                if (course.hasJobGuarantee) AssistChip(onClick = {}, label = { Text(tr(lang, "Job Guarantee", "ಉದ್ಯೋಗ ಭರವಸೆ")) })
                            }
                        }
                    }
                }
                item { QuickInfo(course, lang) }
                item { DetailSection(tr(lang, "About This Course", "ಕೋರ್ಸ್ ಬಗ್ಗೆ"), course.courseDescription) }
                item { DetailSection(tr(lang, "Eligibility Criteria", "ಅರ್ಹತೆ"), course.eligibility) }
                if (course.hasJobGuarantee) item { DetailSection(tr(lang, "Job Guarantee Details", "ಉದ್ಯೋಗ ಭರವಸೆ ವಿವರ"), course.jobGuaranteeDetails.orEmpty()) }
                item { DetailSection(tr(lang, "Certification", "ಪ್ರಮಾಣಪತ್ರ"), course.certificationOffered) }
                item { CenterCard(course, lang) }
                item { Timeline(course, lang) }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(onClick = { nav.navigate("apply/${course.id}") }, Modifier.weight(1f)) { Icon(Icons.Default.Send, null); Text(tr(lang, "Apply", "ಅರ್ಜಿ")) }
                        OutlinedButton(onClick = {
                            val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, "${course.courseName} at ${course.centerName}, starts ${date(course.startDate)}")
                            context.startActivity(Intent.createChooser(send, "Share course"))
                        }) { Icon(Icons.Default.Share, null) }
                    }
                }
            }
    }
}

@Composable
fun QuickInfo(course: Course, lang: String) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatCard(date(course.startDate), tr(lang, "Start Date", "ಆರಂಭ"), Modifier.weight(1f))
            StatCard("${course.durationMonths} mo", tr(lang, "Duration", "ಅವಧಿ"), Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatCard("${course.seatsAvailable}/${course.totalSeats}", tr(lang, "Seats", "ಸೀಟು"), Modifier.weight(1f))
            StatCard(date(course.registrationDeadline), tr(lang, "Apply By", "ಕೊನೆ ದಿನ"), Modifier.weight(1f))
        }
    }
}

@Composable
fun DetailSection(title: String, body: String) {
    Column {
        SectionTitle(title)
        Card { Text(body, Modifier.padding(16.dp), lineHeight = 20.sp) }
    }
}

@Composable
fun CenterCard(course: Course, lang: String) {
    val context = LocalContext.current
    Column {
        SectionTitle(tr(lang, "Training Center", "ತರಬೇತಿ ಕೇಂದ್ರ"))
        Card {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(course.centerName, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text(course.centerAddress, color = Color.Gray)
                Row {
                    OutlinedButton(onClick = { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("geo:${course.centerLatitude},${course.centerLongitude}?q=${course.centerLatitude},${course.centerLongitude}(${Uri.encode(course.centerName)})"))) }) { Icon(Icons.Default.Map, null); Text(tr(lang, "Map", "ನಕ್ಷೆ")) }
                    Spacer(Modifier.width(8.dp))
                    OutlinedButton(onClick = { context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:9876543210"))) }) { Icon(Icons.Default.Phone, null); Text(tr(lang, "Call", "ಕರೆ")) }
                }
            }
        }
    }
}

@Composable
fun Timeline(course: Course, lang: String) {
    DetailSection(tr(lang, "Important Dates", "ಮುಖ್ಯ ದಿನಾಂಕಗಳು"), "${tr(lang, "Registration Deadline", "ಅರ್ಜಿ ಕೊನೆ")}: ${date(course.registrationDeadline)}\n${tr(lang, "Course Starts", "ಕೋರ್ಸ್ ಆರಂಭ")}: ${date(course.startDate)}\n${tr(lang, "Course Ends", "ಕೋರ್ಸ್ ಮುಕ್ತಾಯ")}: ${date(course.endDate)}\n${tr(lang, "Certificate Issuance", "ಪ್ರಮಾಣಪತ್ರ")}: ${date(course.endDate + 15L * 24 * 60 * 60 * 1000)}")
}

@Composable
fun ApplyScreen(nav: NavHostController, vm: AppViewModel, courseId: Long, lang: String) {
    val courses by vm.courses.collectAsStateWithLifecycle()
    val profile by vm.profile.collectAsStateWithLifecycle()
    val course = courses.firstOrNull { it.id == courseId }
    var notes by remember { mutableStateOf("") }
    var accepted by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    Scaffold(topBar = { BackBar(nav, tr(lang, "Apply for Course", "ಕೋರ್ಸ್‌ಗೆ ಅರ್ಜಿ")) }) { padding ->
        if (course == null) EmptyState("Course not found", "") else LazyColumn(Modifier.padding(padding), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            item { CourseMiniCard(course) {} }
            item {
                SectionTitle(tr(lang, "Your Profile", "ನಿಮ್ಮ ಪ್ರೊಫೈಲ್"))
                Card { Column(Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) { ProfileImage(profile?.profilePicturePath, 64); Spacer(Modifier.width(16.dp)); Column { Text(profile?.fullName ?: "No profile", fontWeight = FontWeight.Bold); Text("${profile?.age ?: ""} • ${profile?.education ?: ""}") } }
                    TextButton(onClick = { nav.navigate("editProfile") }) { Icon(Icons.Default.Edit, null); Text(tr(lang, "Edit", "ತಿದ್ದು")) }
                } }
            }
            if (profile != null) item { DetailSection(tr(lang, "Candidate Summary", "ಅಭ್ಯರ್ಥಿ ಸಾರಾಂಶ"), vm.candidateSummary(profile!!)) }
            item { OutlinedTextField(notes, { notes = it }, Modifier.fillMaxWidth(), label = { Text(tr(lang, "Additional notes", "ಹೆಚ್ಚುವರಿ ಟಿಪ್ಪಣಿ")) }, minLines = 3) }
            item { Row(verticalAlignment = Alignment.CenterVertically) { Checkbox(accepted, { accepted = it }); Text(tr(lang, "I agree to share my information with the training center", "ನನ್ನ ಮಾಹಿತಿಯನ್ನು ತರಬೇತಿ ಕೇಂದ್ರದೊಂದಿಗೆ ಹಂಚಲು ಒಪ್ಪುತ್ತೇನೆ")) } }
            item { Button(enabled = accepted && profile != null, onClick = { vm.apply(course, notes, { nav.navigate("applications") }, { message = it }) }, modifier = Modifier.fillMaxWidth()) { Text(tr(lang, "Submit Application", "ಅರ್ಜಿ ಸಲ್ಲಿಸಿ")) } }
        }
    }
    message?.let { AlertDialog(onDismissRequest = { message = null }, confirmButton = { TextButton({ message = null }) { Text("OK") } }, title = { Text(it) }) }
}

@Composable
fun ApplicationDetailScreen(nav: NavHostController, vm: AppViewModel, appId: Long, lang: String) {
    val apps by vm.applications.collectAsStateWithLifecycle()
    val app = apps.firstOrNull { it.id == appId }
    Scaffold(topBar = { BackBar(nav, tr(lang, "Application Details", "ಅರ್ಜಿ ವಿವರ")) }) { padding ->
        if (app == null) EmptyState("Application not found", "") else LazyColumn(Modifier.padding(padding), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            item { Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF8E1))) { Column(Modifier.fillMaxWidth().padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) { Icon(Icons.Default.Work, null, tint = Secondary, modifier = Modifier.size(60.dp)); Text("Application ${app.applicationStatus}", fontSize = 22.sp, fontWeight = FontWeight.Bold); Text(tr(lang, "Your application is under review", "ನಿಮ್ಮ ಅರ್ಜಿ ಪರಿಶೀಲನೆಯಲ್ಲಿದೆ"), color = Color.Gray) } } }
            item { DetailSection(tr(lang, "Application Details", "ಅರ್ಜಿ ಮಾಹಿತಿ"), "ID: #${app.id}\n${tr(lang, "Applied On", "ಅರ್ಜಿದಿನ")}: ${date(app.applicationDate)}") }
            item { DetailSection(tr(lang, "Course Information", "ಕೋರ್ಸ್ ಮಾಹಿತಿ"), "${app.courseName}\n${app.centerName}") }
            item { DetailSection(tr(lang, "Your Profile Summary", "ನಿಮ್ಮ ಸಾರಾಂಶ"), app.candidateSummary) }
            if (!app.notes.isNullOrBlank()) item { DetailSection(tr(lang, "Your Notes", "ನಿಮ್ಮ ಟಿಪ್ಪಣಿ"), app.notes) }
            item { OutlinedButton(onClick = { vm.deleteApplication(app); nav.popBackStack() }, Modifier.fillMaxWidth()) { Icon(Icons.Default.Delete, null); Text(tr(lang, "Withdraw/Delete Application", "ಅರ್ಜಿಯನ್ನು ತೆಗೆದುಹಾಕಿ")) } }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BackBar(nav: NavHostController, title: String) {
    TopAppBar(title = { Text(title) }, navigationIcon = { IconButton(onClick = { nav.popBackStack() }) { Icon(Icons.Default.ArrowBack, null) } })
}

@Composable
fun ProfileSetupScreen(nav: NavHostController, vm: AppViewModel, firstRun: Boolean) {
    val lang by vm.language.collectAsStateWithLifecycle()
    val existing by vm.profile.collectAsStateWithLifecycle()
    var imagePath by remember(existing?.profilePicturePath) { mutableStateOf(existing?.profilePicturePath) }
    var fullName by remember(existing?.fullName) { mutableStateOf(existing?.fullName ?: "") }
    var age by remember(existing?.age) { mutableStateOf(existing?.age?.toString() ?: "") }
    var gender by remember(existing?.gender) { mutableStateOf(existing?.gender ?: "Male") }
    var phone by remember(existing?.phoneNumber) { mutableStateOf(existing?.phoneNumber ?: "") }
    var email by remember(existing?.email) { mutableStateOf(existing?.email ?: "") }
    var address by remember(existing?.address) { mutableStateOf(existing?.address ?: "") }
    var district by remember(existing?.district) { mutableStateOf(existing?.district ?: "Tumakuru") }
    var state by remember(existing?.state) { mutableStateOf(existing?.state ?: "Karnataka") }
    var pincode by remember(existing?.pincode) { mutableStateOf(existing?.pincode ?: "") }
    var education by remember(existing?.education) { mutableStateOf(existing?.education ?: "10th Pass") }
    var aadhaar by remember(existing?.hasAadhaar) { mutableStateOf(existing?.hasAadhaar ?: true) }
    var bank by remember(existing?.hasBankAccount) { mutableStateOf(existing?.hasBankAccount ?: true) }
    var preferred by remember(existing?.preferredTrades) { mutableStateOf(existing?.preferredTrades ?: "Electrician") }
    var error by remember { mutableStateOf<String?>(null) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) vm.saveProfileImage(uri, existing) { imagePath = it }
    }
    Scaffold(topBar = { if (!firstRun) BackBar(nav, tr(lang, "Edit Profile", "ಪ್ರೊಫೈಲ್ ತಿದ್ದು")) }) { padding ->
        Column(Modifier.padding(padding).verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(tr(lang, "Profile Setup", "ಪ್ರೊಫೈಲ್ ರಚನೆ"), fontSize = 26.sp, fontWeight = FontWeight.Bold)
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    ProfileImage(imagePath, 104)
                    TextButton(onClick = { launcher.launch("image/*") }) { Icon(Icons.Default.Add, null); Text(tr(lang, "Upload Photo", "ಫೋಟೋ ಸೇರಿಸಿ")) }
                    if (imagePath != null) TextButton(onClick = { imagePath = null }) { Icon(Icons.Default.Delete, null); Text(tr(lang, "Remove Photo", "ಫೋಟೋ ಅಳಿಸಿ")) }
                }
            }
            OutlinedTextField(fullName, { fullName = it }, Modifier.fillMaxWidth(), label = { Text(tr(lang, "Full Name", "ಪೂರ್ಣ ಹೆಸರು")) })
            OutlinedTextField(age, { age = it.filter(Char::isDigit) }, Modifier.fillMaxWidth(), label = { Text(tr(lang, "Age", "ವಯಸ್ಸು")) })
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { listOf("Male", "Female", "Other").forEach { FilterChip(gender == it, { gender = it }, label = { Text(it) }) } }
            OutlinedTextField(phone, { phone = it.filter(Char::isDigit).take(10) }, Modifier.fillMaxWidth(), label = { Text(tr(lang, "Phone Number", "ಫೋನ್ ಸಂಖ್ಯೆ")) })
            OutlinedTextField(email, { email = it }, Modifier.fillMaxWidth(), label = { Text("Email") })
            OutlinedTextField(address, { address = it }, Modifier.fillMaxWidth(), label = { Text(tr(lang, "Address", "ವಿಳಾಸ")) })
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(district, { district = it }, Modifier.weight(1f), label = { Text(tr(lang, "District", "ಜಿಲ್ಲೆ")) })
                OutlinedTextField(state, { state = it }, Modifier.weight(1f), label = { Text(tr(lang, "State", "ರಾಜ್ಯ")) })
            }
            OutlinedTextField(pincode, { pincode = it.filter(Char::isDigit).take(6) }, Modifier.fillMaxWidth(), label = { Text(tr(lang, "Pincode", "ಪಿನ್ ಕೋಡ್")) })
            OutlinedTextField(education, { education = it }, Modifier.fillMaxWidth(), label = { Text(tr(lang, "Education", "ಶಿಕ್ಷಣ")) })
            OutlinedTextField(preferred, { preferred = it }, Modifier.fillMaxWidth(), label = { Text(tr(lang, "Preferred Trades", "ಇಷ್ಟದ ವೃತ್ತಿಗಳು")) })
            Row(verticalAlignment = Alignment.CenterVertically) { Checkbox(aadhaar, { aadhaar = it }); Text(tr(lang, "I have Aadhaar Card", "ನನ್ನ ಬಳಿ ಆಧಾರ್ ಇದೆ")) }
            Row(verticalAlignment = Alignment.CenterVertically) { Checkbox(bank, { bank = it }); Text(tr(lang, "I have Bank Account", "ನನ್ನ ಬಳಿ ಬ್ಯಾಂಕ್ ಖಾತೆ ಇದೆ")) }
            error?.let { Text(it, color = Color.Red) }
            Button(onClick = {
                val ageValue = age.toIntOrNull()
                error = when {
                    fullName.isBlank() || phone.length != 10 || address.isBlank() || district.isBlank() || pincode.length != 6 || education.isBlank() -> tr(lang, "Please fill all required fields correctly", "ದಯವಿಟ್ಟು ಅಗತ್ಯ ಮಾಹಿತಿಯನ್ನು ಸರಿಯಾಗಿ ತುಂಬಿ")
                    ageValue == null || ageValue !in 15..60 -> tr(lang, "Age must be between 15 and 60", "ವಯಸ್ಸು 15 ರಿಂದ 60 ನಡುವೆ ಇರಬೇಕು")
                    email.isNotBlank() && !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches() -> tr(lang, "Enter a valid email", "ಸರಿಯಾದ ಇಮೇಲ್ ಹಾಕಿ")
                    else -> null
                }
                if (error == null) {
                    vm.saveProfile(UserProfile(fullName = fullName, age = ageValue!!, gender = gender, phoneNumber = phone, email = email, address = address, district = district, state = state, pincode = pincode, education = education, hasAadhaar = aadhaar, hasBankAccount = bank, preferredTrades = preferred, preferredDuration = "Both", profilePicturePath = imagePath))
                    nav.navigate("home") { popUpTo(if (firstRun) "profileSetup" else "editProfile") { inclusive = true } }
                }
            }, Modifier.fillMaxWidth()) { Text(tr(lang, "Save & Continue", "ಉಳಿಸಿ ಮುಂದುವರಿಸಿ")) }
        }
    }
}

@Composable
fun FavoriteTradesScreen(nav: NavHostController, vm: AppViewModel, lang: String) {
    val favorites by vm.favoriteTrades.collectAsStateWithLifecycle()
    var adding by remember { mutableStateOf(false) }
    Scaffold(topBar = { BackBar(nav, tr(lang, "Favorite Trades", "ಇಷ್ಟದ ವೃತ್ತಿಗಳು")) }, floatingActionButton = { FloatingActionButton({ adding = true }) { Icon(Icons.Default.Add, null) } }) { padding ->
        LazyColumn(Modifier.padding(padding), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item { Text(tr(lang, "Get notified when new batches start in your favorite trades", "ನಿಮ್ಮ ಇಷ್ಟದ ವೃತ್ತಿಗಳಲ್ಲಿ ಹೊಸ ಬ್ಯಾಚ್ ಆರಂಭವಾದಾಗ ಸೂಚನೆ ಪಡೆಯಿರಿ"), color = Color.Gray) }
            if (favorites.isEmpty()) item { EmptyState(tr(lang, "No Favorite Trades", "ಇಷ್ಟದ ವೃತ್ತಿಗಳು ಇಲ್ಲ"), tr(lang, "Add trades to get notifications", "ಸೂಚನೆಗಳಿಗೆ ವೃತ್ತಿ ಸೇರಿಸಿ")) }
            items(favorites) { fav ->
                Card { Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Work, null, tint = Primary)
                    Column(Modifier.weight(1f).padding(start = 12.dp)) { Text(fav.tradeName, fontWeight = FontWeight.Bold); Text(if (fav.enableNotifications) "Notifications enabled" else "Notifications off", color = Color.Gray, fontSize = 12.sp) }
                    Switch(fav.enableNotifications, { vm.setFavoriteEnabled(fav.id, it) })
                    IconButton({ vm.deleteFavorite(fav) }) { Icon(Icons.Default.Delete, null, tint = Color.Red) }
                } }
            }
        }
    }
    if (adding) AlertDialog(onDismissRequest = { adding = false }, title = { Text(tr(lang, "Add Trade", "ವೃತ್ತಿ ಸೇರಿಸಿ")) }, text = {
        Column { Trades.forEach { Text(it, Modifier.fillMaxWidth().clickable { vm.addFavorite(it); adding = false }.padding(12.dp)) } }
    }, confirmButton = {})
}

@Composable
fun SuccessStoriesScreen(nav: NavHostController, vm: AppViewModel, lang: String) {
    val stories by vm.stories.collectAsStateWithLifecycle()
    var filter by remember { mutableStateOf("All") }
    val shown = if (filter == "All") stories else stories.filter { it.tradeCategory == filter }
    Scaffold(topBar = { BackBar(nav, tr(lang, "Success Stories", "ಯಶೋಗಾಥೆಗಳು")) }) { padding ->
        LazyColumn(Modifier.padding(padding), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item { LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) { item { FilterChip(filter == "All", { filter = "All" }, label = { Text("All") }) }; items(Trades.take(6)) { FilterChip(filter == it, { filter = it }, label = { Text(it) }) } } }
            items(shown) { story -> StoryCard(story, lang, onOpen = { nav.navigate("story/${story.id}") }, onLike = { vm.likeStory(story.id) }) }
        }
    }
}

@Composable
fun StoryCard(story: SuccessStory, lang: String, onOpen: () -> Unit, onLike: () -> Unit) {
    Card(Modifier.fillMaxWidth().clickable(onClick = onOpen)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(Modifier.fillMaxWidth().height(150.dp).clip(RoundedCornerShape(8.dp)).background(Brush.horizontalGradient(listOf(Primary, Secondary))), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.Person, null, tint = Color.White, modifier = Modifier.size(72.dp))
            }
            Text(story.personName, fontWeight = FontWeight.Bold, fontSize = 20.sp)
            Text("Age ${story.age}, from ${story.village}", color = Color.Gray)
            AssistChip(onClick = {}, label = { Text(story.tradeCategory) })
            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9))) { Text("${story.currentJobTitle} at ${story.companyName}\n${story.monthlySalary.orEmpty()}", Modifier.padding(12.dp), color = Success) }
            Text("\"${story.quote.orEmpty()}\"", maxLines = 2, overflow = TextOverflow.Ellipsis)
            Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                TextButton(onClick = onLike) { Icon(Icons.Default.Star, null); Text(story.likes.toString()) }
                TextButton(onClick = onOpen) { Text(tr(lang, "Read Full Story", "ಪೂರ್ಣ ಓದಿ")) }
            }
        }
    }
}

@Composable
fun SuccessStoryDetailScreen(nav: NavHostController, vm: AppViewModel, storyId: Long, lang: String) {
    val stories by vm.stories.collectAsStateWithLifecycle()
    val story = stories.firstOrNull { it.id == storyId }
    val context = LocalContext.current
    Scaffold(topBar = { BackBar(nav, tr(lang, "Success Story", "ಯಶೋಗಾಥೆ")) }) { padding ->
        if (story == null) EmptyState("Story not found", "") else LazyColumn(Modifier.padding(padding), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            item { StoryCard(story, lang, {}, { vm.likeStory(story.id) }) }
            item { DetailSection(tr(lang, "Training Journey", "ತರಬೇತಿ ಪಯಣ"), "${story.courseTaken}\n${story.centerName}\nCompleted: ${story.completionYear}") }
            item { DetailSection(tr(lang, "Current Employment", "ಪ್ರಸ್ತುತ ಉದ್ಯೋಗ"), "${story.currentJobTitle}\n${story.companyName}\n${story.monthlySalary.orEmpty()}") }
            item { DetailSection(tr(lang, "Full Story", "ಪೂರ್ಣ ಕಥೆ"), story.storyText) }
            item { Button(onClick = { context.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, story.storyText), "Share story")) }, Modifier.fillMaxWidth()) { Icon(Icons.Default.Share, null); Text(tr(lang, "Share Story", "ಹಂಚಿಕೊಳ್ಳಿ")) } }
        }
    }
}

@Composable
fun SettingsScreen(nav: NavHostController, vm: AppViewModel, lang: String) {
    val current = if (lang == "en") "English" else "ಕನ್ನಡ"
    Scaffold(topBar = { BackBar(nav, tr(lang, "Settings", "ಸೆಟ್ಟಿಂಗ್‌ಗಳು")) }) { padding ->
        Column(Modifier.padding(padding).verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            SectionTitle(tr(lang, "Notifications", "ಸೂಚನೆಗಳು"))
            SettingRow(tr(lang, "Enable Notifications", "ಸೂಚನೆಗಳನ್ನು ಸಕ್ರಿಯಗೊಳಿಸಿ"), tr(lang, "Receive alerts for new courses", "ಹೊಸ ಕೋರ್ಸ್‌ಗಳಿಗೆ ಸೂಚನೆ ಪಡೆಯಿರಿ"), true, {})
            SettingRow(tr(lang, "Favorite Trades Alerts", "ಇಷ್ಟದ ವೃತ್ತಿ ಸೂಚನೆ"), tr(lang, "Notify when batches start in your favorites", "ಇಷ್ಟದ ಬ್ಯಾಚ್ ಆರಂಭವಾದಾಗ ಸೂಚನೆ"), true, {})
            SectionTitle(tr(lang, "Language", "ಭಾಷೆ"))
            Card(Modifier.clickable { vm.toggleLanguage() }) { Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Default.Language, null, tint = Primary); Column(Modifier.weight(1f).padding(start = 12.dp)) { Text(tr(lang, "App Language", "ಅಪ್ ಭಾಷೆ")); Text(current, color = Color.Gray) }; Text("🌐") } }
            SectionTitle(tr(lang, "Data & Storage", "ಡೇಟಾ ಮತ್ತು ಸಂಗ್ರಹಣೆ"))
            DetailSection(tr(lang, "Offline Support", "ಆಫ್‌ಲೈನ್ ಬೆಂಬಲ"), tr(lang, "Courses, centers, applications, favorites and stories are stored in Room database.", "ಕೋರ್ಸ್, ಕೇಂದ್ರ, ಅರ್ಜಿ, ಇಷ್ಟದ ವೃತ್ತಿ ಮತ್ತು ಕಥೆಗಳು Room ಡೇಟಾಬೇಸ್‌ನಲ್ಲಿ ಉಳಿಯುತ್ತವೆ."))
            SectionTitle(tr(lang, "About", "ಬಗ್ಗೆ"))
            Text("Namma-Skill\nVersion 1.0.0\nAndroid App Development using GenAI")
        }
    }
}

@Composable
fun SettingRow(title: String, sub: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    var value by remember { mutableStateOf(checked) }
    Card { Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) { Text(title); Text(sub, color = Color.Gray, fontSize = 12.sp) }
        Switch(value, { value = it; onChange(it) })
    } }
}
