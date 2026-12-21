package com.freeletics.sample.root

import com.freeletics.flowredux2.FlowReduxStateMachineFactory
import com.freeletics.flowredux2.initializeWith
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi

object RootState

sealed interface RootAction {
    data object ScreenButtonClicked : RootAction

    data object DialogButtonClicked : RootAction

    data object BottomSheetButtonClicked : RootAction

    data object ReplaceAllButtonClicked : RootAction
}

@Inject
@OptIn(ExperimentalCoroutinesApi::class)
class RootStateMachine(
    private val navigator: RootNavigator,
) : FlowReduxStateMachineFactory<RootState, RootAction>() {
    init {
        initializeWith { RootState }

        spec {
            inState<RootState> {
                onActionEffect<RootAction.ScreenButtonClicked> { navigator.navigateToScreen() }
                onActionEffect<RootAction.DialogButtonClicked> { navigator.navigateToDialog() }
                onActionEffect<RootAction.BottomSheetButtonClicked> { navigator.navigateToBottomSheet() }
                onActionEffect<RootAction.ReplaceAllButtonClicked> { navigator.replaceAllWithNewRoot() }
            }
        }
    }
}
