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
import org.jetbrains.kotlin.psi.KtImportDirective

/** Keeps the physics and game logic free of Android, so they stay fast to test and easy to move. */
class PlatformCodeInCore(ruleConfig: Config) : Rule(ruleConfig) {
    override val issue = Issue(
        "PlatformCodeInCore",
        Severity.Defect,
        "The sim and game modules must not use Android or Compose.",
        Debt.TWENTY_MINS,
    )

    private val corePackages: List<String> by config(listOf("com.tortugas12.carsim.sim", "com.tortugas12.carsim.game"))
    private val platformPackages: List<String> by config(listOf("android", "androidx", "java.awt", "javax.swing"))
    private var inCore = false

    override fun visitKtFile(file: KtFile) {
        inCore = corePackages.any { file.packageFqName.asString().isWithin(it) }
        super.visitKtFile(file)
    }

    override fun visitImportDirective(importDirective: KtImportDirective) {
        super.visitImportDirective(importDirective)
        val path = importDirective.importPath?.pathStr ?: return
        if (inCore && platformPackages.any { path.isWithin(it) }) {
            val message = "$path is platform code. Move whatever needs it to the render or app module."
            report(CodeSmell(issue, Entity.from(importDirective), message))
        }
    }

    private fun String.isWithin(parent: String) = this == parent || startsWith("$parent.")
}
