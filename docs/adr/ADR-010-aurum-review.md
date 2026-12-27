# ADR-010 — Separate navigation and pending decisions

Status: proposed

A launcher widget may outlive the transaction state it displays. Opening a widget routes to a destination, never mutates money, and only opens a requested editor for a still-pending transaction. Explicit widget decisions use a conditional pending-only update in Room. A failed refresh must not repeat a financial decision. General editing retains the existing status API.

History replaces the redundant Home Add shortcut; the central dock action remains the single add entry point. Display and review logic use the same operating filters as ledger reporting. Possible duplicates and ambiguous SMS are hints, not proof. While the audit is loading, suggestions are withheld rather than treating missing evidence as permission.
