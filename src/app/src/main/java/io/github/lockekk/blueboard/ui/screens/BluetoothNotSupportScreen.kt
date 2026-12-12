package io.github.lockekk.blueboard.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import io.github.lockekk.blueboard.R
import io.github.lockekk.blueboard.common.extensions.getActivity
import io.github.lockekk.blueboard.ui.components.SimpleDialog

@Composable
fun BluetoothNotSupportScreen() {
    val activity = LocalContext.current.getActivity()
    SimpleDialog(
        confirmButtonText = null,
        dismissButtonText = stringResource(id = R.string.close),
        onConfirmation = { activity?.finish() },
        onDismissRequest = { activity?.finish() },
        dialogTitle = stringResource(id = R.string.error),
        dialogText = stringResource(id = R.string.bluetooth_not_supported_message)
    )
}