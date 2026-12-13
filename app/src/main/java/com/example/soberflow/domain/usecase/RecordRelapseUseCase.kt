package com.example.soberflow.domain.usecase

import com.example.soberflow.domain.model.Relapse
import com.example.soberflow.domain.repository.CounterRepository
import com.example.soberflow.domain.repository.RelapseRepository

/**
 * Caso de uso para registrar una recaída en la base de datos Room.
 * Mantiene la fecha de inicio original del contador para preservar el historial continuo
 * y el cálculo del máximo de días sobrios (Mejor Racha).
 */
class RecordRelapseUseCase(
    private val relapseRepository: RelapseRepository,
    private val counterRepository: CounterRepository
) {

    /**
     * @param counterId ID del contador afectado.
     * @param timestamp Fecha/hora de la recaída (ms).
     * @param trigger Motivo o desencadenante.
     * @param note Notas de reflexión personal.
     */
    suspend operator fun invoke(
        counterId: Long,
        timestamp: Long,
        trigger: String,
        note: String
    ): Long {

        val relapse = Relapse(
            counterId = counterId,
            timestamp = timestamp,
            trigger = trigger,
            note = note
        )

        return relapseRepository.insertRelapse(relapse)
    }
}
