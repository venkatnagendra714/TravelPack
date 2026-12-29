package uk.ac.tees.mad.s3623092.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import uk.ac.tees.mad.s3623092.data.ChecklistItemEntity
import uk.ac.tees.mad.s3623092.data.TravelPackDatabase
import uk.ac.tees.mad.s3623092.data.TripAttachmentEntity
import uk.ac.tees.mad.s3623092.data.TripEntity
import uk.ac.tees.mad.s3623092.data.TripRepository
import uk.ac.tees.mad.s3623092.notifications.TripNotificationScheduler
import uk.ac.tees.mad.s3623092.util.TripFileUtils

class TripViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val database =
        TravelPackDatabase.getDatabase(application)

    private val repository =
        TripRepository(
            tripDao = database.tripDao(),
            tripAttachmentDao = database.tripAttachmentDao(),
            checklistItemDao = database.checklistItemDao()
        )

    private val appContext =
        application.applicationContext

    val trips: StateFlow<List<TripEntity>> =
        repository.allTrips.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(
                5_000
            ),
            initialValue = emptyList()
        )

    fun saveTripWithAttachmentsAndChecklist(
        trip: TripEntity,
        attachments: List<TripAttachmentEntity>,
        checklistItems: List<ChecklistItemEntity>,
        onComplete: (Boolean) -> Unit = {}
    ) {
        viewModelScope.launch {
            var savedAttachments =
                emptyList<TripAttachmentEntity>()

            val success =
                try {
                    val tripId =
                        repository.insertTrip(trip)

                    savedAttachments =
                        attachments.map { attachment ->
                            attachment.copy(
                                tripId = tripId
                            )
                        }

                    repository.insertAttachments(
                        savedAttachments
                    )

                    val cleanedChecklistItems =
                        checklistItems
                            .filter { item ->
                                item.title.trim().isNotEmpty()
                            }
                            .map { item ->
                                item.copy(
                                    id = 0L,
                                    tripId = tripId,
                                    title = item.title.trim(),
                                    isCompleted = false
                                )
                            }

                    repository.insertChecklistItems(
                        cleanedChecklistItems
                    )

                    TripNotificationScheduler
                        .scheduleTripNotifications(
                            context = appContext,
                            tripId = tripId,
                            tripName = trip.name,
                            startDate = trip.startDate
                        )

                    true
                } catch (_: Exception) {
                    savedAttachments.forEach { attachment ->
                        TripFileUtils.deleteStoredFile(
                            context = appContext,
                            uriString = attachment.uri
                        )
                    }

                    false
                }

            onComplete(success)
        }
    }

    fun updateTrip(
        trip: TripEntity,
        onComplete: (Boolean) -> Unit = {}
    ) {
        viewModelScope.launch {
            val success =
                try {
                    repository.updateTrip(trip)

                    TripNotificationScheduler
                        .cancelTripNotifications(
                            context = appContext,
                            tripId = trip.id
                        )

                    TripNotificationScheduler
                        .scheduleTripNotifications(
                            context = appContext,
                            tripId = trip.id,
                            tripName = trip.name,
                            startDate = trip.startDate
                        )

                    true
                } catch (_: Exception) {
                    false
                }

            onComplete(success)
        }
    }

    fun deleteTrip(
        trip: TripEntity,
        onComplete: (Boolean) -> Unit = {}
    ) {
        viewModelScope.launch {
            val success =
                try {
                    val attachments =
                        repository.getAttachmentsForTripOnce(
                            trip.id
                        )

                    TripNotificationScheduler
                        .cancelTripNotifications(
                            context = appContext,
                            tripId = trip.id
                        )

                    repository.deleteTrip(trip)

                    attachments.forEach { attachment ->
                        TripFileUtils.deleteStoredFile(
                            context = appContext,
                            uriString = attachment.uri
                        )
                    }

                    true
                } catch (_: Exception) {
                    false
                }

            onComplete(success)
        }
    }

    fun attachmentsForTrip(
        tripId: Long
    ): Flow<List<TripAttachmentEntity>> {
        return if (tripId == 0L) {
            emptyFlow()
        } else {
            repository.getAttachmentsForTrip(
                tripId
            )
        }
    }

    fun addAttachments(
        tripId: Long,
        attachments: List<TripAttachmentEntity>,
        onComplete: (Boolean) -> Unit = {}
    ) {
        if (
            tripId == 0L ||
            attachments.isEmpty()
        ) {
            onComplete(true)
            return
        }

        viewModelScope.launch {
            val tripAttachments =
                attachments.map { attachment ->
                    attachment.copy(
                        tripId = tripId
                    )
                }

            val success =
                try {
                    repository.insertAttachments(
                        tripAttachments
                    )

                    true
                } catch (_: Exception) {
                    tripAttachments.forEach { attachment ->
                        TripFileUtils.deleteStoredFile(
                            context = appContext,
                            uriString = attachment.uri
                        )
                    }

                    false
                }

            onComplete(success)
        }
    }

    fun deleteAttachment(
        attachment: TripAttachmentEntity,
        onComplete: (Boolean) -> Unit = {}
    ) {
        viewModelScope.launch {
            val success =
                try {
                    repository.deleteAttachment(
                        attachment
                    )

                    TripFileUtils.deleteStoredFile(
                        context = appContext,
                        uriString = attachment.uri
                    )

                    true
                } catch (_: Exception) {
                    false
                }

            onComplete(success)
        }
    }

    fun checklistForTrip(
        tripId: Long
    ): Flow<List<ChecklistItemEntity>> {
        return if (tripId == 0L) {
            emptyFlow()
        } else {
            repository.getChecklistForTrip(
                tripId
            )
        }
    }

    fun addChecklistItem(
        tripId: Long,
        title: String,
        onComplete: (Boolean) -> Unit = {}
    ) {
        val cleanTitle =
            title.trim()

        if (
            tripId == 0L ||
            cleanTitle.isBlank()
        ) {
            onComplete(false)
            return
        }

        viewModelScope.launch {
            val success =
                try {
                    repository.insertChecklistItem(
                        ChecklistItemEntity(
                            tripId = tripId,
                            title = cleanTitle,
                            isCompleted = false
                        )
                    )

                    true
                } catch (_: Exception) {
                    false
                }

            onComplete(success)
        }
    }

    fun updateChecklistItem(
        item: ChecklistItemEntity,
        onComplete: (Boolean) -> Unit = {}
    ) {
        viewModelScope.launch {
            val success =
                try {
                    repository.updateChecklistItem(
                        item
                    )

                    true
                } catch (_: Exception) {
                    false
                }

            onComplete(success)
        }
    }

    fun deleteChecklistItem(
        item: ChecklistItemEntity,
        onComplete: (Boolean) -> Unit = {}
    ) {
        viewModelScope.launch {
            val success =
                try {
                    repository.deleteChecklistItem(
                        item
                    )

                    true
                } catch (_: Exception) {
                    false
                }

            onComplete(success)
        }
    }
}