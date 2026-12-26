package com.vegam

import android.content.res.Resources
import android.content.res.Configuration
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalConfiguration
import com.vegam.data.DemoRepository
import com.vegam.ui.theme.VegamTheme
import java.util.Locale

class UiStrings(private val resources: Resources) {
    operator fun invoke(id: Int, vararg args: Any): String = resources.getString(id,*args)
}

@Composable fun LocalisedDemo(repo: DemoRepository, content: @Composable () -> Unit) {
    val state by repo.state.collectAsState()
    val context=LocalContext.current
    val configuration=LocalConfiguration.current
    val localized=remember(context,configuration,state?.language) {
        val config=Configuration(configuration).apply { setLocale(Locale.forLanguageTag(state?.language ?: "en")) }
        context.createConfigurationContext(config)
    }
    CompositionLocalProvider(LocalContext provides localized, LocalConfiguration provides localized.resources.configuration) {
        VegamTheme(content=content)
    }
}

fun explanationResource(id: com.vegam.core.Explanation): Int = when (id) {
    com.vegam.core.Explanation.WAITING_NETWORK -> R.string.explain_waiting
    com.vegam.core.Explanation.DELIVERY_NOT_HELP -> R.string.explain_delivered
    com.vegam.core.Explanation.ACK_SEEN -> R.string.explain_seen
    com.vegam.core.Explanation.INTERRUPTED -> R.string.explain_interrupted
    com.vegam.core.Explanation.LOCATION_UNKNOWN -> R.string.location_unavailable
    com.vegam.core.Explanation.STATUS_ONLY -> R.string.explain_generic
}
