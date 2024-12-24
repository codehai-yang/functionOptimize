package HarnessPackOpti.newElecPosition;

import HarnessPackOpti.topoOptimize.OptimizeStopInput;

import java.io.File;
import java.nio.file.Files;

public class Test {
    public static void main(String[] args) throws Exception {
        File file = new File("data/DataCoopWithEB/elec/1206.txt");
        String jsonContent = new String(Files.readAllBytes(file.toPath()));//将文件中内容转为字符串
        ElecPositionVariantCalculationDemo elecPositionVariantCalculation = new ElecPositionVariantCalculationDemo();
        elecPositionVariantCalculation.ElecPositionVariantCalculation(jsonContent);




//        OptimizeStopInput optimizeStopInput = new OptimizeStopInput();
//        Thread logicThread2 = new Thread(() -> {
//            try {
//                elecPositionVariantCalculation.ElecPositionVariantCalculation(jsonContent);
//            } catch (Exception e) {
//                throw new RuntimeException(e);
//            }
//        });
//        logicThread2.start();

//        try {
//            Thread.sleep(300000); // 等待5秒
//            optimizeStopInput.stopTopoOptimize("f8867789-63e1-4342-b791-bf3fedc1cac7");
//        } catch (InterruptedException e) {
//            Thread.currentThread().interrupt();
//        }
    }
}
