# SPQR phone/v1 JSON fixtures

Canonical copy. SPQR-bridge vendors these under `tests/contract/phone-v1/`; change both together.

All values, including the pairing response token, are synthetic. Bodyless responses and
multipart/binary attachment bodies have no JSON payload to fixture. A request omits absent
optional fields; responses can include explicit nulls. Unknown event types must remain skippable.

When fixtures change, run `(cd contract/phone-v1 && sha256sum *.json > SHA256SUMS)`.
