
package com.example.a216645_rimaniza_lab1

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.a216645_rimaniza_lab1.data.repository.CycleRepository

class CycleViewModelFactory(
    private val repository: CycleRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {

        if (
            modelClass.isAssignableFrom(
                CycleViewModel::class.java
            )
        ) {
            return CycleViewModel(repository) as T
        }

        throw IllegalArgumentException(
            "Unknown ViewModel class"
        )
    }
}
