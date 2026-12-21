package com.freeletics.sample.screenwithresult

import com.freeletics.flowredux2.FlowReduxStateMachineFactory
import com.freeletics.flowredux2.initializeWith
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi

data class ScreenWithResultState(val data: String)

sealed interface ScreenWithResultAction {
    data class UpdateResult(val data: String) : ScreenWithResultAction

    data object DeliverResult : ScreenWithResultAction
}

@Inject
@OptIn(ExperimentalCoroutinesApi::class)
class ScreenWithResultStateMachine(
    private val navigator: ScreenWithResultNavigator,
) : FlowReduxStateMachineFactory<ScreenWithResultState, ScreenWithResultAction>() {
    init {
        initializeWith { ScreenWithResultState(data = "") }

        spec {
            inState<ScreenWithResultState> {
                on<ScreenWithResultAction.UpdateResult> { action -> mutate { copy(data = action.data) } }
                onActionEffect<ScreenWithResultAction.DeliverResult> { navigator.deliverResult(snapshot.data) }
            }
        }
    }
}
