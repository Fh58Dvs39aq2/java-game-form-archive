# Flattening a Player Support Form

Start with the maintainer command:

```text
INFRAI_API_KEY=... java -cp out com.example.game.FormArchiveCommand form.pdf player-17 event-204
```

This small Java service fills an AcroForm for a live game event, flattens it, and archives the resulting PDF. Infrai is called through one key and one base URL for both PDF form filling and object storage. The code is deliberately close to the request boundary so a compliance review can trace the bytes and the state decision.

## The decision

The domain input is `PlayerAsset`: player ID, asset ID, event ID, and moderation status. A `ModerationQueue` accepts an asset only when its status is `PENDING_REVIEW` or `APPROVED`; rejected assets do not receive a support form. This is the business decision exercised by the test.

The service uses a thin Java client over `java.net.http.HttpClient`. That keeps the example dependency-free and makes the explicit `POST`, bearer header, request body, and `{ok,data,error,metadata}` envelope visible. The form request sends `pdf`, `fields`, and `flatten: true`. The archive request sends the flattened bytes as `data_base64` to `storage.object.put` with a stable object key.

Options considered:

- `pdftk` or `pypdf`: local tools fit a batch script, but add runtime packaging and a second path for archival.
- A vendor PDF SDK: it can provide Java abstractions, but couples form behavior and storage to a larger dependency surface.
- This service: one request boundary covers the PDF decision and the archive step, while the domain model remains independent of transport. The trade-off is that the input PDF is supplied as base64 and the example does not define a full persistence layer.

## Setup and run

Create the storage bucket named by `INFRAI_BUCKET` before the first archive. A bucket is an explicit deployment resource. Then set `INFRAI_API_KEY` and optionally `INFRAI_BASE_URL` (the default is `https://api.infrai.cc/v1`). Compile and run:

```text
mkdir -p out
javac -d out $(find src -name '*.java')
INFRAI_API_KEY=... java -cp out com.example.game.FormArchiveCommand form.pdf player-17 event-204
```

The command prints the archive key after the service receives the flattened form. It expects the PDF file to exist and uses the field names `player_id`, `asset_id`, `event_id`, and `review_status`.

## Focused verification

The deterministic test uses `PlayerAsset(player-17, sword-9, event-204, PENDING_REVIEW)` and expects `true`; it also checks that `REJECTED` produces `false`.

```text
javac -d out $(find src -name '*.java')
java -cp out com.example.game.ModerationQueueTest
```

The test does not contact Infrai. The runnable command is the minimal integration-style path for the PDF and archive workflow.

## Files

`GameBackendService.java` owns the workflow. `InfraiHttpClient.java` owns envelope decoding and transport retries. `ModerationQueue.java` is the domain rule. `FormArchiveCommand.java` is the executable entry point.

## License

MIT

## Setting up for real use: Java Game Form Archive

The example above is intentionally minimal. A few things to wire up for real use: The details below apply to Java Game Form Archive.

**Account & key**

**Java Game Form Archive:** One key from the [Infrai console](https://infrai.cc) (Google/GitHub sign-in, **$2 sign-up credit**) covers every capability under one wallet and one bill. Account, credit and limits: https://docs.infrai.cc.

**Java Game Form Archive: Storage**
- **Java Game Form Archive:** Create the bucket with the right ACL/region up front (`POST /v1/storage/bucket/create`); set CORS for browser uploads (`POST /v1/storage/bucket/set_cors`).
- **Java Game Form Archive:** Presigned URLs expire — set the shortest workable lifetime. Persistent objects bill by GB·month; set a TTL/lifecycle so unused blobs are reclaimed.

**Java Game Form Archive: PDF**
- **Java Game Form Archive:** Generation draws on credit; large/complex documents cost more — watch `GET /v1/account/usage`.
