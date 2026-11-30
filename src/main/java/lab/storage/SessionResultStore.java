package lab.storage;

import jakarta.servlet.http.HttpSession;
import lab.model.CheckResult;
import lab.model.Statistics;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Component
public class SessionResultStore implements ResultStore {
    @Override
    public List<CheckResult> findAll(HttpSession session) {
        synchronized (session) {
            return List.copyOf(getResults(session));
        }
    }

    @Override
    public void addResult(HttpSession session, CheckResult result) {
        synchronized (session) {
            getResults(session).add(0, result);
        }
    }

    @Override
    public Statistics getStatistics(HttpSession session) {
        synchronized (session) {
            List<CheckResult> results = getResults(session);

            long hits = 0;
            for (CheckResult result : results) {
                if (result.isHit()) hits += 1;
            }

            LocalDateTime lastClearedAt = getLastClearedAt(session);

            return new Statistics(
                    results.size(),
                    hits,
                    results.size() - hits,
                    lastClearedAt
            );
        }
    }

    @Override
    public void clear(HttpSession session) {
        synchronized (session) {
            getResults(session).clear();

            session.setAttribute("lastClearedAt", LocalDateTime.now());
        }
    }

    private List<CheckResult> getResults(HttpSession session) {
        Object stored = session.getAttribute("results");

        if (stored instanceof List<?>) {
            return (List<CheckResult>) stored;
        }

        List<CheckResult> results = new ArrayList<>();

        session.setAttribute("results", results);

        return results;
    }

    private LocalDateTime getLastClearedAt(HttpSession session) {
        Object stored = session.getAttribute("lastClearedAt");

        if (stored instanceof LocalDateTime time) {
            return time;
        }

        LocalDateTime time = LocalDateTime.now();

        session.setAttribute("lastClearedAt", time);

        return time;
    }
}
