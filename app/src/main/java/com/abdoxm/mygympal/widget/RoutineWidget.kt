package com.abdoxm.mygympal.widget

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.*
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.action.clickable
import androidx.glance.appwidget.*
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.layout.*
import androidx.glance.layout.Alignment
import androidx.glance.state.GlanceStateDefinition
import androidx.glance.state.PreferencesGlanceStateDefinition
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import androidx.glance.ColorFilter
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.appWidgetBackground
import com.abdoxm.mygympal.MainActivity
import com.abdoxm.mygympal.data.local.AppDatabase
import com.abdoxm.mygympal.data.model.Routine
import com.abdoxm.mygympal.data.model.BodyPart
import com.abdoxm.mygympal.data.model.Day
import kotlinx.coroutines.flow.first
import java.util.Calendar
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.glance.appwidget.provideContent
import androidx.glance.GlanceTheme
import androidx.glance.action.Action
import androidx.glance.text.TextAlign
import com.abdoxm.mygympal.R

class RoutineCarouselWidget : GlanceAppWidget() {

    override var stateDefinition: GlanceStateDefinition<*> = PreferencesGlanceStateDefinition

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val db = AppDatabase.getDatabase(context)
        val allRoutines = db.routineDao().getAllRoutines().first()

        val calendar = Calendar.getInstance()
        val dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK)
        val currentDay = mapCalendarDayToDay(dayOfWeek)

        val filteredRoutines = allRoutines.filter {
            it.trainingDay == currentDay || it.replaceDay == currentDay
        }

        provideContent {
            GlanceTheme {
                val prefs = currentState<Preferences>()
                val currentIndex = prefs[intPreferencesKey("current_index")] ?: 0

                if (filteredRoutines.isEmpty()) {
                    EmptyDayWidgetContent()
                } else {
                    val safeIndex =
                        if (currentIndex < 0) filteredRoutines.size - 1 else if (currentIndex >= filteredRoutines.size) 0 else currentIndex
                    val routine = filteredRoutines[safeIndex]
                    RoutineWidgetContent(context, routine, safeIndex, filteredRoutines.size)
                }
            }
        }
    }

    private fun mapCalendarDayToDay(dayOfWeek: Int): Day {
        return when (dayOfWeek) {
            Calendar.MONDAY -> Day.MONDAY
            Calendar.TUESDAY -> Day.TUESDAY
            Calendar.WEDNESDAY -> Day.WEDNESDAY
            Calendar.THURSDAY -> Day.THURSDAY
            Calendar.FRIDAY -> Day.FRIDAY
            Calendar.SATURDAY -> Day.SATURDAY
            Calendar.SUNDAY -> Day.SUNDAY
            else -> Day.MONDAY // Fallback
        }
    }

    @Composable
    private fun EmptyDayWidgetContent() {
        Box(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(GlanceTheme.colors.surface)
                .appWidgetBackground()
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "No routines scheduled for today.\nRest day!",
                style = TextStyle(
                    textAlign = TextAlign.Center,
                    color = GlanceTheme.colors.onSurface
                )
            )
        }
    }

    @Composable
    private fun EmptyWidgetContent() {
        Box(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(GlanceTheme.colors.surface)
                .appWidgetBackground()
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "No routines yet.\nOpen app to create one.",
                style = TextStyle(
                    textAlign = TextAlign.Center,
                    color = GlanceTheme.colors.onSurface
                )
            )
        }
    }

    @Composable
    private fun RoutineWidgetContent(
        context: Context,
        routine: Routine,
        index: Int,
        total: Int
    ) {
        Box(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(color = Color(0xFFEAEAEA))
                .appWidgetBackground()
                .cornerRadius(16.dp)
                .clickable(
                    onClick = actionRunCallback<OpenRoutineAction>(
                        actionParametersOf(RoutineIdKey to routine.id.toString())
                    )
                )
        ) {
            Row(
                modifier = GlanceModifier.fillMaxSize().padding(8.dp),
                horizontalAlignment = Alignment.End,
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = GlanceModifier
                        .size(100.dp)
                        .background(Color.White)

                        .cornerRadius(30.dp),
                    contentAlignment = Alignment.Center
                ) {
                    // Base Background
                    Image(
                        provider = ImageProvider(R.drawable.body_neutral),
                        contentDescription = "Body Background",
                        modifier = GlanceModifier.size(90.dp)
                    )
                    
                    // Overlaid Muscle Icons
                    routine.targetMuscles.forEach { bodyPart ->
                        Image(
                            provider = ImageProvider(getIconForBodyPart(bodyPart)),
                            contentDescription = bodyPart.displayName,
                            modifier = GlanceModifier.size(90.dp)
                        )
                    }
                }
            }

            Column(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalAlignment = Alignment.Bottom,
                horizontalAlignment = Alignment.Start
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        provider = ImageProvider(R.drawable.dumble),
                        contentDescription = "Routine Icon",
                        modifier = GlanceModifier.size(24.dp),
                    )
                    Spacer(modifier = GlanceModifier.width(8.dp))
                    Text(
                        text = routine.name,
                        style = TextStyle(
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = ColorProvider(Color.Black)
                        ),
                        maxLines = 1
                    )
                }

                
                val daysText = buildString {
                    routine.trainingDay?.let { append(it.displayName) }
                    routine.replaceDay?.let { 
                        if (isNotEmpty()) append(" - ")
                        append(it.displayName)
                    }
                }
                if (daysText.isNotEmpty()) {
                    Text(
                        text = daysText,
                        style = TextStyle(
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = ColorProvider(Color.Black)
                        ),
                        maxLines = 1
                    )
                }
                Spacer(modifier = GlanceModifier.height(4.dp))
                Text(
                    text = "Click to see workout routine",
                    style = TextStyle(
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        color = GlanceTheme.colors.outline
                    ),
                    maxLines = 1
                )
            }

            // Navigation Row (Bottom-Right)
            if (total > 1) {
                Row(
                    modifier = GlanceModifier
                        .fillMaxSize()
                        .padding(8.dp),
                    verticalAlignment = Alignment.Bottom,
                    horizontalAlignment = Alignment.End
                ) {
                    CircleIconButton(
                        provider = ImageProvider(R.drawable.ic_arrow_back),
                        contentDescription = "Previous",
                        onClick = actionRunCallback<ChangeRoutineAction>(
                            actionParametersOf(DirectionKey to -1)
                        ),
                        modifier = GlanceModifier.size(32.dp)
                    )
                    
                    Spacer(modifier = GlanceModifier.width(8.dp))

                    CircleIconButton(
                        provider = ImageProvider(R.drawable.ic_arrow_forward),
                        contentDescription = "Next",
                        onClick = actionRunCallback<ChangeRoutineAction>(
                            actionParametersOf(DirectionKey to 1)
                        ),
                        modifier = GlanceModifier.size(32.dp)
                    )
                }
            }
        }
    }

    private fun getIconForBodyPart(bodyPart: BodyPart?): Int {
        return when (bodyPart) {
            BodyPart.CHEST -> R.drawable.body_chest
            BodyPart.BACK -> R.drawable.body_back
            BodyPart.BICEPS -> R.drawable.body_biceps
            BodyPart.TRICEPS -> R.drawable.body_triceps
            BodyPart.SHOULDERS -> R.drawable.body_shoulders
            BodyPart.LEGS -> R.drawable.body_legs
            BodyPart.ABS -> R.drawable.body_abs
            else -> R.drawable.body_neutral
        }
    }

    @Composable
    private fun CircleIconButton(
        provider: ImageProvider,
        contentDescription: String,
        onClick: Action,
        modifier: GlanceModifier = GlanceModifier
    ) {
        Box(
            modifier = modifier
                .size(40.dp)
                .background(color = Color.White)
                .cornerRadius(20.dp)
                .clickable(onClick)
                .padding(8.dp),
            contentAlignment = Alignment.Center
        ) {
            Image(
                provider = provider,
                contentDescription = contentDescription,
                colorFilter = ColorFilter.tint(GlanceTheme.colors.onPrimaryContainer),
                modifier = GlanceModifier.fillMaxSize()
            )
        }
    }

    companion object {
        val DirectionKey = ActionParameters.Key<Int>("direction")
        val RoutineIdKey = ActionParameters.Key<String>("routine_id")
    }
}

class ChangeRoutineAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        val direction = parameters[RoutineCarouselWidget.DirectionKey] ?: 0
        
        updateAppWidgetState(context, glanceId) { prefs ->
            val currentIndex = prefs[intPreferencesKey("current_index")] ?: 0
            
            val db = AppDatabase.getDatabase(context)
            val allRoutines = db.routineDao().getAllRoutines().first()
            
            val calendar = Calendar.getInstance()
            val dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK)
            val currentDay = when (dayOfWeek) {
                Calendar.MONDAY -> Day.MONDAY
                Calendar.TUESDAY -> Day.TUESDAY
                Calendar.WEDNESDAY -> Day.WEDNESDAY
                Calendar.THURSDAY -> Day.THURSDAY
                Calendar.FRIDAY -> Day.FRIDAY
                Calendar.SATURDAY -> Day.SATURDAY
                Calendar.SUNDAY -> Day.SUNDAY
                else -> Day.MONDAY
            }

            val filteredRoutines = allRoutines.filter {
                it.trainingDay == currentDay || it.replaceDay == currentDay
            }
            
            val routinesCount = filteredRoutines.size
            
            if (routinesCount > 1) {
                var nextIndex = currentIndex + direction
                if (nextIndex < 0) nextIndex = routinesCount - 1
                if (nextIndex >= routinesCount) nextIndex = 0
                
                prefs[intPreferencesKey("current_index")] = nextIndex
            }
        }
        RoutineCarouselWidget().update(context, glanceId)
    }
}

class OpenRoutineAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        val routineId = parameters[RoutineCarouselWidget.RoutineIdKey]
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
            data = Uri.parse("mygympal://routine/$routineId")
        }
        context.startActivity(intent)
    }
}

class RoutineWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = RoutineCarouselWidget()
}
