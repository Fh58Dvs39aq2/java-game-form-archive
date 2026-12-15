# Design & architecture

> Design notes for **java-game-form-archive** — a runnable java example that Java service for filling and archiving moderated game event PDF forms.

## Overview

This example is intentionally small and dependency-light. It talks to Infrai over plain HTTPS with the documented HTTP method and a `Bearer` key. Infrastructure responses use the envelope `{ ok, data, error, metadata }`.

## Components

- **Thin client** — a ~30-line helper that owns the base URL, the auth header, and envelope unwrapping, so call sites stay readable (e.g. `infrai.pdf.form.fill(...)`).
- **Feature code** — the actual task: game-event-form-archive.
- **Configuration** — the API key is read from the `INFRAI_API_KEY` environment variable; no secret is ever hard-coded.

## Capabilities used

- `pdf.form.fill` — mapped to `POST /v1/pdf/form/fill`.
- `storage.object.put` — mapped to `PUT /v1/storage/object/put/{bucket}/{key}`.

## Error handling

Non-2xx or `ok:false` responses raise with `error.code` plus `error.hint ?? error.message`, so failures are explicit rather than silent. Retries and idempotency keys are noted in the README where relevant.

## Extension points

The thin client is the seam: add a new method that calls another `/v1/...` route and the rest of the code is unchanged. Swap the backend out entirely and the feature code still reads as ordinary application logic.

## Running & testing

```sh
export INFRAI_API_KEY=...   # get a key at https://infrai.cc
mvn -q compile exec:java
```

See `TESTING.md` for the acceptance checklist.
