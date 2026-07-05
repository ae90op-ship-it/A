package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.Subscription
import com.example.data.SubscriptionRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class SubscriptionViewModel(private val repository: SubscriptionRepository) : ViewModel() {
    val subscriptions: StateFlow<List<Subscription>> = repository.allSubscriptions
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun addSubscription(sub: Subscription) {
        viewModelScope.launch { repository.insert(sub) }
    }

    fun updateSubscription(sub: Subscription) {
        viewModelScope.launch { repository.update(sub) }
    }

    fun deleteSubscription(sub: Subscription) {
        viewModelScope.launch { repository.delete(sub) }
    }

    fun markAsPaid(sub: Subscription) {
        viewModelScope.launch {
            if (sub.recurrence == "لمرة واحدة") {
                repository.update(sub.copy(status = "تم الدفع"))
            } else {
                val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
                try {
                    val currentDate = LocalDate.parse(sub.dueDate, formatter)
                    val nextDate = when (sub.recurrence) {
                        "أسبوعي" -> currentDate.plusWeeks(1)
                        "شهري" -> currentDate.plusMonths(1)
                        "سنوي" -> currentDate.plusYears(1)
                        else -> currentDate
                    }
                    repository.update(sub.copy(dueDate = nextDate.format(formatter), status = "مستحق"))
                } catch (e: Exception) {
                    // Fallback just update status
                    repository.update(sub.copy(status = "تم الدفع"))
                }
            }
        }
    }
}

class SubscriptionViewModelFactory(private val repository: SubscriptionRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SubscriptionViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return SubscriptionViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
