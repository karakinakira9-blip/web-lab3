package app;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class HistoryBean implements Serializable {
    private static final long serialVersionUID = 1L;
    private final List<CheckResult> results = new ArrayList<>();
    private String selectedR = "";
    public HistoryBean() {}
    public synchronized void add(CheckResult result) { results.add(result); selectedR = result.getR(); }
    public synchronized List<CheckResult> getResults() { return new ArrayList<>(results); }
    public synchronized String getSelectedR() { return selectedR; }
    public synchronized void clear() { results.clear(); }
}
