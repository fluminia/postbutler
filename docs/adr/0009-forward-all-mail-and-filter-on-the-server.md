# 9. Forward all mail and filter on the server

**English** | [Deutsch](0009-forward-all-mail-and-filter-on-the-server.de.md)

- **Status:** Accepted
- **Date:** 2026-12-26
- **Amends:** [ADR 0003](0003-isolate-the-ai-from-the-mailbox.md)

## Context

[ADR 0003](0003-isolate-the-ai-from-the-mailbox.md) gives Postbutler a dedicated mailbox that contains only notification emails. It assumed that a filter rule in the private mailbox forwards just the alert emails. The provider of the private mailbox does not support this: filter rules can move, copy, mark, keep or discard emails, but cannot forward them. Forwarding is only available for all incoming emails.

Changing the email address at the job platforms is not an option, because their other notifications would then no longer reach the private mailbox.

Postbutler needs the alert emails in their original form: the sender identifies the source, and the HTML content is the input for the parsers ([ADR 0002](0002-use-email-job-alerts-instead-of-scraping.md)). Four options were considered:

- **Manual forwarding.** Regular forwarding replaces the sender with the user's own address and can truncate or reformat the HTML. Forwarding as an attachment keeps the original intact, but needs a manual step for every email, and Postbutler would have to unpack the attachment.
- **Reading the private mailbox directly.** No manual effort, but Postbutler's credentials would open the entire private mailbox. This contradicts the least-privilege principle of ADR 0003.
- **A mail collector in the dedicated mailbox** that fetches emails from the private mailbox. The credentials of the private mailbox would have to be stored in the dedicated account, so anyone with access to that account could also reach the private mailbox.
- **Forwarding all emails and filtering on arrival.** The private mailbox forwards every incoming email. Server-side filter rules in the dedicated mailbox keep the alert emails and discard everything else.

## Decision

- The private mailbox forwards all incoming emails to the dedicated mailbox. The originals stay in the private mailbox.
- In the dedicated mailbox, one server-side filter rule per alert source keeps matching emails in the inbox and stops further filter processing.
- A final rule silently discards all other emails. They are never stored in the dedicated mailbox, not even in the trash.
- The filter rules are activated before forwarding is switched on.
- Postbutler continues to open only the inbox of the dedicated mailbox, read-only.

## Consequences

- Alert emails reach the dedicated mailbox automatically, with their original sender and HTML content. Manually forwarded emails, in contrast, would be discarded, because they carry the user's own address as sender.
- The least-privilege principle of ADR 0003 still holds: if Postbutler's credentials leak, only alert emails are exposed.
- Every private email passes through the dedicated account for a moment. Both mailboxes are hosted by the same provider, so no additional party receives the emails.
- A new alert source needs a new filter rule; until then its emails are discarded. Nothing is lost, because the originals remain in the private mailbox.
- Some providers answer discarded emails with an error message to the sender. This has to be tested before switching to another provider. With the current provider, discarding is silent.
- Forwarding and filtering run on the mail server. Postbutler's processing is still triggered manually only ([ADR 0004](0004-trigger-processing-manually.md)).
