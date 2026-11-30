package lab.storage;

import lab.model.CheckResult;
import lab.model.Statistics;

import java.util.List;

public interface ResultStore {
    List<CheckResult> findAll();
    void addResult(CheckResult result);
    Statistics getStatistics();
    void clear();
}
