package com.freeletics.khonshu.codegen.parser

import com.freeletics.khonshu.codegen.ComposableParameter
import com.freeletics.khonshu.codegen.DestinationData
import com.freeletics.khonshu.codegen.HostActivityData
import com.freeletics.khonshu.codegen.HostViewControllerData
import com.freeletics.khonshu.codegen.HostWindowData
import com.freeletics.khonshu.codegen.Navigation
import com.freeletics.khonshu.codegen.util.activityScope
import com.freeletics.khonshu.codegen.util.appScope
import com.freeletics.khonshu.codegen.util.asLambdaParameter
import com.freeletics.khonshu.codegen.util.expandTypeAliases
import com.freeletics.khonshu.codegen.util.functionToLambda
import com.freeletics.khonshu.codegen.util.khonshuStateMachine
import com.freeletics.khonshu.codegen.util.navRoute
import com.freeletics.khonshu.codegen.util.overlay
import com.freeletics.khonshu.codegen.util.simpleNavHost
import com.freeletics.khonshu.codegen.util.simpleNavHostLambda
import com.freeletics.khonshu.codegen.util.simpleNavHostParameterized
import com.freeletics.khonshu.codegen.util.stateMachineFactory
import com.google.devtools.ksp.processing.KSPLogger
import com.google.devtools.ksp.symbol.KSAnnotation
import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.KSFunctionDeclaration
import com.google.devtools.ksp.symbol.KSType
import com.google.devtools.ksp.symbol.KSTypeAlias
import com.google.devtools.ksp.symbol.KSTypeParameter
import com.google.devtools.ksp.symbol.KSValueArgument
import com.google.devtools.ksp.symbol.KSValueParameter
import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.ParameterizedTypeName
import com.squareup.kotlinpoet.ParameterizedTypeName.Companion.parameterizedBy
import com.squareup.kotlinpoet.TypeName
import com.squareup.kotlinpoet.TypeVariableName
import com.squareup.kotlinpoet.ksp.toClassName
import com.squareup.kotlinpoet.ksp.toTypeName
import com.squareup.kotlinpoet.ksp.toTypeParameterResolver
import org.jetbrains.annotations.VisibleForTesting

internal fun KSFunctionDeclaration.toDestinationData(
    annotation: KSAnnotation,
    logger: KSPLogger,
): DestinationData? {
    val (stateMachineClass, stateParameter, actionParameter) = annotation.stateMachineParameters(logger) ?: return null

    val navigation = Navigation(
        route = annotation.route,
        parentScopeIsRoute = annotation.parentScopeExtendsNavRoute(),
        overlay = annotation.routeExtendsOverlay(),
        destinationScope = annotation.destinationScope,
    )

    return DestinationData(
        baseName = simpleName.asString(),
        packageName = packageName.asString(),
        scope = annotation.route,
        parentScope = annotation.parentScope,
        stateMachine = annotation.stateMachine,
        navigation = navigation,
        composableParameter = getInjectedParameters(stateParameter, actionParameter),
        stateMachineClass = stateMachineClass,
        stateParameter = this.getParameterWithType(stateParameter),
        sendActionParameter = this.getParameterWithType(actionParameter),
    )
}

internal fun KSFunctionDeclaration.toHostActivityData(
    annotation: KSAnnotation,
    logger: KSPLogger,
): HostActivityData? {
    val (stateMachineClass, stateParameter, actionParameter) = annotation.stateMachineParameters(logger) ?: return null

    val navHostParameter = navHostParameter(logger) ?: return null

    if (annotation.scope == activityScope) {
        logger.error(
            "Using ActivityScope as scope for @NavHostActivity is not allowed. Each " +
                "@NavHostActivity should define its own unique scope. ActivityScope will be automatically " +
                "included in each graph generated for @NavHostActivity and can be used to contribute " +
                "to all activities.",
            annotation,
        )
        return null
    }

    return HostActivityData(
        baseName = simpleName.asString(),
        packageName = packageName.asString(),
        scope = annotation.scope,
        parentScope = annotation.parentScope,
        stateMachine = annotation.stateMachine,
        activityBaseClass = annotation.activityBaseClass,
        navHostParameter = navHostParameter,
        composableParameter = getInjectedParameters(stateParameter, actionParameter, navHostParameter.typeName),
        stateMachineClass = stateMachineClass,
        stateParameter = getParameterWithType(stateParameter),
        sendActionParameter = getParameterWithType(actionParameter),
    )
}

