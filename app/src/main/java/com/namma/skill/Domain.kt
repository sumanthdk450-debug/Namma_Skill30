package com.namma.skill

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.google.android.gms.location.LocationServices
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.tasks.await
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

data class CourseFilter(
    val tradeCategories: List<String> = emptyList(),
    val durationType: String = "All",
    val jobGuaranteeOnly: Boolean = false,
    val maxDistance: Int = 100,
    val startDateFrom: Long? = null,
    val startDateTo: Long? = null,
    val availableSeatsOnly: Boolean = false,
    val query: String = ""
)

data class DashboardStats(
    val totalCourses: Int = 0,
    val myApplications: Int = 0,
    val nearbyCenters: Int = 0,
    val favorites: Int = 0
)

class LocationHelper @Inject constructor(@ApplicationContext private val context: Context) {
    private val fused by lazy { LocationServices.getFusedLocationProviderClient(context) }

    suspend fun getCurrentLocation(): android.location.Location? {
        val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        if (!fine && !coarse) return null
        return runCatching { fused.lastLocation.await() }.getOrNull()
    }
}

class CourseRepository @Inject constructor(
    private val courseDao: CourseDao,
    private val applicationDao: ApplicationDao,
    private val centerDao: SkillCenterDao,
    private val favoriteTradeDao: FavoriteTradeDao,
    private val locationHelper: LocationHelper
) {
    fun getAllActiveCoursesFlow(): Flow<List<Course>> = courseDao.getAllActiveCoursesFlow()
    suspend fun getAllActiveCourses(): List<Course> = courseDao.getAllActiveCourses()
    suspend fun getCourseById(courseId: Long): Course? = courseDao.getCourseById(courseId)
    suspend fun getCoursesByTrade(trade: String): List<Course> = courseDao.getCoursesByTrade(trade)

    suspend fun getFilteredCourses(filter: CourseFilter): List<Course> {
        var courses = courseDao.getFilteredCourses(
            trade = filter.tradeCategories.firstOrNull(),
            jobGuarantee = if (filter.jobGuaranteeOnly) true else null,
            durationType = filter.durationType.takeUnless { it == "All" },
            query = filter.query
        )
        filter.startDateFrom?.let { from -> courses = courses.filter { it.startDate >= from } }
        filter.startDateTo?.let { to -> courses = courses.filter { it.startDate <= to } }
        if (filter.availableSeatsOnly) courses = courses.filter { it.seatsAvailable > 0 }
        val location = locationHelper.getCurrentLocation()
        if (location != null && filter.maxDistance < 100) {
            courses = courses.filter {
                calculateDistance(location.latitude, location.longitude, it.centerLatitude, it.centerLongitude) <= filter.maxDistance
            }
        }
        return courses
    }

    suspend fun getDashboardStats(): DashboardStats = DashboardStats(
        totalCourses = courseDao.getActiveCourseCount(),
        myApplications = applicationDao.getApplicationCount(),
        nearbyCenters = centerDao.getAllCenters().size,
        favorites = favoriteTradeDao.getFavoriteCount()
    )

    fun calculateDistance(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val radius = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
            sin(dLon / 2) * sin(dLon / 2)
        return radius * 2 * atan2(sqrt(a), sqrt(1 - a))
    }
}

class SkillCenterRepository @Inject constructor(private val dao: SkillCenterDao) {
    fun getAllCentersFlow(): Flow<List<SkillCenter>> = dao.getAllCentersFlow()
    suspend fun getAllCenters(): List<SkillCenter> = dao.getAllCenters()
    suspend fun searchCenters(query: String): List<SkillCenter> = if (query.isBlank()) dao.getAllCenters() else dao.searchCenters(query)
}

class ApplicationRepository @Inject constructor(private val dao: ApplicationDao) {
    fun getAllApplicationsFlow(): Flow<List<Application>> = dao.getAllApplicationsFlow()
    fun getApplicationsByStatus(status: String): Flow<List<Application>> = dao.getApplicationsByStatus(status)
    suspend fun getApplicationById(id: Long): Application? = dao.getApplicationById(id)
    suspend fun hasAppliedForCourse(courseId: Long): Boolean = dao.hasAppliedForCourse(courseId)
    suspend fun insertApplication(application: Application): Long = dao.insertApplication(application)
    suspend fun deleteApplication(application: Application) = dao.deleteApplication(application)
}

