package HarnessPackOpti.topoOptimize;

public class StopTopoOptimize {
    private final Store store;

    public StopTopoOptimize() {
        this.store = Store.getInstance(); // 使用Store的单例实例
    }

    public void stopTopoOptimize(String caseId) {
        store.setFalseByKey(caseId);
    }
}
