package com.example.a212411_nurainanabiha_norizal_Project2.viewmodel

import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.a212411_nurainanabiha_norizal_Project2.StayMateApplication

object AppViewModelProvider {

    val Factory = viewModelFactory {

        initializer {

            val application =
                this[APPLICATION_KEY] as StayMateApplication

            StayMateViewModel(
                repository = application.container.stayMateRepository,
                context = application.applicationContext
            )
        }
    }
}