class UserProfileRepository @Inject constructor(private val dao: UserProfileDao) {
    fun getProfileFlow(): Flow<UserProfile?> = dao.getProfileFlow()
    suspend fun getProfile(): UserProfile? = dao.getProfile()
    suspend fun save(profile: UserProfile) = dao.upsert(profile.copy(updatedAt = System.currentTimeMillis()))
}

class FavoriteTradeRepository @Inject constructor(private val dao: FavoriteTradeDao) {
    fun getAllFavoriteTradesFlow(): Flow<List<FavoriteTrade>> = dao.getAllFavoriteTradesFlow()
    suspend fun add(trade: String) = dao.insertFavoriteTrade(FavoriteTrade(tradeName = trade))
    suspend fun delete(trade: FavoriteTrade) = dao.deleteFavoriteTrade(trade)
    suspend fun setEnabled(id: Long, enabled: Boolean) = dao.updateNotificationStatus(id, enabled)
}

class SuccessStoryRepository @Inject constructor(private val dao: SuccessStoryDao) {
    fun getAllSuccessStoriesFlow(): Flow<List<SuccessStory>> = dao.getAllSuccessStoriesFlow()
    suspend fun getStoryById(storyId: Long): SuccessStory? = dao.getStoryById(storyId)
    suspend fun like(storyId: Long) = dao.incrementLikes(storyId)
}

class ImageStore @Inject constructor(@ApplicationContext private val context: Context) {
    fun compressAndSave(uri: Uri): String {
        val bitmap = context.contentResolver.openInputStream(uri).use { input ->
            BitmapFactory.decodeStream(input)
        } ?: error("Unable to decode image")
        val maxSide = 1080
        val scale = minOf(1f, maxSide.toFloat() / maxOf(bitmap.width, bitmap.height))
        val scaled = if (scale < 1f) {
            Bitmap.createScaledBitmap(bitmap, (bitmap.width * scale).toInt(), (bitmap.height * scale).toInt(), true)
        } else bitmap
        val dir = File(context.filesDir, "profile_images").apply { mkdirs() }
        val file = File(dir, "profile_${System.currentTimeMillis()}.jpg")
        FileOutputStream(file).use { output -> scaled.compress(Bitmap.CompressFormat.JPEG, 82, output) }
        if (scaled !== bitmap) scaled.recycle()
        bitmap.recycle()
        return file.absolutePath
    }
}

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides @Singleton fun database(@ApplicationContext context: Context): NammaSkillDatabase =
        NammaSkillDatabase.create(context)

    @Provides fun courseDao(db: NammaSkillDatabase): CourseDao = db.courseDao()
    @Provides fun centerDao(db: NammaSkillDatabase): SkillCenterDao = db.skillCenterDao()
    @Provides fun applicationDao(db: NammaSkillDatabase): ApplicationDao = db.applicationDao()
    @Provides fun profileDao(db: NammaSkillDatabase): UserProfileDao = db.userProfileDao()
    @Provides fun favoriteDao(db: NammaSkillDatabase): FavoriteTradeDao = db.favoriteTradeDao()
    @Provides fun storyDao(db: NammaSkillDatabase): SuccessStoryDao = db.successStoryDao()
}

class CourseAlertWorker(
    private val context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val db = NammaSkillDatabase.create(context)
        val favoriteTradeDao = db.favoriteTradeDao()
        val courseDao = db.courseDao()
        val since = System.currentTimeMillis() - 12 * 60 * 60 * 1000
        favoriteTradeDao.getTradesWithNotificationsEnabled().forEach { favorite ->
            courseDao.getNewCoursesForTrade(favorite.tradeName, since).forEach { notifyCourse(it, favorite.tradeName) }
        }
        return Result.success()
    }

    private fun notifyCourse(course: Course, trade: String) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            manager.createNotificationChannel(NotificationChannel("course_alerts", "Course Alerts", NotificationManager.IMPORTANCE_HIGH))
        }
        val intent = Intent(context, MainActivity::class.java).putExtra("courseId", course.id)
        val pendingIntent = PendingIntent.getActivity(context, course.id.toInt(), intent, PendingIntent.FLAG_IMMUTABLE)
        val notification = NotificationCompat.Builder(context, "course_alerts")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("New $trade course available")
            .setContentText("${course.courseName} at ${course.centerName}")
            .setStyle(NotificationCompat.BigTextStyle().bigText("${course.courseName} is starting soon at ${course.centerName}. Apply before the deadline."))
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()
        manager.notify(course.id.toInt(), notification)
    }
}
