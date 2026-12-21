package com.freeletics.khonshu.codegen.codegen

import com.freeletics.khonshu.codegen.BaseData
import com.freeletics.khonshu.codegen.HostData
import com.freeletics.khonshu.codegen.util.bindingContainer
import com.freeletics.khonshu.codegen.util.contributesTo
import com.freeletics.khonshu.codegen.util.createHostNavigator
import com.freeletics.khonshu.codegen.util.forScope
import com.freeletics.khonshu.codegen.util.hostNavigator
import com.freeletics.khonshu.codegen.util.internalNavigatorApi
import com.freeletics.khonshu.codegen.util.navRoute
import com.freeletics.khonshu.codegen.util.navigationDestination
import com.freeletics.khonshu.codegen.util.optIn
import com.freeletics.khonshu.codegen.util.provides
import com.freeletics.khonshu.codegen.util.savedStateHandle
import com.freeletics.khonshu.codegen.util.singleIn
import com.squareup.kotlinpoet.FunSpec
import com.squareup.kotlinpoet.ParameterSpec
import com.squareup.kotlinpoet.ParameterizedTypeName.Companion.parameterizedBy
import com.squareup.kotlinpoet.SET
import com.squareup.kotlinpoet.TypeSpec

internal class HostGraphContributionGenerator(
    override val data: HostData,
) : Generator<BaseData>() {
    private val moduleClassName = ClassName("Khonshu${data.baseName}HostGraph")

    internal fun generate(): TypeSpec {
        return TypeSpec.objectBuilder(moduleClassName)
            .addAnnotation(contributesTo(data.scope))
            .addAnnotation(bindingContainer())
            .addFunction(provideHostNavigator())
            .build()
    }

    private fun provideHostNavigator(): FunSpec {
        return FunSpec.builder("provideHostNavigator")
            .addAnnotation(provides())
            .addAnnotation(singleIn(data.scope))
            .addAnnotation(optIn(internalNavigatorApi))
            .addParameter("startRoot", navRoute)
            .addParameter(
                ParameterSpec.builder("savedStateHandle", savedStateHandle).addAnnotation(forScope(data.scope)).build(),
            )
            .addParameter("destinations", SET.parameterizedBy(navigationDestination))
            .returns(hostNavigator)
            .addStatement("return %M(startRoot, destinations, savedStateHandle)", createHostNavigator)
            .build()
    }
}
