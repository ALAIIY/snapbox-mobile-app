package com.example.myapplication

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.Launch
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.AssignmentTurnedIn
import androidx.compose.material.icons.outlined.Cancel
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.ListAlt
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Upload
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DateRangePicker
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDateRangePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.UUID

// Color Palette matched from the mockups
val PeachBackground = Color(0xFFFCD9B8)
val CardSurfaceColor = Color(0xFFFFF8F2)
val DarkNavyText = Color(0xFF343546)
val MutedGreyText = Color(0xFF706B68)
val CardBorderColor = Color(0xFF8B8480)
val DividerColor = Color(0xFFE0D6CE)
val SwitchActiveOrange = Color(0xFFF48200)
val SwitchInactiveTrack = Color(0xFF63647A)
val UnusedBadgePeach = Color(0xFFFCE0B2)
val DeleteRedColor = Color(0xFFE5534B)
val LogoTopPeach = Color(0xFFF6B76B)
val LogoFrameOrange = Color(0xFFF6A55B)

enum class AppScreen {
    MainMenu,
    Notifications,
    ManageLabels,
    ExportReports,
    ManageLocations,
    AboutUs,
    PrivacyPolicy,
    HelpCenter
}

enum class LabelFilter(val label: String) {
    All("All"),
    Unused("Unused"),
    Used("Used")
}

enum class ExportReportType(val title: String, val subtitle: String) {
    DashboardData(
        title = "Dashboard data",
        subtitle = "Totals, status breakdown and activity shown on the dashboard"
    ),
    AssetInformation(
        title = "Asset information",
        subtitle = "Full asset list with custodian, serial number, location and status"
    )
}

data class MenuItemData(
    val icon: ImageVector,
    val title: String,
    val subtitle: String,
    val onClick: () -> Unit
)

data class NotificationToggleData(
    val icon: ImageVector,
    val title: String,
    val subtitle: String,
    val checked: Boolean,
    val onCheckedChange: (Boolean) -> Unit
)

data class FeatureItemData(
    val icon: ImageVector,
    val title: String,
    val subtitle: String
)

data class PolicySectionData(
    val title: String,
    val description: String
)

data class HelpTopicData(
    val question: String,
    val answer: String
)

data class QrLabelItem(
    val id: String,
    val code: String,
    val assetDetail: String? = null,
    val isUsed: Boolean
)

data class LocationItem(
    val id: String,
    val name: String,
    val assetCount: Int = 0
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                AppContent()
            }
        }
    }
}

@Composable
fun AppContent() {
    val context = LocalContext.current
    var currentScreen by remember { mutableStateOf(AppScreen.MainMenu) }

    // Notification switch states
    var assetsCheckedOut by remember { mutableStateOf(true) }
    var returnDue by remember { mutableStateOf(true) }
    var unusableAssets by remember { mutableStateOf(true) }
    var auditDue by remember { mutableStateOf(false) }
    var notVerifiedAssets by remember { mutableStateOf(true) }
    var appUpdates by remember { mutableStateOf(true) }

    // Shared locations list
    val locations = remember { mutableStateListOf<LocationItem>() }

    val showToast: (String) -> Unit = { message ->
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }

    val openEmailSupport: (String) -> Unit = { subject ->
        val intent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("mailto:support@snapbox.app")
            putExtra(Intent.EXTRA_SUBJECT, subject)
        }
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            showToast("Contact: support@snapbox.app")
        }
    }

    when (currentScreen) {
        AppScreen.MainMenu -> {
            MainMenuScreen(
                onNotificationsClick = { currentScreen = AppScreen.Notifications },
                onManageLabelsClick = { currentScreen = AppScreen.ManageLabels },
                onExportReportsClick = { currentScreen = AppScreen.ExportReports },
                onManageLocationsClick = { currentScreen = AppScreen.ManageLocations },
                onAboutUsClick = { currentScreen = AppScreen.AboutUs },
                onPrivacyPolicyClick = { currentScreen = AppScreen.PrivacyPolicy },
                onHelpCenterClick = { currentScreen = AppScreen.HelpCenter }
            )
        }

        AppScreen.Notifications -> {
            BackHandler { currentScreen = AppScreen.MainMenu }
            NotificationsScreen(
                assetsCheckedOut = assetsCheckedOut,
                onAssetsCheckedOutChange = { assetsCheckedOut = it },
                returnDue = returnDue,
                onReturnDueChange = { returnDue = it },
                unusableAssets = unusableAssets,
                onUnusableAssetsChange = { unusableAssets = it },
                auditDue = auditDue,
                onAuditDueChange = { auditDue = it },
                notVerifiedAssets = notVerifiedAssets,
                onNotVerifiedAssetsChange = { notVerifiedAssets = it },
                appUpdates = appUpdates,
                onAppUpdatesChange = { appUpdates = it },
                onBackClick = { currentScreen = AppScreen.MainMenu }
            )
        }

        AppScreen.ManageLabels -> {
            BackHandler { currentScreen = AppScreen.MainMenu }
            ManageLabelsScreen(
                onBackClick = { currentScreen = AppScreen.MainMenu },
                onExportPdfClick = { selectedCodes ->
                    showToast("Exporting ${selectedCodes.size} QR label(s) to PDF: ${selectedCodes.joinToString()}")
                }
            )
        }

        AppScreen.ExportReports -> {
            BackHandler { currentScreen = AppScreen.MainMenu }
            ExportReportsScreen(
                availableLocations = locations.map { it.name },
                onBackClick = { currentScreen = AppScreen.MainMenu },
                onExportExcelClick = { summary ->
                    showToast(summary)
                }
            )
        }

        AppScreen.ManageLocations -> {
            BackHandler { currentScreen = AppScreen.MainMenu }
            ManageLocationsScreen(
                locations = locations,
                onAddLocation = { name ->
                    locations.add(LocationItem(id = UUID.randomUUID().toString(), name = name, assetCount = 0))
                },
                onRenameLocation = { id, newName ->
                    val index = locations.indexOfFirst { it.id == id }
                    if (index != -1) {
                        locations[index] = locations[index].copy(name = newName)
                    }
                },
                onDeleteLocation = { id ->
                    locations.removeAll { it.id == id }
                },
                onBackClick = { currentScreen = AppScreen.MainMenu }
            )
        }

        AppScreen.AboutUs -> {
            BackHandler { currentScreen = AppScreen.MainMenu }
            AboutUsScreen(
                onBackClick = { currentScreen = AppScreen.MainMenu },
                onEmailClick = { openEmailSupport("SnapBox Support Inquiry") }
            )
        }

        AppScreen.PrivacyPolicy -> {
            BackHandler { currentScreen = AppScreen.MainMenu }
            PrivacyPolicyScreen(
                onBackClick = { currentScreen = AppScreen.MainMenu },
                onContactClick = { currentScreen = AppScreen.HelpCenter }
            )
        }

        AppScreen.HelpCenter -> {
            BackHandler { currentScreen = AppScreen.MainMenu }
            HelpCenterScreen(
                onBackClick = { currentScreen = AppScreen.MainMenu },
                onEmailSupportClick = { openEmailSupport("SnapBox Help Request") },
                onReportSubmitted = { report ->
                    showToast("Problem reported: $report")
                }
            )
        }
    }
}

