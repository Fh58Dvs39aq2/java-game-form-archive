package com.example.game;

import java.nio.file.Path;

public final class FormArchiveCommand {
    public static void main(String[] args) throws Exception {
        if (args.length != 3) throw new IllegalArgumentException("form.pdf player-id event-id");
        String key = System.getenv("INFRAI_API_KEY");
        if (key == null || key.isBlank()) throw new IllegalStateException("INFRAI_API_KEY is required");
        String base = System.getenv().getOrDefault("INFRAI_BASE_URL", "https://api.infrai.cc");
        String bucket = System.getenv().getOrDefault("INFRAI_BUCKET", "game-forms");
        PlayerAsset asset = new PlayerAsset(args[1], "support-form", args[2], "PENDING_REVIEW");
        InfraiHttpClient client = new InfraiHttpClient(base, key);
        String archived = new GameBackendService(new ModerationQueue(), client, bucket).fillAndArchive(asset, Path.of(args[0]));
        System.out.println("archived=" + archived);
    }
}
