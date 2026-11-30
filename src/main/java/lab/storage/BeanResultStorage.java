package lab.storage;

import lab.model.CheckResult;
import lab.model.Statistics;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Component
public class BeanResultStorage implements ResultStore {
    private final List<CheckResult> results = new ArrayList<>();
    private LocalDateTime lastClearedAt = LocalDateTime.now();

    @Override
    public synchronized List<CheckResult> findAll() {
        return List.copyOf(results);
    }

    @Override
    public synchronized void addResult(CheckResult result) {
        results.add(0, result);
    }

    @Override
    public synchronized Statistics getStatistics() {
        long hits = 0;
        for (CheckResult result: results) {
            if (result.isHit()) hits += 1;
        }

        return new Statistics(
                results.size(),
                hits,
                results.size() - hits,
                lastClearedAt
        );
    }

    @Override
    public synchronized void clear() {
        results.clear();
        lastClearedAt = LocalDateTime.now();
    }
}
