package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.MetronomeEngine
import com.example.data.AcademyRepository
import com.example.data.Course
import com.example.data.CourseCategory
import com.example.data.DemoCatalog
import com.example.data.DemoNotification
import com.example.data.LiveClassItem
import com.example.data.MembershipTier
import com.example.data.PracticeSessionItem
import com.example.data.SkillLevel
import com.example.data.UserProfileDoc
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AcademyUiState(
    val userId: String? = null,
    val userEmail: String? = null,
    val userDisplayName: String = "Guest Guitarist",
    val isVerifiedAdmin: Boolean = false,
    val isDemoAdminPreview: Boolean = false,
    val previewTier: MembershipTier = MembershipTier.BASIC,
    val profile: UserProfileDoc? = null,
    val completedLessonIds: Set<String> = emptySet(),
    val cloudCourses: List<Course> = emptyList(),
    val localAdminCourses: List<Course> = emptyList(),
    val cloudLiveClasses: List<LiveClassItem> = emptyList(),
    val localAdminLiveClasses: List<LiveClassItem> = emptyList(),
    val reservedClassIds: Set<String> = emptySet(),
    val demoSessions: List<PracticeSessionItem> = DemoCatalog.initialDemoSessions,
    val cloudSessions: List<PracticeSessionItem> = emptyList(),
    val notifications: List<DemoNotification> = DemoCatalog.sampleNotifications,
    // Admin editable site settings (local preview unless backend settings endpoint configured)
    val heroHeading: String = "MASTER THE GUITAR. UNLEASH YOUR SOUND.",
    val heroSubtitle: String = "From your first acoustic chord to electrifying guitar solos, discover the musician within you.",
    val instructorName: String = DemoCatalog.DEFAULT_INSTRUCTOR,
    val instructorBio: String = "Dedicated studio guitarist and educator helping acoustic and electric players build musical confidence, clean technique, and expressive phrasing. Replace this bio with your verified artist story inside the Admin Console.",
    val supremeLiveDuration: String = DemoCatalog.DEFAULT_SUPREME_LIVE_DURATION,
    // Metronome
    val metronomePlaying: Boolean = false,
    val bpm: Int = 92,
    val beatsPerMeasure: Int = 4,
    val currentBeat: Int = 0,
    // Timer
    val timerRunning: Boolean = false,
    val timerElapsedSeconds: Int = 0,
    val timerFocusArea: String = "Chords & Rhythm",
    // Feedback banner
    val statusBanner: String? = null,
    val errorBanner: String? = null
) {
    val isSignedIn: Boolean get() = !userId.isNullOrBlank()
    val allCourses: List<Course> get() = DemoCatalog.sampleCourses + cloudCourses + localAdminCourses
    val allLiveClasses: List<LiveClassItem> get() = DemoCatalog.sampleLiveClasses + cloudLiveClasses + localAdminLiveClasses
    val allPracticeSessions: List<PracticeSessionItem> get() = cloudSessions + demoSessions
    val weeklyGoalMinutes: Int get() = (profile?.practiceGoalMinutes ?: 180L).toInt().coerceAtLeast(10)
    val totalPracticeMinutes: Int get() = allPracticeSessions.sumOf { it.durationSeconds } / 60
    val effectiveAdminView: Boolean get() = isVerifiedAdmin || isDemoAdminPreview
}

