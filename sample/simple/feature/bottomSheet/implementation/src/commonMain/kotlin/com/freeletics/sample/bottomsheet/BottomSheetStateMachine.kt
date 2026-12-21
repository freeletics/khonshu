package com.freeletics.sample.bottomsheet

import com.freeletics.flowredux2.FlowReduxStateMachineFactory
import com.freeletics.flowredux2.initializeWith
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi

sealed interface BottomSheetState

data object Init : BottomSheetState

sealed interface BottomSheetAction {
    data object DismissRequested : BottomSheetAction
}

@Inject
@OptIn(ExperimentalCoroutinesApi::class)
class BottomSheetStateMachine(
    private val navigator: BottomSheetNavigator,
) : FlowReduxStateMachineFactory<BottomSheetState, BottomSheetAction>() {
    init {
        initializeWith { Init }

        spec {
            inState<BottomSheetState> {
                onActionEffect<BottomSheetAction.DismissRequested> { navigator.navigateBack() }
            }
        }
    }
}
