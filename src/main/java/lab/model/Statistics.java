package lab.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Statistics {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss dd.MM.yyyy");

    private long total;
    private long hits;
    private long misses;
    private LocalDateTime lastClearedAt;

    public Statistics() {
    }

    public Statistics(long total, long hits, long misses, LocalDateTime lastClearedAt) {
        this.total = total;
        this.hits = hits;
        this.misses = misses;
        this.lastClearedAt = lastClearedAt;
    }

    public long getTotal() {
        return total;
    }

    public void setTotal(long total) {
        this.total = total;
    }

    public long getHits() {
        return hits;
    }

    public void setHits(long hits) {
        this.hits = hits;
    }

    public long getMisses() {
        return misses;
    }

    public void setMisses(long misses) {
        this.misses = misses;
    }

    public LocalDateTime getLastClearedAt() {
        return lastClearedAt;
    }

    public void setLastClearedAt(LocalDateTime lastClearedAt) {
        this.lastClearedAt = lastClearedAt;
    }

    public String getFormattedLastClearedAt() {
        if (lastClearedAt == null) {
            return "";
        }

        return lastClearedAt.format(FORMATTER);
    }
}
