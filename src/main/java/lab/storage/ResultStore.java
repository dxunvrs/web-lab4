package lab.storage;

import jakarta.servlet.http.HttpSession;
import lab.model.CheckResult;
import lab.model.Statistics;

import java.util.List;

public interface ResultStore {
    List<CheckResult> findAll(HttpSession session);
    void addResult(HttpSession session, CheckResult result);
    Statistics getStatistics(HttpSession session);
    void clear(HttpSession session);
}
