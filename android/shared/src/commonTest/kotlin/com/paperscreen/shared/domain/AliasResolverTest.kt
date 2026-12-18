package com.paperscreen.shared.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class AliasResolverTest {
    @Test
    fun usesTrimmedCustomAliasAndGenericFallbacksWithoutLeakingEmails() {
        val accounts = listOf(
            "alice.work@company.com",
            "bob.personal@gmail.com",
            "local-calendar",
            "carol@outlook.com",
        )
        val aliases = mapOf(
            "alice.work@company.com" to "  work email  ",
            "bob.personal@gmail.com" to "   ",
        )

        val resolved = AliasResolver.resolveAliases(accounts, aliases)

        assertEquals("work email", resolved["alice.work@company.com"])
        assertEquals("email 1", resolved["bob.personal@gmail.com"])
        assertEquals("profile 1", resolved["local-calendar"])
        assertEquals("email 2", resolved["carol@outlook.com"])

        resolved.values.forEach { label ->
            assertFalse(label.contains("@"), "Alias must never contain a raw email: $label")
        }
    }
}
