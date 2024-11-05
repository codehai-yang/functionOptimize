package HarnessPackOpti.asd;

import HarnessPackOpti.Algorithm.GenerateTopoMatrix;
import HarnessPackOpti.InfoRead.ReadProjectInfo;
import HarnessPackOpti.JsonToMap;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Qwer {
    public static void main(String[] args) throws Exception {
        File file = new File("data/DataCoopWithEB/1022.txt");
        String jsonContent = new String(Files.readAllBytes(file.toPath()));//将文件中内容转为字符串
        JsonToMap jsonToMap = new JsonToMap();
        Map<String, Object> mapFromProject = jsonToMap.TransJsonToMap(jsonContent);
        ReadProjectInfo readProjectInfo = new ReadProjectInfo();
        Map<String, Object> projectInfo = readProjectInfo.getProjectInfo(mapFromProject);
        List<Map<String, String>> loopInfos = (List<Map<String, String>>) projectInfo.get("回路用电器信息");
        List<Map<String, String>> edges = (List<Map<String, String>>) projectInfo.get("所有分支信息");
        List<Map<String, String>> appPositions = (List<Map<String, String>>) projectInfo.get("用电器信息");
        List<String> strPointName = new ArrayList<>();
        List<String> endPointName = new ArrayList<>();
        for (Map<String, String> k : edges) {
            strPointName.add(k.get("分支起点名称"));
            endPointName.add(k.get("分支终点名称"));
        }
        List<List<String>> branchBreakList = new ArrayList<>();
        for (Map<String, String> edge : edges) {
            if (edge.get("分支打断").equals("B")) {
                List<String> interruptedEdgelist = new ArrayList<>();
                interruptedEdgelist.add(edge.get("分支起点名称").toString());
                interruptedEdgelist.add(edge.get("分支终点名称").toString());
                branchBreakList.add(interruptedEdgelist);
            }
        }
        GenerateTopoMatrix adjacencyMatrixGraph = new GenerateTopoMatrix(strPointName, endPointName, branchBreakList);//获取邻接矩阵基本信息
        adjacencyMatrixGraph.adjacencyMatrix();//构建邻接矩阵列表及数组
        adjacencyMatrixGraph.addEdge();//为邻接矩阵添加”边“元素
        adjacencyMatrixGraph.getAdj();
        List<String> allPoint = adjacencyMatrixGraph.getAllPoint();
        String s1 = findNode("LHZCU", appPositions).get("电器位置名称");
        String s2 = findNode("SAC", appPositions).get("电器位置名称");
        FindAll findAll=new FindAll();
        List<List<Integer>> allPaths = findAll.findAllPaths( allPoint.indexOf(s1), allPoint.indexOf(s2), adjacencyMatrixGraph.getAdj(),adjacencyMatrixGraph.getAllPoint());
        int a=1;
    }



    public static   Map<String, String> findNode(String appName, List<Map<String, String>> appPositions) {
        Map<String, String> map = new HashMap<>();
        for (Map<String, String> appPosition : appPositions) {
            if (appPosition.get("用电器名称").equals(appName)) {
                map.put("用电器id", appPosition.get("用电器id"));
                if (appPosition.get("用户更改后用电器位置名称") != null) {
                    map.put("电器位置名称", appPosition.get("用户更改后用电器位置名称"));
                    continue;
                } else if (appPosition.get("用户更改后用电器位置名称") == null && appPosition.get("用电器固化位置点名称") != null) {
                    map.put("电器位置名称", appPosition.get("用电器固化位置点名称"));
                    continue;
                } else if (appPosition.get("用户更改后用电器位置名称") == null && appPosition.get("用电器固化位置点名称") == null) {
                    map.put("电器位置名称", null);
                    continue;
                }
            }
        }
        return map;
    }
}