internal fun KSFunctionDeclaration.toHostWindowData(
    annotation: KSAnnotation,
    logger: KSPLogger,
): HostWindowData? {
    val (stateMachineClass, stateParameter, actionParameter) = annotation.stateMachineParameters(logger) ?: return null

    val navHostParameter = navHostParameter(logger) ?: return null

    return HostWindowData(
        baseName = simpleName.asString(),
        packageName = packageName.asString(),
        scope = annotation.scope,
        parentScope = annotation.parentScope,
        stateMachine = annotation.stateMachine,
        navHostParameter = navHostParameter,
        composableParameter = getInjectedParameters(stateParameter, actionParameter, navHostParameter.typeName),
        stateMachineClass = stateMachineClass,
        stateParameter = getParameterWithType(stateParameter),
        sendActionParameter = getParameterWithType(actionParameter),
    )
}

internal fun KSFunctionDeclaration.toHostViewControllerData(
    annotation: KSAnnotation,
    logger: KSPLogger,
): HostViewControllerData? {
    val (stateMachineClass, stateParameter, actionParameter) = annotation.stateMachineParameters(logger) ?: return null

    val navHostParameter = navHostParameter(logger) ?: return null

    return HostViewControllerData(
        baseName = simpleName.asString(),
        packageName = packageName.asString(),
        scope = annotation.scope,
        parentScope = annotation.parentScope,
        stateMachine = annotation.stateMachine,
        navHostParameter = navHostParameter,
        composableParameter = getInjectedParameters(stateParameter, actionParameter, navHostParameter.typeName),
        stateMachineClass = stateMachineClass,
        stateParameter = getParameterWithType(stateParameter),
        sendActionParameter = getParameterWithType(actionParameter),
    )
}

private val KSAnnotation.scope: ClassName
    get() = findTypeArgumentWithDefault("scope")

private val KSAnnotation.routeType: KSType
    get() = findTypeArgument("route")

private val KSAnnotation.route: ClassName
    get() = routeType.toClassName()

private val KSAnnotation.parentScopeType: KSType?
    get() = findTypeArgumentOrNull("parentScope")

private val KSAnnotation.parentScope: ClassName
    get() = findTypeArgumentWithDefault("parentScope")

private val KSAnnotation.stateMachineType: KSType
    get() = findTypeArgument("stateMachine")

private val KSAnnotation.stateMachine: ClassName
    get() = stateMachineType.toClassName()

private val KSAnnotation.destinationScope: ClassName
    get() = findTypeArgumentWithDefault("destinationScope")

private val KSAnnotation.activityBaseClass: ClassName
    get() = findTypeArgument("activityBaseClass").toClassName()

/**
 * Workaround for https://github.com/google/ksp/issues/2491
 * KSP on native targets doesn't populate defaultArguments for annotation parameters.
 */
private fun KSAnnotation.findTypeArgumentWithDefault(name: String): ClassName {
    val type = findTypeArgumentOrNull(name)
    return when (name) {
        "scope" -> type?.toClassName() ?: activityScope
        "destinationScope" -> type?.toClassName() ?: appScope
        "parentScope" -> type?.toClassName()
            ?: if (shortName.asString() == "NavDestination") activityScope else appScope

        else -> error("Unknown parameter name $name")
    }
}

