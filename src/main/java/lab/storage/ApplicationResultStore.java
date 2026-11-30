package lab.storage;

import jakarta.servlet.ServletContext;
import lab.model.CheckResult;
import lab.model.Statistics;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Component
public class ApplicationResultStore implements ResultStore {
    private final ServletContext servletContext;

    public ApplicationResultStore(ServletContext servletContext) {
        this.servletContext = servletContext;

        servletContext.setAttribute("results", new ArrayList<CheckResult>());
        servletContext.setAttribute("lastClearedAt", LocalDateTime.now());
    }

    @Override
    public List<CheckResult> findAll() {
        synchronized (servletContext) {
            return List.copyOf(getResults());
        }
    }

    @Override
    public void addResult(CheckResult result) {
        synchronized (servletContext) {
            getResults().add(0, result);
        }
    }

    @Override
    public Statistics getStatistics() {
        synchronized (servletContext) {
            List<CheckResult> results = getResults();

            long hits = 0;
            for (CheckResult result: results) {
                if (result.isHit()) hits += 1;
            }

            LocalDateTime lastClearedAt = (LocalDateTime) servletContext.getAttribute("lastClearedAt");

            return new Statistics(
                results.size(),
                hits,
                results.size() - hits,
                lastClearedAt
            );
        }
    }

    @Override
    public void clear() {
        synchronized (servletContext) {
            getResults().clear();

            servletContext.setAttribute("lastClearedAt", LocalDateTime.now());
        }
    }

    private List<CheckResult> getResults() {
        return (List<CheckResult>) servletContext.getAttribute("results");
    }
}
