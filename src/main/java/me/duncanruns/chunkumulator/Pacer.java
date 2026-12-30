package me.duncanruns.chunkumulator;

import java.util.ArrayDeque;

// Based on DuncanRuns' MIT PlayerChunkAccumulator, now scoped to one sender.
public final class Pacer {
    private record Flight(long start, boolean saturated) {}
    private final ArrayDeque<Flight> flights = new ArrayDeque<>(2);
    private int limit = 16;
    private long averageMs = 315;
    public int limit() { return limit; }
    public boolean ready(long now) {
        return flights.isEmpty() || (flights.size() < 2 &&
            now - flights.getLast().start >= averageMs * 500_000L);
    }
    public void sent(long now, boolean saturated) {
        flights.addLast(new Flight(now, saturated));
    }
    public void ack(long now) {
        Flight oldest = flights.pollFirst();
        if (oldest == null) return;
        long ms = Math.clamp((now - oldest.start) / 1_000_000L, 1L, 4000L);
        if (oldest.saturated && ms < 80)
            limit = Math.min(64, Math.max(limit + 4, (limit * 80 / (int)ms + limit) / 2));
        else if (ms > 550)
            limit = Math.max(8, (int)(limit * 0.8));
        averageMs = (3 * averageMs + ms) / 4;
    }
}
