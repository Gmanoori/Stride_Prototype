package com.runclubv1.stride

import android.app.DatePickerDialog
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.BorderStroke
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.draw.clip
import java.time.LocalDate

private const val TOTAL_STEPS = 13

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(
    state: AppUiState,
    viewModel: StrideViewModel,
) {
    val draft = state.draft
    val step = state.onboardingStep.coerceIn(0, TOTAL_STEPS - 1)
    val context = LocalContext.current
    val emailValid = isValidEmail(draft.email)
    val phoneValid = isValidIndianPhone(draft.whatsapp)
    val openBirthDatePicker = {
        val initialDate = parseDateOfBirth(draft.dob) ?: LocalDate.now().minusYears(18)
        DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                viewModel.updateDraft(
                    draft.copy(dob = LocalDate.of(year, month + 1, dayOfMonth).toString()),
                )
            },
            initialDate.year,
            initialDate.monthValue - 1,
            initialDate.dayOfMonth,
        ).apply {
            datePicker.maxDate = System.currentTimeMillis()
        }.show()
    }
    val canContinue = when (step) {
        0 -> draft.fullName.isNotBlank()
        1 -> isValidDateOfBirth(draft.dob)
        2 -> emailValid
        3 -> phoneValid
        7 -> draft.pincode.matches(Regex("^\\d{6}$"))
        else -> true
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 22.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Icon(Icons.AutoMirrored.Filled.DirectionsRun, contentDescription = null, tint = StrideBlue)
            Column(modifier = Modifier.weight(1f)) {
                Text("STRIDE", fontWeight = FontWeight.Black, fontSize = 17.sp, letterSpacing = 1.4.sp)
                Text(if (state.editingPassport) "Runner Passport" else "Your running community", color = Muted, fontSize = 12.sp)
            }
            if (state.editingPassport) {
                IconButton(onClick = viewModel::cancelPassportEdit) {
                    Icon(Icons.Default.Close, contentDescription = "Close profile editing", tint = Muted)
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("STEP ${step + 1} OF $TOTAL_STEPS", color = StrideBlue, fontWeight = FontWeight.Bold, fontSize = 11.sp, letterSpacing = 1.sp)
            androidx.compose.material3.LinearProgressIndicator(
                progress = { (step + 1).toFloat() / TOTAL_STEPS },
                modifier = Modifier.fillMaxWidth(),
                color = StrideBlue,
                trackColor = Border,
            )
        }

        AnimatedContent(
            targetState = step,
            transitionSpec = {
                (slideInHorizontally { it / 5 } + fadeIn()) togetherWith
                    (slideOutHorizontally { -it / 5 } + fadeOut())
            },
            label = "onboarding-question",
        ) { targetStep ->
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(
                    text = stepTitle(targetStep),
                    color = Ink,
                    fontSize = 28.sp,
                    lineHeight = 34.sp,
                    fontWeight = FontWeight.Bold,
                )
                Text(stepHint(targetStep), color = Muted, fontSize = 14.sp, lineHeight = 20.sp)
                when (targetStep) {
                    0 -> OutlinedTextField(
                        value = draft.fullName,
                        onValueChange = { viewModel.updateDraft(draft.copy(fullName = it)) },
                        label = { Text("Full name") },
                        placeholder = { Text("Your name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    1 -> {
                        OutlinedTextField(
                            value = formatDateOfBirth(draft.dob),
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Date of birth") },
                            placeholder = { Text("Choose your date of birth") },
                            isError = draft.dob.isNotBlank() && !isValidDateOfBirth(draft.dob),
                            trailingIcon = {
                                IconButton(onClick = openBirthDatePicker) {
                                    Icon(Icons.Default.CalendarToday, contentDescription = "Choose date of birth")
                                }
                            },
                            supportingText = {
                                val age = ageFromDateOfBirth(draft.dob)
                                when {
                                    draft.dob.isBlank() -> Text("Select a date from the calendar.")
                                    age == null -> Text("Select a valid date in the past.", color = ErrorRed)
                                    else -> Text("$age years old")
                                }
                            },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        QuietButton("Open calendar", onClick = openBirthDatePicker)
                    }
                    2 -> {
                        OutlinedTextField(
                            value = draft.email,
                            onValueChange = { viewModel.updateDraft(draft.copy(email = it.trim())) },
                            label = { Text("Email address") },
                            placeholder = { Text("you@example.com") },
                            isError = draft.email.isNotBlank() && !emailValid,
                            supportingText = {
                                if (draft.email.isNotBlank() && !emailValid) {
                                    Text("Enter a valid email address and domain.", color = ErrorRed)
                                } else {
                                    Text("Use a valid address, such as you@example.com.")
                                }
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    3 -> {
                        OutlinedTextField(
                            value = draft.whatsapp,
                            onValueChange = {
                                viewModel.updateDraft(draft.copy(whatsapp = normalizeIndianPhone(it)))
                            },
                            label = { Text("10-digit WhatsApp number") },
                            placeholder = { Text("98765 43210") },
                            isError = draft.whatsapp.isNotEmpty() && !phoneValid,
                            supportingText = {
                                if (draft.whatsapp.isNotEmpty() && !phoneValid) {
                                    Text("Enter exactly 10 digits. Do not include +91.", color = ErrorRed)
                                } else {
                                    Text("India only. Enter the number without a country code.")
                                }
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    4 -> ChoiceGrid(
                        choices = listOf("Never run", "Occasional / C25K", "Regular 5k/10k", "Marathoner"),
                        selected = setOf(draft.familiarity),
                        onSelect = { viewModel.updateDraft(draft.copy(familiarity = it)) },
                    )
                    5 -> ChoiceGrid(
                        choices = listOf("1-3 km", "5 km", "10 km", "21 km+"),
                        selected = setOf(draft.distanceGoal),
                        onSelect = { viewModel.updateDraft(draft.copy(distanceGoal = it)) },
                    )
                    6 -> ChoiceGrid(
                        choices = listOf("Casual", "Discipline", "Meet people", "Jamming", "Food & Bites", "Race prep"),
                        selected = draft.lookingFor.toSet(),
                        onSelect = { value ->
                            viewModel.updateDraft(draft.copy(lookingFor = draft.lookingFor.toggle(value)))
                        },
                    )
                    7 -> OutlinedTextField(
                        value = draft.pincode,
                        onValueChange = { viewModel.updateDraft(draft.copy(pincode = it.filter(Char::isDigit).take(6))) },
                        label = { Text("Pincode") },
                        placeholder = { Text("560001") },
                        supportingText = { Text("Runs are matched using the pincode you enter, not GPS.") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    8 -> ChoiceGrid(
                        choices = listOf("3 km", "5 km", "10 km", "20 km"),
                        selected = setOf("${draft.radiusKm} km"),
                        onSelect = { viewModel.updateDraft(draft.copy(radiusKm = it.substringBefore(' ').toInt())) },
                    )
                    9 -> ChoiceGrid(
                        choices = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"),
                        selected = draft.activeDays.toSet(),
                        onSelect = { value ->
                            viewModel.updateDraft(draft.copy(activeDays = draft.activeDays.toggle(value)))
                        },
                    )
                    10 -> ChoiceGrid(
                        choices = listOf("Early Morning", "Morning", "Evening", "Night"),
                        selected = draft.activeSlots.toSet(),
                        onSelect = { value ->
                            viewModel.updateDraft(draft.copy(activeSlots = draft.activeSlots.toggle(value)))
                        },
                    )
                    11 -> Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        ThemeModeCard(
                            modifier = Modifier.weight(1f),
                            mode = StrideThemeMode.DAY,
                            selected = state.themeMode == StrideThemeMode.DAY,
                            onClick = { viewModel.setThemeMode(StrideThemeMode.DAY) },
                        )
                        ThemeModeCard(
                            modifier = Modifier.weight(1f),
                            mode = StrideThemeMode.NIGHT,
                            selected = state.themeMode == StrideThemeMode.NIGHT,
                            onClick = { viewModel.setThemeMode(StrideThemeMode.NIGHT) },
                        )
                    }
                    12 -> OutlinedTextField(
                        value = draft.referrals.joinToString(", "),
                        onValueChange = { value ->
                            viewModel.updateDraft(
                                draft.copy(
                                    referrals = value.split(',', '\n').map(String::trim).filter(String::isNotBlank),
                                ),
                            )
                        },
                        label = { Text("Friends to invite (optional)") },
                        placeholder = { Text("Add names separated by commas") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (step > 0) {
                IconButton(onClick = viewModel::previousOnboardingStep) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Previous question", tint = StrideBlue)
                }
            }
            PrimaryButton(
                text = when {
                    step == TOTAL_STEPS - 1 && state.editingPassport -> "Save passport"
                    step == TOTAL_STEPS - 1 -> "Find my runs"
                    else -> "Continue"
                },
                modifier = Modifier.weight(1f),
                enabled = canContinue,
                onClick = {
                    if (step == TOTAL_STEPS - 1) viewModel.savePassport() else viewModel.nextOnboardingStep()
                },
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChoiceGrid(
    choices: List<String>,
    selected: Set<String>,
    onSelect: (String) -> Unit,
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        choices.forEach { choice ->
            ChoiceChip(
                label = choice,
                selected = choice in selected,
                onClick = { onSelect(choice) },
            )
        }
    }
}

private fun stepTitle(step: Int) = when (step) {
    0 -> "What should we call you?"
    1 -> "When’s your birthday?"
    2 -> "Where can we email you?"
    3 -> "What’s your WhatsApp number?"
    4 -> "How familiar are you with running?"
    5 -> "What distance are you working toward?"
    6 -> "What are you looking for in a run club?"
    7 -> "Where should we look for runs?"
    8 -> "How far are you happy to travel?"
    9 -> "Which days work for you?"
    10 -> "What time do you like to run?"
    11 -> "How would you like Stride to feel?"
    else -> "Who should we invite along?"
}

private fun stepHint(step: Int) = when (step) {
    0 -> "Your running passport starts with your name."
    1 -> "We’ll use this to calculate your age for your passport."
    2 -> "Only used for Stride updates and your bookings."
    3 -> "Run groups coordinate through WhatsApp."
    4 -> "There’s a welcoming group for every starting point."
    5 -> "We’ll use your goal to make run suggestions feel right."
    6 -> "Choose as many as you like."
    7 -> "Stride uses only the location information you provide."
    8 -> "Choose a radius for nearby run suggestions."
    9 -> "Select any days that usually work."
    10 -> "Pick the time windows you prefer."
    11 -> "Choose a look. The colors and moving backdrop update right away."
    else -> "This is optional. Separate multiple names with commas."
}

@Composable
private fun ThemeModeCard(
    modifier: Modifier,
    mode: StrideThemeMode,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val isDay = mode == StrideThemeMode.DAY
    val previewColors = if (isDay) {
        listOf(Color(0xFFDBF5FB), Color(0xFF9ED6E8))
    } else {
        listOf(Color(0xFF172640), Color(0xFF344F73))
    }
    Card(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        border = if (selected) BorderStroke(2.dp, StrideBlue) else null,
        colors = CardDefaults.cardColors(containerColor = White),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(68.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Brush.linearGradient(previewColors)),
                contentAlignment = Alignment.Center,
            ) {
                Text(if (isDay) "WATER" else "STARS", color = if (isDay) Color(0xFF416F81) else Color(0xFFD9E9FF), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
            }
            Text(mode.label, color = Ink, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Text(mode.description, color = Muted, fontSize = 11.sp, lineHeight = 15.sp)
            if (selected) {
                Text("Selected", color = StrideBlue, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

private fun List<String>.toggle(value: String): List<String> =
    if (value in this) filterNot { it == value } else this + value
