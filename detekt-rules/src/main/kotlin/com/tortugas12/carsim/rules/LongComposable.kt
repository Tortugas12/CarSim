package com.tortugas12.carsim.rules

import io.gitlab.arturbosch.detekt.api.CodeSmell
import io.gitlab.arturbosch.detekt.api.Config
import io.gitlab.arturbosch.detekt.api.Debt
import io.gitlab.arturbosch.detekt.api.Entity
import io.gitlab.arturbosch.detekt.api.Issue
import io.gitlab.arturbosch.detekt.api.Rule
import io.gitlab.arturbosch.detekt.api.Severity
import io.gitlab.arturbosch.detekt.api.config
import org.jetbrains.kotlin.psi.KtNamedFunction

/** Screens get more room than other functions, because layout code is long but simple. They still get a limit. */
class LongComposable(ruleConfig: Config) : Rule(ruleConfig) {
    override val issue = Issue(
        "LongComposable",
        Severity.Maintainability,
        "A long Compose function is hard to read. Split it into smaller ones.",
        Debt.TWENTY_MINS,
    )

    private val maxLines: Int by config(DEFAULT_MAX_LINES)

    override fun visitNamedFunction(function: KtNamedFunction) {
        super.visitNamedFunction(function)
        if (function.annotationEntries.none { it.shortName?.asString() == "Composable" }) return
        val lines = function.bodyExpression?.text?.lineSequence()?.count() ?: 0
        if (lines > maxLines) {
            val message = "${function.name} has $lines lines. The limit for Compose functions is $maxLines."
            report(CodeSmell(issue, Entity.atName(function), message))
        }
    }

    private companion object {
        const val DEFAULT_MAX_LINES = 60
    }
}
