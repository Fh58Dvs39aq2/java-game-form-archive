package com.example.game;

public final class ModerationQueue {
    public boolean mayGenerateForm(PlayerAsset asset) {
        return "PENDING_REVIEW".equals(asset.moderationStatus())
            || "APPROVED".equals(asset.moderationStatus());
    }
}
