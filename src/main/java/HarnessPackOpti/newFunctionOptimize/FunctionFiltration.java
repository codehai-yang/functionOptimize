package HarnessPackOpti.newFunctionOptimize;

import HarnessPackOpti.Algorithm.FindAllPath;
import HarnessPackOpti.Algorithm.FindBranchByNode;
import HarnessPackOpti.Algorithm.GenerateTopoMatrix;
import HarnessPackOpti.CircuitInfoCalculate.CalculateInlineWet;
import HarnessPackOpti.CircuitInfoCalculate.CalculatePathBreakNumber;
import HarnessPackOpti.CircuitInfoCalculate.CalculatePathLength;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


public class FunctionFiltration {



    /**
     * @Description: 编写一个字典
     * @input: adjacencyMatrixGraph 生成的拓扑图
     * @input: map 解析完成的整车信息
     * @Return: 返回两点之间所有的路径   每个路劲中又详细说明了长度、分支打断等情况
     */
    public Map<String, Object> filtration(GenerateTopoMatrix adjacencyMatrixGraph, Map<String, Object> map) {
        Map<String, Object> result = new HashMap<>();
        List<String> allPoint = adjacencyMatrixGraph.getAllPoint();
        FindAllPath findAllPath = new FindAllPath();
        List<Map<String, String>> edges = (List<Map<String, String>>) map.get("edges");
        for (int i = 0; i < allPoint.size(); i++) {
            String startName = allPoint.get(i);
            for (int j = 0; j < allPoint.size(); j++) {
                String endName = allPoint.get(j);
                List<List<Integer>> allPathBetweenTwoPoint = findAllPath.findAllPathBetweenTwoPoint(adjacencyMatrixGraph.getAdj(), adjacencyMatrixGraph.getAllPoint().indexOf(startName), adjacencyMatrixGraph.getAllPoint().indexOf(endName));
                List<Object> currentPath = new ArrayList<>();
                for (List<Integer> list : allPathBetweenTwoPoint) {
                    //           将路径中的数字转化为对应的名称
                    List<String> listname = convertPathToNumbers(list, adjacencyMatrixGraph.getAllPoint());
//                        开始及进行一个计算
                    Map<String, Object> information = new HashMap<>();
                    FindBranchByNode findBranchByNode = new FindBranchByNode();
                    Map<String, Object> MapbranchByNode = findBranchByNode.findBranchByNode(listname, edges);
                    List<String> edgeIdList = (List<String>) MapbranchByNode.get("idList");
                    CalculatePathLength calculatePathLength = new CalculatePathLength();
                    Map<String, Object> pathLength = calculatePathLength.calculatePathLength(edgeIdList, map);
                    CalculatePathBreakNumber calculatePathBreakNumber = new CalculatePathBreakNumber();
                    Map<String, Object> objectMap = calculatePathBreakNumber.calculatePathBreakNumber(edgeIdList, map);
//        分支打断名称
                    List<String> topologyStatusCodeNameList = (List<String>) objectMap.get("nameList");
                    Integer breakNumber = topologyStatusCodeNameList.size();
                    CalculateInlineWet calculateInlineWet = new CalculateInlineWet();
                    Map<String, String> inlineWet = calculateInlineWet.calculateInlineWet(topologyStatusCodeNameList, map);
                    int count = 0;
                    for (Object mapValue : inlineWet.values()) {
                        if ("w".toUpperCase().equals(mapValue.toString())) {
                            count++;
                        }
                    }
                    if ("w".toUpperCase().equals(getWaterParam(listname.get(0), (List<Map<String, String>>) map.get("points")))) {
                        count++;
                    }
                    if ("w".toUpperCase().equals(getWaterParam(listname.get(listname.size() - 1), (List<Map<String, String>>) map.get("points")))) {
                        count++;
                    }
                    information.put("回路长度", (Double) pathLength.get("长度") / 1000);
                    information.put("打断次数", breakNumber);
                    information.put("湿区个数", count);
                    information.put("路径", listname);
                    currentPath.add(information);
                }
                String name = startName + "-" + endName;
                result.put(name, currentPath);
            }
        }
        return result;
    }

    /**
     * @Description 将路径数字转为点
     * @input numberPath 数字路径
     * @inputExample [23, 17, 135]
     * @input adjacencyMatrixGraph中的allPoint
     * @Return 返回数字对应的点 [仪表线左中点, 前顶横梁左中点, 前舱右纵梁中点]
     */
    public List<String> convertPathToNumbers(List<Integer> numberPath, List<String> allPoint) {
        List<String> points = new ArrayList<>();
        for (Integer point : numberPath) {
            points.add(allPoint.get(point));
        }
        return points;
    }
    /**
     * @Description 判断所在点的干湿
     * @input name 路径点名称
     * @inputExample 前围板外中点
     * @input maps 所有端点信息
     * @Return 端点的干湿状态 W
     */
    public String getWaterParam(String name, List<Map<String, String>> maps) {
        for (Map<String, String> map : maps) {
            if (name.equals(map.get("pointName"))) {
                return map.get("waterParam");
            }
        }
        return null;
    }
}
