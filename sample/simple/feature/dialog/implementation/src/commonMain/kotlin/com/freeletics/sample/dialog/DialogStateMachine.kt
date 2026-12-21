package com.freeletics.sample.dialog

import com.freeletics.flowredux2.FlowReduxStateMachineFactory
import com.freeletics.flowredux2.initializeWith
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi

object DialogState

sealed interface DialogAction {
    data object DismissRequested : DialogAction
}

@Inject
@OptIn(ExperimentalCoroutinesApi::class)
class DialogStateMachine(
    private val navigator: DialogNavigator,
) : FlowReduxStateMachineFactory<DialogState, DialogAction>() {
    init {
        initializeWith { DialogState }

        spec {
            inState<DialogState> {
                onActionEffect<DialogAction.DismissRequested> { navigator.navigateBack() }
            }
        }
    }
}
