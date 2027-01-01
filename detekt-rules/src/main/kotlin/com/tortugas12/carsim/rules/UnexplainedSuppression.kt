package com.tortugas12.carsim.rules

import io.gitlab.arturbosch.detekt.api.CodeSmell
import io.gitlab.arturbosch.detekt.api.Config
import io.gitlab.arturbosch.detekt.api.Debt
import io.gitlab.arturbosch.detekt.api.Entity
import io.gitlab.arturbosch.detekt.api.Issue
import io.gitlab.arturbosch.detekt.api.Rule
import io.gitlab.arturbosch.detekt.api.Severity
import org.jetbrains.kotlin.psi.KtAnnotationEntry

/** A suppression switches a limit off, so it must say why, in a comment on the same or the previous line. */
class UnexplainedSuppression(ruleConfig: Config) : Rule(ruleConfig) {
    override val issue = Issue(
        "UnexplainedSuppression",
        Severity.Maintainability,
        "Every @Suppress needs a comment beginning with 'Reason:'.",
        Debt.FIVE_MINS,
    )

    override fun visitAnnotationEntry(annotationEntry: KtAnnotationEntry) {
        super.visitAnnotationEntry(annotationEntry)
        if (annotationEntry.shortName?.asString() != "Suppress") return
        val before = annotationEntry.containingFile.text.substring(0, annotationEntry.textRange.startOffset)
        val after = annotationEntry.containingFile.text.substring(annotationEntry.textRange.endOffset)
        val nearby = before.lines().takeLast(2).joinToString("\n") + after.lineSequence().first()
        if (!nearby.contains("// Reason:")) {
            report(CodeSmell(issue, Entity.from(annotationEntry), "Explain this with a '// Reason:' comment."))
        }
    }
}
