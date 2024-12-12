package HarnessPackOpti.topoOptimize;

import java.io.File;
import java.nio.file.Files;

public class ToPoTest {
    public static void main(String[] args) throws Exception {
        OptimizeStopStatusStore optimizeStopStatusStore = OptimizeStopStatusStore.getInstance();
        File file = new File("data/DataCoopWithEB/topoTxT/拓扑优化.txt");
        String jsonContent = new String(Files.readAllBytes(file.toPath()));//将文件中内容转为字符串
        HarnessBranchTopoOptimize topoDemo = new HarnessBranchTopoOptimize();
//        topoDemo.topoOptimize(jsonContent);
        OptimizeStopInput optimizeStopInput = new OptimizeStopInput();

        Thread logicThread2 = new Thread(() -> {
            try {
                topoDemo.topoOptimize(jsonContent);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
        logicThread2.start();

        try {
            Thread.sleep(50000); // 等待5秒
            optimizeStopInput.stopTopoOptimize("eddbac1e-31b9-4148-ba62-faba8a3e40a2");
//            store.setFalseByKey("d6221788-622a-45ba-9386-5f9fc34f2126");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }


    }
}
