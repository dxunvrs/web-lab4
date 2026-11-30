package lab.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class CheckResult {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss dd.MM.yyyy");

    private Point point;
    private boolean hit;
    private LocalDateTime checkedAt;
    private double duration;

    public CheckResult() {
    }

    public CheckResult(Point point, boolean hit, LocalDateTime checkedAt, double duration
    ) {
        this.point = point;
        this.hit = hit;
        this.checkedAt = checkedAt;
        this.duration = duration;
    }

    public Point getPoint() {
        return point;
    }

    public void setPoint(Point point) {
        this.point = point;
    }

    public boolean isHit() {
        return hit;
    }

    public void setHit(boolean hit) {
        this.hit = hit;
    }

    public LocalDateTime getCheckedAt() {
        return checkedAt;
    }

    public void setCheckedAt(LocalDateTime checkedAt) {
        this.checkedAt = checkedAt;
    }

    public String getFormattedCheckedAt() {
        if (checkedAt == null) {
            return "";
        }

        return checkedAt.format(FORMATTER);
    }

    public double getDuration() {
        return duration;
    }

    public void setDuration(double duration) {
        this.duration = duration;
    }
}
