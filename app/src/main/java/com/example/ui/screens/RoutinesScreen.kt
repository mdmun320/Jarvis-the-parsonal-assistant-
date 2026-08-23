package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Routine
import com.example.ui.components.RoutineCard
import com.example.ui.theme.SleekBackground
import com.example.ui.theme.SleekBlue
import com.example.ui.theme.SleekBlueDark
import com.example.ui.theme.SleekBlueLight
import com.example.ui.theme.SleekBorder
import com.example.ui.theme.SleekBorderLight
import com.example.ui.theme.SleekIndigo
import com.example.ui.theme.SleekSurface
import com.example.ui.theme.SleekSurfaceElevated
import com.example.ui.theme.SleekTextBody
import com.example.ui.theme.SleekTextPrimary
import com.example.ui.theme.SleekTextSecondary
import com.example.ui.theme.SleekTextTertiary

@Composable
fun RoutinesScreen(
    routines: List<Routine>,
    onExecuteRoutine: (Routine) -> Unit,
    onDeleteRoutine: (Routine) -> Unit,
    onAddRoutine: (String, String, String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showAddDialog by remember { mutableStateOf(false) }

    var routineTitle by remember { mutableStateOf("") }
    var routineTrigger by remember { mutableStateOf("") }
    var routineDesc by remember { mutableStateOf("") }
    var routineActions by remember { mutableStateOf("SET_VOLUME:80,LIST_NOTES") }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = SleekBackground,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = SleekBlue,
                contentColor = Color.White,
                shape = CircleShape,
                modifier = Modifier.testTag("add_routine_fab")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Routine")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header Info Card
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = SleekSurface),
                    border = BorderStroke(1.dp, SleekBorder),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .background(Brush.linearGradient(listOf(SleekBlueLight, SleekIndigo)), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Bolt,
                                contentDescription = "Routines",
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column {
                            Text(
                                text = "Automation Routines",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = SleekTextPrimary
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Execute multiple phone actions with a single voice trigger or tap",
                                fontSize = 12.sp,
                                color = SleekTextSecondary,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }
            }

            items(routines, key = { it.id }) { routine ->
                RoutineCard(
                    routine = routine,
                    onExecute = onExecuteRoutine,
                    onDelete = onDeleteRoutine
                )
            }

            item {
                Spacer(modifier = Modifier.height(60.dp))
            }
        }
    }

    // Add Custom Routine Dialog
    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            containerColor = SleekSurface,
            shape = RoundedCornerShape(24.dp),
            title = {
                Text("Create Custom Automation", color = SleekTextPrimary, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = routineTitle,
                        onValueChange = { routineTitle = it },
                        label = { Text("Routine Title (e.g. Workout Mode)") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = SleekTextPrimary,
                            unfocusedTextColor = SleekTextPrimary,
                            focusedBorderColor = SleekBlue,
                            unfocusedBorderColor = SleekBorder
                        ),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("routine_title_input")
                    )

                    OutlinedTextField(
                        value = routineTrigger,
                        onValueChange = { routineTrigger = it },
                        label = { Text("Voice Trigger (e.g. Start Workout)") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = SleekTextPrimary,
                            unfocusedTextColor = SleekTextPrimary,
                            focusedBorderColor = SleekBlue,
                            unfocusedBorderColor = SleekBorder
                        ),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("routine_trigger_input")
                    )

                    OutlinedTextField(
                        value = routineDesc,
                        onValueChange = { routineDesc = it },
                        label = { Text("Description") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = SleekTextPrimary,
                            unfocusedTextColor = SleekTextPrimary,
                            focusedBorderColor = SleekBlue,
                            unfocusedBorderColor = SleekBorder
                        ),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("routine_desc_input")
                    )

                    OutlinedTextField(
                        value = routineActions,
                        onValueChange = { routineActions = it },
                        label = { Text("Action Sequence (Comma separated)") },
                        placeholder = { Text("SET_VOLUME:90,TOGGLE_FLASHLIGHT:ON") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = SleekTextPrimary,
                            unfocusedTextColor = SleekTextPrimary,
                            focusedBorderColor = SleekBlue,
                            unfocusedBorderColor = SleekBorder
                        ),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("routine_actions_input")
                    )
                    Text(
                        text = "Available action tags: SET_VOLUME:X, TOGGLE_FLASHLIGHT:ON/OFF, MUTE_SOUND, VIBRATE_MODE, BATTERY_STATUS, LIST_NOTES, SET_ALARM:07:00",
                        fontSize = 11.sp,
                        color = SleekTextTertiary
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (routineTitle.isNotBlank()) {
                            onAddRoutine(
                                routineTitle,
                                routineTrigger.ifBlank { routineTitle },
                                routineDesc.ifBlank { "Custom automated routine" },
                                routineActions
                            )
                            routineTitle = ""
                            routineTrigger = ""
                            routineDesc = ""
                            showAddDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SleekBlue),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("save_routine_button")
                ) {
                    Text("Save Routine", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("Cancel", color = SleekTextSecondary)
                }
            }
        )
    }
}
