package org.koin.androidx.viewmodel.dsl

import org.koin.core.module.Module
import androidx.lifecycle.ViewModel
import org.koin.core.definition.Definition

inline fun <reified T : ViewModel> Module.viewModel(
    noinline definition: Definition<T>
) = factory(definition = definition)
