# Strangler migration plan

1. Deploy both implementations behind `StranglerRouter`.
2. Start at 0% modern traffic; verify legacy totals match the golden master.
3. Increase to 5%, then 25%, then 100% for internal traffic while monitoring mismatches.
4. Route requests deterministically by request key so a retry gets the same implementation.
5. On any exception from the modern path, fall back to the legacy implementation and record
   the fallback for investigation.
6. Delete the legacy path and router only after the old path has no traffic and the rollback
   window has passed.

## Rollback

Set the modern percentage to 0. No schema migration is required for the router itself.