class AcademyViewModel(
    private val repository: AcademyRepository,
    private val currentUserId: String?,
    private val currentUserEmail: String?,
    private val currentUserName: String?
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        AcademyUiState(
            userId = currentUserId,
            userEmail = currentUserEmail,
            userDisplayName = currentUserName?.takeIf { it.isNotBlank() } ?: "Guest Guitarist"
        )
    )
    val uiState: StateFlow<AcademyUiState> = _uiState.asStateFlow()

    private val metronomeEngine = MetronomeEngine()
    private var metronomeJob: Job? = null
    private var timerJob: Job? = null

    init {
        if (!currentUserId.isNullOrBlank()) {
            startAuthenticatedListeners(currentUserId)
        }
    }

    private fun startAuthenticatedListeners(uid: String) {
        viewModelScope.launch {
            val admin = repository.checkAdminStatus(uid)
            _uiState.update { it.copy(isVerifiedAdmin = admin) }
        }

        viewModelScope.launch {
            repository.observeProfile(uid)
                .catch { e -> handleStreamError("profile", e) }
                .collect { doc ->
                    if (doc != null) {
                        _uiState.update {
                            it.copy(
                                profile = doc,
                                userDisplayName = doc.displayName.ifBlank { it.userDisplayName }
                            )
                        }
                    } else {
                        repository.ensureOrUpdateProfile(
                            displayName = currentUserName?.ifBlank { "Guitarist" } ?: "Guitarist",
                            email = currentUserEmail,
                            bio = "Exploring acoustic & electric guitar in Guitarverse Academy.",
                            skillLevel = SkillLevel.BEGINNER,
                            practiceGoalMinutes = 180
                        )
                    }
                }
        }

        viewModelScope.launch {
            repository.observeLessonProgress(uid)
                .catch { e -> handleStreamError("lessonProgress", e) }
                .collect { progressMap ->
                    val completed = progressMap.filterValues { it }.keys
                    _uiState.update { it.copy(completedLessonIds = completed) }
                }
        }

        viewModelScope.launch {
            repository.observePracticeSessions(uid)
                .catch { e -> handleStreamError("practiceSessions", e) }
                .collect { docs ->
                    val items = docs.map { d ->
                        PracticeSessionItem(
                            id = d.id,
                            focusArea = d.focusArea,
                            durationSeconds = d.durationSeconds.toInt(),
                            bpm = d.bpm.toInt(),
                            notes = d.notes,
                            timestampLabel = "Synced to cloud",
                            syncedToCloud = true
                        )
                    }
                    _uiState.update { it.copy(cloudSessions = items) }
                }
        }

        viewModelScope.launch {
            repository.observeReservations(uid)
                .catch { e -> handleStreamError("reservations", e) }
                .collect { docs ->
                    val reserved = docs.filter { it.status == "RESERVED" }.map { it.classId }.toSet()
                    _uiState.update { it.copy(reservedClassIds = reserved) }
                }
        }

        viewModelScope.launch {
            repository.observePublishedCourses(uid)
                .catch { e -> handleStreamError("courses", e) }
                .collect { docs ->
                    val mapped = docs.map { d ->
                        Course(
                            id = d.id,
                            title = d.title,
                            description = d.description,
                            category = CourseCategory.entries.firstOrNull { it.name == d.category } ?: CourseCategory.ELECTRIC,
                            difficulty = SkillLevel.fromRaw(d.difficulty),
                            instructor = _uiState.value.instructorName,
                            requiredTier = MembershipTier.fromRaw(d.requiredTier),
                            durationLabel = d.durationLabel,
                            isAcousticArt = d.category == "ACOUSTIC",
                            modules = emptyList(),
                            published = d.published,
                            isCustomAdmin = true
                        )
                    }
                    _uiState.update { it.copy(cloudCourses = mapped) }
                }
        }

        viewModelScope.launch {
            repository.observePublishedLiveClasses(uid)
                .catch { e -> handleStreamError("liveClasses", e) }
                .collect { docs ->
                    val mapped = docs.map { d ->
                        LiveClassItem(
                            id = d.id,
                            title = d.title,
                            instructor = d.instructor,
                            category = "Live Workshop",
                            scheduledLabel = d.scheduledLabel,
                            durationMinutes = d.durationMinutes.toInt(),
                            eligibleTier = MembershipTier.fromRaw(d.eligibleTier),
                            maxSeats = d.maxSeats.toInt(),
                            bookedSeats = 0,
                            status = d.status,
                            published = d.published,
                            isCustomAdmin = true
                        )
                    }
                    _uiState.update { it.copy(cloudLiveClasses = mapped) }
                }
        }
    }

    private fun handleStreamError(stream: String, error: Throwable) {
        val fsError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (fsError == null && error is CancellationException) throw error
        Log.w(TAG, "Stream error on $stream", fsError ?: error)
        _uiState.update {
            it.copy(errorBanner = "Sync issue on $stream: ${(fsError ?: error).localizedMessage ?: "Permission or network error"}")
        }
    }

    fun clearBanners() {
        _uiState.update { it.copy(statusBanner = null, errorBanner = null) }
    }

    fun showStatus(msg: String) {
        _uiState.update { it.copy(statusBanner = msg, errorBanner = null) }
    }

    fun showError(msg: String) {
        _uiState.update { it.copy(errorBanner = msg, statusBanner = null) }
    }

    fun selectDemoPreviewTier(tier: MembershipTier) {
        _uiState.update {
            it.copy(
                previewTier = tier,
                statusBanner = "DEMO MODE: Previewing ${tier.displayName} curriculum & access rules (no real billing processed)."
            )
        }
    }

    fun toggleDemoAdminPreview(enabled: Boolean) {
        _uiState.update {
            it.copy(
                isDemoAdminPreview = enabled,
                statusBanner = if (enabled) "DEMO ADMIN PREVIEW enabled (local only — server writes require verified admin role)." else "Exited Demo Admin preview."
            )
        }
    }

    fun toggleLessonComplete(lessonId: String, courseId: String) {
        val state = _uiState.value
        val newCompleted = lessonId !in state.completedLessonIds
        _uiState.update {
            val next = if (newCompleted) it.completedLessonIds + lessonId else it.completedLessonIds - lessonId
            it.copy(completedLessonIds = next)
        }
        if (state.isSignedIn) {
            viewModelScope.launch {
                val result = repository.setLessonCompleted(lessonId, courseId, newCompleted)
                if (result.isFailure) {
                    showError("Couldn't sync progress to Firestore: ${result.exceptionOrNull()?.localizedMessage}")
                }
            }
        }
    }

    fun toggleReservation(classItem: LiveClassItem) {
        val state = _uiState.value
        val tier = state.previewTier
        if (tier.liveClassesPerWeek == 0) {
            showError("Live classes require NOBEL (2/week) or SUPREME (3/week). Switch Demo Preview tier or upgrade when payments go live.")
            return
        }
        if (classItem.eligibleTier == MembershipTier.SUPREME && tier != MembershipTier.SUPREME) {
            showError("This masterclass is exclusive to SUPREME members.")
            return
        }
        val alreadyBooked = classItem.id in state.reservedClassIds
        if (!alreadyBooked && classItem.bookedSeats >= classItem.maxSeats) {
            showError("This live session has reached its maximum seat limit.")
            return
        }

        val nextStatus = if (alreadyBooked) "CANCELLED" else "RESERVED"
        _uiState.update {
            val updated = if (alreadyBooked) it.reservedClassIds - classItem.id else it.reservedClassIds + classItem.id
            val note = DemoNotification(
                id = "res_${System.currentTimeMillis()}",
                title = if (alreadyBooked) "Reservation Cancelled (Demo)" else "Seat Reserved (Demo)",
                message = "${classItem.title} · ${classItem.scheduledLabel}. Email delivery unavailable in Demo Mode.",
                channel = "In-App Only",
                timeLabel = "Just now"
            )
            it.copy(
                reservedClassIds = updated,
                notifications = listOf(note) + it.notifications,
                statusBanner = if (alreadyBooked) "Cancelled demo seat for ${classItem.title}." else "Demo seat reserved for ${classItem.title} (no live meeting link issued)."
            )
        }

        if (state.isSignedIn) {
            viewModelScope.launch {
                val res = repository.saveReservation(classItem, nextStatus)
                if (res.isFailure) {
                    showError("Reservation sync failed: ${res.exceptionOrNull()?.localizedMessage}")
                }
            }
        }
    }

    fun updateProfile(displayName: String, bio: String, skillLevel: SkillLevel, goalMinutes: Int) {
        val state = _uiState.value
        if (!state.isSignedIn) {
            _uiState.update {
                it.copy(
                    userDisplayName = displayName.ifBlank { "Guest Guitarist" },
                    statusBanner = "Updated local Demo Mode profile. Sign in with Google to save to Firestore."
                )
            }
            return
        }
        viewModelScope.launch {
            val res = repository.ensureOrUpdateProfile(displayName, state.userEmail, bio, skillLevel, goalMinutes)
            if (res.isSuccess) {
                showStatus("Profile saved to Firestore.")
            } else {
                showError("Failed to save profile: ${res.exceptionOrNull()?.localizedMessage}")
            }
        }
    }

    fun submitContact(name: String, email: String, subject: String, message: String, onDone: () -> Unit) {
        if (name.isBlank() || email.isBlank() || !email.contains("@") || subject.isBlank() || message.trim().length < 5) {
            showError("Please complete all fields with a valid email and message (5+ chars).")
            return
        }
        if (!_uiState.value.isSignedIn) {
            showStatus("Demo Mode: Inquiry validated locally. Sign in with Google to store it in Firestore (email delivery not configured).")
            onDone()
            return
        }
        viewModelScope.launch {
            val res = repository.submitContactInquiry(name, email, subject, message)
            if (res.isSuccess) {
                showStatus("Inquiry saved securely to Firestore (email notification provider not configured).")
                onDone()
            } else {
                showError("Could not submit inquiry: ${res.exceptionOrNull()?.localizedMessage}")
            }
        }
    }

    // Admin actions
    fun addCourse(
        title: String,
        description: String,
        category: CourseCategory,
        difficulty: SkillLevel,
        requiredTier: MembershipTier,
        durationLabel: String
    ) {
        if (title.trim().length < 2 || description.trim().length < 5) {
            showError("Enter a valid course title and description.")
            return
        }
        val state = _uiState.value
        if (state.isVerifiedAdmin) {
            viewModelScope.launch {
                val res = repository.createCourseAsAdmin(title, description, category, difficulty, requiredTier, durationLabel, true)
                if (res.isSuccess) showStatus("Course published to Firestore.")
                else showError("Admin course write failed: ${res.exceptionOrNull()?.localizedMessage}")
            }
        } else {
            val localCourse = Course(
                id = "demo_course_${System.currentTimeMillis()}",
                title = title.trim(),
                description = description.trim(),
                category = if (category == CourseCategory.ALL) CourseCategory.ELECTRIC else category,
                difficulty = difficulty,
                instructor = state.instructorName,
                requiredTier = requiredTier,
                durationLabel = durationLabel.ifBlank { "2h 00m" },
                isAcousticArt = category == CourseCategory.ACOUSTIC,
                modules = emptyList(),
                published = true,
                isCustomAdmin = true
            )
            _uiState.update {
                it.copy(
                    localAdminCourses = listOf(localCourse) + it.localAdminCourses,
                    statusBanner = "Demo Admin: Course added locally (not persisted to server)."
                )
            }
        }
    }

    fun deleteCourse(course: Course) {
        val state = _uiState.value
        if (course.isCustomAdmin && state.isVerifiedAdmin && !course.id.startsWith("demo_course_")) {
            viewModelScope.launch {
                val res = repository.deleteCourseAsAdmin(course.id)
                if (res.isSuccess) showStatus("Course deleted from Firestore.")
                else showError("Delete failed: ${res.exceptionOrNull()?.localizedMessage}")
            }
        } else {
            _uiState.update {
                it.copy(
                    localAdminCourses = it.localAdminCourses.filterNot { c -> c.id == course.id },
                    statusBanner = "Removed local demo course."
                )
            }
        }
    }

    fun addLiveClass(
        title: String,
        scheduledLabel: String,
        durationMinutes: Int,
        eligibleTier: MembershipTier,
        maxSeats: Int
    ) {
        if (title.trim().length < 2 || scheduledLabel.trim().length < 2) {
            showError("Enter class title and schedule time.")
            return
        }
        val state = _uiState.value
        if (state.isVerifiedAdmin) {
            viewModelScope.launch {
                val res = repository.createLiveClassAsAdmin(
                    title,
                    state.instructorName,
                    scheduledLabel,
                    durationMinutes,
                    eligibleTier,
                    maxSeats
                )
                if (res.isSuccess) showStatus("Live class scheduled in Firestore.")
                else showError("Schedule failed: ${res.exceptionOrNull()?.localizedMessage}")
            }
        } else {
            val localClass = LiveClassItem(
                id = "demo_live_${System.currentTimeMillis()}",
                title = title.trim(),
                instructor = state.instructorName,
                category = "Live Class (Demo)",
                scheduledLabel = scheduledLabel.trim(),
                durationMinutes = durationMinutes.coerceIn(15, 240),
                eligibleTier = if (eligibleTier == MembershipTier.SUPREME) MembershipTier.SUPREME else MembershipTier.NOBEL,
                maxSeats = maxSeats.coerceIn(1, 500),
                bookedSeats = 0,
                isCustomAdmin = true
            )
            _uiState.update {
                it.copy(
                    localAdminLiveClasses = listOf(localClass) + it.localAdminLiveClasses,
                    statusBanner = "Demo Admin: Live class added locally (not persisted to server)."
                )
            }
        }
    }

    fun updateSiteSettings(
        heroHeading: String,
        heroSubtitle: String,
        instructorName: String,
        instructorBio: String,
        supremeLiveDuration: String
    ) {
        _uiState.update {
            it.copy(
                heroHeading = heroHeading.ifBlank { it.heroHeading },
                heroSubtitle = heroSubtitle.ifBlank { it.heroSubtitle },
                instructorName = instructorName.ifBlank { it.instructorName },
                instructorBio = instructorBio.ifBlank { it.instructorBio },
                supremeLiveDuration = supremeLiveDuration.ifBlank { DemoCatalog.DEFAULT_SUPREME_LIVE_DURATION },
                statusBanner = "Site settings updated in current session preview."
            )
        }
    }

    // Metronome controls
    fun setBpm(bpm: Int) {
        _uiState.update { it.copy(bpm = bpm.coerceIn(40, 220)) }
    }

    fun setBeatsPerMeasure(beats: Int) {
        _uiState.update { it.copy(beatsPerMeasure = beats, currentBeat = 0) }
    }

    fun toggleMetronome() {
        if (_uiState.value.metronomePlaying) {
            stopMetronome()
        } else {
            startMetronome()
        }
    }

    private fun startMetronome() {
        metronomeJob?.cancel()
        _uiState.update { it.copy(metronomePlaying = true, currentBeat = 0) }
        metronomeJob = viewModelScope.launch(Dispatchers.Default) {
            var beat = 0
            while (true) {
                val snap = _uiState.value
                val beatsCount = snap.beatsPerMeasure.coerceAtLeast(1)
                val beatIndex = beat % beatsCount
                _uiState.update { it.copy(currentBeat = beatIndex) }
                metronomeEngine.playBeat(isAccent = beatIndex == 0)
                val intervalMs = (60_000L / snap.bpm.coerceIn(40, 220))
                delay(intervalMs)
                beat++
            }
        }
    }

    private fun stopMetronome() {
        metronomeJob?.cancel()
        metronomeJob = null
        _uiState.update { it.copy(metronomePlaying = false, currentBeat = 0) }
    }

    // Practice timer controls
    fun setTimerFocus(focus: String) {
        _uiState.update { it.copy(timerFocusArea = focus) }
    }

    fun toggleTimer() {
        if (_uiState.value.timerRunning) {
            timerJob?.cancel()
            timerJob = null
            _uiState.update { it.copy(timerRunning = false) }
        } else {
            _uiState.update { it.copy(timerRunning = true) }
            timerJob = viewModelScope.launch {
                while (true) {
                    delay(1000L)
                    _uiState.update { it.copy(timerElapsedSeconds = it.timerElapsedSeconds + 1) }
                }
            }
        }
    }

    fun resetTimer() {
        timerJob?.cancel()
        timerJob = null
        _uiState.update { it.copy(timerRunning = false, timerElapsedSeconds = 0) }
    }

    fun saveTimerSession(notes: String) {
        val state = _uiState.value
        val seconds = state.timerElapsedSeconds.coerceAtLeast(1)
        if (state.timerElapsedSeconds == 0) {
            showError("Start the practice timer before saving a session.")
            return
        }
        resetTimer()
        if (state.isSignedIn) {
            viewModelScope.launch {
                val res = repository.logPracticeSession(state.timerFocusArea, seconds, state.bpm, notes)
                if (res.isSuccess) showStatus("Practice session saved to Firestore!")
                else showError("Could not save session: ${res.exceptionOrNull()?.localizedMessage}")
            }
        } else {
            val item = PracticeSessionItem(
                id = "demo_s_${System.currentTimeMillis()}",
                focusArea = state.timerFocusArea,
                durationSeconds = seconds,
                bpm = state.bpm,
                notes = notes.ifBlank { "Practice session" },
                timestampLabel = "Local Demo Log",
                syncedToCloud = false
            )
            _uiState.update {
                it.copy(
                    demoSessions = listOf(item) + it.demoSessions,
                    statusBanner = "Saved to Demo Mode practice history. Sign in with Google to sync."
                )
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        stopMetronome()
        timerJob?.cancel()
    }

    private companion object {
        const val TAG = "AcademyVM"
    }
}
