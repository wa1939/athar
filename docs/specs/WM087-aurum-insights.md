# WM087 — Aurum: trace spending from a summary to its records

## Goal
Help people understand a change in spending, find the underlying entries and correct a transaction without losing their place. Use the existing local ledger and keep money in its original currency.

## Inputs and outputs
Today compares seven calendar days ending today with the preceding seven. Count confirmed operating expenses in the reporting currency; exclude transfers, reconciliation entries and future observations. A day opens its matching ledger. History replaces the duplicate Add shortcut because the dock already offers entry from every tab.

Trends compares cumulative expenses over matched periods. A tap, drag or accessible day step changes the selected period; opening evidence must use that same scope. Merchant profiles and category views share the filters. Plan shows category-specific remaining limits, not a promise about disposable income. Only current monthly limits may show a daily allowance.

## Edge cases and acceptance
- An empty day explains why it has no transactions. Missing limits and mixed currencies never produce fabricated balances.
- Review always opens the collection. Similar pending transactions and ambiguous message types are advisory; they are not automatically posted or removed. Editing does not confirm a transaction.
- Widgets can hide private values and open the selected record. A stale decision must not overwrite a subsequent ledger decision.
- Manual setup works without granting SMS access. Restore requires explicit consent. Arabic and English use Latin digits with currency-first figures.

## Non-goals
No migration of historical financial decisions, cloud processing, salary prediction, release signing or deployment. See [ADR-010](../adr/ADR-010-aurum-review.md).
