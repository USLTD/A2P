package io.github.usltd.a2p.core.config

/** Shared order rules for editor, preview and host. Wire keys stay unchanged. */
internal object HomepageLayoutPolicy {
    const val ACCOUNT_GROUP = "top_level_account_category"
    const val PERSONALIZE = "personalize"
    const val LEGACY_PERSONALIZE = "a2p_personalize"
    const val PERSONALIZE_GROUP = "top_level_personalize_category"

    fun canonicalRowKey(key: String) = if (key == LEGACY_PERSONALIZE) PERSONALIZE else key

    fun groups(layout: HomeLayout, accountFirst: Boolean): List<String> =
        completeOrder(layout.groups, HomeCatalog.defaultGroups(accountFirst))

    fun allRows(layout: HomeLayout, group: HomeGroup): List<String> =
        completeOrder(layout.rows[group.key].orEmpty(), group.rows.map { it.key })

    fun rows(layout: HomeLayout, group: HomeGroup, personalize: Boolean): List<String> =
        allRows(layout, group).filter { personalize || it != PERSONALIZE }

    fun moveGroups(layout: HomeLayout, order: List<String>, accountFirst: Boolean): HomeLayout {
        val defaults = HomeCatalog.defaultGroups(accountFirst)
        require(order.size == defaults.size && order.toSet() == defaults.toSet())
        return layout.copy(groups = if (order == defaults) emptyList() else order)
    }

    /** Hidden optional rows keep their slots while visible rows are moved. */
    fun moveRows(layout: HomeLayout, group: HomeGroup, order: List<String>, personalize: Boolean): HomeLayout {
        val visible = rows(layout, group, personalize)
        require(order.size == visible.size && order.toSet() == visible.toSet())
        val visibleSet = visible.toSet()
        val iterator = order.iterator()
        val merged = allRows(layout, group).map { if (it in visibleSet) iterator.next() else it }
        val defaults = group.rows.map { it.key }
        return layout.copy(rows = if (merged == defaults) layout.rows - group.key
            else layout.rows + (group.key to merged))
    }

    /**
     * Reuse existing numeric slots where possible. If known siblings tie or
     * collide with unknown sibling orders, allocate nearby unique slots without
     * modifying the unknown siblings. Fail closed if no safe Int slot remains.
     */
    fun orderSlots(existing: List<Int>, reserved: Set<Int>): List<Int>? {
        var previous = Int.MIN_VALUE.toLong() - 1
        val result = ArrayList<Int>(existing.size)
        for (original in existing.sorted()) {
            var next = maxOf(original.toLong(), previous + 1)
            while (next <= Int.MAX_VALUE && next.toInt() in reserved) next++
            if (next > Int.MAX_VALUE) return null
            result += next.toInt()
            previous = next
        }
        return result
    }
}
