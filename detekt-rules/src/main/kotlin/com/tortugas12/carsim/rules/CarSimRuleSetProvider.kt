package com.tortugas12.carsim.rules

import io.gitlab.arturbosch.detekt.api.Config
import io.gitlab.arturbosch.detekt.api.RuleSet
import io.gitlab.arturbosch.detekt.api.RuleSetProvider

/** Code rules that are specific to this project. Switched on in config/detekt/detekt.yml. */
class CarSimRuleSetProvider : RuleSetProvider {
    override val ruleSetId = "carsim"

    override fun instance(config: Config) = RuleSet(
        ruleSetId,
        listOf(
            FileTooLong(config),
            LongComposable(config),
            PlatformCodeInCore(config),
            UnexplainedSuppression(config),
        ),
    )
}
