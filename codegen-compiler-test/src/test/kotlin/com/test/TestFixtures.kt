package com.test

import com.freeletics.flowredux2.FlowReduxStateMachineFactory
import com.freeletics.khonshu.codegen.Overlay
import com.freeletics.khonshu.navigation.NavRoot
import com.freeletics.khonshu.navigation.NavRoute
import kotlinx.coroutines.ExperimentalCoroutinesApi

public class TestScreen

public class TestClass

public class TestRoute : NavRoute

public class TestOverlayRoute : NavRoute, Overlay

public class TestRoot : NavRoot

@OptIn(ExperimentalCoroutinesApi::class)
public class TestStateMachineFactory : FlowReduxStateMachineFactory<TestState, TestAction>()

public object TestAction

public object TestState
