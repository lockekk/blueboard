package io.github.lockekk.blueboard.presentation.viewmodel

import androidx.lifecycle.ViewModel
import io.github.lockekk.blueboard.domain.usecases.GyroscopeSensorUseCase
import kotlinx.coroutines.flow.StateFlow

class GyroscopeSensorViewModel(
    private val useCase: GyroscopeSensorUseCase
): ViewModel() {

    fun startListening() {
        useCase.startListening()
    }

    fun stopListening() {
        useCase.stopListening()
    }

    fun getDisplayRotation(): Int = useCase.getDisplayRotation()

    val positions: StateFlow<Triple<Float, Float, Float>> get() = useCase.getPositions()
}