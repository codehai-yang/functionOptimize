package HarnessPackOpti.topoOptimize;

import java.io.File;
import java.nio.file.Files;

public class ToPoTest {
    public static void main(String[] args) throws Exception {
        File file = new File("data/DataCoopWithEB/20250106.txt");
        String jsonContent = new String(Files.readAllBytes(file.toPath()));//将文件中内容转为字符串
        HarnessBranchTopoOptimize topoDemo = new HarnessBranchTopoOptimize();
        topoDemo.topoOptimize(jsonContent);
        OptimizeStopInput optimizeStopInput = new OptimizeStopInput();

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
//            Thread.sleep(10000); // 等待5秒
//            optimizeStopInput.stopTopoOptimize("0c5c3598-1541-43e0-b037-183cb8ab0c4e");
//        } catch (InterruptedException e) {
//            Thread.currentThread().interrupt();
//        }


    }
}
