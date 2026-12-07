package com.miestante.app.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.miestante.app.ui.theme.*

@Composable
fun StoryAddBookModal(
    onDismiss: () -> Unit,
    onBookCreated: (title: String, totalPages: Int) -> Unit
) {
    var step by remember { mutableIntStateOf(0) }
    var title by remember { mutableStateOf("") }
    var pagesText by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val titleFocus = remember { FocusRequester() }
    val pagesFocus = remember { FocusRequester() }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFF1E140E), DarkBackground, Color(0xFF0A0A0D))
                    )
                )
                .pointerInput(step) {
                    detectTapGestures { offset ->
                        if (offset.x < size.width * 0.28f && step == 1) {
                            errorMsg = null
                            step = 0
                        }
                    }
                }
                .systemBarsPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    for (i in 0..1) {
                        val targetProgress = when {
                            i <= step -> 1f
                            else -> 0f
                        }
                        val animatedProgress by animateFloatAsState(
                            targetValue = targetProgress,
                            animationSpec = tween(durationMillis = 350),
                            label = "storyBar$i"
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(3.5.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(Color.White.copy(alpha = 0.2f))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(animatedProgress)
                                    .background(OrangeAccent)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (step == 0) "Paso 1 de 2 • Nuevo libro" else "Paso 2 de 2 • Extensión",
                        color = OrangeSoft,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Cerrar",
                            tint = TextPrimary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(36.dp))

                AnimatedContent(
                    targetState = step,
                    transitionSpec = {
                        if (targetState > initialState) {
                            (slideInHorizontally(tween(300)) { it / 2 } + fadeIn(tween(300))) togetherWith
                                (slideOutHorizontally(tween(300)) { -it / 2 } + fadeOut(tween(200)))
                        } else {
                            (slideInHorizontally(tween(300)) { -it / 2 } + fadeIn(tween(300))) togetherWith
                                (slideOutHorizontally(tween(300)) { it / 2 } + fadeOut(tween(200)))
                        }
                    },
                    modifier = Modifier.weight(1f),
                    label = "storyContent"
                ) { currentStep ->
                    if (currentStep == 0) {
                        LaunchedEffect(Unit) { titleFocus.requestFocus() }
                        Column {
                            Text(
                                text = "¿Qué libro vas a empezar?",
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary,
                                lineHeight = 34.sp
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Luego podrás añadir la portada manualmente desde el estante.",
                                fontSize = 14.sp,
                                color = TextSecondary
                            )
                            Spacer(modifier = Modifier.height(28.dp))
                            OutlinedTextField(
                                value = title,
                                onValueChange = {
                                    title = it
                                    errorMsg = null
                                },
                                placeholder = { Text("Ej. Cien años de soledad") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(
                                    capitalization = KeyboardCapitalization.Sentences,
                                    imeAction = ImeAction.Next
                                ),
                                keyboardActions = KeyboardActions(
                                    onNext = {
                                        if (title.isBlank()) {
                                            errorMsg = "Escribe el nombre del libro"
                                        } else {
                                            step = 1
                                        }
                                    }
                                ),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = OrangeAccent,
                                    unfocusedBorderColor = DarkBorder,
                                    focusedTextColor = TextPrimary,
                                    unfocusedTextColor = TextPrimary,
                                    cursorColor = OrangeAccent
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .focusRequester(titleFocus)
                            )
                        }
                    } else {
                        LaunchedEffect(Unit) { pagesFocus.requestFocus() }
                        Column {
                            Text(
                                text = "¿Cuántas páginas tiene?",
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary,
                                lineHeight = 34.sp
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Libro: ${title.trim()}",
                                fontSize = 14.sp,
                                color = OrangeSoft,
                                fontWeight = FontWeight.Medium
                            )
                            Spacer(modifier = Modifier.height(28.dp))
                            OutlinedTextField(
                                value = pagesText,
                                onValueChange = { input ->
                                    if (input.all { it.isDigit() }) {
                                        pagesText = input
                                        errorMsg = null
                                    }
                                },
                                placeholder = { Text("Ej. 350") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Number,
                                    imeAction = ImeAction.Done
                                ),
                                keyboardActions = KeyboardActions(
                                    onDone = {
                                        val pages = pagesText.toIntOrNull() ?: 0
                                        if (pages <= 0) {
                                            errorMsg = "Ingresa un número válido mayor a 0"
                                        } else {
                                            onBookCreated(title.trim(), pages)
                                        }
                                    }
                                ),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = OrangeAccent,
                                    unfocusedBorderColor = DarkBorder,
                                    focusedTextColor = TextPrimary,
                                    unfocusedTextColor = TextPrimary,
                                    cursorColor = OrangeAccent
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .focusRequester(pagesFocus)
                            )
                        }
                    }
                }

                if (errorMsg != null) {
                    Text(
                        text = errorMsg!!,
                        color = ErrorRed,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                }

                Button(
                    onClick = {
                        if (step == 0) {
                            if (title.isBlank()) {
                                errorMsg = "Escribe el nombre del libro"
                            } else {
                                errorMsg = null
                                step = 1
                            }
                        } else {
                            val pages = pagesText.toIntOrNull() ?: 0
                            if (pages <= 0) {
                                errorMsg = "Ingresa un número válido mayor a 0"
                            } else {
                                onBookCreated(title.trim(), pages)
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = OrangeAccent,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                ) {
                    Text(
                        text = if (step == 0) "Siguiente" else "Añadir al estante",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
