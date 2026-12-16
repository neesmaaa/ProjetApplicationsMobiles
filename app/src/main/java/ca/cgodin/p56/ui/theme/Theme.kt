/*
 * Copyright (C) 2023 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package ca.cgodin.p56.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val LightColorScheme = lightColorScheme(
    primary = OrangeCuisine,
    onPrimary = SurfaceClaire,
    primaryContainer = FondSelection,
    onPrimaryContainer = TexteBrun,
    secondary = VertHerbes,
    onSecondary = SurfaceClaire,
    tertiary = VertBande,
    onTertiary = TexteBrun,
    background = FondCreme,
    onBackground = TexteBrun,
    surface = SurfaceClaire,
    onSurface = TexteBrun,

    tertiaryContainer = VertDoux,
    onTertiaryContainer = VertForet,

    secondaryContainer = VertDoux,
    onSecondaryContainer = TexteBrun,
    onSurfaceVariant = BrunGris,
)

private val DarkColorScheme = darkColorScheme(
    primary = OrangeDoux,
    onPrimary = FondBrun,
    primaryContainer = SelectionSombre,
    onPrimaryContainer = TexteCreme,
    secondary = VertDoux,
    onSecondary = FondBrun,
    tertiary = VertFonce,
    onTertiary = FondBrun,
    background = FondBrun,
    onBackground = TexteCreme,
    surface = SurfaceBrune,
    onSurface = TexteCreme,

    tertiaryContainer = VertForet,
    onTertiaryContainer = VertDoux,

    secondaryContainer = SelectionSombre,
    onSecondaryContainer = TexteCreme,
    onSurfaceVariant = GrisCreme,


    /* Other default colors to override
    background = Color(0xFFFFFBFE),
    surface = Color(0xFFFFFBFE),
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = Color(0xFF1C1B1F),
    onSurface = Color(0xFF1C1B1F),
    */
)

@Composable
fun ProjetFinalTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    role: String? = null,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    // 1. le theme de depart (ton code d'avant, juste renomme)
    val base = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }
    val colorScheme = if (darkTheme) base else when (role) {
        "Beginner" -> base.copy(
            background = FondVert,
            primary = VertFonce,

            tertiary = VertBande,
            tertiaryContainer = VertPale,
            onTertiaryContainer = VertTexte,
            secondaryContainer = VertPastille
        )
        "Home cook" -> base.copy(
            background = FondCreme,
            primary = OrangeFonce,

            tertiary = OrangeBande,
            tertiaryContainer = OrangePeche,
            onTertiaryContainer = BrunOrange,
            secondaryContainer = OrangePastille
        )
        "Chef" -> base.copy(
            background = FondRose,
            primary = RougeFonce,

            tertiary = RougeBande,
            tertiaryContainer = RosePale,
            onTertiaryContainer = BrunRouge,
            secondaryContainer = RosePastille
        )
        else -> base
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}