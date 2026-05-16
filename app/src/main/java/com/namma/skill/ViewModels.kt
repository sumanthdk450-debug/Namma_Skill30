package com.namma.skill

import android.content.Context
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

val Trades = listOf("Electrician", "Sewing", "Coding", "Welding", "Mobile Repair", "Plumbing", "Carpentry", "Beautician", "Two-Wheeler Mechanic")

@HiltViewModel
class AppViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val db: NammaSkillDatabase,
    private val courseRepository: CourseRepository,
    private val centerRepository: SkillCenterRepository,
    private val profileRepository: UserProfileRepository,
    private val favoriteTradeRepository: FavoriteTradeRepository,
    private val successStoryRepository: SuccessStoryRepository,
    private val applicationRepository: ApplicationRepository,
    private val imageStore: ImageStore
) : ViewModel() {
    private val prefs = context.getSharedPreferences("namma_skill", Context.MODE_PRIVATE)
    val language = MutableStateFlow(prefs.getString("language", "en") ?: "en")
    val startupRoute = MutableStateFlow<String?>(null)
    val selectedTrade = MutableStateFlow("All")
    val searchQuery = MutableStateFlow("")
    val filter = MutableStateFlow(CourseFilter())
    val stats = MutableStateFlow(DashboardStats())
    val profile = profileRepository.getProfileFlow().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)
    val centers = centerRepository.getAllCentersFlow().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val applications = applicationRepository.getAllApplicationsFlow().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val favoriteTrades = favoriteTradeRepository.getAllFavoriteTradesFlow().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val stories = successStoryRepository.getAllSuccessStoriesFlow().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val courses: StateFlow<List<Course>> = combine(courseRepository.getAllActiveCoursesFlow(), selectedTrade, searchQuery, filter) { all, trade, query, advanced ->
        var list = all
        if (trade != "All") list = list.filter { it.tradeCategory == trade }
        if (query.isNotBlank()) list = list.filter {
            it.courseName.contains(query, true) || it.tradeCategory.contains(query, true) || it.centerName.contains(query, true)
        }
        if (advanced.tradeCategories.isNotEmpty()) list = list.filter { it.tradeCategory in advanced.tradeCategories }
        if (advanced.durationType == "Short-term") list = list.filter { it.durationMonths < 6 }
        if (advanced.durationType == "Long-term") list = list.filter { it.durationMonths >= 6 }
        if (advanced.jobGuaranteeOnly) list = list.filter { it.hasJobGuarantee }
        if (advanced.availableSeatsOnly) list = list.filter { it.seatsAvailable > 0 }
        advanced.startDateFrom?.let { from -> list = list.filter { it.startDate >= from } }
        advanced.startDateTo?.let { to -> list = list.filter { it.startDate <= to } }
        list.sortedBy { it.startDate }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        seedIfNeeded()
        resolveStartupRoute()
        refreshStats()
    }

    private fun seedIfNeeded() = viewModelScope.launch {
        if (courseRepository.getAllActiveCourses().isEmpty()) {
            db.skillCenterDao().insertCenters(SeedData.centers)
            db.courseDao().insertCourses(SeedData.courses)
            db.successStoryDao().insertSuccessStories(SeedData.stories)
            favoriteTradeRepository.add("Electrician")
            favoriteTradeRepository.add("Mobile Repair")
        }
        refreshStats()
    }

    fun toggleLanguage() {
        val next = if (language.value == "en") "kn" else "en"
        prefs.edit().putString("language", next).apply()
        language.value = next
    }

    fun setOnboardingSeen() {
        prefs.edit().putBoolean("onboarding_seen", true).apply()
    }

    fun hasSeenOnboarding(): Boolean = prefs.getBoolean("onboarding_seen", false)

    private fun resolveStartupRoute() = viewModelScope.launch {
        startupRoute.value = when {
            !hasSeenOnboarding() -> "onboarding"
            profileRepository.getProfile() == null -> "profileSetup"
            else -> "home"
        }
    }

    fun saveProfile(profile: UserProfile) = viewModelScope.launch {
        profileRepository.save(profile)
        refreshStats()
    }

    fun saveProfileImage(uri: android.net.Uri, current: UserProfile?, onSaved: (String) -> Unit) = viewModelScope.launch {
        val path = imageStore.compressAndSave(uri)
        current?.let { profileRepository.save(it.copy(profilePicturePath = path)) }
        onSaved(path)
    }

    fun apply(course: Course, notes: String?, onDone: (Long) -> Unit, onError: (String) -> Unit) = viewModelScope.launch {
        val p = profileRepository.getProfile()
        if (p == null) {
            onError("Create your profile before applying")
            return@launch
        }
        if (applicationRepository.hasAppliedForCourse(course.id)) {
            onError("You already applied for this course")
            return@launch
        }
        val summary = candidateSummary(p)
        val id = applicationRepository.insertApplication(
            Application(
                courseId = course.id,
                courseName = course.courseName,
                centerName = course.centerName,
                applicantName = p.fullName,
                applicantAge = p.age,
                applicantGender = p.gender,
                applicantEducation = p.education,
                applicantPhone = p.phoneNumber,
                applicantEmail = p.email,
                applicantAddress = p.address,
                applicationStatus = "Pending",
                candidateSummary = summary,
                notes = notes
            )
        )
        refreshStats()
        onDone(id)
    }

    fun candidateSummary(profile: UserProfile): String =
        "Candidate: ${profile.fullName}, ${profile.age} years old ${profile.gender.lowercase()} from ${profile.address}, ${profile.district}. Education: ${profile.education}. " +
            "${if (profile.hasAadhaar) "Has Aadhaar. " else ""}${if (profile.hasBankAccount) "Has Bank Account. " else ""}" +
            "Interested in ${profile.preferredTrades.ifBlank { "skill training" }}. Contact: ${profile.phoneNumber}."

    fun addFavorite(trade: String) = viewModelScope.launch {
        if (favoriteTrades.value.none { it.tradeName == trade }) favoriteTradeRepository.add(trade)
        refreshStats()
    }

    fun deleteFavorite(trade: FavoriteTrade) = viewModelScope.launch {
        favoriteTradeRepository.delete(trade)
        refreshStats()
    }

    fun setFavoriteEnabled(id: Long, enabled: Boolean) = viewModelScope.launch {
        favoriteTradeRepository.setEnabled(id, enabled)
    }

    fun deleteApplication(application: Application) = viewModelScope.launch {
        applicationRepository.deleteApplication(application)
        refreshStats()
    }

    fun likeStory(storyId: Long) = viewModelScope.launch {
        successStoryRepository.like(storyId)
    }

    fun refreshStats() = viewModelScope.launch {
        stats.value = courseRepository.getDashboardStats()
    }
}

@HiltViewModel
class DetailViewModel @Inject constructor(
    private val courseRepository: CourseRepository,
    private val applicationRepository: ApplicationRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    val course = MutableStateFlow<Course?>(null)
    val hasApplied = MutableStateFlow(false)

    init {
        val id = savedStateHandle.get<String>("courseId")?.toLongOrNull() ?: 0
        viewModelScope.launch {
            course.value = courseRepository.getCourseById(id)
            hasApplied.value = applicationRepository.hasAppliedForCourse(id)
        }
    }
}
