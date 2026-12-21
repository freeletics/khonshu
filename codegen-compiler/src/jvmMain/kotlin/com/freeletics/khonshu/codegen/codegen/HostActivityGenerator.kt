package com.freeletics.khonshu.codegen.codegen

import com.freeletics.khonshu.codegen.BaseData
import com.freeletics.khonshu.codegen.HostActivityData
import com.freeletics.khonshu.codegen.util.InternalCodegenApi
import com.freeletics.khonshu.codegen.util.androidUri
import com.freeletics.khonshu.codegen.util.asLaunchInfo
import com.freeletics.khonshu.codegen.util.assistContent
import com.freeletics.khonshu.codegen.util.bundle
import com.freeletics.khonshu.codegen.util.compositionLocalProvider
import com.freeletics.khonshu.codegen.util.globalGraphProvider
import com.freeletics.khonshu.codegen.util.internalNavigatorApi
import com.freeletics.khonshu.codegen.util.localHostGraphProvider
import com.freeletics.khonshu.codegen.util.navHost
import com.freeletics.khonshu.codegen.util.optIn
import com.freeletics.khonshu.codegen.util.remember
import com.freeletics.khonshu.codegen.util.retain
import com.freeletics.khonshu.codegen.util.savedStateHandle
import com.freeletics.khonshu.codegen.util.setContent
import com.freeletics.khonshu.codegen.util.shareableRoute
import com.freeletics.khonshu.codegen.util.suppressLint
import com.squareup.kotlinpoet.FunSpec
import com.squareup.kotlinpoet.KModifier.OVERRIDE
import com.squareup.kotlinpoet.KModifier.PRIVATE
import com.squareup.kotlinpoet.PropertySpec
import com.squareup.kotlinpoet.STRING
import com.squareup.kotlinpoet.TypeSpec

internal val Generator<out BaseData>.activityName
    get() = "Khonshu${data.baseName}Activity"

internal class HostActivityGenerator(
    override val data: HostActivityData,
) : Generator<HostActivityData>() {
    internal fun generate(): TypeSpec {
        return TypeSpec.classBuilder(activityName)
            .addAnnotation(optIn(InternalCodegenApi, internalNavigatorApi))
            .addAnnotation(suppressLint("RestrictedApi"))
            .superclass(data.activityBaseClass)
            .addProperty(savedStateHandleProperty())
            .addProperty(currentWebUriProperty())
            .addFunction(onCreateFun())
            .addFunction(onProvideAssistContentFun())
            .addFunction(onSaveInstanceStateFun())
            .build()
    }

    private fun currentWebUriProperty(): PropertySpec {
        return PropertySpec.builder("currentWebUri", STRING.copy(nullable = true))
            .addModifiers(PRIVATE)
            .mutable(true)
            .initializer("null")
            .build()
    }

    private fun savedStateHandleProperty(): PropertySpec {
        return PropertySpec.builder("savedStateHandle", savedStateHandle.copy(nullable = true))
            .addModifiers(PRIVATE)
            .mutable(true)
            .initializer("null")
            .build()
    }

    private fun onCreateFun(): FunSpec {
        return FunSpec.builder("onCreate")
            .addModifiers(OVERRIDE)
            .addParameter("savedInstanceState", bundle.copy(nullable = true))
            .addStatement("super.onCreate(savedInstanceState)")
            .beginControlFlow("%M", setContent)
            .beginControlFlow("val graph = %M", retain)
            .addStatement("val globalGraphProvider = application as %T", globalGraphProvider)
            .addStatement(
                "val parentGraph = globalGraphProvider.getGraph<%T>(%T::class)",
                graphFactoryClassName,
                data.parentScope,
            )
            .addStatement("val savedStateHandle = %T.createHandle(savedInstanceState, null)", savedStateHandle)
            .addStatement("parentGraph.%L(savedStateHandle, intent.%M())", graphFactoryCreateFunctionName, asLaunchInfo)
            .endControlFlow()
            .addStatement("savedStateHandle = graph.savedStateHandle")
            .beginControlFlow("val graphProvider = %M(graph)", remember)
            .addStatement("%T(graph, application as %T)", graphProviderClassName, globalGraphProvider)
            .endControlFlow()
            .beginControlFlow("%L(graph) { modifier, destinationChangedCallback ->", composableName)
            .beginControlFlow("%M(%M provides graphProvider)", compositionLocalProvider, localHostGraphProvider)
            .addStatement("%M(⇥", navHost)
            .addStatement("navigator = %M(graph) { graph.hostNavigator },", remember)
            .addStatement("modifier = modifier,")
            .addCode(
                "destinationChangedCallback = { root, route ->\n" +
                    "  currentWebUri = (route as? %T)?.webUri\n" +
                    "  destinationChangedCallback?.invoke(root, route)\n" +
                    "},\n",
                shareableRoute,
            )
            .addStatement("⇤)")
            .endControlFlow()
            .endControlFlow()
            .endControlFlow()
            .build()
    }

    private fun onProvideAssistContentFun(): FunSpec {
        return FunSpec.builder("onProvideAssistContent")
            .addModifiers(OVERRIDE)
            .addParameter("outContent", assistContent)
            .addStatement("super.onProvideAssistContent(outContent)")
            .addStatement("outContent.webUri = currentWebUri?.let(%T::parse)", androidUri)
            .build()
    }

    private fun onSaveInstanceStateFun(): FunSpec {
        return FunSpec.builder("onSaveInstanceState")
            .addModifiers(OVERRIDE)
            .addParameter("outState", bundle)
            .addStatement("super.onSaveInstanceState(outState)")
            .addStatement("val bundle = savedStateHandle?.savedStateProvider()?.saveState()")
            .addStatement("outState.putAll(bundle ?: %T.EMPTY)", bundle)
            .build()
    }
}
