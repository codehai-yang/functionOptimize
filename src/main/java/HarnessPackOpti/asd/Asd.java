//package HarnessPackOpti.asd;
//
//import HarnessPackOpti.Algorithm.GenerateTopoMatrix;
//import HarnessPackOpti.InfoRead.ReadProjectInfo;
//import HarnessPackOpti.InfoRead.ReadWireInfoLibrary;
//import HarnessPackOpti.JsonToMap;
//
//import java.io.File;
//import java.nio.file.Files;
//import java.util.*;
//
//public class Asd {
//    public static void main(String[] args) throws Exception {
//
//        File file = new File("data/DataCoopWithEB/1022.txt");
//        String jsonContent = new String(Files.readAllBytes(file.toPath()));//将文件中内容转为字符串
//        JsonToMap jsonToMap = new JsonToMap();
//        Map<String, Object> mapFromProject = jsonToMap.TransJsonToMap(jsonContent);
//        ReadProjectInfo readProjectInfo = new ReadProjectInfo();
//        Map<String, Object> projectInfo = readProjectInfo.getProjectInfo(mapFromProject);
//
//        List<Map<String, String>> loopInfos = (List<Map<String, String>>) projectInfo.get("回路用电器信息");
//        List<Map<String, String>> edges = (List<Map<String, String>>) projectInfo.get("所有分支信息");
//        List<Map<String, String>> appPositions = (List<Map<String, String>>) projectInfo.get("用电器信息");
////      读取导线选型的excel文件
//        ReadWireInfoLibrary readWireInfoLibrary = new ReadWireInfoLibrary();
//        Map<String, Map<String, String>> elecFixedLocationLibrary = readWireInfoLibrary.getElecFixedLocationLibrary();
//        //        首先走一遍整车计算  获取当中的焊点等一系列信息
//        CircuitinfoOutPut circuitinfoOutPut = new CircuitinfoOutPut();
//        Map<String, Object> objectMap = circuitinfoOutPut.circuitinfoOutPut(projectInfo, elecFixedLocationLibrary);
//        //        创建拓扑图
//        List<String> strPointName = new ArrayList<>();
//        List<String> endPointName = new ArrayList<>();
//        for (Map<String, String> k : edges) {
//            strPointName.add(k.get("分支起点名称"));
//            endPointName.add(k.get("分支终点名称"));
//        }
//        List<List<String>> branchBreakList = new ArrayList<>();
//        for (Map<String, String> edge : edges) {
//            if (edge.get("分支打断").equals("B")) {
//                List<String> interruptedEdgelist = new ArrayList<>();
//                interruptedEdgelist.add(edge.get("分支起点名称").toString());
//                interruptedEdgelist.add(edge.get("分支终点名称").toString());
//                branchBreakList.add(interruptedEdgelist);
//            }
//        }
//        GenerateTopoMatrix adjacencyMatrixGraph = new GenerateTopoMatrix(strPointName, endPointName, branchBreakList);//获取邻接矩阵基本信息
//        adjacencyMatrixGraph.adjacencyMatrix();//构建邻接矩阵列表及数组
//        adjacencyMatrixGraph.addEdge();//为邻接矩阵添加”边“元素
//        adjacencyMatrixGraph.getAdj();
//
//
//        Map<String, String> multiLoopAddress = new HashMap<>();
//        Map<String, Object> multiLoopInfos = (Map<String, Object>) objectMap.get("multiLoopInfos");
//        Set<String> stringSet = multiLoopInfos.keySet();
//        for (String s : stringSet) {
////            当前焊点的详细信息
//            Map<String, Object> solderJoint = (Map<String, Object>) multiLoopInfos.get(s);
//            Map<String, Object> objectMap1 = (Map<String, Object>) solderJoint.get("第1中心点信息");
//            String centerPointName = objectMap1.get("中心点名称").toString();
//            multiLoopAddress.put(s, centerPointName);
//        }
//        for (Map<String, String> appPosition : appPositions) {
//          if (!appPosition.get("用电器名称").toString().startsWith("[")){
//             multiLoopAddress.put(appPosition.get("用电器名称").toString(), findNode(appPosition.get("用电器名称").toString(),appPositions).get("电器位置名称"));
//          }
//        }
//
//        for (Map<String, String> loopInfo : loopInfos) {
//            if (loopInfo.get("回路id").toString().equals("35a44b95-c884-4801-9c82-7996979db4af")) {
//                int asd = 1;
//            }
//            String startPoint = loopInfo.get("回路起点用电器");
//            String endPoint = loopInfo.get("回路终点用电器");
//            String materials = loopInfo.get("回路导线选型").toString();
//            String id = loopInfo.get("回路id").toString();
//
//            Boolean flag = startPoint.startsWith("[") || endPoint.startsWith("[");
//
//            CalculateCircuitCostWeightasd calculateCircuitCostWeightasd=new CalculateCircuitCostWeightasd();
//            calculateCircuitCostWeightasd.findTwoPointInfo(projectInfo, multiLoopAddress.get(endPoint), multiLoopAddress.get(startPoint), adjacencyMatrixGraph, flag, elecFixedLocationLibrary, materials,id);
//        }
//
//
//
//
//    }
//
//
//    /**
//     * @Description 根据app名称找到对应的节点
//     * @input 用电器名称
//     * @inputExample BMS
//     * @input appPositions 用电器位置信息
//     * @Return 电器id->用电器id   用电器位置名称->用电器位置名称   {电器位置名称=前围板外中点, 用电器id=ee8600dc-1ab6-4fa2-a043-1e0a0cb1c6d7}
//     */
//    public static   Map<String, String> findNode(String appName, List<Map<String, String>> appPositions) {
//        Map<String, String> map = new HashMap<>();
//        for (Map<String, String> appPosition : appPositions) {
//            if (appPosition.get("用电器名称").equals(appName)) {
//                map.put("用电器id", appPosition.get("用电器id"));
//                if (appPosition.get("用户更改后用电器位置名称") != null) {
//                    map.put("电器位置名称", appPosition.get("用户更改后用电器位置名称"));
//                    continue;
//                } else if (appPosition.get("用户更改后用电器位置名称") == null && appPosition.get("用电器固化位置点名称") != null) {
//                    map.put("电器位置名称", appPosition.get("用电器固化位置点名称"));
//                    continue;
//                } else if (appPosition.get("用户更改后用电器位置名称") == null && appPosition.get("用电器固化位置点名称") == null) {
//                    map.put("电器位置名称", null);
//                    continue;
//                }
//            }
//        }
//        return map;
//    }
//
//}
