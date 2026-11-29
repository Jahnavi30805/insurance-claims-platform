# Backend configuration

## Shared JWT signing key

Set `JWT_SECRET` in the runtime environment for the Auth, Policy, Claim, and Approval services before starting them. Supply the existing Auth signing-key value through your environment or secret manager; do not commit it to source control or print it in logs. All four services use that same value for HS256 signing and validation.

The explicit HS256 migration invalidates tokens issued by the previous implicit HS384 configuration. Users must sign in again after deployment; user records are unaffected.
