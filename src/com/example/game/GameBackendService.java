package com.example.game;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class GameBackendService {
    private final ModerationQueue queue;
    private final InfraiHttpClient client;
    private final String bucket;

    public GameBackendService(ModerationQueue queue, InfraiHttpClient client, String bucket) {
        this.queue = queue; this.client = client; this.bucket = bucket;
    }

    public String fillAndArchive(PlayerAsset asset, Path source) throws IOException, InterruptedException {
        if (!queue.mayGenerateForm(asset)) throw new IllegalStateException("asset is awaiting moderation");
        String fields = "{\"player_id\":\"" + asset.playerId() + "\",\"asset_id\":\"" + asset.assetId()
            + "\",\"event_id\":\"" + asset.eventId() + "\",\"review_status\":\"" + asset.moderationStatus() + "\"}";
        byte[] pdf = Files.readAllBytes(source);
        byte[] flattenedPdf = client.fillForm(pdf, fields);
        String objectKey = "events/" + asset.eventId() + "/players/" + asset.playerId() + "/" + asset.assetId() + ".pdf";
        client.archive(bucket, objectKey, flattenedPdf);
        return objectKey;
    }
}
