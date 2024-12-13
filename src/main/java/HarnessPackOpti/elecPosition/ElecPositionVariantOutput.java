package HarnessPackOpti.elecPosition;

import HarnessPackOpti.Algorithm.GenerateTopoMatrix;
import HarnessPackOpti.InfoRead.ReadProjectInfo;
import HarnessPackOpti.InfoRead.ReadWireInfoLibrary;
import HarnessPackOpti.JsonToMap;

import java.io.File;
import java.nio.file.Files;
import java.util.*;
import java.util.stream.Collectors;

public class ElecPositionVariantOutput {
    public static void main(String[] args) throws Exception {
        File file = new File("data/DataCoopWithEB/elec/1206.txt");
        String jsonContent = new String(Files.readAllBytes(file.toPath()));//将文件中内容转为字符串
        ElecPositionVariantOutput elecPositionVariantOutput = new ElecPositionVariantOutput();
        elecPositionVariantOutput.ElecPositionVariantOutput(jsonContent);
    }

    public void ElecPositionVariantOutput(String jsonContent) throws Exception {
        JsonToMap jsonToMap = new JsonToMap();
        Map<String, Object> mapFile = jsonToMap.TransJsonToMap(jsonContent);
        ReadProjectInfo readProjectInfo = new ReadProjectInfo();
        Map<String, Object> projectInfo = readProjectInfo.getProjectInfo(mapFile);
        List<Map<String, Object>> appPositions = (List<Map<String, Object>>) mapFile.get("appPositions");
        List<Map<String, Object>> edges = (List<Map<String, Object>>) mapFile.get("edges");
        List<Map<String, Object>> loopInfos = (List<Map<String, Object>>) projectInfo.get("loopInfos");

        ReadWireInfoLibrary readWireInfoLibrary = new ReadWireInfoLibrary();
        Map<String, Map<String, String>> elecFixedLocationLibrary = readWireInfoLibrary.getElecFixedLocationLibrary();
        List<String> strPointNameList = new ArrayList<>();
        List<String> endPointNameList = new ArrayList<>();
        for (Map<String, Object> k : edges) {
            strPointNameList.add(k.get("startPointName").toString());
            endPointNameList.add(k.get("endPointName").toString());
        }
        List<List<String>> branchBreakList = new ArrayList<>();
        for (Map<String, Object> edge : edges) {
            if (edge.get("topologyStatusCode").equals("B")) {
                List<String> interruptedEdgelist = new ArrayList<>();
                interruptedEdgelist.add(edge.get("startPointName").toString());
                interruptedEdgelist.add(edge.get("endPointName").toString());
                branchBreakList.add(interruptedEdgelist);
            }
        }
        GenerateTopoMatrix adjacencyMatrixGraph = new GenerateTopoMatrix(strPointNameList, endPointNameList, branchBreakList);//获取邻接矩阵基本信息
        adjacencyMatrixGraph.adjacencyMatrix();//构建邻接矩阵列表及数组
        adjacencyMatrixGraph.addEdge();//为邻接矩阵添加”边“元素
        adjacencyMatrixGraph.getAdj();
        List<String> allPoint = adjacencyMatrixGraph.getAllPoint();

//        当前用电说了位置可变，没有勾选可变的位置点



//        选的点两端分支都为B
//        数量太大了 error


        //        首先找出当中位置不固定的用电器
        Map<String, List<String>> elecChangeablePosition = new HashMap<>();
        Set<String> functionPointSet = new HashSet<>();
        for (Map<String, Object> appPosition : appPositions) {
            String appName = appPosition.get("appName").toString();
            List<String> changePosition = (List<String>) appPosition.get("changeAddress");
            if (appName.startsWith("[")) {
                functionPointSet.add(appName);
            }
        }
        Set<String> elecChangeablePositionSet = new HashSet<>(elecChangeablePosition.keySet());
//        筛选出可变的回路
        List<Map<String, Object>> unfixedLoopInfoList = new ArrayList<>();
        for (Map<String, Object> loopInfo : loopInfos) {
            String startApp = loopInfo.get("startApp").toString();
            String endApp = loopInfo.get("endApp").toString();
            if (elecChangeablePositionSet.contains(startApp) || elecChangeablePositionSet.contains(endApp)) {
                unfixedLoopInfoList.add(loopInfo);
            }
        }
        List<String> elecChangeablePositionList = elecChangeablePositionSet.stream().collect(Collectors.toList());
        List<List<String>> correlationElec = new ArrayList<>();

//      可变用电器一一比对   将符合要求的放到一个组里面
        for (int i = 0; i < elecChangeablePositionList.size() - 1; i++) {
            for (int j = i + 1; j < elecChangeablePositionList.size(); j++) {
                String elec1 = elecChangeablePositionList.get(i);
                String elec2 = elecChangeablePositionList.get(j);


                List<Map<String, Object>> group = new ArrayList<>();
                for (Map<String, Object> map : unfixedLoopInfoList) {
                    if ((map.get("startApp").equals(elec1) && map.get("endApp").equals(elec2))
                            || (map.get("startApp").equals(elec2) && map.get("endApp").equals(elec1))) {
                        group.add(map);
                    }
                }
//                计算当前是否达到一个阈值
                double costNumber = 0.0;
                for (Map<String, Object> map : group) {
                    String loopWireway = map.get("loopWireway").toString();
                    Map<String, String> map1 = elecFixedLocationLibrary.get(loopWireway);
                    costNumber += Double.parseDouble(map1.get("导线单位商务价（元/米）"));
                }
                if (costNumber > 2) {
                    List<String> elec = new ArrayList<>();
                    elec.add(elecChangeablePositionList.get(i));
                    elec.add(elecChangeablePositionList.get(j));
                    correlationElec.add(elec);
                }
            }
        }
//        对当前的用电器进行一个分组
        List<List<String>> lists = elecGroup(elecChangeablePositionSet.stream().collect(Collectors.toList()), correlationElec);
//        按照当前的分组计算
        int possibilityNumber = 0;
        for (List<String> group : lists) {
            int currentPossibility = 1;
            for (String s : group) {
                currentPossibility *= elecChangeablePosition.get(s).size();
            }
            possibilityNumber += currentPossibility;
        }

    }
    public List<List<String>> elecGroup(List<String> elecName, List<List<String>> correlationElec) {
        Map<String, List<String>> graph = new HashMap<>();
        for (List<String> relation : correlationElec) {
            String node1 = relation.get(0);
            String node2 = relation.get(1);
            graph.computeIfAbsent(node1, k -> new ArrayList<>()).add(node2);
            graph.computeIfAbsent(node2, k -> new ArrayList<>()).add(node1);
        }

        // 记录节点是否已被访问过，避免重复访问
        Map<String, Boolean> visited = new HashMap<>();
        for (String elec : elecName) {
            visited.put(elec, false);
        }

        List<List<String>> groups = new ArrayList<>();
        for (String elec : elecName) {
            if (!visited.get(elec)) {
                List<String> group = new ArrayList<>();
                dfs(elec, graph, visited, group);
                groups.add(group);
            }
        }

        return groups;
    }
    private static void dfs(String node, Map<String, List<String>> graph, Map<String, Boolean> visited, List<String> group) {
        visited.put(node, true);
        group.add(node);
        if (graph.containsKey(node)) {
            List<String> neighbors = graph.get(node);
            for (String neighbor : neighbors) {
                if (!visited.get(neighbor)) {
                    dfs(neighbor, graph, visited, group);
                }
            }
        }
    }
}
