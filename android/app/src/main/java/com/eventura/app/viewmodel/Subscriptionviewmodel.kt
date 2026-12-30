package com.eventura.app.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eventura.app.data.models.subscription.SubscriptionPlan
import com.eventura.app.data.models.subscription.UserSubscriptionData
import com.eventura.app.repository.SubscriptionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SubscriptionViewModel @Inject constructor(
    private val repository: SubscriptionRepository
) : ViewModel() {

    companion object {
        private const val TAG = "SubscriptionVM"
    }

    // State Flows
    private val _plans = MutableStateFlow<List<SubscriptionPlan>>(emptyList())
    val plans: StateFlow<List<SubscriptionPlan>> = _plans.asStateFlow()

    private val _userSubscription = MutableStateFlow<UserSubscriptionData?>(null)
    val userSubscription: StateFlow<UserSubscriptionData?> = _userSubscription.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _successMessage = MutableStateFlow<String?>(null)
    val successMessage: StateFlow<String?> = _successMessage.asStateFlow()

    private val _selectedPlan = MutableStateFlow<SubscriptionPlan?>(null)
    val selectedPlan: StateFlow<SubscriptionPlan?> = _selectedPlan.asStateFlow()

    init {
        loadSubscriptionPlans()
        loadUserSubscription()
    }

    /**
     * Load all available subscription plans
     */
    fun loadSubscriptionPlans() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            try {
                Log.d(TAG, "Loading subscription plans...")
                val result = repository.getSubscriptionPlans()

                result.fold(
                    onSuccess = { plansList ->
                        _plans.value = plansList
                        Log.d(TAG, "Loaded ${plansList.size} plans")
                    },
                    onFailure = { error ->
                        val msg = error.message ?: "Failed to load plans"
                        _errorMessage.value = msg
                        Log.e(TAG, "Error: $msg", error)
                    }
                )
            } catch (e: Exception) {
                _errorMessage.value = "Unexpected error: ${e.message}"
                Log.e(TAG, "Exception loading plans", e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    /**
     * Load current user's subscription
     */
    fun loadUserSubscription() {
        viewModelScope.launch {
            try {
                Log.d(TAG, "Loading user subscription...")
                val result = repository.getUserSubscription()

                result.fold(
                    onSuccess = { data ->
                        _userSubscription.value = data
                        Log.d(TAG, "Has subscription: ${data.hasSubscription}")
                    },
                    onFailure = { error ->
                        Log.e(TAG, "Error loading subscription: ${error.message}", error)
                        // Don't show error to user - no subscription is valid state
                    }
                )
            } catch (e: Exception) {
                Log.e(TAG, "Exception loading subscription", e)
            }
        }
    }

    /**
     * Select a plan for purchase
     */
    fun selectPlan(plan: SubscriptionPlan) {
        _selectedPlan.value = plan
        Log.d(TAG, "Selected plan: ${plan.name}")
    }

    /**
     * Create subscription after payment
     */
    fun createSubscription(planId: Int, paymentId: String?, orderId: String?) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            _successMessage.value = null

            try {
                Log.d(TAG, "Creating subscription...")
                val result = repository.createSubscription(planId, paymentId, orderId)

                result.fold(
                    onSuccess = { data ->
                        _successMessage.value = "Subscription activated successfully!"
                        Log.d(TAG, "Subscription created: ${data.subscriptionId}")

                        // Reload user subscription
                        loadUserSubscription()
                    },
                    onFailure = { error ->
                        val msg = error.message ?: "Failed to create subscription"
                        _errorMessage.value = msg
                        Log.e(TAG, "Error: $msg", error)
                    }
                )
            } catch (e: Exception) {
                _errorMessage.value = "Unexpected error: ${e.message}"
                Log.e(TAG, "Exception creating subscription", e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    /**
     * Clear messages
     */
    fun clearMessages() {
        _errorMessage.value = null
        _successMessage.value = null
    }

    /**
     * Refresh all data
     */
    fun refresh() {
        loadSubscriptionPlans()
        loadUserSubscription()
    }
}