package io.github.bhavesh3628.memcplayer.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import io.github.bhavesh3628.memcplayer.R
import io.github.bhavesh3628.memcplayer.ui.theme.MemcPlayerTheme

/** Root composable. Milestone 1 replaces the placeholder with navigation (library, player). */
@Composable
fun MemcPlayerApp() {
    Scaffold { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineMedium,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun MemcPlayerAppPreview() {
    MemcPlayerTheme {
        MemcPlayerApp()
    }
}
