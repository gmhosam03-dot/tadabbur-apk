package com.example.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.audio.AudioPlaybackState
import com.example.data.local.AppPreferencesState
import com.example.data.model.KidsReciter
import com.example.data.model.RecitationStyle
import com.example.data.model.SurahMeta

@Composable
fun KidsVoicesScreen(
    prefs: AppPreferencesState,
    surahs: List<SurahMeta>,
    audioState: AudioPlaybackState,
    onSelectKidsStyle: (RecitationStyle) -> Unit,
    onSelectKidsReciter: (String) -> Unit,
    onPlayKidsSurah: (KidsReciter, Int, String) -> Unit,
    onOpenSurahInReader: (Int, Int) -> Unit,
    onToggleCurrentAudio: () -> Unit,
    onNextTrack: () -> Unit,
    onPreviousTrack: () -> Unit,
    onStopAudio: () -> Unit,
    onClearAudioError: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    RecitersHubScreen(
        mode = RecitersHubMode.KIDS,
        prefs = prefs,
        surahs = surahs,
        audioState = audioState,
        onSelectSheikh = {},
        onPlaySheikhSurah = { _, _, _ -> },
        onSelectKidsStyle = onSelectKidsStyle,
        onSelectKidsReciter = onSelectKidsReciter,
        onPlayKidsSurah = onPlayKidsSurah,
        onOpenSurahInReader = onOpenSurahInReader,
        onToggleCurrentAudio = onToggleCurrentAudio,
        onNextTrack = onNextTrack,
        onPreviousTrack = onPreviousTrack,
        onStopAudio = onStopAudio,
        onClearAudioError = onClearAudioError,
        onBack = onBack,
        modifier = modifier
    )
}
