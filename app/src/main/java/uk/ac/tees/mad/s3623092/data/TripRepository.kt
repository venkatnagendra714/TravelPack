package uk.ac.tees.mad.s3623092.data

import kotlinx.coroutines.flow.Flow

class TripRepository(
    private val tripDao: TripDao,
    private val tripAttachmentDao: TripAttachmentDao,
    private val checklistItemDao: ChecklistItemDao
) {
    val allTrips: Flow<List<TripEntity>> =
        tripDao.getAllTrips()

    suspend fun insertTrip(
        trip: TripEntity
    ): Long {
        return tripDao.insertTrip(
            trip
        )
    }

    suspend fun updateTrip(
        trip: TripEntity
    ) {
        tripDao.updateTrip(
            trip
        )
    }

    suspend fun deleteTrip(
        trip: TripEntity
    ) {
        tripAttachmentDao.deleteAttachmentsForTrip(
            trip.id
        )

        tripDao.deleteTrip(
            trip
        )
    }

    fun getAttachmentsForTrip(
        tripId: Long
    ): Flow<List<TripAttachmentEntity>> {
        return tripAttachmentDao.getAttachmentsForTrip(
            tripId
        )
    }

    suspend fun getAttachmentsForTripOnce(
        tripId: Long
    ): List<TripAttachmentEntity> {
        return tripAttachmentDao.getAttachmentsForTripOnce(
            tripId
        )
    }

    suspend fun insertAttachments(
        attachments: List<TripAttachmentEntity>
    ) {
        if (attachments.isEmpty()) {
            return
        }

        tripAttachmentDao.insertAttachments(
            attachments
        )
    }

    suspend fun deleteAttachment(
        attachment: TripAttachmentEntity
    ) {
        tripAttachmentDao.deleteAttachment(
            attachment
        )
    }

    fun getChecklistForTrip(
        tripId: Long
    ): Flow<List<ChecklistItemEntity>> {
        return checklistItemDao.getChecklistForTrip(
            tripId
        )
    }

    suspend fun insertChecklistItem(
        item: ChecklistItemEntity
    ): Long {
        return checklistItemDao.insertChecklistItem(
            item
        )
    }

    suspend fun insertChecklistItems(
        items: List<ChecklistItemEntity>
    ) {
        if (items.isEmpty()) {
            return
        }

        checklistItemDao.insertChecklistItems(
            items
        )
    }

    suspend fun updateChecklistItem(
        item: ChecklistItemEntity
    ) {
        checklistItemDao.updateChecklistItem(
            item
        )
    }

    suspend fun deleteChecklistItem(
        item: ChecklistItemEntity
    ) {
        checklistItemDao.deleteChecklistItem(
            item
        )
    }
}