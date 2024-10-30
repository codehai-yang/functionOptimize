package HarnessPackOpti.topoOptimize;

import HarnessPackOpti.Algorithm.FindShortestPath;
import HarnessPackOpti.Algorithm.GenerateTopoMatrix;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class CheckElecEdge {
//

    /**
     * @Description 判断用电器对应位置点两端是否存在分支为C
     * @input 用电器名称
     * @input 用电器对应的位置点
     * @input 所有的分支信息
     */
    public static boolean checkElecEdge( String pointName, List<Map<String, String>> edges) {
        for (Map<String, String> edge : edges) {
            if (edge.get("startPointName").equals(pointName) || edge.get("endPointName").equals(pointName) || edge.get("topologyStatusCode").equalsIgnoreCase("C")){
                return true;
            }
        }
        return false;
    }



    /**
     * @Description 检测每条回路是否至少存在一条路线
     * @input 起点用电器对应的位置点
     * @input 终点用电器对应的位置点
     * @input 所有的分支信息
     */

    public static boolean whetherhHavePath ( String startPointName,String endPointName, List<Map<String, String>> edges) {
        List<String> strPointNameList = new ArrayList<>();
        List<String> endPointNameList = new ArrayList<>();
        for (Map<String, String> k : edges) {
            strPointNameList.add(k.get("分支起点名称"));
            endPointNameList.add(k.get("分支终点名称"));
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

        GenerateTopoMatrix adjacencyMatrixGraph = new GenerateTopoMatrix(strPointNameList, endPointNameList, branchBreakList);//获取邻接矩阵基本信息
        adjacencyMatrixGraph.adjacencyMatrix();//构建邻接矩阵列表及数组
        adjacencyMatrixGraph.addEdge();//为邻接矩阵添加”边“元素
        adjacencyMatrixGraph.getAdj();
        List<String> allPoint = adjacencyMatrixGraph.getAllPoint();

        FindShortestPath findShortestPath = new FindShortestPath();
        List<Integer> shortestPathBetweenTwoPoint = findShortestPath.findShortestPathBetweenTwoPoint(adjacencyMatrixGraph.getAdj(), allPoint.indexOf(startPointName), allPoint.indexOf(endPointName));

        if (shortestPathBetweenTwoPoint != null) {
           return  true;
        }

        return false;
    }


}
