package uk.ac.tees.mad.s3623092.util

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.location.Location
import androidx.core.content.ContextCompat
import com.google.android.gms.location.CurrentLocationRequest
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale

object LocationUtils {

    fun hasLocationPermission(context: Context): Boolean {
        val finePermission =
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED

        val coarsePermission =
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED

        return finePermission || coarsePermission
    }

    fun getCurrentLocation(
        context: Context,
        locationClient: FusedLocationProviderClient,
        onSuccess: (Location) -> Unit,
        onError: () -> Unit
    ) {
        if (!hasLocationPermission(context)) {
            onError()
            return
        }

        try {
            val cancellationTokenSource =
                CancellationTokenSource()

            val request =
                CurrentLocationRequest.Builder()
                    .setPriority(
                        Priority.PRIORITY_HIGH_ACCURACY
                    )
                    .setMaxUpdateAgeMillis(0L)
                    .build()

            locationClient.getCurrentLocation(
                request,
                cancellationTokenSource.token
            ).addOnSuccessListener { freshLocation ->
                if (freshLocation != null) {
                    onSuccess(freshLocation)
                } else {
                    locationClient.lastLocation
                        .addOnSuccessListener { lastLocation ->
                            if (lastLocation != null) {
                                onSuccess(lastLocation)
                            } else {
                                onError()
                            }
                        }
                        .addOnFailureListener {
                            onError()
                        }
                }
            }.addOnFailureListener {
                locationClient.lastLocation
                    .addOnSuccessListener { lastLocation ->
                        if (lastLocation != null) {
                            onSuccess(lastLocation)
                        } else {
                            onError()
                        }
                    }
                    .addOnFailureListener {
                        onError()
                    }
            }
        } catch (_: SecurityException) {
            onError()
        } catch (_: Exception) {
            onError()
        }
    }

    suspend fun getAddressFromLocation(
        context: Context,
        location: Location
    ): String? {
        return withContext(Dispatchers.IO) {
            try {
                if (!Geocoder.isPresent()) {
                    return@withContext null
                }

                val geocoder = Geocoder(
                    context,
                    Locale.getDefault()
                )

                @Suppress("DEPRECATION")
                val addresses: List<Address>? =
                    geocoder.getFromLocation(
                        location.latitude,
                        location.longitude,
                        1
                    )

                val address =
                    addresses?.firstOrNull()
                        ?: return@withContext null

                val fullAddress =
                    address.getAddressLine(0)
                        .orEmpty()
                        .trim()

                if (fullAddress.isNotBlank()) {
                    return@withContext fullAddress
                }

                val parts = listOfNotNull(
                    address.subLocality,
                    address.locality,
                    address.subAdminArea,
                    address.adminArea,
                    address.countryName
                ).filter {
                    it.isNotBlank()
                }

                parts.joinToString(", ")
            } catch (_: Exception) {
                null
            }
        }
    }

    fun formatCoordinates(
        location: Location
    ): String {
        return String.format(
            Locale.UK,
            "%.5f, %.5f",
            location.latitude,
            location.longitude
        )
    }
}