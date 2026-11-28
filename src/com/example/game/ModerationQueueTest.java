package com.example.game;

public final class ModerationQueueTest {
    public static void main(String[] args) {
        ModerationQueue queue = new ModerationQueue();
        check(queue.mayGenerateForm(new PlayerAsset("player-17", "sword-9", "event-204", "PENDING_REVIEW")));
        check(!queue.mayGenerateForm(new PlayerAsset("player-17", "sword-9", "event-204", "REJECTED")));
        System.out.println("ModerationQueueTest passed");
    }

    private static void check(boolean value) {
        if (!value) throw new AssertionError("moderation decision mismatch");
    }
}
