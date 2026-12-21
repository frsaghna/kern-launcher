package com.kern.launcher.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.kern.launcher.command.CommandRegistry
import com.kern.launcher.ui.theme.KernTextSecondary

/**
 * Help manual generated from CommandRegistry, so it can never drift
 * from the commands the parser actually accepts.
 */
@Composable
fun HelpDialog(
    sharpCorners: Boolean,
    onDismiss: () -> Unit
) {
    val cornerRadius = if (sharpCorners) 0.dp else 12.dp

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(cornerRadius))
                .border(1.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(cornerRadius)),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "KERN MANUAL",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            fontSize = 18.sp
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }

                CommandRegistry.specs.groupBy { it.section }.forEach { (section, specs) ->
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "$section:",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    specs.forEach { spec ->
                        HelpItem(spec.usage, spec.description)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "KEYBOARD & GESTURE SHORTCUTS:",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                )
                Spacer(modifier = Modifier.height(6.dp))
                HelpItem("Enter / Return", "Execute selected item or command")
                HelpItem("Up / Down Arrow", "Navigate command history")
                HelpItem("Swipe Left / Right", "Launch your assigned app shortcuts")
                HelpItem("Tap Clock / Date", "Open System Clock / Calendar apps")

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape = RoundedCornerShape(cornerRadius),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("CLOSE MANUAL", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun HelpItem(command: String, description: String) {
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Text(
            text = command,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
        )
        Text(
            text = description,
            style = MaterialTheme.typography.labelSmall.copy(
                color = KernTextSecondary,
                fontSize = 12.sp
            )
        )
    }
}
