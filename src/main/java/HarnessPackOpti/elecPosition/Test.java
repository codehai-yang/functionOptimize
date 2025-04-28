package HarnessPackOpti.elecPosition;

import HarnessPackOpti.topoOptimize.OptimizeStopInput;

import java.io.File;
import java.nio.file.Files;

public class Test {
    public static void main(String[] args) throws Exception {
        File file = new File("data/DataCoopWithEB/elec/1206.txt");
        String jsonContent = new String(Files.readAllBytes(file.toPath()));//将文件中内容转为字符串
        ElecPositionVariantCalculation elecPositionVariantCalculation = new ElecPositionVariantCalculation();
        OptimizeStopInput optimizeStopInput = new OptimizeStopInput();
        elecPositionVariantCalculation.elecPositionVariantCalculation(jsonContent);
//        Thread logicThread2 = new Thread(() -> {
//            try {
//                elecPositionVariantCalculation.elecPositionVariantCalculation(jsonContent);
//            } catch (Exception e) {
//                throw new RuntimeException(e);
//            }
//        });
//        logicThread2.start();
//
//        try {
//            Thread.sleep(3000); // 等待5秒
//            optimizeStopInput.stopTopoOptimize("bafcebab-7f8b-4c71-8976-92d0f7e85e86");
//        } catch (InterruptedException e) {
//            Thread.currentThread().interrupt();
//        }
    }
}
