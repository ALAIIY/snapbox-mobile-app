package com.example.menuscreen

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.automirrored.outlined.ListAlt
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.LockReset
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.menuscreen.ui.theme.MenuScreenTheme

data class MenuItemData(
    val title: String,
    val icon: ImageVector,
    val onClick: () -> Unit
)

data class NotificationToggleItem(
    val key: String,
    val title: String,
    val subtitle: String
)

data class UserProfile(
    val fullName: String = "Laurence Ryan Cruz",
    val email: String = "laurenceryancruz@gmail.com",
    val mobileNumber: String = "",
    val position: String = "IT Support"
) {
    val initials: String
        get() {
            val parts = fullName.trim().split("\\s+".toRegex()).filter { it.isNotEmpty() }
            return when {
                parts.size >= 2 -> "${parts.first().first()}${parts.last().first()}".uppercase()
                parts.size == 1 -> parts.first().take(2).uppercase()
                else -> "LC"
            }
        }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MenuScreenTheme {
                var currentScreen by remember { mutableStateOf("main_menu") }
                var userProfile by remember { mutableStateOf(UserProfile()) }

                // Default switch states matching your design
                val notificationSettings = remember {
                    mutableStateMapOf(
                        "checked_out" to true,
                        "return_due" to true,
                        "unusable_assets" to true,
                        "audit_due" to false,
                        "not_verified" to true,
                        "role_changes" to false,
                        "login_another_device" to true,
                        "admin_mode_entered" to true,
                        "sync_offline" to false,
                        "app_updates" to true
                    )
                }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = Color(0xFFF6D5B8)
                ) { innerPadding ->
                    when (currentScreen) {
                        "main_menu" -> {
                            MainMenuScreen(
                                profile = userProfile,
                                onNavigateToManageProfile = { currentScreen = "manage_profile" },
                                onNavigateToSecurity = { currentScreen = "security" },
                                onNavigateToNotifications = { currentScreen = "notifications" },
                                modifier = Modifier.padding(innerPadding)
                            )
                        }
                        "manage_profile" -> {
                            ManageProfileScreen(
                                profile = userProfile,
                                onBack = { currentScreen = "main_menu" },
                                onSave = { updatedProfile ->
                                    userProfile = updatedProfile
                                    currentScreen = "main_menu"
                                },
                                modifier = Modifier.padding(innerPadding)
                            )
                        }
                        "security" -> {
                            SecurityScreen(
                                onBack = { currentScreen = "main_menu" },
                                modifier = Modifier.padding(innerPadding)
                            )
                        }
                        "notifications" -> {
                            NotificationsScreen(
                                settings = notificationSettings,
                                onToggle = { key, isChecked ->
                                    notificationSettings[key] = isChecked
                                },
                                onBack = { currentScreen = "main_menu" },
                                modifier = Modifier.padding(innerPadding)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MainMenuScreen(
    profile: UserProfile,
    onNavigateToManageProfile: () -> Unit,
    onNavigateToSecurity: () -> Unit,
    onNavigateToNotifications: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    val onItemClicked: (String) -> Unit = { title ->
        Toast.makeText(context, "Clicked: $title", Toast.LENGTH_SHORT).show()
    }

    val accountItems = listOf(
        MenuItemData("Manage Profile", Icons.Outlined.Person) { onNavigateToManageProfile() },
        MenuItemData("Password & Security", Icons.Outlined.Lock) { onNavigateToSecurity() },
        MenuItemData("Notifications", Icons.Outlined.Notifications) { onNavigateToNotifications() }
    )

    val workToolsItems = listOf(
        MenuItemData("Manage Labels", Icons.Outlined.EditNote) { onItemClicked("Manage Labels") },
        MenuItemData("Export Reports", Icons.Outlined.Description) { onItemClicked("Export Reports") },
        MenuItemData("Manage Locations", Icons.Outlined.Folder) { onItemClicked("Manage Locations") }
    )

    val supportItems = listOf(
        MenuItemData("About Us", Icons.AutoMirrored.Outlined.ListAlt) { onItemClicked("About Us") },
        MenuItemData("Privacy Policy", Icons.AutoMirrored.Outlined.HelpOutline) { onItemClicked("Privacy Policy") },
        MenuItemData("Help Center", Icons.AutoMirrored.Outlined.HelpOutline) { onItemClicked("Help Center") }
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 32.dp)
    ) {
        Header(profile = profile)

        Spacer(modifier = Modifier.height(12.dp))

        MenuSection(title = "ACCOUNT", items = accountItems)

        Spacer(modifier = Modifier.height(20.dp))

        MenuSection(title = "WORK TOOLS", items = workToolsItems)

        Spacer(modifier = Modifier.height(20.dp))

        MenuSection(title = "SUPPORT", items = supportItems)

        Spacer(modifier = Modifier.height(20.dp))

        AdminSection(
            onAdminModeClick = { onItemClicked("Enter Admin Mode") }
        )

        Spacer(modifier = Modifier.height(28.dp))

        SignOutFooter(
            onSignOutClick = { onItemClicked("Sign Out") }
        )
    }
}

@Composable
fun Header(
    profile: UserProfile,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Color(0xFFF6D5B8))
            .padding(horizontal = 24.dp, vertical = 16.dp)
    ) {
        Text(
            text = "MAIN MENU",
            color = Color(0xFF2B3044),
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 6.sp
        )

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFFBF6F3)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = profile.initials,
                    color = Color(0xFF2B3044),
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column {
                Text(
                    text = profile.fullName,
                    color = Color(0xFF2B3044),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = profile.email,
                    color = Color(0xFF6B6E7B),
                    fontSize = 14.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            RoleBadge(
                text = "Inventory Manager",
                backgroundColor = Color(0xFFFF8500),
                textColor = Color.White,
                modifier = Modifier.weight(1f)
            )
            RoleBadge(
                text = "Assignment Officer",
                backgroundColor = Color(0xFFFF8500),
                textColor = Color.White,
                modifier = Modifier.weight(1f)
            )
            RoleBadge(
                text = "Super Admin",
                backgroundColor = Color(0xFF2B3044),
                textColor = Color(0xFFFF8500),
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun RoleBadge(
    text: String,
    backgroundColor: Color,
    textColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(backgroundColor)
            .padding(vertical = 8.dp, horizontal = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = textColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            fontStyle = FontStyle.Italic,
            maxLines = 1
        )
    }
}

@Composable
fun MenuSection(
    title: String,
    items: List<MenuItemData>,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
    ) {
        Text(
            text = title,
            color = Color(0xFF5D606E),
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.5.sp,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = Color(0xFFFBF6F3),
            border = BorderStroke(1.dp, Color(0xFF2B3044).copy(alpha = 0.5f))
        ) {
            Column {
                items.forEachIndexed { index, item ->
                    MenuRowItem(
                        title = item.title,
                        icon = item.icon,
                        onClick = item.onClick
                    )
                    if (index < items.lastIndex) {
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            thickness = 1.dp,
                            color = Color(0xFF2B3044).copy(alpha = 0.15f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MenuRowItem(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = Color(0xFF2B3044),
            modifier = Modifier.size(24.dp)
        )

        Spacer(modifier = Modifier.width(16.dp))

        Text(
            text = title,
            color = Color(0xFF2B3044),
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f)
        )

        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = Color(0xFF2B3044),
            modifier = Modifier.size(24.dp)
        )
    }
}

@Composable
fun AdminSection(
    onAdminModeClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
    ) {
        Text(
            text = "ADMIN-ONLY SECTION",
            color = Color(0xFF5D606E),
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.5.sp,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = Color(0xFF2B3044)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onAdminModeClick)
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.HelpOutline,
                    contentDescription = "Enter Admin Mode",
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )

                Spacer(modifier = Modifier.width(16.dp))

                Text(
                    text = "Enter Admin Mode",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.weight(1f)
                )

                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = null,
                    tint = Color(0xFFFF8500),
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Composable
fun SignOutFooter(
    onSignOutClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Button(
            onClick = onSignOutClick,
            shape = RoundedCornerShape(50),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFFF8500),
                contentColor = Color.White
            ),
            elevation = ButtonDefaults.buttonElevation(
                defaultElevation = 4.dp,
                pressedElevation = 2.dp
            ),
            modifier = Modifier
                .width(220.dp)
                .height(52.dp)
        ) {
            Text(
                text = "SIGN OUT",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Version 1.0.0",
            color = Color(0xFF5D606E),
            fontSize = 13.sp
        )
    }
}

// ==========================================
// MANAGE PROFILE SCREEN
// ==========================================

@Composable
fun ManageProfileScreen(
    profile: UserProfile,
    onBack: () -> Unit,
    onSave: (UserProfile) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    BackHandler { onBack() }

    var fullName by remember { mutableStateOf(profile.fullName) }
    var email by remember { mutableStateOf(profile.email) }
    var mobileNumber by remember { mutableStateOf(profile.mobileNumber) }
    var position by remember { mutableStateOf(profile.position) }
    var positionDropdownExpanded by remember { mutableStateOf(false) }

    val positions = listOf(
        "IT Support",
        "Inventory Manager",
        "Assignment Officer",
        "System Administrator",
        "Media & Production"
    )

    val currentInitials = remember(fullName) {
        val parts = fullName.trim().split("\\s+".toRegex()).filter { it.isNotEmpty() }
        when {
            parts.size >= 2 -> "${parts.first().first()}${parts.last().first()}".uppercase()
            parts.size == 1 -> parts.first().take(2).uppercase()
            else -> "LC"
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 12.dp)
            .padding(bottom = 32.dp)
    ) {
        BackTopBar(onBack = onBack)

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "MANAGE\nPROFILE",
            color = Color(0xFF2B3044),
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 6.sp,
            lineHeight = 34.sp
        )

        Spacer(modifier = Modifier.height(22.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(78.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFFBF6F3))
                        .border(2.dp, Color(0xFFFF8500), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = currentInitials,
                        color = Color(0xFF2B3044),
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFFF8500))
                        .clickable {
                            Toast.makeText(context, "Change photo clicked", Toast.LENGTH_SHORT).show()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CameraAlt,
                        contentDescription = "Camera",
                        tint = Color(0xFF2B3044),
                        modifier = Modifier.size(15.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column {
                Text(
                    text = "PROFILE PHOTO",
                    color = Color(0xFF4A4D5C),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            Toast.makeText(context, "Change photo clicked", Toast.LENGTH_SHORT).show()
                        },
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFFBF6F3),
                            contentColor = Color(0xFF2B3044)
                        ),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = "Change photo",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            Toast.makeText(context, "Photo removed", Toast.LENGTH_SHORT).show()
                        },
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, Color(0xFF2B3044)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = Color(0xFF2B3044)
                        ),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = "Remove",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        ProfileTextField(
            label = "Full name",
            value = fullName,
            onValueChange = { fullName = it },
            placeholder = "Enter your full name"
        )

        Spacer(modifier = Modifier.height(14.dp))

        ProfileTextField(
            label = "Email",
            value = email,
            onValueChange = { email = it },
            placeholder = "Enter your email",
            keyboardType = KeyboardType.Email
        )

        Spacer(modifier = Modifier.height(14.dp))

        ProfileTextField(
            label = "Mobile number (optional)",
            value = mobileNumber,
            onValueChange = { mobileNumber = it },
            placeholder = "+63 9XX XXX XXXX",
            keyboardType = KeyboardType.Phone
        )

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = "Position or ministry",
            color = Color(0xFF2B3044),
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 6.dp)
        )

        Box {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { positionDropdownExpanded = true },
                shape = RoundedCornerShape(50),
                color = Color(0xFFFBF6F3),
                border = BorderStroke(1.dp, Color(0xFF2B3044).copy(alpha = 0.6f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 15.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = position,
                        color = Color(0xFF3E4254),
                        fontSize = 15.sp,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = "Select Position",
                        tint = Color(0xFF2B3044)
                    )
                }
            }

            DropdownMenu(
                expanded = positionDropdownExpanded,
                onDismissRequest = { positionDropdownExpanded = false },
                modifier = Modifier.background(Color(0xFFFBF6F3))
            ) {
                positions.forEach { item ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = item,
                                color = Color(0xFF2B3044),
                                fontSize = 14.sp
                            )
                        },
                        onClick = {
                            position = item
                            positionDropdownExpanded = false
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = Color(0xFFFBF6F3)
        ) {
            Column(
                modifier = Modifier.padding(18.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.Lock,
                        contentDescription = "Locked",
                        tint = Color(0xFF2B3044),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Managed by an administrator",
                        color = Color(0xFF2B3044),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Roles",
                    color = Color(0xFF4A4D5C),
                    fontSize = 13.sp
                )

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AdminRoleChip("Viewer")
                    AdminRoleChip("Encoder")
                    AdminRoleChip("Assignment Officer")
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Status",
                        color = Color(0xFF4A4D5C),
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Color(0xFF6BBF2A))
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = "Active",
                                tint = Color(0xFF1F3A0D),
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Active",
                                color = Color(0xFF1F3A0D),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = { onBack() },
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, Color(0xFF2B3044)),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = Color(0xFF2B3044)
                ),
                modifier = Modifier
                    .weight(0.38f)
                    .height(50.dp)
            ) {
                Text(
                    text = "Cancel",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Button(
                onClick = {
                    Toast.makeText(context, "Profile saved!", Toast.LENGTH_SHORT).show()
                    onSave(
                        profile.copy(
                            fullName = fullName,
                            email = email,
                            mobileNumber = mobileNumber,
                            position = position
                        )
                    )
                },
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFFF8500),
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .weight(0.62f)
                    .height(50.dp)
            ) {
                Text(
                    text = "Save changes",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun ProfileTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            color = Color(0xFF2B3044),
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 6.dp)
        )

        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            placeholder = {
                Text(
                    text = placeholder,
                    color = Color(0xFF7B7E8C),
                    fontSize = 15.sp
                )
            },
            textStyle = TextStyle(
                color = Color(0xFF3E4254),
                fontSize = 15.sp
            ),
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            shape = RoundedCornerShape(50),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color(0xFFFBF6F3),
                unfocusedContainerColor = Color(0xFFFBF6F3),
                focusedBorderColor = Color(0xFFFF8500),
                unfocusedBorderColor = Color(0xFF2B3044).copy(alpha = 0.6f),
                cursorColor = Color(0xFF2B3044)
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun AdminRoleChip(text: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(Color(0xFFF9C87C))
            .padding(horizontal = 12.dp, vertical = 5.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = Color(0xFF2B3044),
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
    }
}

// ==========================================
// SECURITY SCREEN
// ==========================================

@Composable
fun SecurityScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    BackHandler { onBack() }

    val onSecurityItemClicked: (String) -> Unit = { title ->
        Toast.makeText(context, "Clicked: $title", Toast.LENGTH_SHORT).show()
    }

    val securityControlItems = listOf(
        MenuItemData("Active Sessions", Icons.Outlined.Person) { onSecurityItemClicked("Active Sessions") },
        MenuItemData("Login Alerts", Icons.Outlined.Person) { onSecurityItemClicked("Login Alerts") },
        MenuItemData("Recent Security Activity", Icons.Outlined.Person) { onSecurityItemClicked("Recent Security Activity") }
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(vertical = 12.dp)
            .padding(bottom = 32.dp)
    ) {
        Box(modifier = Modifier.padding(horizontal = 24.dp)) {
            BackTopBar(onBack = onBack)
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "SECURITY",
            color = Color(0xFF2B3044),
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 6.sp,
            modifier = Modifier.padding(horizontal = 24.dp)
        )

        Spacer(modifier = Modifier.height(22.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
        ) {
            Text(
                text = "LOGIN AND RECOVERY",
                color = Color(0xFF5D606E),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(50),
                color = Color(0xFFFBF6F3),
                border = BorderStroke(1.dp, Color(0xFF2B3044).copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSecurityItemClicked("Change Password") }
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.LockReset,
                        contentDescription = "Change Password",
                        tint = Color(0xFF2B3044),
                        modifier = Modifier.size(28.dp)
                    )

                    Spacer(modifier = Modifier.width(16.dp))

                    Text(
                        text = "Change Password",
                        color = Color(0xFF2B3044),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.weight(1f)
                    )

                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        tint = Color(0xFF2B3044),
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        MenuSection(
            title = "SECURITY CONTROLS",
            items = securityControlItems
        )
    }
}

// ==========================================
// NOTIFICATIONS SCREEN
// ==========================================

@Composable
fun NotificationsScreen(
    settings: Map<String, Boolean>,
    onToggle: (String, Boolean) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    val assetsItems = listOf(
        NotificationToggleItem(
            key = "checked_out",
            title = "Assets checked out to you",
            subtitle = "Receive notifications about the assets you hold"
        ),
        NotificationToggleItem(
            key = "return_due",
            title = "Return due or overdue",
            subtitle = "Notify you when an asset is overdue"
        ),
        NotificationToggleItem(
            key = "unusable_assets",
            title = "Unusable assets",
            subtitle = "Receive notifications of assets that needs attention or unusable"
        )
    )

    val auditItems = listOf(
        NotificationToggleItem(
            key = "audit_due",
            title = "Audit due",
            subtitle = "Receive notifications about assets that are on due"
        ),
        NotificationToggleItem(
            key = "not_verified",
            title = "Not verified assets",
            subtitle = "Receive notifications of assets that are not verified within 90 days"
        )
    )

    val accountAndRolesItems = listOf(
        NotificationToggleItem(
            key = "role_changes",
            title = "Role changes",
            subtitle = "Receive notifications about changes in your roles"
        ),
        NotificationToggleItem(
            key = "login_another_device",
            title = "Login on another device",
            subtitle = "Get notified when a new login is detected on another device"
        ),
        NotificationToggleItem(
            key = "admin_mode_entered",
            title = "Admin mode entered",
            subtitle = "Get notified when you or someone entered admin mode using your account"
        )
    )

    val systemItems = listOf(
        NotificationToggleItem(
            key = "sync_offline",
            title = "Sync or offline reminders",
            subtitle = "Receive offline notifications"
        ),
        NotificationToggleItem(
            key = "app_updates",
            title = "App Updates",
            subtitle = "Get notified when a new updates is released"
        )
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(vertical = 12.dp)
            .padding(bottom = 32.dp)
    ) {
        Box(modifier = Modifier.padding(horizontal = 24.dp)) {
            BackTopBar(onBack = onBack)
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "NOTIFICATIONS",
            color = Color(0xFF2B3044),
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 5.sp,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 24.dp)
        )

        Spacer(modifier = Modifier.height(20.dp))

        NotificationSection(
            title = "ASSETS",
            items = assetsItems,
            settings = settings,
            onToggle = onToggle
        )

        Spacer(modifier = Modifier.height(20.dp))

        NotificationSection(
            title = "AUDIT",
            items = auditItems,
            settings = settings,
            onToggle = onToggle
        )

        Spacer(modifier = Modifier.height(20.dp))

        NotificationSection(
            title = "ACCOUNT AND ROLES",
            items = accountAndRolesItems,
            settings = settings,
            onToggle = onToggle
        )

        Spacer(modifier = Modifier.height(20.dp))

        NotificationSection(
            title = "SYSTEM",
            items = systemItems,
            settings = settings,
            onToggle = onToggle
        )
    }
}

@Composable
fun NotificationSection(
    title: String,
    items: List<NotificationToggleItem>,
    settings: Map<String, Boolean>,
    onToggle: (String, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
    ) {
        Text(
            text = title,
            color = Color(0xFF5D606E),
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.5.sp,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = Color(0xFFFBF6F3),
            border = BorderStroke(1.dp, Color(0xFF2B3044).copy(alpha = 0.5f))
        ) {
            Column {
                items.forEachIndexed { index, item ->
                    val isChecked = settings[item.key] ?: false
                    NotificationToggleRow(
                        item = item,
                        checked = isChecked,
                        onCheckedChange = { onToggle(item.key, it) }
                    )
                    if (index < items.lastIndex) {
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            thickness = 1.dp,
                            color = Color(0xFF2B3044).copy(alpha = 0.15f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun NotificationToggleRow(
    item: NotificationToggleItem,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Outlined.HelpOutline,
            contentDescription = item.title,
            tint = Color(0xFF2B3044),
            modifier = Modifier.size(28.dp)
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 8.dp)
        ) {
            Text(
                text = item.title,
                color = Color(0xFF2B3044),
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = item.subtitle,
                color = Color(0xFF6B6E7B),
                fontSize = 11.sp,
                fontStyle = FontStyle.Italic,
                lineHeight = 14.sp
            )
        }

        Text(
            text = if (checked) "On" else "Off",
            color = Color(0xFF2B3044),
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(end = 8.dp)
        )

        CustomNotificationSwitch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}

@Composable
fun CustomNotificationSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val trackColor by animateColorAsState(
        targetValue = if (checked) Color(0xFFFF8500) else Color(0xFF5A617A),
        label = "trackColor"
    )
    val thumbColor by animateColorAsState(
        targetValue = if (checked) Color.White else Color(0xFF2B3044),
        label = "thumbColor"
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 24.dp else 4.dp,
        label = "thumbOffset"
    )

    Box(
        modifier = Modifier
            .width(52.dp)
            .height(30.dp)
            .clip(RoundedCornerShape(50))
            .background(trackColor)
            .clickable { onCheckedChange(!checked) },
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .size(22.dp)
                .clip(CircleShape)
                .background(thumbColor)
        )
    }
}

@Composable
fun BackTopBar(onBack: () -> Unit) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable { onBack() }
            .padding(vertical = 4.dp, horizontal = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
            contentDescription = "Back",
            tint = Color(0xFF2B3044),
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = "Back",
            color = Color(0xFF6B6E7B),
            fontSize = 13.sp,
            fontStyle = FontStyle.Italic
        )
    }
}

@Preview(showBackground = true, heightDp = 1200)
@Composable
fun NotificationsScreenPreview() {
    MenuScreenTheme {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color(0xFFF6D5B8)
        ) { innerPadding ->
            NotificationsScreen(
                settings = mapOf(
                    "checked_out" to true,
                    "return_due" to true,
                    "unusable_assets" to true,
                    "audit_due" to false,
                    "not_verified" to true,
                    "role_changes" to false,
                    "login_another_device" to true,
                    "admin_mode_entered" to true,
                    "sync_offline" to false,
                    "app_updates" to true
                ),
                onToggle = { _, _ -> },
                onBack = {},
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}