/**
 * Reusable interactive search bar used across Manage Labels, Manage Locations, and Help Center.
 * Tapping anywhere on the pill focuses the input field and opens the keyboard.
 */
@Composable
fun SearchPillBar(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier
) {
    val focusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(CircleShape)
            .clickable {
                focusRequester.requestFocus()
                keyboardController?.show()
            },
        shape = CircleShape,
        color = CardSurfaceColor,
        border = BorderStroke(1.dp, CardBorderColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Outlined.Search,
                contentDescription = placeholder,
                tint = DarkNavyText,
                modifier = Modifier.size(22.dp)
            )

            Spacer(modifier = Modifier.width(12.dp))

            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart
            ) {
                if (query.isEmpty()) {
                    Text(
                        text = placeholder,
                        fontSize = 14.sp,
                        color = MutedGreyText
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = TextStyle(
                        fontSize = 14.sp,
                        color = DarkNavyText
                    ),
                    cursorBrush = SolidColor(DarkNavyText),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(
                        onSearch = {
                            keyboardController?.hide()
                            focusManager.clearFocus()
                        }
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequester)
                )
            }

            if (query.isNotEmpty()) {
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.Outlined.Close,
                    contentDescription = "Clear search",
                    tint = MutedGreyText,
                    modifier = Modifier
                        .size(18.dp)
                        .clip(CircleShape)
                        .clickable { onQueryChange("") }
                )
            }
        }
    }
}

@Composable
fun MainMenuScreen(
    onNotificationsClick: () -> Unit = {},
    onManageLabelsClick: () -> Unit = {},
    onExportReportsClick: () -> Unit = {},
    onManageLocationsClick: () -> Unit = {},
    onAboutUsClick: () -> Unit = {},
    onPrivacyPolicyClick: () -> Unit = {},
    onHelpCenterClick: () -> Unit = {}
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PeachBackground)
            .verticalScroll(scrollState)
            .padding(horizontal = 24.dp, vertical = 32.dp)
    ) {
        Text(
            text = "MAIN  MENU",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 5.sp,
            color = DarkNavyText
        )

        Spacer(modifier = Modifier.height(24.dp))

        SectionLabel(text = "NOTIFICATIONS")
        Spacer(modifier = Modifier.height(12.dp))
        SinglePillMenuCard(
            item = MenuItemData(
                icon = Icons.Outlined.Notifications,
                title = "Notifications",
                subtitle = "Choose which alerts and reminders you receive",
                onClick = onNotificationsClick
            )
        )

        Spacer(modifier = Modifier.height(24.dp))

        SectionLabel(text = "WORK TOOLS")
        Spacer(modifier = Modifier.height(12.dp))
        GroupedMenuCard(
            items = listOf(
                MenuItemData(
                    icon = Icons.Outlined.EditNote,
                    title = "Manage Labels",
                    subtitle = "Browse, filter and export QR labels as a printable PDF",
                    onClick = onManageLabelsClick
                ),
                MenuItemData(
                    icon = Icons.Outlined.Description,
                    title = "Export Reports",
                    subtitle = "Download dashboard data or asset information as Excel",
                    onClick = onExportReportsClick
                ),
                MenuItemData(
                    icon = Icons.Outlined.LocationOn,
                    title = "Manage Locations",
                    subtitle = "Add, rename or delete rooms like Yadah Room or Storage Room 1",
                    onClick = onManageLocationsClick
                )
            )
        )

        Spacer(modifier = Modifier.height(24.dp))

        SectionLabel(text = "SUPPORT")
        Spacer(modifier = Modifier.height(12.dp))
        GroupedMenuCard(
            items = listOf(
                MenuItemData(
                    icon = Icons.Outlined.ListAlt,
                    title = "About Us",
                    subtitle = "Learn what SnapBox does and how to contact us",
                    onClick = onAboutUsClick
                ),
                MenuItemData(
                    icon = Icons.Outlined.Lock,
                    title = "Privacy Policy",
                    subtitle = "See what we collect and how your data is used",
                    onClick = onPrivacyPolicyClick
                ),
                MenuItemData(
                    icon = Icons.Outlined.Info,
                    title = "Help Center",
                    subtitle = "Find answers or contact support",
                    onClick = onHelpCenterClick
                )
            )
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Version 1.0.0",
            fontSize = 12.sp,
            color = MutedGreyText,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
    }
}