private fun KSAnnotation.findTypeArgumentOrNull(name: String): KSType? {
    val argument = arguments.find { it.name?.asString() == name }
        ?: defaultArguments.find { it.name?.asString() == name }
        ?: return null
    val value = argument.value ?: return null
    return value as? KSType
        ?: error("Expected argument $name in ${shortName.asString()} to be a type, was $value")
}

private fun KSAnnotation.findTypeArgument(name: String): KSType {
    val argument = findArgument(name)
    return argument.value as? KSType
        ?: error("Expected argument $name in ${shortName.asString()} to be a type was ${argument.value}")
}

private fun KSAnnotation.findArgument(name: String): KSValueArgument {
    return arguments.find { it.name?.asString() == name }
        ?: defaultArguments.find { it.name?.asString() == name }
        ?: error("Could not find argument $name in ${shortName.asString()}")
}

private fun KSFunctionDeclaration.getParameterWithType(expectedType: TypeName): ComposableParameter? {
    return getParameter { it == expectedType }
}

private fun KSFunctionDeclaration.getParameter(condition: (TypeName) -> Boolean): ComposableParameter? {
    return parameters.firstNotNullOfOrNull { parameter ->
        parameter.toComposableParameter(condition)
    }
}

private fun KSFunctionDeclaration.getInjectedParameters(vararg exclude: TypeName): List<ComposableParameter> {
    return parameters.mapNotNull { parameter ->
        parameter.toComposableParameter { !exclude.contains(it) }
    }
}

private fun KSValueParameter.toComposableParameter(condition: (TypeName) -> Boolean): ComposableParameter? {
    return type.toTypeName()
        .functionToLambda()
        .takeIf(condition)
        ?.let { ComposableParameter(name!!.asString(), it) }
}

private fun KSFunctionDeclaration.navHostParameter(logger: KSPLogger): ComposableParameter? {
    val parameter = getParameterWithType(simpleNavHost)
        ?: getParameterWithType(simpleNavHostParameterized)
        // the lambda can use type aliases, for example the deprecated NavRoot and BaseRoute for NavRoute
        ?: getParameter { it.expandTypeAliases().functionToLambda() == simpleNavHostLambda }
    if (parameter == null) {
        logger.error("Could not find a NavHost parameter with type $simpleNavHost")
    }
    return parameter
}

private fun KSAnnotation.stateMachineParameters(logger: KSPLogger): Triple<ClassName, TypeName, TypeName>? {
    val stateMachineDeclaration = stateMachineType.declaration as KSClassDeclaration

    val stateMachineType = stateMachineDeclaration.allSuperTypes(true).firstNotNullOfOrNull { superType ->
        superType.asParameterized()?.takeIf { it.rawType == khonshuStateMachine || it.rawType == stateMachineFactory }
    }
    if (stateMachineType == null) {
        logger.error("$stateMachine does not extend $khonshuStateMachine or $stateMachineFactory")
        return null
    }

    val stateMachineClass = stateMachineType.rawType
    val stateParameter = stateMachineType.typeArguments[0]
    val actionParameter = stateMachineType.typeArguments[1].asLambdaParameter()
    return Triple(stateMachineClass, stateParameter, actionParameter)
}

private fun KSAnnotation.parentScopeExtendsNavRoute(): Boolean {
    val declaration = (parentScopeType ?: return false).declaration as KSClassDeclaration
    return declaration.allSuperTypes(false).any { it == navRoute }
}

private fun KSAnnotation.routeExtendsOverlay(): Boolean {
    val declaration = routeType.declaration as KSClassDeclaration
    return declaration.allSuperTypes(false).any { it == overlay }
}

private fun TypeName.asParameterized(): ParameterizedTypeName? {
    return this as? ParameterizedTypeName
}

/**
 * Creates a [Sequence] of all direct and indirect super types. This uses a depth first search.
 *
 * While walking through the type hierarchy the method will resolve type parameters so that the emitted
 * `TypeName` values will have resolved `typeArguments` instead of intermediate `TypeVariableNames`. See
 * [updateWith] for more details.
 */
