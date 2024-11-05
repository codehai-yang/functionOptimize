package HarnessPackOpti.asd;

import HarnessPackOpti.Algorithm.FindAllPath;
import HarnessPackOpti.Algorithm.FindShortestPath;
import HarnessPackOpti.Algorithm.GenerateTopoMatrix;
import HarnessPackOpti.InfoRead.ReadProjectInfo;
import HarnessPackOpti.JsonToMap;

import java.io.File;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class TestDemo {
    public static void main(String[] args) throws Exception {
        File file = new File("data/DataCoopWithEB/1022.txt");
        String jsonContent = new String(Files.readAllBytes(file.toPath()));//将文件中内容转为字符串
        JsonToMap jsonToMap = new JsonToMap();
        Map<String, Object> mapFromProject = jsonToMap.TransJsonToMap(jsonContent);
        ReadProjectInfo readProjectInfo = new ReadProjectInfo();
        Map<String, Object> projectInfo = readProjectInfo.getProjectInfo(mapFromProject);
        List<Map<String, String>> edges = (List<Map<String, String>>) projectInfo.get("所有分支信息");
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


        int start1=allPoint.indexOf("左门槛中点");
        int start2=allPoint.indexOf("车身线左前inline点");
        int start3=allPoint.indexOf("仪表线左侧inline点");
        int start4=allPoint.indexOf("前舱线左后inline点");
        String end1="车身线左前inline点";
//        String end2="仪表线左侧inline点";
//        String end3="前舱线左后inline点";
//        FindAllPath findAllPath = new FindAllPath();
//        List<List<Integer>> allPathBetweenTwoPoint = findAllPath.findAllPathBetweenTwoPoint(adjacencyMatrixGraph.getAdj(), allPoint.indexOf(start), allPoint.indexOf(end));
//
//        FindShortestPath findShortestPath = new FindShortestPath();
//        List<Integer> shortestPathBetweenTwoPoint = findShortestPath.findShortestPathBetweenTwoPoint(adjacencyMatrixGraph.getAdj(), allPoint.indexOf(start), allPoint.indexOf(end));
//        List<String> list1 = convertPathToNumbers(shortestPathBetweenTwoPoint, adjacencyMatrixGraph.getAllPoint());
//
//        for (List<Integer> list : allPathBetweenTwoPoint) {
//            List<String> listname = convertPathToNumbers(list, adjacencyMatrixGraph.getAllPoint());
//            int i=0;
//        }




    }


    /**
     * @Description 将路径数字转为点
     * @input numberPath 数字路径
     * @inputExample [23, 17, 135]
     * @input adjacencyMatrixGraph中的allPoint
     * @Return 返回数字对应的点 [仪表线左中点, 前顶横梁左中点, 前舱右纵梁中点]
     */
    public static List<String> convertPathToNumbers(List<Integer> numberPath, List<String> allPoint) {
        List<String> points = new ArrayList<>();
        for (Integer point : numberPath) {
            points.add(allPoint.get(point));
        }
        return points;
    }
}