@Composable
fun PrivacyPolicyScreen(
    onBackClick: () -> Unit,
    onContactClick: () -> Unit
) {
    val scrollState = rememberScrollState()

    val policySections = remember {
        listOf(
            PolicySectionData(
                title = "Information we collect",
                description = "Account details such as your name and email, and the asset records you create or update, including serial numbers, locations and custodians."
            ),
            PolicySectionData(
                title = "How we use it",
                description = "To manage assets, generate QR labels and reports, send the notifications you choose, and keep admin actions secure."
            ),
            PolicySectionData(
                title = "Sharing",
                description = "We do not sell your data. Information is visible only to members of your organization, based on their role."
            ),
            PolicySectionData(
                title = "Retention",
                description = "Records are kept while your organization uses SnapBox and are removed on request afterwards."
            ),
            PolicySectionData(
                title = "Your choices",
                description = "You can update your profile, manage notifications, and ask for your data to be exported or deleted."
            ),
            PolicySectionData(
                title = "Contact",
                description = "Questions about privacy? Reach out through the Help Center."
            )
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PeachBackground)
            .verticalScroll(scrollState)
            .padding(horizontal = 24.dp, vertical = 28.dp)
    ) {
        // Top Header: Back Arrow + P R I V A C Y   P O L I C Y
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            IconButton(
                onClick = onBackClick,
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back to Main Menu",
                    tint = DarkNavyText,
                    modifier = Modifier.size(26.dp)
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = "PRIVACY  POLICY",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 3.5.sp,
                color = DarkNavyText
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = "Last updated December 5, 2026",
            fontSize = 12.sp,
            color = MutedGreyText
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Grouped Policy Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            color = CardSurfaceColor,
            border = BorderStroke(1.dp, CardBorderColor)
        ) {
            Column {
                policySections.forEachIndexed { index, section ->
                    val isContactRow = section.title == "Contact"
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(
                                if (isContactRow) {
                                    Modifier.clickable { onContactClick() }
                                } else {
                                    Modifier
                                }
                            )
                            .padding(horizontal = 20.dp, vertical = 16.dp)
                    ) {
                        Text(
                            text = section.title,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = DarkNavyText
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = section.description,
                            fontSize = 12.sp,
                            lineHeight = 17.sp,
                            color = MutedGreyText
                        )
                    }

                    if (index < policySections.lastIndex) {
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 20.dp),
                            thickness = 1.dp,
                            color = DividerColor
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun HelpCenterScreen(
    onBackClick: () -> Unit,
    onEmailSupportClick: () -> Unit,
    onReportSubmitted: (String) -> Unit
) {
    val scrollState = rememberScrollState()
    var searchQuery by remember { mutableStateOf("") }
    var selectedTopic by remember { mutableStateOf<HelpTopicData?>(null) }

    var showReportDialog by remember { mutableStateOf(false) }
    var problemText by remember { mutableStateOf("") }

    val allTopics = remember {
        listOf(
            HelpTopicData(
                question = "How do I scan a QR label?",
                answer = "Open the SnapBox scanner from the bottom navigation bar and point your camera at the 5-digit QR code sticker on the asset until the asset record loads."
            ),
            HelpTopicData(
                question = "Reprint or export QR labels",
                answer = "Go to Main Menu > Manage Labels, check the QR labels you need (both Unused and Used labels can be selected), and tap Export to PDF."
            ),
            HelpTopicData(
                question = "Check out and return an asset",
                answer = "Scan the asset's QR label or open its record, tap Check Out to assign a custodian and due date, or tap Return when the item is brought back."
            ),
            HelpTopicData(
                question = "Report an unusable asset",
                answer = "Open the asset's detail page, change its status to Unusable, and add remarks describing the issue so admins are notified."
            ),
            HelpTopicData(
                question = "Export asset data to Excel",
                answer = "Go to Main Menu > Export Reports, select Dashboard data or Asset information, choose your columns and filters, and tap Export to Excel."
            )
        )
    }

    val filteredTopics = allTopics.filter { topic ->
        searchQuery.isBlank() ||
                topic.question.contains(searchQuery, ignoreCase = true) ||
                topic.answer.contains(searchQuery, ignoreCase = true)
    }

    // Topic Answer Dialog
    selectedTopic?.let { topic ->
        AlertDialog(
            onDismissRequest = { selectedTopic = null },
            containerColor = CardSurfaceColor,
            title = {
                Text(
                    text = topic.question,
                    fontWeight = FontWeight.Bold,
                    color = DarkNavyText
                )
            },
            text = {
                Text(
                    text = topic.answer,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    color = MutedGreyText
                )
            },
            confirmButton = {
                Button(
                    onClick = { selectedTopic = null },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SwitchActiveOrange,
                        contentColor = Color.White
                    )
                ) {
                    Text("Got it", fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    // Report a Problem Dialog
    if (showReportDialog) {
        AlertDialog(
            onDismissRequest = {
                showReportDialog = false
                problemText = ""
            },
            containerColor = CardSurfaceColor,
            title = {
                Text(
                    text = "Report a problem",
                    fontWeight = FontWeight.Bold,
                    color = DarkNavyText
                )
            },
            text = {
                OutlinedTextField(
                    value = problemText,
                    onValueChange = { problemText = it },
                    placeholder = { Text("Describe what went wrong...") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val trimmed = problemText.trim()
                        if (trimmed.isNotEmpty()) {
                            onReportSubmitted(trimmed)
                            problemText = ""
                            showReportDialog = false
                        }
                    },
                    enabled = problemText.trim().isNotEmpty(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SwitchActiveOrange,
                        contentColor = Color.White
                    )
                ) {
                    Text("Submit", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showReportDialog = false
                        problemText = ""
                    }
                ) {
                    Text("Cancel", color = MutedGreyText)
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PeachBackground)
            .verticalScroll(scrollState)
            .padding(horizontal = 24.dp, vertical = 28.dp)
    ) {
        // Top Header: Back Arrow + H E L P   C E N T E R
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            IconButton(
                onClick = onBackClick,
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back to Main Menu",
                    tint = DarkNavyText,
                    modifier = Modifier.size(26.dp)
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = "HELP  CENTER",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 3.5.sp,
                color = DarkNavyText
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Usable Search Pill Bar
        SearchPillBar(
            query = searchQuery,
            onQueryChange = { searchQuery = it },
            placeholder = "Search help topics"
        )

        Spacer(modifier = Modifier.height(22.dp))

        // Section: POPULAR TOPICS
        SectionLabel(text = "POPULAR TOPICS")
        Spacer(modifier = Modifier.height(12.dp))

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            color = CardSurfaceColor,
            border = BorderStroke(1.dp, CardBorderColor)
        ) {
            if (filteredTopics.isEmpty()) {
                Text(
                    text = "No help topics match \"$searchQuery\".",
                    fontSize = 14.sp,
                    color = MutedGreyText,
                    modifier = Modifier.padding(24.dp)
                )
            } else {
                Column {
                    filteredTopics.forEachIndexed { index, topic ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedTopic = topic }
                                .padding(horizontal = 20.dp, vertical = 16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = topic.question,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = DarkNavyText,
                                modifier = Modifier.weight(1f)
                            )

                            Spacer(modifier = Modifier.width(12.dp))

                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = topic.question,
                                tint = DarkNavyText,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        if (index < filteredTopics.lastIndex) {
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 20.dp),
                                thickness = 1.dp,
                                color = DividerColor
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Section: STILL NEED HELP?
        SectionLabel(text = "STILL NEED HELP?")
        Spacer(modifier = Modifier.height(12.dp))

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            color = CardSurfaceColor,
            border = BorderStroke(1.dp, CardBorderColor)
        ) {
            Column {
                // Row 1: Email support
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onEmailSupportClick() }
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Email,
                        contentDescription = "Email support",
                        tint = DarkNavyText,
                        modifier = Modifier.size(26.dp)
                    )

                    Spacer(modifier = Modifier.width(16.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Email support",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
                            color = DarkNavyText
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "support@snapbox.app",
                            fontSize = 11.sp,
                            color = MutedGreyText
                        )
                    }
                }

                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    thickness = 1.dp,
                    color = DividerColor
                )

                // Row 2: Report a problem
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            problemText = ""
                            showReportDialog = true
                        }
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Info,
                        contentDescription = "Report a problem",
                        tint = DarkNavyText,
                        modifier = Modifier.size(26.dp)
                    )

                    Spacer(modifier = Modifier.width(16.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Report a problem",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
                            color = DarkNavyText
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Tell us what went wrong",
                            fontSize = 11.sp,
                            color = MutedGreyText
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Report a problem",
                        tint = DarkNavyText,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun AboutUsScreen(
    onBackClick: () -> Unit,
    onEmailClick: (String) -> Unit
) {
    val scrollState = rememberScrollState()

    val features = remember {
        listOf(
            FeatureItemData(
                icon = Icons.Outlined.Inventory2,
                title = "Track every asset",
                subtitle = "See where each asset is and who is holding it"
            ),
            FeatureItemData(
                icon = Icons.Outlined.AssignmentTurnedIn,
                title = "Audit with confidence",
                subtitle = "Verify assets and spot what has not been checked"
            ),
            FeatureItemData(
                icon = Icons.Outlined.ListAlt,
                title = "Keep a full history",
                subtitle = "Check-outs, returns and changes are all recorded"
            )
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PeachBackground)
            .verticalScroll(scrollState)
            .padding(horizontal = 24.dp, vertical = 28.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            IconButton(
                onClick = onBackClick,
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back to Main Menu",
                    tint = DarkNavyText,
                    modifier = Modifier.size(26.dp)
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = "ABOUT  US",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 4.sp,
                color = DarkNavyText
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            color = CardSurfaceColor,
            border = BorderStroke(1.dp, CardBorderColor)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 26.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                SnapBoxLogoMark(modifier = Modifier.size(86.dp))

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "SnapBox",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkNavyText
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Asset tracking made simple",
                    fontSize = 13.sp,
                    color = MutedGreyText
                )

                Spacer(modifier = Modifier.height(12.dp))

                Surface(
                    shape = CircleShape,
                    color = DarkNavyText
                ) {
                    Text(
                        text = "Version 1.0.0",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 5.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        SectionLabel(text = "WHAT SNAPBOX DOES")
        Spacer(modifier = Modifier.height(12.dp))

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            color = CardSurfaceColor,
            border = BorderStroke(1.dp, CardBorderColor)
        ) {
            Column {
                features.forEachIndexed { index, feature ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = feature.icon,
                            contentDescription = feature.title,
                            tint = DarkNavyText,
                            modifier = Modifier.size(26.dp)
                        )

                        Spacer(modifier = Modifier.width(16.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = feature.title,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Medium,
                                color = DarkNavyText
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = feature.subtitle,
                                fontSize = 11.sp,
                                lineHeight = 14.sp,
                                color = MutedGreyText
                            )
                        }
                    }

                    if (index < features.lastIndex) {
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 20.dp),
                            thickness = 1.dp,
                            color = DividerColor
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        SectionLabel(text = "CONTACT")
        Spacer(modifier = Modifier.height(12.dp))

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(CircleShape)
                .clickable { onEmailClick("support@snapbox.app") },
            shape = CircleShape,
            color = CardSurfaceColor,
            border = BorderStroke(1.dp, CardBorderColor)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.Email,
                    contentDescription = "Email us",
                    tint = DarkNavyText,
                    modifier = Modifier.size(26.dp)
                )

                Spacer(modifier = Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Email us",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        color = DarkNavyText
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "support@snapbox.app",
                        fontSize = 12.sp,
                        color = MutedGreyText
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "© 2026 SnapBox. All rights reserved.",
            fontSize = 11.sp,
            color = MutedGreyText,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
    }
}

@Composable
fun SnapBoxLogoMark(modifier: Modifier = Modifier) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .padding(8.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val bracketLen = w * 0.22f
            val bracketStroke = 2.5.dp.toPx()
            val bracketRadius = 6.dp.toPx()

            val topLeft = Path().apply {
                moveTo(0f, bracketLen)
                lineTo(0f, bracketRadius)
                quadraticTo(0f, 0f, bracketRadius, 0f)
                lineTo(bracketLen, 0f)
            }
            val topRight = Path().apply {
                moveTo(w - bracketLen, 0f)
                lineTo(w - bracketRadius, 0f)
                quadraticTo(w, 0f, w, bracketRadius)
                lineTo(w, bracketLen)
            }
            val bottomLeft = Path().apply {
                moveTo(0f, h - bracketLen)
                lineTo(0f, h - bracketRadius)
                quadraticTo(0f, h, bracketRadius, h)
                lineTo(bracketLen, h)
            }
            val bottomRight = Path().apply {
                moveTo(w - bracketLen, h)
                lineTo(w - bracketRadius, h)
                quadraticTo(w, h, w, h - bracketRadius)
                lineTo(w, h - bracketLen)
            }
            listOf(topLeft, topRight, bottomLeft, bottomRight).forEach { path ->
                drawPath(
                    path = path,
                    color = LogoFrameOrange,
                    style = Stroke(width = bracketStroke, cap = StrokeCap.Round)
                )
            }

            val cx = w * 0.50f
            val topY = h * 0.16f
            val midY = h * 0.36f
            val botY = h * 0.84f
            val leftX = w * 0.16f
            val rightX = w * 0.84f

            val topFace = Path().apply {
                moveTo(cx, topY)
                lineTo(rightX, midY)
                lineTo(cx, midY + (midY - topY))
                lineTo(leftX, midY)
                close()
            }
            drawPath(path = topFace, color = LogoTopPeach)

            val leftFace = Path().apply {
                moveTo(leftX, midY + 2.dp.toPx())
                lineTo(cx - 1.5.dp.toPx(), midY + (midY - topY) + 2.dp.toPx())
                lineTo(cx - 1.5.dp.toPx(), botY)
                lineTo(leftX, botY - (midY - topY))
                close()
            }
            drawPath(path = leftFace, color = SwitchActiveOrange)

            val qrStroke = 1.6.dp.toPx()
            val qSize = w * 0.085f
            val qStartX = leftX + w * 0.07f
            val qStartY = midY + h * 0.11f
            drawRect(
                color = Color.White,
                topLeft = Offset(qStartX, qStartY),
                size = Size(qSize, qSize),
                style = Stroke(width = qrStroke)
            )
            drawRect(
                color = Color.White,
                topLeft = Offset(qStartX + qSize + 3.dp.toPx(), qStartY + 2.dp.toPx()),
                size = Size(qSize, qSize),
                style = Stroke(width = qrStroke)
            )
            drawRect(
                color = Color.White,
                topLeft = Offset(qStartX, qStartY + qSize + 3.dp.toPx()),
                size = Size(qSize, qSize),
                style = Stroke(width = qrStroke)
            )
            drawRect(
                color = Color.White,
                topLeft = Offset(qStartX + qSize + 3.dp.toPx(), qStartY + qSize + 5.dp.toPx()),
                size = Size(qSize * 0.55f, qSize * 0.55f)
            )

            val binder1 = Path().apply {
                moveTo(cx + 2.dp.toPx(), midY + (midY - topY) + 2.dp.toPx())
                lineTo(cx + w * 0.13f, midY + (midY - topY) * 0.62f)
                lineTo(cx + w * 0.13f, botY - (midY - topY) * 0.38f)
                lineTo(cx + 2.dp.toPx(), botY)
                close()
            }
            drawPath(path = binder1, color = DarkNavyText)

            val binder2 = Path().apply {
                moveTo(cx + w * 0.16f, midY + (midY - topY) * 0.52f)
                lineTo(cx + w * 0.26f, midY + (midY - topY) * 0.22f)
                lineTo(cx + w * 0.26f, botY - (midY - topY) * 0.78f)
                lineTo(cx + w * 0.16f, botY - (midY - topY) * 0.48f)
                close()
            }
            drawPath(path = binder2, color = DarkNavyText)

            val binder3 = Path().apply {
                moveTo(cx + w * 0.29f, midY + (midY - topY) * 0.14f)
                lineTo(rightX, midY + 2.dp.toPx())
                lineTo(rightX, botY - (midY - topY))
                lineTo(cx + w * 0.29f, botY - (midY - topY) * 0.86f)
                close()
            }
            drawPath(path = binder3, color = DarkNavyText)

            drawCircle(
                color = Color.White,
                radius = 1.6.dp.toPx(),
                center = Offset(cx + w * 0.075f, midY + h * 0.22f)
            )
            drawCircle(
                color = Color.White,
                radius = 1.5.dp.toPx(),
                center = Offset(cx + w * 0.21f, midY + h * 0.18f)
            )
        }
    }
}

@Composable
fun ManageLocationsScreen(
    locations: List<LocationItem>,
    onAddLocation: (String) -> Unit,
    onRenameLocation: (String, String) -> Unit,
    onDeleteLocation: (String) -> Unit,
    onBackClick: () -> Unit
) {
    val scrollState = rememberScrollState()
    var searchQuery by remember { mutableStateOf("") }

    var showAddDialog by remember { mutableStateOf(false) }
    var newLocationName by remember { mutableStateOf("") }

    var editingLocation by remember { mutableStateOf<LocationItem?>(null) }
    var editedLocationName by remember { mutableStateOf("") }

    var deletingLocation by remember { mutableStateOf<LocationItem?>(null) }

    val filteredLocations = locations.filter {
        searchQuery.isBlank() || it.name.contains(searchQuery, ignoreCase = true)
    }

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = {
                showAddDialog = false
                newLocationName = ""
            },
            containerColor = CardSurfaceColor,
            title = {
                Text(
                    text = "Add location",
                    fontWeight = FontWeight.Bold,
                    color = DarkNavyText
                )
            },
            text = {
                OutlinedTextField(
                    value = newLocationName,
                    onValueChange = { newLocationName = it },
                    singleLine = true,
                    placeholder = { Text("e.g. Yadah Room") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val trimmed = newLocationName.trim()
                        if (trimmed.isNotEmpty()) {
                            onAddLocation(trimmed)
                            newLocationName = ""
                            showAddDialog = false
                        }
                    },
                    enabled = newLocationName.trim().isNotEmpty(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SwitchActiveOrange,
                        contentColor = Color.White
                    )
                ) {
                    Text("Add", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showAddDialog = false
                        newLocationName = ""
                    }
                ) {
                    Text("Cancel", color = MutedGreyText)
                }
            }
        )
    }

    editingLocation?.let { target ->
        AlertDialog(
            onDismissRequest = { editingLocation = null },
            containerColor = CardSurfaceColor,
            title = {
                Text(
                    text = "Rename location",
                    fontWeight = FontWeight.Bold,
                    color = DarkNavyText
                )
            },
            text = {
                OutlinedTextField(
                    value = editedLocationName,
                    onValueChange = { editedLocationName = it },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val trimmed = editedLocationName.trim()
                        if (trimmed.isNotEmpty()) {
                            onRenameLocation(target.id, trimmed)
                            editingLocation = null
                        }
                    },
                    enabled = editedLocationName.trim().isNotEmpty(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SwitchActiveOrange,
                        contentColor = Color.White
                    )
                ) {
                    Text("Save", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { editingLocation = null }) {
                    Text("Cancel", color = MutedGreyText)
                }
            }
        )
    }

    deletingLocation?.let { target ->
        AlertDialog(
            onDismissRequest = { deletingLocation = null },
            containerColor = CardSurfaceColor,
            title = {
                Text(
                    text = "Delete location?",
                    fontWeight = FontWeight.Bold,
                    color = DarkNavyText
                )
            },
            text = {
                Text(
                    text = "Are you sure you want to delete \"${target.name}\"?",
                    color = MutedGreyText
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteLocation(target.id)
                        deletingLocation = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DeleteRedColor,
                        contentColor = Color.White
                    )
                ) {
                    Text("Delete", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingLocation = null }) {
                    Text("Cancel", color = MutedGreyText)
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PeachBackground)
            .verticalScroll(scrollState)
            .padding(horizontal = 24.dp, vertical = 28.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            IconButton(
                onClick = onBackClick,
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back to Main Menu",
                    tint = DarkNavyText,
                    modifier = Modifier.size(26.dp)
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = "MANAGE  LOCATIONS",
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 3.sp,
                color = DarkNavyText
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Usable Search Pill Bar
        SearchPillBar(
            query = searchQuery,
            onQueryChange = { searchQuery = it },
            placeholder = "Search locations"
        )

        Spacer(modifier = Modifier.height(18.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            SectionLabel(text = "LOCATIONS (${locations.size})")

            Surface(
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable {
                        newLocationName = ""
                        showAddDialog = true
                    },
                shape = CircleShape,
                color = SwitchActiveOrange
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = "Add location",
                        tint = DarkNavyText,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Add location",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkNavyText
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            color = CardSurfaceColor,
            border = BorderStroke(1.dp, CardBorderColor)
        ) {
            if (locations.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Outlined.LocationOn,
                        contentDescription = null,
                        tint = MutedGreyText,
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "No locations yet",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        color = DarkNavyText
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Tap + Add location to create your first room.",
                        fontSize = 12.sp,
                        color = MutedGreyText
                    )
                }
            } else if (filteredLocations.isEmpty()) {
                Text(
                    text = "No locations match \"$searchQuery\".",
                    fontSize = 14.sp,
                    color = MutedGreyText,
                    modifier = Modifier.padding(24.dp)
                )
            } else {
                Column {
                    filteredLocations.forEachIndexed { index, location ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.LocationOn,
                                contentDescription = location.name,
                                tint = DarkNavyText,
                                modifier = Modifier.size(24.dp)
                            )

                            Spacer(modifier = Modifier.width(14.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = location.name,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = DarkNavyText
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "${location.assetCount} assets",
                                    fontSize = 11.sp,
                                    color = MutedGreyText
                                )
                            }

                            IconButton(
                                onClick = {
                                    editingLocation = location
                                    editedLocationName = location.name
                                },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.EditNote,
                                    contentDescription = "Rename ${location.name}",
                                    tint = DarkNavyText,
                                    modifier = Modifier.size(22.dp)
                                )
                            }

                            IconButton(
                                onClick = { deletingLocation = location },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Delete,
                                    contentDescription = "Delete ${location.name}",
                                    tint = DeleteRedColor,
                                    modifier = Modifier.size(21.dp)
                                )
                            }
                        }

                        if (index < filteredLocations.lastIndex) {
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 18.dp),
                                thickness = 1.dp,
                                color = DividerColor
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Edit a location to rename it, or delete it when it is no longer used.",
            fontSize = 11.sp,
            lineHeight = 15.sp,
            color = MutedGreyText
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ExportReportsScreen(
    availableLocations: List<String> = emptyList(),
    onBackClick: () -> Unit,
    onExportExcelClick: (String) -> Unit
) {
    val scrollState = rememberScrollState()

    var selectedReportType by remember { mutableStateOf<ExportReportType?>(null) }

    val allColumns = remember {
        listOf(
            "Asset name",
            "Serial number",
            "Custodian",
            "Location",
            "Status",
            "Date acquired",
            "Remarks"
        )
    }
    val selectedColumns = remember { mutableStateListOf<String>() }

    val locationOptions = remember(availableLocations) {
        listOf("All locations") + availableLocations
    }
    var selectedLocation by remember { mutableStateOf("All locations") }
    var locationExpanded by remember { mutableStateOf(false) }

    val statusOptions = remember { listOf("All statuses", "Available", "Checked out", "Unusable") }
    var selectedStatus by remember { mutableStateOf("All statuses") }
    var statusExpanded by remember { mutableStateOf(false) }

    var startDateMillis by remember { mutableStateOf<Long?>(null) }
    var endDateMillis by remember { mutableStateOf<Long?>(null) }
    var showDatePicker by remember { mutableStateOf(false) }

    val formattedDateRange = remember(startDateMillis, endDateMillis) {
        if (startDateMillis == null) {
            ""
        } else {
            val formatter = SimpleDateFormat("MMM d, yyyy", Locale.US).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }
            val startStr = formatter.format(Date(startDateMillis!!))
            if (endDateMillis != null && endDateMillis != startDateMillis) {
                "$startStr – ${formatter.format(Date(endDateMillis!!))}"
            } else {
                startStr
            }
        }
    }

    if (showDatePicker) {
        val dateRangePickerState = rememberDateRangePickerState(
            initialSelectedStartDateMillis = startDateMillis,
            initialSelectedEndDateMillis = endDateMillis
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        startDateMillis = dateRangePickerState.selectedStartDateMillis
                        endDateMillis = dateRangePickerState.selectedEndDateMillis
                        showDatePicker = false
                    }
                ) {
                    Text("OK", color = DarkNavyText, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel", color = MutedGreyText)
                }
            }
        ) {
            DateRangePicker(
                state = dateRangePickerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(460.dp)
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PeachBackground)
            .verticalScroll(scrollState)
            .padding(horizontal = 24.dp, vertical = 28.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            IconButton(
                onClick = onBackClick,
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back to Main Menu",
                    tint = DarkNavyText,
                    modifier = Modifier.size(26.dp)
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = "EXPORT  REPORTS",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 3.5.sp,
                color = DarkNavyText
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        SectionLabel(text = "WHAT TO EXPORT")
        Spacer(modifier = Modifier.height(12.dp))

        ExportReportType.entries.forEachIndexed { index, reportType ->
            val isSelected = selectedReportType == reportType
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .clickable {
                        selectedReportType = if (isSelected) null else reportType
                    },
                shape = RoundedCornerShape(24.dp),
                color = CardSurfaceColor,
                border = BorderStroke(
                    width = if (isSelected) 2.dp else 1.dp,
                    color = if (isSelected) DarkNavyText else CardBorderColor
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CustomRadioCircle(selected = isSelected)

                    Spacer(modifier = Modifier.width(16.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = reportType.title,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = DarkNavyText
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = reportType.subtitle,
                            fontSize = 11.sp,
                            lineHeight = 14.sp,
                            color = MutedGreyText
                        )
                    }
                }
            }

            if (index < ExportReportType.entries.lastIndex) {
                Spacer(modifier = Modifier.height(12.dp))
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        SectionLabel(text = "COLUMNS TO INCLUDE")
        Spacer(modifier = Modifier.height(12.dp))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            allColumns.forEach { column ->
                val isSelected = column in selectedColumns
                Surface(
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable {
                            if (isSelected) {
                                selectedColumns.remove(column)
                            } else {
                                selectedColumns.add(column)
                            }
                        },
                    shape = CircleShape,
                    color = if (isSelected) DarkNavyText else CardSurfaceColor,
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (isSelected) DarkNavyText else CardBorderColor
                    )
                ) {
                    Text(
                        text = column,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isSelected) Color.White else DarkNavyText,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        SectionLabel(text = "FILTERS")
        Spacer(modifier = Modifier.height(12.dp))

        FilterFieldLabel(text = "Location")
        Spacer(modifier = Modifier.height(6.dp))
        Box(modifier = Modifier.fillMaxWidth()) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(CircleShape)
                    .clickable { locationExpanded = true },
                shape = CircleShape,
                color = CardSurfaceColor,
                border = BorderStroke(1.dp, CardBorderColor)
            ) {
                Text(
                    text = selectedLocation,
                    fontSize = 14.sp,
                    color = DarkNavyText,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp)
                )
            }
            DropdownMenu(
                expanded = locationExpanded,
                onDismissRequest = { locationExpanded = false }
            ) {
                locationOptions.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option, color = DarkNavyText) },
                        onClick = {
                            selectedLocation = option
                            locationExpanded = false
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        FilterFieldLabel(text = "Status")
        Spacer(modifier = Modifier.height(6.dp))
        Box(modifier = Modifier.fillMaxWidth()) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(CircleShape)
                    .clickable { statusExpanded = true },
                shape = CircleShape,
                color = CardSurfaceColor,
                border = BorderStroke(1.dp, CardBorderColor)
            ) {
                Text(
                    text = selectedStatus,
                    fontSize = 14.sp,
                    color = DarkNavyText,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp)
                )
            }
            DropdownMenu(
                expanded = statusExpanded,
                onDismissRequest = { statusExpanded = false }
            ) {
                statusOptions.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option, color = DarkNavyText) },
                        onClick = {
                            selectedStatus = option
                            statusExpanded = false
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        FilterFieldLabel(text = "Date range")
        Spacer(modifier = Modifier.height(6.dp))
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(CircleShape)
                .clickable { showDatePicker = true },
            shape = CircleShape,
            color = CardSurfaceColor,
            border = BorderStroke(1.dp, CardBorderColor)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = formattedDateRange,
                    fontSize = 14.sp,
                    color = DarkNavyText,
                    modifier = Modifier.weight(1f)
                )
                if (formattedDateRange.isNotEmpty()) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = "Clear date range",
                        tint = MutedGreyText,
                        modifier = Modifier
                            .size(18.dp)
                            .clickable {
                                startDateMillis = null
                                endDateMillis = null
                            }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = CardSurfaceColor,
            border = BorderStroke(1.dp, CardBorderColor)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.Description,
                    contentDescription = "Excel spreadsheet",
                    tint = DarkNavyText,
                    modifier = Modifier.size(26.dp)
                )

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Excel spreadsheet",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = DarkNavyText
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = ".xlsx · opens in Excel and Google Sheets",
                        fontSize = 11.sp,
                        color = MutedGreyText
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        Button(
            onClick = {
                val reportLabel = selectedReportType?.title ?: "Report"
                val colsText = if (selectedColumns.isEmpty()) "default columns" else "${selectedColumns.size} columns"
                onExportExcelClick("Exporting $reportLabel ($colsText) to Excel")
            },
            enabled = selectedReportType != null,
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = SwitchActiveOrange,
                contentColor = Color.White,
                disabledContainerColor = SwitchActiveOrange.copy(alpha = 0.45f),
                disabledContentColor = Color.White.copy(alpha = 0.8f)
            ),
            elevation = ButtonDefaults.buttonElevation(
                defaultElevation = 4.dp,
                pressedElevation = 1.dp
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Text(
                text = "EXPORT TO EXCEL",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp
            )
        }
    }
}

@Composable
fun FilterFieldLabel(text: String) {
    Text(
        text = text,
        fontSize = 12.sp,
        fontWeight = FontWeight.Medium,
        color = MutedGreyText
    )
}

@Composable
fun CustomRadioCircle(selected: Boolean) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(22.dp)
            .clip(CircleShape)
            .border(
                width = 1.8.dp,
                color = DarkNavyText,
                shape = CircleShape
            )
    ) {
        if (selected) {
            Box(
                modifier = Modifier
                    .size(11.dp)
                    .clip(CircleShape)
                    .background(DarkNavyText)
            )
        }
    }
}

@Composable
fun ManageLabelsScreen(
    onBackClick: () -> Unit,
    onExportPdfClick: (List<String>) -> Unit
) {
    val scrollState = rememberScrollState()

    val allLabels = remember {
        listOf(
            QrLabelItem(id = "1", code = "SB-000128", isUsed = false),
            QrLabelItem(id = "2", code = "SB-000129", isUsed = false),
            QrLabelItem(id = "3", code = "SB-000130", isUsed = false),
            QrLabelItem(id = "4", code = "SB-000087", assetDetail = "Laptop · Yadah Room", isUsed = true),
            QrLabelItem(id = "5", code = "SB-000042", assetDetail = "Projector · Storage Room 1", isUsed = true)
        )
    }

    val unusedCount = allLabels.count { !it.isUsed }
    val usedCount = allLabels.count { it.isUsed }

    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf(LabelFilter.All) }
    val selectedIds = remember { mutableStateListOf("1", "2") }

    val filteredLabels = allLabels.filter { item ->
        val matchesFilter = when (selectedFilter) {
            LabelFilter.All -> true
            LabelFilter.Unused -> !item.isUsed
            LabelFilter.Used -> item.isUsed
        }
        val matchesSearch = searchQuery.isBlank() ||
                item.code.contains(searchQuery, ignoreCase = true) ||
                (item.assetDetail?.contains(searchQuery, ignoreCase = true) == true)
        matchesFilter && matchesSearch
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PeachBackground)
            .verticalScroll(scrollState)
            .padding(horizontal = 24.dp, vertical = 28.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            IconButton(
                onClick = onBackClick,
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back to Main Menu",
                    tint = DarkNavyText,
                    modifier = Modifier.size(26.dp)
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = "MANAGE  LABELS",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 3.5.sp,
                color = DarkNavyText
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatSummaryCard(
                count = unusedCount.toString(),
                label = "Unused QR codes",
                onClick = { selectedFilter = LabelFilter.Unused },
                modifier = Modifier.weight(1f)
            )
            StatSummaryCard(
                count = usedCount.toString(),
                label = "Used QR codes",
                onClick = { selectedFilter = LabelFilter.Used },
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Usable Search Pill Bar
        SearchPillBar(
            query = searchQuery,
            onQueryChange = { searchQuery = it },
            placeholder = "Search QR code or asset"
        )

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LabelFilter.entries.forEach { filter ->
                val isSelected = selectedFilter == filter
                Surface(
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable { selectedFilter = filter },
                    shape = CircleShape,
                    color = if (isSelected) DarkNavyText else CardSurfaceColor,
                    border = BorderStroke(1.dp, if (isSelected) DarkNavyText else CardBorderColor)
                ) {
                    Text(
                        text = filter.label,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isSelected) Color.White else DarkNavyText,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        SectionLabel(text = "QR LABELS · ${selectedIds.size} SELECTED")

        Spacer(modifier = Modifier.height(10.dp))

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            color = CardSurfaceColor,
            border = BorderStroke(1.dp, CardBorderColor)
        ) {
            if (filteredLabels.isEmpty()) {
                Text(
                    text = "No matching QR labels found.",
                    fontSize = 14.sp,
                    color = MutedGreyText,
                    modifier = Modifier.padding(24.dp)
                )
            } else {
                Column {
                    filteredLabels.forEachIndexed { index, item ->
                        val isChecked = item.id in selectedIds
                        val toggleSelection = {
                            if (isChecked) {
                                selectedIds.remove(item.id)
                            } else {
                                selectedIds.add(item.id)
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { toggleSelection() }
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RoundedSquareCheckbox(checked = isChecked)

                            Spacer(modifier = Modifier.width(12.dp))

                            QrCodeThumbnail()

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.code,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = DarkNavyText
                                )
                                if (item.assetDetail != null) {
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = item.assetDetail,
                                        fontSize = 11.sp,
                                        color = MutedGreyText
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            StatusPillBadge(isUsed = item.isUsed)
                        }

                        if (index < filteredLabels.lastIndex) {
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                thickness = 1.dp,
                                color = DividerColor
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Used labels can be reprinted if a label is damaged or unreadable.",
            fontSize = 11.sp,
            lineHeight = 15.sp,
            color = MutedGreyText
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                val chosenCodes = allLabels.filter { it.id in selectedIds }.map { it.code }
                onExportPdfClick(chosenCodes)
            },
            enabled = selectedIds.isNotEmpty(),
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = SwitchActiveOrange,
                contentColor = Color.White,
                disabledContainerColor = SwitchActiveOrange.copy(alpha = 0.45f),
                disabledContentColor = Color.White.copy(alpha = 0.8f)
            ),
            elevation = ButtonDefaults.buttonElevation(
                defaultElevation = 4.dp,
                pressedElevation = 1.dp
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Text(
                text = "EXPORT TO PDF (${selectedIds.size})",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp
            )
        }
    }
}

@Composable
fun StatSummaryCard(
    count: String,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(22.dp),
        color = CardSurfaceColor,
        border = BorderStroke(1.dp, CardBorderColor)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp)
        ) {
            Text(
                text = count,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = DarkNavyText
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                fontSize = 12.sp,
                color = MutedGreyText
            )
        }
    }
}

@Composable
fun RoundedSquareCheckbox(checked: Boolean) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(22.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(if (checked) DarkNavyText else Color.Transparent)
            .border(
                width = 1.5.dp,
                color = DarkNavyText,
                shape = RoundedCornerShape(6.dp)
            )
    ) {
        if (checked) {
            Icon(
                imageVector = Icons.Filled.Check,
                contentDescription = "Selected",
                tint = Color.White,
                modifier = Modifier.size(15.dp)
            )
        }
    }
}

@Composable
fun QrCodeThumbnail() {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(40.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(Color.White)
            .border(1.dp, CardBorderColor, RoundedCornerShape(10.dp))
            .padding(7.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = 2.dp.toPx()
            val gap = 3.dp.toPx()
            val cell = (size.width - gap) / 2f
            val corner = CornerRadius(2.dp.toPx(), 2.dp.toPx())

            drawRoundRect(
                color = DarkNavyText,
                topLeft = Offset.Zero,
                size = Size(cell, cell),
                cornerRadius = corner,
                style = Stroke(width = strokePx)
            )
            drawRoundRect(
                color = DarkNavyText,
                topLeft = Offset(cell + gap, 0f),
                size = Size(cell, cell),
                cornerRadius = corner,
                style = Stroke(width = strokePx)
            )
            drawRoundRect(
                color = DarkNavyText,
                topLeft = Offset(0f, cell + gap),
                size = Size(cell, cell),
                cornerRadius = corner,
                style = Stroke(width = strokePx)
            )
            val dot = (cell - 2.dp.toPx()) / 2f
            drawRect(
                color = DarkNavyText,
                topLeft = Offset(cell + gap, cell + gap),
                size = Size(dot, dot)
            )
            drawRect(
                color = DarkNavyText,
                topLeft = Offset(cell + gap + dot + 2.dp.toPx(), cell + gap + dot + 2.dp.toPx()),
                size = Size(dot, dot)
            )
        }
    }
}

@Composable
fun StatusPillBadge(isUsed: Boolean) {
    Surface(
        shape = CircleShape,
        color = if (isUsed) DarkNavyText else UnusedBadgePeach
    ) {
        Text(
            text = if (isUsed) "Used" else "Unused",
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (isUsed) Color.White else DarkNavyText,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun NotificationsScreen(
    assetsCheckedOut: Boolean,
    onAssetsCheckedOutChange: (Boolean) -> Unit,
    returnDue: Boolean,
    onReturnDueChange: (Boolean) -> Unit,
    unusableAssets: Boolean,
    onUnusableAssetsChange: (Boolean) -> Unit,
    auditDue: Boolean,
    onAuditDueChange: (Boolean) -> Unit,
    notVerifiedAssets: Boolean,
    onNotVerifiedAssetsChange: (Boolean) -> Unit,
    appUpdates: Boolean,
    onAppUpdatesChange: (Boolean) -> Unit,
    onBackClick: () -> Unit
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PeachBackground)
            .verticalScroll(scrollState)
            .padding(horizontal = 24.dp, vertical = 28.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            IconButton(
                onClick = onBackClick,
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back to Main Menu",
                    tint = DarkNavyText,
                    modifier = Modifier.size(26.dp)
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = "NOTIFICATIONS",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 4.sp,
                color = DarkNavyText
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        SectionLabel(text = "ASSETS")
        Spacer(modifier = Modifier.height(12.dp))
        GroupedToggleCard(
            items = listOf(
                NotificationToggleData(
                    icon = Icons.AutoMirrored.Outlined.Launch,
                    title = "Assets checked out to you",
                    subtitle = "Receive notifications about the assets you hold",
                    checked = assetsCheckedOut,
                    onCheckedChange = onAssetsCheckedOutChange
                ),
                NotificationToggleData(
                    icon = Icons.Outlined.DateRange,
                    title = "Return due or overdue",
                    subtitle = "Notify you when an asset is overdue",
                    checked = returnDue,
                    onCheckedChange = onReturnDueChange
                ),
                NotificationToggleData(
                    icon = Icons.Outlined.Cancel,
                    title = "Unusable assets",
                    subtitle = "Receive notifications of assets that needs attention or unusable",
                    checked = unusableAssets,
                    onCheckedChange = onUnusableAssetsChange
                )
            )
        )

        Spacer(modifier = Modifier.height(24.dp))

        SectionLabel(text = "AUDIT")
        Spacer(modifier = Modifier.height(12.dp))
        GroupedToggleCard(
            items = listOf(
                NotificationToggleData(
                    icon = Icons.Outlined.ListAlt,
                    title = "Audit due",
                    subtitle = "Receive notifications about assets that are on due",
                    checked = auditDue,
                    onCheckedChange = onAuditDueChange
                ),
                NotificationToggleData(
                    icon = Icons.Outlined.WarningAmber,
                    title = "Not verified assets",
                    subtitle = "Receive notifications of assets that are not verified within 90 days",
                    checked = notVerifiedAssets,
                    onCheckedChange = onNotVerifiedAssetsChange
                )
            )
        )

        Spacer(modifier = Modifier.height(24.dp))

        SectionLabel(text = "SYSTEM")
        Spacer(modifier = Modifier.height(12.dp))
        SinglePillToggleCard(
            item = NotificationToggleData(
                icon = Icons.Outlined.Upload,
                title = "App Updates",
                subtitle = "Get notified when a new updates is released",
                checked = appUpdates,
                onCheckedChange = onAppUpdatesChange
            )
        )
    }
}

@Composable
fun SectionLabel(text: String) {
    Text(
        text = text,
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 1.5.sp,
        color = MutedGreyText
    )
}

@Composable
fun SinglePillMenuCard(item: MenuItemData) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(CircleShape)
            .clickable { item.onClick() },
        shape = CircleShape,
        color = CardSurfaceColor,
        border = BorderStroke(1.dp, CardBorderColor)
    ) {
        MenuRowContent(item = item)
    }
}

@Composable
fun GroupedMenuCard(items: List<MenuItemData>) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = CardSurfaceColor,
        border = BorderStroke(1.dp, CardBorderColor)
    ) {
        Column {
            items.forEachIndexed { index, item ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { item.onClick() }
                ) {
                    MenuRowContent(item = item)
                }

                if (index < items.lastIndex) {
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 20.dp),
                        thickness = 1.dp,
                        color = DividerColor
                    )
                }
            }
        }
    }
}

@Composable
fun MenuRowContent(item: MenuItemData) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = item.icon,
            contentDescription = item.title,
            tint = DarkNavyText,
            modifier = Modifier.size(26.dp)
        )

        Spacer(modifier = Modifier.width(16.dp))

        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = item.title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = DarkNavyText
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = item.subtitle,
                fontSize = 11.sp,
                fontStyle = FontStyle.Italic,
                lineHeight = 14.sp,
                color = MutedGreyText
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
            contentDescription = "Navigate to ${item.title}",
            tint = DarkNavyText,
            modifier = Modifier.size(22.dp)
        )
    }
}

@Composable
fun SinglePillToggleCard(item: NotificationToggleData) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(CircleShape)
            .clickable { item.onCheckedChange(!item.checked) },
        shape = CircleShape,
        color = CardSurfaceColor,
        border = BorderStroke(1.dp, CardBorderColor)
    ) {
        ToggleRowContent(item = item)
    }
}

@Composable
fun GroupedToggleCard(items: List<NotificationToggleData>) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = CardSurfaceColor,
        border = BorderStroke(1.dp, CardBorderColor)
    ) {
        Column {
            items.forEachIndexed { index, item ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { item.onCheckedChange(!item.checked) }
                ) {
                    ToggleRowContent(item = item)
                }

                if (index < items.lastIndex) {
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 20.dp),
                        thickness = 1.dp,
                        color = DividerColor
                    )
                }
            }
        }
    }
}

@Composable
fun ToggleRowContent(item: NotificationToggleData) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = item.icon,
            contentDescription = item.title,
            tint = DarkNavyText,
            modifier = Modifier.size(26.dp)
        )

        Spacer(modifier = Modifier.width(14.dp))

        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = item.title,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                color = DarkNavyText
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = item.subtitle,
                fontSize = 11.sp,
                fontStyle = FontStyle.Italic,
                lineHeight = 14.sp,
                color = MutedGreyText
            )
        }

        Spacer(modifier = Modifier.width(10.dp))

        Text(
            text = if (item.checked) "On" else "Off",
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = DarkNavyText
        )

        Spacer(modifier = Modifier.width(8.dp))

        Switch(
            checked = item.checked,
            onCheckedChange = item.onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = SwitchActiveOrange,
                uncheckedThumbColor = DarkNavyText,
                uncheckedTrackColor = SwitchInactiveTrack,
                uncheckedBorderColor = Color.Transparent
            )
        )
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
fun PrivacyAndHelpPreview() {
    MaterialTheme {
        HelpCenterScreen(
            onBackClick = {},
            onEmailSupportClick = {},
            onReportSubmitted = {}
        )
    }
}