@VisibleForTesting
internal fun KSClassDeclaration.allSuperTypes(resolveTypeParameters: Boolean): Sequence<TypeName> {
    return allSuperTypes(toClassName(), resolveTypeParameters)
}

private fun KSClassDeclaration.allSuperTypes(
    typeName: TypeName,
    resolveTypeParameters: Boolean,
): Sequence<TypeName> = sequence {
    val parentTypeParameters = typeParameters
    val parentTypeArguments = (typeName as? ParameterizedTypeName)?.typeArguments ?: emptyList()
    superTypes.forEach { superTypeReference ->
        // without resolving type parameters only the raw type matters, so it's enough to follow the alias
        val superType = superTypeReference.resolve().let { if (resolveTypeParameters) it else it.expandTypeAlias() }
        var superTypeName: TypeName
        if (resolveTypeParameters) {
            superTypeName = superType.toTypeName(parentTypeParameters.toTypeParameterResolver())
            if (parentTypeArguments.isNotEmpty() && superTypeName is ParameterizedTypeName) {
                superTypeName = superTypeName.updateWith(parentTypeArguments, parentTypeParameters)
            }
        } else if (superType is KSClassDeclaration) {
            superTypeName = (superType as KSClassDeclaration).toClassName()
        } else {
            superTypeName = superType.toTypeName()
        }
        if (superTypeName is ParameterizedTypeName && !resolveTypeParameters) {
            superTypeName = superTypeName.rawType
        }
        yield(superTypeName)

        val superDeclaration = superType.declaration as? KSClassDeclaration ?: return@forEach
        yieldAll(superDeclaration.allSuperTypes(superTypeName, resolveTypeParameters))
    }
}

private fun KSType.expandTypeAlias(): KSType {
    val alias = declaration as? KSTypeAlias ?: return this
    return alias.type.resolve().expandTypeAlias()
}

/**
 * Changes the type arguments of the `ParameterizedTypeName` this is called on to the
 * real resolved `TypeName` values given to this function.
 *
 * Example type hierarchy (that the type parameter order gets swapped is intentional):
 * - TestStateMachine : FooStateMachine<com.test.TestAction, com.test.TestState>
 * - FooStateMachine<A, S> : StateMachine<S, A>
 * - StateMachine<State, Action>
 *
 * When this is called for `StateMachine<S, A>`, `parentTypeArguments` will be
 * `[com.test.TestAction, com.test.TestState]` and `parentTypeParameters` will be `[A, S]`.
 *
 * The function will then iterate through `[S, A]` from the `ParameterizedTypeName`. In each iteration it will
 * find the index of the variable name in `parentTypeParameters` and then use that index to get the actual
 * type from `parentTypeArguments`.
 *
 * Example:
 * 1) First iteration
 *      a) search `S`
 *      b) index in `parentTypeParameters` is `1`
 *      c) `TypeName` at index `1` in `parentTypeArguments` is `com.test.TestState`
 * 2) Second iteration
 *      a) search `A`
 *      b) index in `parentTypeParameters` is `0`
 *      c) `TypeName` at index `0` in `parentTypeArguments` is `com.test.TestAction`
 *
 * Result: `StateMachine<S, A>` becomes `StateMachine<com.test.TestState, com.test.TestAction>`
 */
private fun ParameterizedTypeName.updateWith(
    parentTypeArguments: List<TypeName>,
    parentTypeParameters: List<KSTypeParameter>,
): ParameterizedTypeName {
    val updated = typeArguments.map { argument ->
        if (argument is TypeVariableName) {
            val index = parentTypeParameters.indexOfFirst { it.name.asString() == argument.name }
            if (index >= 0) {
                parentTypeArguments[index]
            } else {
                argument
            }
        } else {
            argument
        }
    }
    return rawType.parameterizedBy(updated)
}
