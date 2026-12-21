package com.freeletics.sample.newroot

import com.freeletics.flowredux2.FlowReduxStateMachineFactory
import com.freeletics.flowredux2.initializeWith
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi

object NewRootState

sealed interface NewRootAction {
    data object ScreenButtonClicked : NewRootAction

    data object DialogButtonClicked : NewRootAction

    data object BottomSheetButtonClicked : NewRootAction

    data object NavigateToRootButtonClicked : NewRootAction
}

@Inject
@OptIn(ExperimentalCoroutinesApi::class)
class NewRootStateMachine(
    private val navigator: NewRootNavigator,
) : FlowReduxStateMachineFactory<NewRootState, NewRootAction>() {
    init {
        initializeWith { NewRootState }

        spec {
            inState<NewRootState> {
                onActionEffect<NewRootAction.ScreenButtonClicked> { navigator.navigateToScreen() }
                onActionEffect<NewRootAction.DialogButtonClicked> { navigator.navigateToDialog() }
                onActionEffect<NewRootAction.BottomSheetButtonClicked> { navigator.navigateToBottomSheet() }
                onActionEffect<NewRootAction.NavigateToRootButtonClicked> { navigator.navigateToRoot() }
            }
        }
    }
}
