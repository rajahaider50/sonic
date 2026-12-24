package com.sonic.`super`.fast.ai.ui.settings.appearance

import com.sonic.`super`.fast.ai.ui.settings.*
import com.sonic.`super`.fast.ai.ui.settings.SettingsSection.*
import com.sonic.`super`.fast.ai.ui.settings.home.SettingsHomeIcons
import com.sonic.`super`.fast.ai.ui.settings.home.homeAccents
import androidx.compose.runtime.Composable

@Composable
internal fun AppearancePage(open: (SettingsSection) -> Unit) {
    val (blue, green, amber, orange, violet) = homeAccents()
    with(SettingsHomeIcons) {
        SettingsRowList(listOf(
            listOf(
                SettingsRowItem(Theme, orange, THEMES.title) { open(THEMES) },
                SettingsRowItem(TextSize, green, TEXT_SIZE.title) { open(TEXT_SIZE) },
                SettingsRowItem(Font, violet, CUSTOM_FONTS.title) { open(CUSTOM_FONTS) },
                SettingsRowItem(Wallpaper, amber, CHAT_WALLPAPER.title) { open(CHAT_WALLPAPER) },
                SettingsRowItem(Glass, blue, GLASS_MOTION.title) { open(GLASS_MOTION) }
            ),
            listOf(SettingsRowItem(Paw, amber, PETS.title) { open(PETS) })
        ))
    }
}

