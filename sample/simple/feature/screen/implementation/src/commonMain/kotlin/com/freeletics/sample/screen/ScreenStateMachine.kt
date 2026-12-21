package com.freeletics.sample.screen

import com.freeletics.flowredux2.FlowReduxStateMachineFactory
import com.freeletics.flowredux2.initializeWith
import com.freeletics.sample.screen.nav.ScreenRoute
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi

data class ScreenState(val number: Int, val result: String? = null, val locationPermissionGranted: Boolean? = null)

sealed interface ScreenAction {
    data object ScreenButtonClicked : ScreenAction

    data object DialogButtonClicked : ScreenAction

    data object BottomSheetButtonClicked : ScreenAction

    data object ReplaceAllButtonClicked : ScreenAction

    data object ScreenForResultButtonClicked : ScreenAction

    data object LocationPermissionButtonClicked : ScreenAction
}

@Inject
@OptIn(ExperimentalCoroutinesApi::class)
class ScreenStateMachine(
    route: ScreenRoute,
    private val navigator: ScreenNavigator,
    private val locationPermissionNavigator: LocationPermissionNavigator,
) : FlowReduxStateMachineFactory<ScreenState, ScreenAction>() {
    init {
        initializeWith { ScreenState(route.number) }

        spec {
            inState<ScreenState> {
                collectWhileInState(navigator.destinationResult.results) { result ->
                    mutate { copy(result = result.data) }
                }
                collectWhileInState(locationPermissionNavigator.locationPermissionGranted) { granted ->
                    mutate { copy(locationPermissionGranted = granted) }
                }

                onActionEffect<ScreenAction.ScreenButtonClicked> { navigator.navigateToScreen() }
                onActionEffect<ScreenAction.DialogButtonClicked> { navigator.navigateToDialog() }
                onActionEffect<ScreenAction.BottomSheetButtonClicked> { navigator.navigateToBottomSheet() }
                onActionEffect<ScreenAction.ReplaceAllButtonClicked> { navigator.replaceAllWithNewRoot() }
                onActionEffect<ScreenAction.ScreenForResultButtonClicked> { navigator.navigateToScreenForResult() }
                onActionEffect<ScreenAction.LocationPermissionButtonClicked> {
                    locationPermissionNavigator.requestLocationPermission()
                }
            }
        }
    }
}
