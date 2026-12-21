package com.freeletics.khonshu.codegen.parser

import com.freeletics.flowredux2.FlowReduxStateMachineFactory
import com.freeletics.flowredux2.initializeWith

public abstract class TestStateMachine<S : Any, A : Any>(
    initial: S,
) : FlowReduxStateMachineFactory<S, A>() {
    init {
        initializeWith { initial }
    }
}
