package uk.ac.tees.mad.s3623092.ui.screens

import android.net.Uri
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import uk.ac.tees.mad.s3623092.ui.model.AttachmentUiModel
import uk.ac.tees.mad.s3623092.ui.model.ChecklistUiModel
import uk.ac.tees.mad.s3623092.ui.model.TripUiModel
import uk.ac.tees.mad.s3623092.ui.tabs.ChecklistTab
import uk.ac.tees.mad.s3623092.ui.tabs.DocumentsTab
import uk.ac.tees.mad.s3623092.ui.tabs.OverviewTab
import uk.ac.tees.mad.s3623092.ui.tabs.WeatherTab
import uk.ac.tees.mad.s3623092.ui.theme.TravelPackTheme
import uk.ac.tees.mad.s3623092.weather.WeatherUiState

enum class DashboardTab {
    OVERVIEW,
    CHECKLIST,
    DOCUMENTS,
    WEATHER
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    trips: List<TripUiModel>,
    selectedTripId: Long?,
    selectedTab: DashboardTab,
    onTripSelected: (TripUiModel) -> Unit,
    onTabSelected: (DashboardTab) -> Unit,
    onAddTrip: () -> Unit,
    onManageTrips: () -> Unit,
    checklistItems: List<ChecklistUiModel>,
    newChecklistItemTitle: String,
    onNewChecklistItemTitleChange: (String) -> Unit,
    onAddChecklistItem: () -> Unit,
    onToggleChecklistItem: (ChecklistUiModel) -> Unit,
    onDeleteChecklistItem: (ChecklistUiModel) -> Unit,
    attachments: List<AttachmentUiModel>,
    onAttachmentsSelected: (List<Uri>) -> Unit,
    onOpenAttachment: (AttachmentUiModel) -> Unit,
    onDeleteAttachment: (AttachmentUiModel) -> Unit,
    weatherState: WeatherUiState,
    onRetryWeather: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tabs =
        listOf(
            DashboardTab.OVERVIEW,
            DashboardTab.CHECKLIST,
            DashboardTab.DOCUMENTS,
            DashboardTab.WEATHER
        )

    val selectedIndex =
        tabs.indexOf(selectedTab).coerceAtLeast(0)

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text("Trip Dashboard")
                },
                actions = {
                    TextButton(
                        onClick = onManageTrips
                    ) {
                        Text("Manage")
                    }

                    TextButton(
                        onClick = onAddTrip
                    ) {
                        Text("Add trip")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            PrimaryTabRow(
                selectedTabIndex = selectedIndex
            ) {
                tabs.forEach { tab ->
                    Tab(
                        selected = selectedTab == tab,
                        onClick = {
                            onTabSelected(tab)
                        },
                        text = {
                            Text(
                                text = tabTitle(tab)
                            )
                        }
                    )
                }
            }

            when (selectedTab) {
                DashboardTab.OVERVIEW -> {
                    OverviewTab(
                        trips = trips,
                        selectedTripId = selectedTripId,
                        onTripSelected = onTripSelected,
                        onAddTrip = onAddTrip,
                        onManageTrips = onManageTrips,
                        modifier = Modifier.weight(1f)
                    )
                }

                DashboardTab.CHECKLIST -> {
                    ChecklistTab(
                        trips = trips,
                        selectedTripId = selectedTripId,
                        onTripSelected = onTripSelected,
                        checklistItems = checklistItems,
                        newItemTitle = newChecklistItemTitle,
                        onNewItemTitleChange =
                            onNewChecklistItemTitleChange,
                        onAddChecklistItem =
                            onAddChecklistItem,
                        onToggleChecklistItem =
                            onToggleChecklistItem,
                        onDeleteChecklistItem =
                            onDeleteChecklistItem,
                        modifier = Modifier.weight(1f)
                    )
                }

                DashboardTab.DOCUMENTS -> {
                    DocumentsTab(
                        trips = trips,
                        selectedTripId = selectedTripId,
                        onTripSelected = onTripSelected,
                        attachments = attachments,
                        onAttachmentsSelected =
                            onAttachmentsSelected,
                        onOpenAttachment =
                            onOpenAttachment,
                        onDeleteAttachment =
                            onDeleteAttachment,
                        modifier = Modifier.weight(1f)
                    )
                }

                DashboardTab.WEATHER -> {
                    WeatherTab(
                        trips = trips,
                        selectedTripId = selectedTripId,
                        onTripSelected = onTripSelected,
                        weatherState = weatherState,
                        onRetry = onRetryWeather,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

private fun tabTitle(
    tab: DashboardTab
): String {
    return when (tab) {
        DashboardTab.OVERVIEW -> "Overview"
        DashboardTab.CHECKLIST -> "Checklist"
        DashboardTab.DOCUMENTS -> "Documents"
        DashboardTab.WEATHER -> "Weather"
    }
}

@Preview(
    showBackground = true,
    showSystemUi = true,
    widthDp = 400,
    heightDp = 800
)
@Composable
private fun DashboardScreenPreview() {
    val sampleTrip =
        TripUiModel(
            id = 1L,
            name = "Scotland Trip",
            fromLocation = "London",
            toLocation = "Edinburgh",
            startDate = "10/12/2027",
            endDate = "15/12/2027",
            notes = "Winter holiday"
        )

    TravelPackTheme {
        DashboardScreen(
            trips = listOf(sampleTrip),
            selectedTripId = sampleTrip.id,
            selectedTab = DashboardTab.OVERVIEW,
            onTripSelected = {},
            onTabSelected = {},
            onAddTrip = {},
            onManageTrips = {},
            checklistItems = listOf(
                ChecklistUiModel(
                    id = 1L,
                    tripId = 1L,
                    title = "Pack passport",
                    isCompleted = false
                )
            ),
            newChecklistItemTitle = "",
            onNewChecklistItemTitleChange = {},
            onAddChecklistItem = {},
            onToggleChecklistItem = {},
            onDeleteChecklistItem = {},
            attachments = emptyList(),
            onAttachmentsSelected = {},
            onOpenAttachment = {},
            onDeleteAttachment = {},
            weatherState = WeatherUiState(),
            onRetryWeather = {}
        )
    }
}