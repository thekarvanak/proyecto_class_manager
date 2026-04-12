package com.example.primerlabcompose.ui.screens

import android.content.Context
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.primerlabcompose.ui.navigation.Screen

// ── Colores del Tutorial ──────────────────────────────────────────────────
private val TutorialPrimary = Color(0xFF2D1FD1)
private val TutorialBg = Color(0xFFF8F9FC)
private val TutorialTextTitle = Color(0xFF0F172A)
private val TutorialTextDesc = Color(0xFF64748B)
private val TutorialIndicatorInactive = Color(0xFFCBD5E1)

// ── Datos de cada paso ────────────────────────────────────────────────────
private data class TutorialStepData(
    val title: String,
    val description: String
)

private val tutorialSteps = listOf(
    TutorialStepData(
        title = "Organiza tu día al máximo",
        description = "Gestiona tus pendientes, prioriza lo importante y alcanza tus objetivos diarios de forma sencilla."
    ),
    TutorialStepData(
        title = "Tu horario bajo control",
        description = "Visualiza tus tareas en una vista de calendario interactiva. Arrastra, suelta y organiza tus días de forma intuitiva para que nunca pierdas una entrega."
    ),
    TutorialStepData(
        title = "Alcanza tus metas",
        description = "Visualiza tus avances diarios y mantente motivado viendo cómo completas cada una de tus tareas."
    )
)

// ── Companion: SharedPreferences ──────────────────────────────────────────
object TutorialPrefs {
    private const val PREFS_NAME = "tutorial_prefs"
    private const val KEY_COMPLETED = "tutorial_completed"

    fun isCompleted(context: Context): Boolean {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_COMPLETED, false)
    }

    fun markCompleted(context: Context) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_COMPLETED, true)
            .apply()
    }
}

// ── Pantalla principal del Tutorial ───────────────────────────────────────
@Composable
fun TutorialScreen(navController: NavController) {
    val context = LocalContext.current
    var currentStep by remember { mutableIntStateOf(0) }

    fun finishTutorial() {
        TutorialPrefs.markCompleted(context)
        navController.navigate(Screen.Calendar.route) {
            popUpTo(Screen.Tutorial.route) {
                inclusive = true
            }
            launchSingleTop = true
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = TutorialBg
    ) {
        AnimatedContent(
            targetState = currentStep,
            transitionSpec = {
                if (targetState > initialState) {
                    slideInHorizontally { it } togetherWith slideOutHorizontally { -it }
                } else {
                    slideInHorizontally { -it } togetherWith slideOutHorizontally { it }
                }
            },
            label = "TutorialStep"
        ) { step ->
            TutorialStepContent(
                data = tutorialSteps[step],
                stepIndex = step,
                totalSteps = tutorialSteps.size,
                isLast = step == tutorialSteps.lastIndex,
                onNext = {
                    if (step < tutorialSteps.lastIndex) currentStep = step + 1
                    else finishTutorial()
                },
                onBack = if (step > 0) {
                    { currentStep = step - 1 }
                } else null,
                onSkip = { finishTutorial() }
            )
        }
    }
}

// ── Contenido de un paso individual ───────────────────────────────────────
@Composable
private fun TutorialStepContent(
    data: TutorialStepData,
    stepIndex: Int,
    totalSteps: Int,
    isLast: Boolean,
    onNext: () -> Unit,
    onBack: (() -> Unit)?,
    onSkip: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // ── Fila superior: Atrás y Saltar ─────────────────────────────────
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (onBack != null) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(TutorialPrimary.copy(alpha = 0.1f))
                        .clickable { onBack() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Atrás",
                        tint = TutorialPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            } else {
                Spacer(modifier = Modifier.size(40.dp))
            }

            Text(
                text = "Saltar",
                modifier = Modifier.clickable { onSkip() },
                color = TutorialPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
        }

        Spacer(modifier = Modifier.height(30.dp))

        // ── Ilustración placeholder ───────────────────────────────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(280.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(Color.White),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Imagen Paso ${stepIndex + 1}", color = TutorialTextDesc)
                Text(
                    "(Ilustración de tutorial)",
                    fontSize = 12.sp,
                    color = TutorialIndicatorInactive
                )
            }
        }

        Spacer(modifier = Modifier.height(40.dp))

        // ── Título ────────────────────────────────────────────────────────
        Text(
            text = data.title,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            color = TutorialTextTitle,
            lineHeight = 32.sp
        )

        Spacer(modifier = Modifier.height(16.dp))

        // ── Descripción ───────────────────────────────────────────────────
        Text(
            text = data.description,
            fontSize = 15.sp,
            textAlign = TextAlign.Center,
            color = TutorialTextDesc,
            lineHeight = 24.sp,
            modifier = Modifier.padding(horizontal = 12.dp)
        )

        Spacer(modifier = Modifier.weight(1f))

        // ── Indicadores de progreso (Dots) ────────────────────────────────
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(totalSteps) { index ->
                val isActive = index == stepIndex
                Box(
                    modifier = Modifier
                        .size(width = if (isActive) 24.dp else 8.dp, height = 8.dp)
                        .clip(CircleShape)
                        .background(if (isActive) TutorialPrimary else TutorialIndicatorInactive)
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // ── Botón de acción principal ─────────────────────────────────────
        Button(
            onClick = onNext,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = TutorialPrimary)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = if (isLast) "Empezar" else "Siguiente",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                if (!isLast) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}





