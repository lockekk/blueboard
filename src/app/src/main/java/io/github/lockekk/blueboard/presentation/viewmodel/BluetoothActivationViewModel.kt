package io.github.lockekk.blueboard.presentation.viewmodel

import androidx.lifecycle.ViewModel
import io.github.lockekk.blueboard.domain.usecases.BluetoothActivationUseCase
import kotlinx.coroutines.flow.Flow

class BluetoothActivationViewModel(
    private val useCase: BluetoothActivationUseCase
): ViewModel() {
    val hideBluetoothActivationButton: Flow<Boolean> get() = useCase.hideBluetoothActivationButton()
}