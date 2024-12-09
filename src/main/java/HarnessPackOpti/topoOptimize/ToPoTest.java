package HarnessPackOpti.topoOptimize;

import java.io.File;
import java.nio.file.Files;

public class ToPoTest {
    public static void main(String[] args) throws Exception {
        Store store = Store.getInstance();
        File file = new File("data/DataCoopWithEB/topoTxT/拓扑优化.txt");
        String jsonContent = new String(Files.readAllBytes(file.toPath()));//将文件中内容转为字符串
        ToPoOptimize topoDemo = new ToPoOptimize();
        topoDemo.topoOptimize(jsonContent);

//        Thread logicThread2 = new Thread(() -> {
//            try {
//                topoDemo.topoOptimize(jsonContent);
//            } catch (Exception e) {
//                throw new RuntimeException(e);
//            }
//        });
//        logicThread2.start();
//
//        try {
//            Thread.sleep(200000); // 等待5秒
//            store.setFalseByKey("d0ef89ad-e89b-43e6-9c88-ab06778465e3");
//        } catch (InterruptedException e) {
//            Thread.currentThread().interrupt();
//        }


    }
}
