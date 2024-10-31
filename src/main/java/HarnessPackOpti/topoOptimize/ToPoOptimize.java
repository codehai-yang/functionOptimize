package HarnessPackOpti.topoOptimize;

import HarnessPackOpti.Algorithm.FindShortestPath;
import HarnessPackOpti.Algorithm.GenerateTopoMatrix;
import HarnessPackOpti.JsonToMap;

import java.util.*;
import java.util.stream.Collectors;

public class ToPoOptimize {

    public static Integer RandomSamleNumber = 100;

    /**
     * @input togetherConsiderList 作为一个整体进行考虑 统一进行变化
     * @input  mustBSCList 哪些不能改变必须为B/S/C
     * @input  existSCList 那些分支若存在 必须为S/C
     * @input jsonContent 没有进行解析的txt文件
     */
    public void topoOptimize(List<List<String>> togetherConsiderList, Map<String, List<String>> mustBSCList, Map<String, List<String>> existSCList, String jsonContent) throws Exception {
        JsonToMap jsonToMap = new JsonToMap();
        Map<String, Object> mapFile = jsonToMap.TransJsonToMap(jsonContent);
//       筛选出不需要进行统一变化和不能改变的分支
        List<Map<String, Object>> edges = (List<Map<String, Object>>) mapFile.get("edges");
        List<Map<String, Object>> topoInfo = (List<Map<String, Object>>) mapFile.get("loopInfos");
        List<Map<String, String>> appPositions = (List<Map<String, String>>) mapFile.get("appPositions");
        Map<String, String> eleclection = getEleclection(appPositions);

        List<String> extraEdges = new ArrayList<>();
        List<String> normList = new ArrayList<>();
        for (Map<String, Object> map : edges) {
            String id = (String) map.get("id").toString();
            normList.add(id);
            boolean flag = false;
            for (List<String> strings : togetherConsiderList) {
                if (strings.contains(id)) {
                    flag = true;
                    break;
                }
            }
            if (!flag){
                Set<String> set = mustBSCList.keySet();
                for (String s : set) {
                    List<String> list = mustBSCList.get(s);
                    if (list.contains(id)) {
                        flag = true;
                        break;
                    }
                }
            }



            if (!flag) {
                extraEdges.add(id);
            }
        }
//        接下来对当中的信息进行一个变化
//        首先对进行整体考虑的进行一个变化
        List<Map<String, List<String>>> changeTogetherList = changeTogether(togetherConsiderList);
//        对额外的样本进行一个随机变化
        List<Map<String, List<String>>> changeExtraList = changeExtra(extraEdges);
//       接下来对这些打断情况进行重新的排列组合  按照normList排放顺序依次将对应分支的状况填写到分支当中去
        List<List<String>> statueList = new ArrayList<>();
        for (Map<String, List<String>> listMap : changeTogetherList) {
            for (Map<String, List<String>> stringListMap : changeExtraList) {
                Map<String, List<String>> map = new HashMap<>();
                map.put("B", new ArrayList<>(listMap.get("B")));
                map.put("S", new ArrayList<>(listMap.get("S")));
                map.put("C", new ArrayList<>(listMap.get("C")));
                map.get("B").addAll(stringListMap.get("B"));
                map.get("S").addAll(stringListMap.get("S"));
                map.get("C").addAll(stringListMap.get("C"));
                map.get("B").addAll(mustBSCList.get("B"));
                map.get("S").addAll(mustBSCList.get("S"));
                map.get("C").addAll(mustBSCList.get("C"));
                List<String> list = new ArrayList<>();
                for (String s : normList) {
                    if (map.get("B").contains(s)) {
                        list.add("B");
                    } else if (map.get("S").contains(s)) {
                        list.add("S");
                    } else {
                        list.add("C");
                    }
                }
                statueList.add(list);
            }
        }

        List<List<String>> resultList = new ArrayList<>();
//       对组合成的情况进行一个检查 1、有些分支存在必须为C或者S
        for (List<String> list : statueList) {
            boolean flag = true;
            Set<String> existSCSet = existSCList.keySet();
            for (String s : existSCSet) {
                List<String> existSonList = existSCList.get(s);
                for (String existSon : existSonList) {

                    if ( !"B".equalsIgnoreCase(list.get(normList.indexOf(existSon))) &&  !s.equalsIgnoreCase(list.get(normList.indexOf(existSon))) ) {
                        flag=false;
                    }
                }
            }

            if (flag){
                resultList.add(list);
            }

        }
//        将目前的txt按照目前的打断状况进行一个修改
        List<List> finalList = new ArrayList<>();

        for (List<String> list : resultList) {
            List<Map<String, Object>> coppyedges = edges;
            for (Map<String, Object> coppyedge : coppyedges) {
                String id = (String) coppyedge.get("id");
                coppyedge.put("topologyStatusCode", list.get(normList.indexOf(id)));
            }

            Boolean edgesFlag = true;
            Boolean circuitFlag = true;
//            2、 每个用电器周围至少存在一个分支  3、生成的方案必须使得每个回路导通
            for (Map<String, String> appPosition : appPositions) {
                String pointName = eleclection.get(appPosition.get("appName"));
                if (!checkElecEdge(pointName, edges)) {
                    edgesFlag = false;
                    break ;
                }
            }

            for (Map<String, Object> objectMap : topoInfo) {
                String startpoint = eleclection.get(objectMap.get("startApp").toString());
                String endpoint = eleclection.get(objectMap.get("endApp").toString());
                if (!whetherhHavePath(startpoint, endpoint, edges)) {
                    circuitFlag = false;
                    break ;
                }
            }
            if (edgesFlag && circuitFlag) {
                finalList.add(coppyedges);
            }
        }
        int asd=1;

    }

