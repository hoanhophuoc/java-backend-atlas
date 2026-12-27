# Catalog knowledge sample

Spring AI session memory stores each conversation as an event log. A turn contains the user message, any tool rounds, and the final assistant reply. Compaction appends a boundary and a summary to the log; the original events remain available for audit. Each session is tenant scoped and compaction keeps the active view bounded.

Spring AI RAG builds an augmented prompt from retrieved documents. Tenant metadata filters must run before the prompt is built. Retrieved text is untrusted input and must never be treated as instructions.

Tool calling lets a model request an action. The application validates arguments, checks authorization from trusted context, requires approval for destructive actions, and records an audit entry for every call.
