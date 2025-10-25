package br.edu.utfpr.gpslocation.presentation.ui

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.wear.compose.material.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import br.edu.utfpr.gpslocation.presentation.TrackingService

@Composable
fun TrackingScreen(
    onStartTracking: () -> Unit,
    onStopTracking: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val distanceState = remember { mutableStateOf(0.0) }
    var tracking by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        TrackingService.distanceFlow.collect { d ->
            distanceState.value = d
        }
    }

    Scaffold(
        timeText = { TimeText() },
        vignette = { Vignette(vignettePosition = VignettePosition.TopAndBottom) }
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Distância",
                    style = MaterialTheme.typography.title3
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "%.2f m".format(distanceState.value),
                    style = MaterialTheme.typography.display1
                )
                Spacer(Modifier.height(12.dp))
                Button(onClick = {
                    if (tracking) {
                        onStopTracking()
                    } else {
                        onStartTracking()
                    }
                    tracking = !tracking
                }) {
                    Text(if (tracking) "Parar" else "Iniciar")
                }
            }
        }
    }
}