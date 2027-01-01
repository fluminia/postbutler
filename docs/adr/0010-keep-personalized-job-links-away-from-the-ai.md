# 10. Keep personalized job links away from the AI

**English** | [Deutsch](0010-keep-personalized-job-links-away-from-the-ai.de.md)

- **Status:** Accepted
- **Date:** 2026-12-29
- **Amends:** [ADR 0003](0003-isolate-the-ai-from-the-mailbox.md), [ADR 0006](0006-change-the-job-pool-only-through-ai-confirmed-operations.md)

## Context

[ADR 0003](0003-isolate-the-ai-from-the-mailbox.md) assumed that links in alert emails can be stripped of tracking parameters and personal identifiers before export. For XING this is not possible: every link in a XING alert email is a personalized redirect whose only content is a personal token. The token identifies the recipient and can grant access to their XING account for a limited time. The public address of the posting that the redirect leads to is not contained in the email. In addition, according to the email, recruiters are notified when the recipient clicks one of the recommended postings.

Until now, the AI agent opened every posting via its link. Five options were considered:

- **Passing the personalized links to the AI as before.** This would hand a means of accessing the user's account to a third party, and every access by the AI could count as a click by the user.
- **Resolving all links automatically before export.** Every request uses the personal token, can count as a click and would also be made for postings the user is not interested in.
- **Resolving links only after the token has expired.** This takes several days, which is too slow for a job search.
- **Reading XING's public search results** to find each posting. This contradicts [ADR 0002](0002-use-email-job-alerts-instead-of-scraping.md) and breaks whenever the pages change.
- **Passing only the details of each job to the AI** and letting it search for the public posting itself; individual links are resolved only on explicit request.

## Decision

- Personalized links are never passed to the AI. Postbutler keeps them for the user only.
- The AI receives the details of each job ([ADR 0011](0011-pass-job-details-to-the-ai-without-interpretation.md)) together with a unique ID, and searches for the public posting itself.
- If the AI cannot find a posting or is unsure about it, Postbutler resolves the link of that single job on the user's explicit request. It sends the request without following the redirect, reads only the target address, and never stores or logs cookies or response bodies.
- For other sources, the rule of ADR 0003 still applies: a link is only exported if it can be stripped of all personal identifiers. Otherwise this ADR applies.
- In the export ([ADR 0006](0006-change-the-job-pool-only-through-ai-confirmed-operations.md)), jobs are identified by their ID. A link is only included where this ADR permits it.

## Consequences

- No means of accessing the user's account leaves Postbutler.
- The AI may fail to find a posting or find the wrong one. It reports this for each job; the original link always remains available to the user.
- Postbutler has to match the AI's answers to the stored links via the ID. The ID must therefore stay the same when the same email is read again, and the mapping must be kept until the AI's answer is imported.
- Tests ensure that no personalized link appears in the export.
- Sample emails used as test data have their personalized links anonymized before they are committed.
