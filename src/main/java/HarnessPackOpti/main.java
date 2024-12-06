package HarnessPackOpti;

import HarnessPackOpti.ErrorOutput.BunLenErrorOuput;
import HarnessPackOpti.ErrorOutput.CircuitErrorOutput;
import HarnessPackOpti.ErrorOutput.ElecLocationErrorOutput;
import HarnessPackOpti.ErrorOutput.TopoErrorOutput;
import HarnessPackOpti.ProjectInfoOutPut.ElecFixedLocationOutput;
import HarnessPackOpti.ProjectInfoOutPut.MultiProjectCircuitInfoOutput;
import HarnessPackOpti.ProjectInfoOutPut.ProjectCircuitInfoOutput;

import java.nio.file.Files;
import java.io.File;

public class main {
    public static void main(String[] args) throws Exception {

//        long l = System.currentTimeMillis();
//        File file = new File("data/DataCoopWithEB/1114.txt");
//        String jsonContent = new String(Files.readAllBytes(file.toPath()));//将文件中内容转为字符串
//        ProjectCircuitInfoOutput projectCircuitInfoOutput = new ProjectCircuitInfoOutput();
//        projectCircuitInfoOutput.projectCircuitInfoOutput(jsonContent);
//        MultiProjectCircuitInfoOutput multiProjectCircuitInfoOutput = new MultiProjectCircuitInfoOutput();
//        String s = multiProjectCircuitInfoOutput.projectCircuitInfoOutputList(jsonContent);
//        System.out.println("运行时间：" + (System.currentTimeMillis() - l) + "ms");


//
//        File file = new File("data/DataCoopWithEB/基础信息整合.txt");
//        String jsonContent = new String(Files.readAllBytes(file.toPath()));//将文件中内容转为字符串
//
//        ProjectErrorOutput projectErrorOutput = new ProjectErrorOutput();
//       projectErrorOutput.projectErrorOutput(jsonContent);


//        System.out.println("adj"+adj);
////         调用方法寻找最短路径
//        FindShortestPath pathSearch = new FindShortestPath();
//        List<Integer> shortestPath = pathSearch.findShortestPath(adj,5, 134);
//        System.out.println("最短路径: " + shortestPath);
//         调用方法寻找所有路径

//        FindAllPath allPathSearch = new FindAllPath();
//        List<List<Integer>> allPath = allPathSearch.findAllPath(adj, 12, 121);
//        System.out.println("所有路径: " + allPath);
//
//        adjacencyMatrixGraph.printMatrix();
//        FindTopoBreak breakRecognize = new FindTopoBreak();
//        breakRecognize.recognizeBreak(adjacencyMatrixGraph.getAdj() ,adjacencyMatrixGraph.getAllPoint());


//        ReadWireInfoLibrary readWireInfoLibrary = new ReadWireInfoLibrary();
//        readWireInfoLibrary.getElecFixedLocationLibrary();
//        最终检查
//        File file = new File("data/DataCoopWithEB/基础信息整合.txt");
//        String jsonContent = new String(Files.readAllBytes(file.toPath()));//将文件中内容转为字符串

        //读取整个文件内容，并转为到字符串
        File file = new File("data/DataCoopWithEB/topoOptimize.txt");
        String jsonContent = new String(Files.readAllBytes(file.toPath()));//将文件中内容转为字符串
////
        TopoErrorOutput topoError = new TopoErrorOutput();
        topoError.topoErrorOutput(jsonContent);

//        BunLenErrorOuput bunLenError = new BunLenErrorOuput();
//        bunLenError.budLenErrorOutput(jsonContent);
////
//
//
//        ConfigOutput configOutput = new ConfigOutput();
//        configOutput.getConfig();
//
//
//        File file1 = new File("data/DataCoopWithEB/929b.txt");
//        String jsonContent1 = new String(Files.readAllBytes(file1.toPath()));//将文件中内容转为字符串
//        CircuitErrorOutput circuitErrorOutput=new CircuitErrorOutput();
//        circuitErrorOutput.circuitErrorOutput(jsonContent1);




//        File file2 = new File("data/DataCoopWithEB/123.txt");
//        File file2 = new File("data/DataCoopWithEB/基础信息整合.txt");
//        String jsonContent2 = new String(Files.readAllBytes(file2.toPath()));//将文件中内容转为字符串
//
//        ElecLocationErrorOutput elecLocationErrorOutput = new ElecLocationErrorOutput();
//        elecLocationErrorOutput.electionErrorOutput(jsonContent2);
//
//
//        ElecFixedLocationOutput elecFixedLocationOutput = new ElecFixedLocationOutput();
//        elecFixedLocationOutput.elecFixedLocationOutput(jsonContent2);
//


    }
}
