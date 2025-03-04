package HarnessPackOpti.topoOptimize;

import java.io.File;
import java.nio.file.Files;

public class ToPoTest {
    public static void main(String[] args) throws Exception {
        File file = new File("data/DataCoopWithEB/20250106.txt");
        String jsonContent = new String(Files.readAllBytes(file.toPath()));//将文件中内容转为字符串
        HarnessBranchTopoOptimize topoDemo = new HarnessBranchTopoOptimize();
        topoDemo.topoOptimize(jsonContent);
//        OptimizeStopInput optimizeStopInput = new OptimizeStopInput();
//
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
//            Thread.sleep(300000); // 等待5秒
//            optimizeStopInput.stopTopoOptimize("de178d1d-5a29-4d92-aaa1-4c76e9719725");
//        } catch (InterruptedException e) {
//            Thread.currentThread().interrupt();
//        }


    }
}
