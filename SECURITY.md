# Security notes

This pass fixed the three most critical OWASP findings:

| Finding | OWASP | Fix |
|---|---|---|
| SQL injection | A03 Injection | Every query in `Account`, `CheckingAccount`, `SavingAccount`, `Transaction` and `EnquireTransaction` uses `PreparedStatement` with bound parameters. Balance updates and transaction searches are also scoped to the logged-in `CustomerID`. |
| Client-supplied identity | A01 Broken Access Control, A07 Identification and Authentication Failures | `LoginServlet` accepts POST only, starts a fresh session on login and stores `Username`/`CustomerName` in it. Protected JSPs include `AuthCheck.jspf`, which redirects to the login page when there is no session, and read the user only from the session. `Logout.jsp` invalidates the session. User-controlled values rendered in pages are HTML-encoded with `HtmlUtil.escape`. |
| Plaintext passwords and hardcoded DB config | A02 Cryptographic Failures, A05 Security Misconfiguration | Passwords are stored as `salt:hash` (PBKDF2WithHmacSHA256, 65,536 iterations, 16-byte random salt). DB settings come from `BANK_DB_URL`/`BANK_DB_USER`/`BANK_DB_PASSWORD` or an uncommitted `db.properties` (see `db.properties.example`). |

## Deployment prerequisites

- **Password migration.** Existing rows in `Account` hold plaintext passwords and will no longer validate. Before deploying, reset those passwords or run a one-off re-hash migration (or add re-hash-on-login).
- **Column width.** The stored hash is 69 characters, so `Account.Password` must be at least `VARCHAR(100)`.

## Remaining gaps (not addressed in this pass)

- **Transport security (A02).** No TLS. Serve only over HTTPS, set `encrypt=true` on the JDBC URL, and mark the session cookie `Secure`.
- **CSRF (A01).** State-changing forms (deposit, withdraw, transfer, open account, sign-up), login and logout have no anti-CSRF token or Origin check (login CSRF and forced logout are possible), and there is no `SameSite` cookie attribute.
- **MFA (A07).** Single-factor password login only.
- **Brute-force protection (A07).** No rate limiting, account lockout or delay on failed logins.
- **Password policy (A07).** No minimum length or breached-password check.
- **Session hardening (A05/A07).** No `web.xml` session config (`HttpOnly`, `Secure`, idle timeout), and no security headers (CSP, `X-Frame-Options`, HSTS). The frameset UI needs a clickjacking review.
- **Input validation and business logic (A04).** Amounts are not checked to be positive. Balance updates are read-then-write with no DB transaction or row lock, so concurrent requests can race.
- **Missing handlers (A01).** The `Pre*.jsp`, `InquireTransactions.jsp` and `WithdrawServlet` targets aren't in this repository. Whatever implements them must read the user from the session and include `AuthCheck.jspf`.
- **Logging and error handling (A09).** Exceptions and SQL state go to stdout. There is no audit log of logins or money movement.
- **Predictable identifiers.** Transaction numbers come from `java.util.Random` in a 4-digit range.
