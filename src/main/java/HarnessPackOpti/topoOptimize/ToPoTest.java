package HarnessPackOpti.topoOptimize;

import java.io.File;
import java.nio.file.Files;

public class ToPoTest {
    public static void main(String[] args) throws Exception {
        Store store = Store.getInstance();
        File file = new File("data/DataCoopWithEB/topoTxT/拓扑优化.txt");
        String jsonContent = new String(Files.readAllBytes(file.toPath()));//将文件中内容转为字符串
        ToPoOptimize topoDemo = new ToPoOptimize();
//        topoDemo.topoOptimize(jsonContent);
        StopTopoOptimize stopTopoOptimize = new StopTopoOptimize();

        Thread logicThread2 = new Thread(() -> {
            try {
                topoDemo.topoOptimize(jsonContent);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
        logicThread2.start();

        try {
            Thread.sleep(100000); // 等待5秒
            stopTopoOptimize.stopTopoOptimize("d6221788-622a-45ba-9386-5f9fc34f2126");
//            store.setFalseByKey("d6221788-622a-45ba-9386-5f9fc34f2126");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }


    }
}
