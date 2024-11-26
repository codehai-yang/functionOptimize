package HarnessPackOpti.topoOptimize;

import java.util.concurrent.ConcurrentHashMap;

public class Store {
    private static Store instance;
    private final ConcurrentHashMap<String, Boolean> store = new ConcurrentHashMap<>();

    // 私有构造方法，防止外部直接创建实例
    private Store() {}

    // 公共静态方法，获取唯一的Store实例
    public static Store getInstance() {
        if (instance == null) {
            synchronized (Store.class) {
                if (instance == null) {
                    instance = new Store();
                }
            }
        }
        return instance;
    }

    public void setKey(String id) {
        store.put(id, true);
    }

    public Boolean get(String id) {
        return store.get(id);
    }

    public void setFalseByKey(String id) {
        store.put(id, false);
    }
}