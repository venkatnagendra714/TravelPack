package uk.ac.tees.mad.s3623092.ui.tabs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import uk.ac.tees.mad.s3623092.ui.components.TripCard
import uk.ac.tees.mad.s3623092.ui.model.TripUiModel
import uk.ac.tees.mad.s3623092.ui.theme.TravelPackTheme
import uk.ac.tees.mad.s3623092.util.TripDateUtils

@Composable
fun OverviewTab(
    trips: List<TripUiModel>,
    selectedTripId: Long?,
    onTripSelected: (TripUiModel) -> Unit,
    onAddTrip: () -> Unit,
    onManageTrips: () -> Unit,
    modifier: Modifier = Modifier
) {
    val sortedTrips = remember(trips) {
        trips.sortedWith { first, second ->
            TripDateUtils.compareDates(
                first.startDate,
                second.startDate
            )
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Trip overview",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )

        if (sortedTrips.isEmpty()) {
            EmptyTripContent(
                onAddTrip = onAddTrip
            )
        } else {
            Text(
                text = "Upcoming trips",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            sortedTrips.forEach { trip ->
                TripCard(
                    trip = trip,
                    selected = trip.id == selectedTripId,
                    onClick = {
                        onTripSelected(trip)
                    }
                )
            }

            OutlinedButton(
                onClick = onManageTrips,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Manage trips")
            }

            Button(
                onClick = onAddTrip,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Add another trip")
            }
        }
    }
}

@Composable
private fun EmptyTripContent(
    onAddTrip: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "No trips added yet",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Add your first trip to organise your travel details."
            )

            Button(
                onClick = onAddTrip,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Add your first trip")
            }
        }
    }
}

@Preview(
    showBackground = true,
    showSystemUi = true,
    widthDp = 400,
    heightDp = 800
)
@Composable
private fun OverviewTabPreview() {
    val sampleTrips = listOf(
        TripUiModel(
            id = 1L,
            name = "Scotland Trip",
            fromLocation = "Middlesbrough, UK",
            toLocation = "Edinburgh, UK",
            startDate = "2026-12-30",
            endDate = "2027-01-05",
            notes = "Christmas holiday"
        ),
        TripUiModel(
            id = 2L,
            name = "Business Trip",
            fromLocation = "Middlesbrough, UK",
            toLocation = "London, UK",
            startDate = "2027-01-06",
            endDate = "2027-01-08",
            notes = "Important meeting"
        )
    )

    TravelPackTheme {
        OverviewTab(
            trips = sampleTrips,
            selectedTripId = 1L,
            onTripSelected = {},
            onAddTrip = {},
            onManageTrips = {}
        )
    }
}