package com.tortugas12.carsim.rules

import io.gitlab.arturbosch.detekt.api.CodeSmell
import io.gitlab.arturbosch.detekt.api.Config
import io.gitlab.arturbosch.detekt.api.Debt
import io.gitlab.arturbosch.detekt.api.Entity
import io.gitlab.arturbosch.detekt.api.Issue
import io.gitlab.arturbosch.detekt.api.Rule
import io.gitlab.arturbosch.detekt.api.Severity
import io.gitlab.arturbosch.detekt.api.config
import org.jetbrains.kotlin.psi.KtFile

/** Stops any file from growing into a god-file. */
class FileTooLong(ruleConfig: Config) : Rule(ruleConfig) {
    override val issue = Issue(
        "FileTooLong",
        Severity.Maintainability,
        "A long file is hard to read and edit. Split it by responsibility.",
        Debt.TWENTY_MINS,
    )

    private val maxLines: Int by config(DEFAULT_MAX_LINES)

    override fun visitKtFile(file: KtFile) {
        super.visitKtFile(file)
        val lines = file.text.trimEnd().lineSequence().count()
        if (lines > maxLines) {
            val message = "${file.name} has $lines lines. The limit is $maxLines. Split it by responsibility."
            report(CodeSmell(issue, Entity.from(file), message))
        }
    }

    private companion object {
        const val DEFAULT_MAX_LINES = 300
    }
}
