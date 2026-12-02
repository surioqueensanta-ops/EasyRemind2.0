package com.app.easyremind.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.dp
import com.app.easyremind.R
import com.app.easyremind.ui.components.AppLogo
import com.app.easyremind.ui.components.NeoCard

private data class TeamMember(
    val name: String,
    val role: String,
    @param:DrawableRes val photoRes: Int? = null,
)

private val teamMembers = listOf(
    TeamMember("Balansag, Geraldine R.", "Project Manager / Requirements Lead", photoRes = R.drawable.balansag),
    TeamMember("Balanquit, Junel M.", "UI/UX & Frontend Developer", photoRes = R.drawable.balanquit),
    TeamMember("Surio, Queensanta B.", "Backend / Data & Logic Developer", photoRes = R.drawable.surio),
    TeamMember("Quimbo, Elizamae L.", "Reminder, Testing & Integration Lead", photoRes = R.drawable.quimbo),
)

@Composable
fun AboutScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val versionName = context.packageManager.getPackageInfo(context.packageName, 0).versionName.orEmpty()
    val colors = MaterialTheme.colorScheme
    Column(Modifier.fillMaxSize().background(colors.background)) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = colors.onBackground)
            }
            Text("About", style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold, color = colors.onBackground)
        }
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            AppLogo(size = 80.dp)
            Spacer(Modifier.height(16.dp))
            Text("EasyRemind", style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold, color = colors.onBackground)
            Spacer(Modifier.height(4.dp))
            Text("Version $versionName", style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant)
            Spacer(Modifier.height(20.dp))
            Text(
                "EasyRemind helps students organize their weekly class schedules and receive reminders before each class. With a built-in focus timer, students can also manage their study sessions. Schedules are saved on the device and remain available offline.",
                style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(24.dp))
            NeoCard(Modifier.fillMaxWidth(), contentPadding = 18.dp) {
                Text("Developed by", modifier = Modifier.fillMaxWidth(),
                    style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center,
                    fontWeight = FontWeight.SemiBold, color = colors.onSurface)
                Spacer(Modifier.height(16.dp))
                HorizontalDivider(color = colors.outlineVariant)
                Spacer(Modifier.height(16.dp))
                Column {
                    teamMembers.forEachIndexed { index, member ->
                        MemberRow(member)
                        if (index < teamMembers.lastIndex) {
                            Spacer(Modifier.height(16.dp))
                            HorizontalDivider(color = colors.outlineVariant)
                            Spacer(Modifier.height(16.dp))
                        }
                    }
                }
                Spacer(Modifier.height(18.dp))
                HorizontalDivider(color = colors.outlineVariant)
                Spacer(Modifier.height(12.dp))
                Text("IT102 — Mobile Application Development\nFinal Project",
                    modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
            }
            Spacer(Modifier.height(24.dp))
            Text("Made for students.\nBuilt for focus.", style = MaterialTheme.typography.bodyMedium,
                color = colors.primary, textAlign = TextAlign.Center)
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun MemberRow(member: TeamMember) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(Modifier.size(52.dp).clip(CircleShape)
            .background(MaterialTheme.colorScheme.primaryContainer), contentAlignment = Alignment.Center) {
            val photo = member.photoRes
            if (photo != null) {
                Image(painterResource(photo), contentDescription = "Photo of ${member.name}",
                    modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
            } else {
                Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(28.dp),
                    tint = MaterialTheme.colorScheme.onPrimaryContainer)
            }
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(member.name, style = MaterialTheme.typography.bodyMedium,
                fontSize = 16.sp, fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface)
            Text(member.role, style = MaterialTheme.typography.bodySmall, fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
