package com.sanyaa.live.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.sanyaa.live.ui.theme.*

@Composable
fun ProfileScreen() {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Account", style = MaterialTheme.typography.headlineMedium) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = IvoryWhite)
            )
        },
        containerColor = IvoryWhite
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            // Profile header
            Card(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(RoseSoft),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Person, contentDescription = null, tint = RosePrimary, modifier = Modifier.size(36.dp))
                    }
                    Spacer(Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Guest User", style = MaterialTheme.typography.titleLarge)
                        Text("Sign in to access your orders & more", style = MaterialTheme.typography.bodyMedium, color = GrayMedium)
                    }
                    Icon(Icons.Default.ChevronRight, contentDescription = null, tint = GrayMedium)
                }
            }

            // Sign in button
            Button(
                onClick = {},
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = RosePrimary)
            ) {
                Text("Sign In / Create Account", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(vertical = 4.dp))
            }

            Spacer(Modifier.height(24.dp))

            // Orders section
            SectionLabel("My Orders")
            ProfileMenuRow(icon = Icons.Default.ShoppingBag, label = "My Orders", sublabel = "Track, return or buy again")
            ProfileMenuRow(icon = Icons.Default.LocalOffer, label = "My Coupons", sublabel = "View available offers")
            ProfileMenuRow(icon = Icons.Default.FavoriteBorder, label = "Wishlist", sublabel = "Items you saved")

            Spacer(Modifier.height(8.dp))

            // Settings section
            SectionLabel("Settings")
            ProfileMenuRow(icon = Icons.Default.LocationOn, label = "Saved Addresses", sublabel = "Add or edit delivery addresses")
            ProfileMenuRow(icon = Icons.Default.Notifications, label = "Notifications", sublabel = "Manage alerts")
            ProfileMenuRow(icon = Icons.Default.Language, label = "Language", sublabel = "English")

            Spacer(Modifier.height(8.dp))

            // Support section
            SectionLabel("Help & Support")
            ProfileMenuRow(icon = Icons.Default.Help, label = "Help Center", sublabel = "FAQs and support")
            ProfileMenuRow(icon = Icons.Default.Policy, label = "Privacy Policy")
            ProfileMenuRow(icon = Icons.Default.Description, label = "Terms & Conditions")

            Spacer(Modifier.height(24.dp))

            // App info
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Sanyaa Live", style = MaterialTheme.typography.titleLarge, color = RosePrimary)
                Spacer(Modifier.height(2.dp))
                Text("Version 1.0.0 · Women's Fashion", style = MaterialTheme.typography.bodyMedium, color = GrayMedium)
            }

            Spacer(Modifier.height(100.dp))
        }
    }
}

@Composable
private fun SectionLabel(label: String) {
    Text(
        label,
        style = MaterialTheme.typography.labelLarge,
        color = GrayMedium,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
    )
}

@Composable
private fun ProfileMenuRow(
    icon: ImageVector,
    label: String,
    sublabel: String = "",
    onClick: () -> Unit = {}
) {
    Surface(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        color = SurfaceWhite
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(shape = RoundedCornerShape(10.dp), color = RoseSoft, modifier = Modifier.size(40.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = RosePrimary, modifier = Modifier.size(20.dp))
                }
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(label, style = MaterialTheme.typography.titleMedium)
                if (sublabel.isNotEmpty()) {
                    Text(sublabel, style = MaterialTheme.typography.bodyMedium, color = GrayMedium)
                }
            }
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = GrayLight)
        }
    }
    Divider(modifier = Modifier.padding(start = 70.dp), color = DividerColor)
}
