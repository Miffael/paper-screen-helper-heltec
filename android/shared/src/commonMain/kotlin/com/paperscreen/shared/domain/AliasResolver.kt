package com.paperscreen.shared.domain

/**
 * Resolves account identifiers to privacy-safe labels for display and board transmission.
 *
 * Raw email addresses or account names are never returned when an alias is missing;
 * instead, deterministic generic labels such as `email 1` or `profile 1` are generated.
 */
object AliasResolver {
    fun resolveAliases(
        orderedAccountIds: List<String>,
        customAliases: Map<String, String>,
    ): Map<String, String> {
        var emailCounter = 0
        var profileCounter = 0

        return buildMap {
            orderedAccountIds.distinct().forEach { accountId ->
                val custom = customAliases[accountId]?.trim().orEmpty()
                if (custom.isNotEmpty()) {
                    put(accountId, custom)
                } else if (accountId.contains("@")) {
                    emailCounter += 1
                    put(accountId, "email $emailCounter")
                } else {
                    profileCounter += 1
                    put(accountId, "profile $profileCounter")
                }
            }
        }
    }

    fun resolveSingle(
        accountId: String,
        orderedAccountIds: List<String>,
        customAliases: Map<String, String>,
    ): String {
        val combinedIds = if (accountId in orderedAccountIds) {
            orderedAccountIds
        } else {
            orderedAccountIds + accountId
        }
        return resolveAliases(combinedIds, customAliases)[accountId] ?: "profile 1"
    }
}