    /**
     * @Description 判断用电器对应位置点两端是否存在分支为C
     * @input 用电器对应的位置点
     * @input 所有的分支信息
     */
    public static boolean checkElecEdge(String pointName, List<Map<String, Object>> edges) {
        for (Map<String, Object> edge : edges) {
            if ((edge.get("startPointName").toString().equals(pointName) || edge.get("endPointName").toString().equals(pointName)) && edge.get("topologyStatusCode").toString().equalsIgnoreCase("C")) {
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

    public static boolean whetherhHavePath(String startPointName, String endPointName, List<Map<String, Object>> edges) {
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

        FindShortestPath findShortestPath = new FindShortestPath();
        List<Integer> shortestPathBetweenTwoPoint = findShortestPath.findShortestPathBetweenTwoPoint(adjacencyMatrixGraph.getAdj(), allPoint.indexOf(startPointName), allPoint.indexOf(endPointName));

        if (shortestPathBetweenTwoPoint != null) {
            return true;
        }

        return false;
    }


    //    根据提供的样本进行随机变化
    public static List<Map<String, List<String>>> changeTogether(List<List<String>> togetherConsiderList) {
        Random random = new Random();
        List<Map<String, List<String>>> originalList = new ArrayList<>();
        for (Integer i = 0; i < RandomSamleNumber; i++) {
            Map<String, List<String>> map = new HashMap<>();
            map.put("C", new ArrayList<>());
            map.put("B", new ArrayList<>());
            map.put("S", new ArrayList<>());
            for (List<String> list : togetherConsiderList) {
                int randomNumber = random.nextInt(3);
                switch (randomNumber) {
                    case 0:
                        map.get("C").addAll(list);
                        break;
                    case 1:
                        map.get("B").addAll(list);
                        break;
                    case 2:
                        map.get("S").addAll(list);
                        break;
                }
            }

            originalList.add(map);
        }
        return originalList.stream().distinct().collect(Collectors.toList());

    }

    //  对单独的样本进行一个随机变化
    public static List<Map<String, List<String>>> changeExtra(List<String> extraEdges) {
        Random random = new Random();
        List<Map<String, List<String>>> originalList = new ArrayList<>();
        for (Integer i = 0; i < RandomSamleNumber; i++) {
            Map<String, List<String>> map = new HashMap<>();
            map.put("C", new ArrayList<>());
            map.put("B", new ArrayList<>());
            map.put("S", new ArrayList<>());
            for (String list : extraEdges) {
                int randomNumber = random.nextInt(3);
                switch (randomNumber) {
                    case 0:
                        map.get("C").add(list);
                        break;
                    case 1:
                        map.get("B").add(list);
                        break;
                    case 2:
                        map.get("S").add(list);
                        break;
                }
            }

            originalList.add(map);
        }
        return originalList.stream().distinct().collect(Collectors.toList());
    }


    //   找到所有同电器对应的位置点
    public static Map<String, String> getEleclection(List<Map<String, String>> mapList) {
        Map<String, String> resultMap = new HashMap<>();
        for (Map<String, String> stringMap : mapList) {
            String result = "";
            if (stringMap.get("unregularPointName") != null) {
                result = stringMap.get("unregularPointName");
            } else if (stringMap.get("unregularPointName") == null && stringMap.get("regularPointName") != null) {
                result = stringMap.get("regularPointName");
            } else if (stringMap.get("unregularPointName") == null && stringMap.get("regularPointName") == null) {
                result = null;
            }

            resultMap.put(stringMap.get("appName"), result);

        }
//        System.out.println("从txt中读取到的用电器，经过位置判断后共计"+resultList.size()+"个");
        return resultMap;
    }
}
