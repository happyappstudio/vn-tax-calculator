package com.happyappstudio.vntax.core.monetization

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

object PremiumState {

    private val _isPremium = MutableStateFlow(false)

    val isPremium: StateFlow<Boolean> = _isPremium

    fun setPremium(value: Boolean) {
        _isPremium.value = value
    }

}