package HarnessPackOpti.topoOptimize;

import HarnessPackOpti.Algorithm.FindShortestPath;
import HarnessPackOpti.Algorithm.FindTopoBreak;
import HarnessPackOpti.Algorithm.GenerateTopoMatrix;
import HarnessPackOpti.JsonToMap;
import com.sun.org.apache.xpath.internal.operations.Bool;

import java.util.*;
import java.util.stream.Collectors;

public class ToPoOptimize {
    //    随机变换样本数量
    public static Integer LessRandomSamleNumber = 1000;
    //    top几的数量规定
    public static final Integer TopNumber = 10;
    //    迭代次数
    public static final Integer HybridizationNumber = 10;
    //    定义一个仓库
    public static List<List<String>> WareHouse = new ArrayList<>();

    public void topoOptimize(String jsonContent) throws Exception {
        WriterToCSV writerToCSV = new WriterToCSV();
        JsonToMap jsonToMap = new JsonToMap();
        Map<String, Object> jsonMap = jsonToMap.TransJsonToMap(jsonContent);
        List<Map<String, Object>> edges = (List<Map<String, Object>>) jsonMap.get("edges");
        List<Map<String, String>> appPositions = (List<Map<String, String>>) jsonMap.get("appPositions");
        Map<String, String> eleclection = getEleclection(appPositions);
//        首先对所有的分支进行一个分类    固定的，非固定的
        Map<String, List<String>> completefixedMap = new HashMap<>();
        Map<String, List<String>> togetherBCMap = new HashMap<>();
        List<String> singleBCList = new ArrayList<>();
        List<String> singleSCList = new ArrayList<>();
        List<String> singleBSList = new ArrayList<>();
        List<String> singleBSCList = new ArrayList<>();
        List<String> normList = new ArrayList<>();
//       穿腔的id
        List<String> wearId = new ArrayList<>();
//        互斥的情况
        Map<String, Map<String, List<String>>> mutexMap = new HashMap<>();
        for (Map<String, Object> edge : edges) {
            normList.add(edge.get("id").toString());
//            勾选的情况为 sc的时候 当作c扔到 fixedList中去
            Map<String, Object> map = (Map<String, Object>) edge.get("optimize");
//            将穿腔的id添加到wearId中去
            if ((Boolean) map.get("wearName")) {
                wearId.add(edge.get("id").toString());
            }
//            存在互斥的情况 将id添加到mutexMap中去
            if (map.get("mutexName") != null) {
                String mutexName = map.get("mutexName").toString();
                String[] split = mutexName.split("-");
                if (mutexMap.containsKey(split[0])) {
                    Map<String, List<String>> map1 = mutexMap.get(split[0]);
                    if (map1.containsKey(mutexName)) {
                        map1.get(mutexName).add(edge.get("id").toString());
                    } else {
                        List<String> idList = new ArrayList<>();
                        idList.add(edge.get("id").toString());
                        map1.put(mutexName, idList);
                    }
                } else {
                    Map<String, List<String>> sonMap = new HashMap<>();
                    List<String> idList = new ArrayList<>();
                    idList.add(edge.get("id").toString());
                    sonMap.put(mutexName, idList);
                    mutexMap.put(split[0], sonMap);
                }
            }


            //            当只有一个勾选的的情况 将该分支加入对应的框里面
            int trueCount = 0;
            if ((Boolean) map.get("B")) {
                trueCount++;
            }
            if ((Boolean) map.get("S")) {
                trueCount++;
            }
            if ((Boolean) map.get("C")) {
                trueCount++;
            }
            if (trueCount == 1) {
                if ((Boolean) map.get("B")) {
                    if (completefixedMap.containsKey("B")) {
                        completefixedMap.get("B").add(edge.get("id").toString());
                    } else {
                        List<String> list = new ArrayList<>();
                        list.add(edge.get("id").toString());
                        completefixedMap.put("B", list);
                    }
                }

                if ((Boolean) map.get("C")) {
                    if (completefixedMap.containsKey("C")) {
                        completefixedMap.get("C").add(edge.get("id").toString());
                    } else {
                        List<String> list = new ArrayList<>();
                        list.add(edge.get("id").toString());
                        completefixedMap.put("C", list);
                    }
                }
                if ((Boolean) map.get("S")) {
                    if (completefixedMap.containsKey("S")) {
                        completefixedMap.get("S").add(edge.get("id").toString());
                    } else {
                        List<String> list = new ArrayList<>();
                        list.add(edge.get("id").toString());
                        completefixedMap.put("S", list);
                    }
                }
                continue;
            }

//            是否为cs这种情况   分别放入到对应的集合中去
            if ((Boolean) map.get("B") == false && (Boolean) map.get("S") == true && (Boolean) map.get("C") == true) {
                if (map.get("group") == null) {
                    singleSCList.add(edge.get("id").toString());
                }
                continue;
            }

//            当前为bs的的
            if ((Boolean) map.get("B") == false && (Boolean) map.get("S") == true && (Boolean) map.get("C") == true) {
                if (map.get("group") == null) {
                    singleBSList.add(edge.get("id").toString());
                }
                continue;
            }
//            当前为bsc的的
            if ((Boolean) map.get("B") == true && (Boolean) map.get("S") == true && (Boolean) map.get("C") == true) {
                if (map.get("group") == null) {
                    singleBSCList.add(edge.get("id").toString());
                }
                continue;
            }
//            当前为bs的的
            if ((Boolean) map.get("B") == true && (Boolean) map.get("S") == true && (Boolean) map.get("C") == false) {
                if (map.get("group") == null) {
                    singleSCList.add(edge.get("id").toString());
                }
                continue;
            }
//            剩下的都是都是在BC中进行一个挑选
            if (map.get("group") == null) {
                singleBCList.add(edge.get("id").toString());
            } else {
                if (togetherBCMap.containsKey(map.get("group").toString())) {
                    togetherBCMap.get(map.get("group").toString()).add(edge.get("id").toString());
                } else {
                    List<String> list = new ArrayList<>();
                    list.add(edge.get("id").toString());
                    togetherBCMap.put(map.get("group").toString(), list);
                }
            }

        }

        //        将统一的map格式改为list
        List<List<String>> togetherBCList = new ArrayList<>();
        for (
                String key : togetherBCMap.keySet()) {
            togetherBCList.add(togetherBCMap.get(key));
        }

        //       找出那些符合变B的情况
        List<String> conformList = new ArrayList<>();
        conformList.addAll(singleBCList);
        conformList.addAll(singleBSList);
        conformList.addAll(singleBSCList);
        for (List<String> list : togetherBCList) {
            conformList.add(list.get(0));
        }


        //        只要不是指定为B的   全部设置为C   检查是否符合条件
        List<String> onlyNameB = new ArrayList<>();
        if (completefixedMap.containsKey("B")) {
            onlyNameB.addAll(completefixedMap.get("B"));
        }

        List<String> onlyNameS = new ArrayList<>();
        if (completefixedMap.containsKey("S")) {
            List<String> list = completefixedMap.get("S");
            onlyNameS.addAll(list);
        }

        List<String> initialScheme = new ArrayList<>();
        List<Map<String, Object>> coppyedges = new ArrayList<>();
        for (Map<String, Object> edge : edges) {
            coppyedges.add(edge);
        }
        for (Map<String, Object> coppyedge : coppyedges) {
            String id = (String) coppyedge.get("id");
            if (!onlyNameB.contains(id)) {
                coppyedge.put("topologyStatusCode", "C");
                initialScheme.add("C");
            } else {
                initialScheme.add("B");
            }
        }

        Boolean firstState = checkFirstOption(coppyedges, appPositions, eleclection, mutexMap);
        if (!firstState) {
            return;
        }

//        从第一个B开始循环    selectNumberB 选取的B的数量
        int selectNumberB = 1;
//        每个B对应的的平均闭环数量
        Map<Integer, Double> averageNumberB = new HashMap<>();
        while (true) {
//            是否结束当前循环
            Boolean breakLoop = false;
//            闭环总数
            Double loopTotal = 0.0;
//            累计样本成功数量
            Double simpleSuccess = 0.0;
//            累计样本失败数量
            int simpleFail = 0;
            while (true) {
//                 在符合要求的范围内选定量的数量
                List<String> list = selectId(conformList, selectNumberB);
//                needCahngeId  选取的点当中可能存在组团的情况，
                List<String> needCahngeId = new ArrayList<>();
                for (String s : list) {
                    List<String> changeId = new ArrayList<>();
                    changeId.add(s);
                    for (List<String> strings : togetherBCList) {
                        if (strings.contains(s)) {
                            changeId = strings;
                        }
                    }
                    needCahngeId.addAll(changeId);
                }
//                检查是否符合用电器周围是否存在分支  以及所有回路是否导通的要求
                List<String> changeList = initialScheme.stream().collect(Collectors.toList());
                List<Map<String, Object>> coppysonedges = edges.stream().collect(Collectors.toList());
                for (String s : needCahngeId) {
                    int i = normList.indexOf(s);
                    changeList.set(i, "B");
                }
                for (String s : onlyNameS) {
                    int i = normList.indexOf(s);
                    changeList.set(i, "S");
                }
                for (Map<String, Object> coppyedge : coppysonedges) {
                    String id = (String) coppyedge.get("id");
                    int number = normList.indexOf(id);
                    String s = changeList.get(number);
                    coppyedge.put("topologyStatusCode", s);
                }
                Boolean sonSate = checkFirstOption(coppysonedges, appPositions, eleclection，mutexMap);
//                计算当前方案的分支闭合数量  对应的数量进行一个添加
                if (sonSate) {
                    List<List<String>> lists = recognizeLoopNew(coppysonedges);
                    simpleSuccess++;
                    loopTotal += lists.size();
                } else {
                    simpleFail++;
                }
                if (simpleSuccess > 50 || simpleFail > 10000) {
                    if (simpleSuccess != 0) {
                        double v = loopTotal / simpleSuccess;
                        if (v < 1) {
                            breakLoop = true;
                            break;
                        } else {
                            averageNumberB.put(selectNumberB, v);
                        }
                    }
                }
            }
            if (breakLoop) {
                break;
            }
            selectNumberB++;
        }

        //        对当前的平均数做一个排序找到第一个闭合平均值小于6的B的数量
        List<Map.Entry<Integer, Double>> list = new ArrayList<>(averageNumberB.entrySet());
        Collections.sort(list, new Comparator<Map.Entry<Integer, Double>>() {
            @Override
            public int compare(Map.Entry<Integer, Double> o1, Map.Entry<Integer, Double> o2) {
                return o2.getValue().compareTo(o1.getValue());
            }
        });
        Integer firstKeyLessThanSix = null;
        Integer lastKey = null;
        for (Map.Entry<Integer, Double> entry : list) {
            if (entry.getValue() < 6 && firstKeyLessThanSix == null) {
                firstKeyLessThanSix = entry.getKey();
            }
        }
        if (list.size() > 0) {
            lastKey = list.get(list.size() - 1).getKey();
        }
//        接下来就是根据上面找到的key进行一个样本的创建


//        根据当前排序找到第一个平均值小于6的key  以及最后一名的key

    }

    /**
     * @Description: 生成随机方案
     * @input: minLoopNumber B的最小个数
     * @input: maxLoopNumber B的最大个数
     * @input: initialScheme 初始方案
     * @input: togetherBCList 组合的B集合
     * @input: conformList  可变的B集合
     * @input: normList  可变的B集合
     * @input: onlyNameS  可变的B集合
     * @input: edges txt中egges部分
     * @input: appPositions  txt中appPositions部分
     * @input: eleclection  用电器对应的位置
     * @inputExample:
     * @Return:
     */
    public static List<List<String>> initialOptimize(int minLoopNumber, int maxLoopNumber, List<String> initialScheme,
                                                     List<List<String>> togetherBCList,
                                                     List<String> conformList,
                                                     List<String> normList,
                                                     List<String> onlyNameS,
                                                     List<Map<String, Object>> edges,
                                                     List<Map<String, String>> appPositions,
                                                     Map<String, String> eleclection,
                                                     Map<String, Map<String, List<String>>> mutexMap) {
        Set<List<String>> resultList = new HashSet<>();
        while (resultList.size() < LessRandomSamleNumber) {
            for (int i = minLoopNumber; i <= maxLoopNumber; i++) {
//                 在符合要求的范围内选定量的数量
                List<String> list = selectId(conformList, i);
//                needCahngeId  选取的点当中可能存在组团的情况，
                List<String> needCahngeId = new ArrayList<>();
                for (String s : list) {
                    List<String> changeId = new ArrayList<>();
                    changeId.add(s);
                    for (List<String> strings : togetherBCList) {
                        if (strings.contains(s)) {
                            changeId = strings;
                        }
                    }
                    needCahngeId.addAll(changeId);
                }

//                检查当前生成的方案是否符合要求
                List<String> changeList = initialScheme.stream().collect(Collectors.toList());
                List<Map<String, Object>> coppysonedges = edges.stream().collect(Collectors.toList());
                for (String s : needCahngeId) {
                    int number = normList.indexOf(s);
                    changeList.set(number, "B");
                }
                for (String s : onlyNameS) {
                    int number = normList.indexOf(s);
                    changeList.set(number, "S");
                }
                for (Map<String, Object> coppyedge : coppysonedges) {
                    String id = (String) coppyedge.get("id");
                    int number = normList.indexOf(id);
                    String s = changeList.get(number);
                    coppyedge.put("topologyStatusCode", s);
                }
                Boolean sonSate = checkFirstOption(coppysonedges, appPositions, eleclection, mutexMap);
//               判断生成的list  是否在仓库里界面    再判断是否在resultList集合里面

            }
        }


        return null;
    }


    /**
     * @Description: 分支闭环数量检查
     * @input:
     * @inputExample:
     * @Return:
     */
    public static List<List<String>> recognizeLoopNew(List<Map<String, Object>> edges) {


        List<String> strPointNameList = new ArrayList<>();
        List<String> endPointNameList = new ArrayList<>();
        List<List<String>> branchBreakList = new ArrayList<>();
        for (Map<String, Object> k : edges) {
            strPointNameList.add((String) k.get("startPointName"));
            endPointNameList.add((String) k.get("endPointName"));
        }
        for (Map<String, Object> edge : edges) {
            if (edge.get("topologyStatusCode").equals("B") || edge.get("topologyStatusCode").equals("S")) {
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
        List<List<Integer>> adj = adjacencyMatrixGraph.getAdj();


        List<List<String>> recognizeLoop = new ArrayList<>();
//        对分支进行循环
        for (Map<String, Object> objectMap : edges) {
            if (objectMap.get("topologyStatusCode").toString().equalsIgnoreCase("B")) {
                continue;
            }
//            获取到分支起点和分支终点
            String startPointName = (String) objectMap.get("startPointName");
            String endPointName = (String) objectMap.get("endPointName");
//            判断分支起点或者分支终点是否存在在allpoint里面  不存在直接跳出当前循环
            if (!allPoint.contains(startPointName) || !allPoint.contains(endPointName)) {
                continue;
            }
            Integer startPointNumber = allPoint.indexOf(startPointName);
            Integer endPointNumber = allPoint.indexOf(endPointName);
//            拷贝一份adj
            List<List<Integer>> copyAdj = new ArrayList<>(adj);
//            删除当前与他有关的分支有关的路劲关系
            copyAdj.get(startPointNumber).remove(endPointNumber);
            copyAdj.get(endPointNumber).remove(startPointNumber);
//            查看删除后的adj的是否存在最短路劲的状况
            FindShortestPath findShortestPath = new FindShortestPath();
            List<Integer> shortestPathBetweenTwoPoint = findShortestPath.findShortestPathBetweenTwoPoint(copyAdj, startPointNumber, endPointNumber);
            if (shortestPathBetweenTwoPoint != null) {
                recognizeLoop.add(findPathLoop(allPoint, shortestPathBetweenTwoPoint, edges));
            }
        }

        return recognizeLoop;

    }

    //    将对应的点数字编号转为名称
    public static List<String> findPathLoop(List<String> allPoints, List<Integer> path, List<Map<String, Object>> edges) {
        List<String> list = new ArrayList<>();
        for (Integer integer : path) {
            list.add(allPoints.get(integer));
        }
        List<String> edgeNameList = new ArrayList<>();
        for (Map<String, Object> edge : edges) {
            String startPointName = (String) edge.get("startPointName");
            String endPointName = (String) edge.get("endPointName");
            if (list.contains(startPointName) && list.contains(endPointName)) {
                String edgeName = edge.get("edgeName").toString();
                edgeNameList.add(edgeName);
            }
        }
        return edgeNameList;
    }


    //    根据提供的list从中随机选取是个id进行返回
    public static List<String> selectId(List<String> edgeId, int selectnumber) {
        Set<String> returnSet = new HashSet<>();
        Random random = new Random();
        while (returnSet.size() < selectnumber) {
            int number = random.nextInt(edgeId.size());
            returnSet.add(edgeId.get(number));
        }

        return returnSet.stream().collect(Collectors.toList());
    }

    //    对初始方案进行一个检查

    /**
     * @Description: 对生成的方案进行一个检查： 1、是否存在互斥的情况 2、回路是否导通 3、用电器周围是否至少存在一个分支
     * @input: edges  生成需要检查的分支
     * @input: appPositions 没有解析txt中的用电器像信息
     * @input: eleclection  用电器对应的位置
     * @input: mutexMap   互斥的情况集合
     * @Return:
     */
    public static Boolean checkFirstOption(List<Map<String, Object>> edges, List<Map<String, String>> appPositions, Map<String, String> eleclection,
                                           Map<String, Map<String, List<String>>> mutexMap) {

        List<String> normList = new ArrayList<>();
        List<String> stateList = new ArrayList<>();
        for (Map<String, Object> edge : edges) {
            normList.add(edge.get("id").toString());
            stateList.add(edge.get("topologyStatusCode").toString());
        }
        //       对互斥的情况进行一个检查
        Set<String> mutexName = mutexMap.keySet();
        for (String s : mutexName) {
            Map<String, List<String>> listMap = mutexMap.get(s);
            Set<String> sonset = listMap.keySet();
            for (String edgeId : sonset) {
                List<String> list = listMap.get(edgeId);
                if (stateList.get(normList.indexOf(list.get(0))).equals("B")){
                    for (String topologyStatusCode : list) {
                        if (!topologyStatusCode.equals("B")){
                            return false;
                        }
                    }
                }else {
                    for (String topologyStatusCode : list) {
                        if (!(topologyStatusCode.equals("C") || topologyStatusCode.equals("S"))){
                            return false;
                        }
                    }
                }
            }
        }


        List<String> strPointNameList = new ArrayList<>();
        List<String> endPointNameList = new ArrayList<>();
        Integer number = 0;
        for (Map<String, Object> k : edges) {
            if (k.get("topologyStatusCode").toString().equals("B")) {
                number++;
            }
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

        FindTopoBreak breakRecognize = new FindTopoBreak();
        List<List<String>> breakRec = breakRecognize.recognizeBreak(adjacencyMatrixGraph.getAdj(),
                adjacencyMatrixGraph.getAllPoint());
//            2、 每个用电器周围至少存在一个分支  3、生成的方案必须使得每个回路导通
        if (breakRec.size()>1){
            return false;
        }

        Boolean edgesFlag = true;

        for (Map<String, String> appPosition : appPositions) {
            String pointName = eleclection.get(appPosition.get("appName"));
            if (!checkElecEdge(pointName, edges)) {
               return false;
            }
        }

        if (breakRec.size() == 1 && edgesFlag) {
            return true;
        }
        return false;
    }


    /**
     * @Description 递归进行杂交
     * @input findBest   随机样本的top5数据
     * @input referMap
     * @input dictionary  生成的字典
     * @Return
     */
    public static List<Map<String, Object>> hybridization(List<Map<String, Object>> findBest, Map<String, Object> referMap) {
//        首先将top5的方案存放到一个集合中去
        List<List<String>> sampleList = new ArrayList<>();
        findBest.forEach(map -> {
            sampleList.add((List<String>) map.get("方案"));
        });
//        对每一个方案进行一个不断的变异
        for (List<String> list : sampleList) {
//            对当前的方案进行变异

        }

        return null;
    }


    /**
     * @Description 变异
     * @input normList    原方案中分支的排放顺序
     * @input sample      初始样本   对这个样本进行一个变异
     * @input singleBCList
     * @input singleBSCList
     * @input togetherBCList
     * @Return
     */
    public static List<List<String>> variation(List<String> normList, List<String> sample, List<String> singleBCList, List<List<String>> togetherBCList) {
        Random random = new Random();
        List<List<String>> result = new ArrayList<>();
        List<String> container = new ArrayList<>(singleBCList);
        for (List<String> list : togetherBCList) {
            container.add(list.get(0));
        }
        for (int i = 0; i < LessRandomSamleNumber; i++) {
//            最多可以随机去点的个数

            for (int j = 0; j < container.size(); j++) {
                List<String> stringsCopy = new ArrayList<>(sample);
                for (int k = 0; k <= j; k++) {
//                    首先在容器随机取出一个   判断这个分支是单个的还是组里面的    对他进行一个改变   并且添加到result中去
                    String id = container.get(random.nextInt(container.size()));
                    if (singleBCList.contains(id)) {
//                        对单个的进行改变
                        stringsCopy.set(normList.indexOf(id), random.nextInt(1) == 1 ? "S" : "C");
                    } else {
//                        对组里面的进行改变
                        for (List<String> list1 : togetherBCList) {
                            if (list1.get(0).equals(id)) {
                                stringsCopy.set(normList.indexOf(id), list1.get(random.nextInt(list1.size())));
                            }
                        }
                    }
                }
            }
        }
        return result;
    }

    // 递归生成所有可能的组合
    public static List<List<String>> generateCombinations(List<List<String>> lists) {
        List<List<String>> result = new ArrayList<>();
        // 如果传入的列表为空，则返回一个空的组合列表
        if (lists.isEmpty()) {
            result.add(new ArrayList<>());
            return result;
        }

        // 获取第一个子列表
        List<String> firstList = lists.get(0);
        // 获取剩余子列表的组合
        List<List<String>> restCombinations = generateCombinations(lists.subList(1, lists.size()));

        // 遍历第一个子列表的每个元素
        for (String element : firstList) {
            // 遍历剩余子列表的每个组合
            for (List<String> restCombination : restCombinations) {
                // 创建新的组合列表
                List<String> newCombination = new ArrayList<>();
                // 将当前第一个子列表的元素加入新组合列表
                newCombination.add(element);
                // 将剩余子列表的组合加入新组合列表
                newCombination.addAll(restCombination);
                // 将新组合加入结果列表
                result.add(newCombination);
            }
        }

        return result;
    }


    //    根据提供的样本进行随机变化
    public static List<Map<String, List<String>>> changeTogether(List<List<String>> togetherConsiderList) {
        Random random = new Random();
        List<Map<String, List<String>>> originalList = new ArrayList<>();
        for (Integer i = 0; i < LessRandomSamleNumber; i++) {
            Map<String, List<String>> map = new HashMap<>();
            map.put("C", new ArrayList<>());
            map.put("B", new ArrayList<>());
            for (List<String> list : togetherConsiderList) {
                int randomNumber = random.nextInt(2);
                switch (randomNumber) {
                    case 0:
                        map.get("C").addAll(list);
                        break;
                    case 1:
                        map.get("B").addAll(list);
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
        for (Integer i = 0; i < LessRandomSamleNumber; i++) {
            Map<String, List<String>> map = new HashMap<>();
            map.put("C", new ArrayList<>());
            map.put("B", new ArrayList<>());
            for (String list : extraEdges) {
                int randomNumber = random.nextInt(2);
                switch (randomNumber) {
                    case 0:
                        map.get("C").add(list);
                        break;
                    case 1:
                        map.get("B").add(list);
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

    /**
     * @Description 判断用电器对应位置点两端是否存在分支为C
     * @input 用电器对应的位置点
     * @input 所有的分支信息
     */
    public static boolean checkElecEdge(String pointName, List<Map<String, Object>> edges) {
        for (Map<String, Object> edge : edges) {
            if ((edge.get("startPointName").toString().equals(pointName) || edge.get("endPointName").toString().equals(pointName)) && !edge.get("topologyStatusCode").toString().equalsIgnoreCase("B")) {
                return true;
            }
        }
        return false;
    }


    //    对交叉变化后每个样本进行计算找出当中最优的是个值
    public List<Map<String, Object>> findBest(List<Map<String, Object>> radomList, String name) {
//       找出当中的最大值最小值
        double minCost = Double.parseDouble(((Map<String, Object>) radomList.get(0).get(name)).get("总成本").toString());
        double maxCost = Double.parseDouble(((Map<String, Object>) radomList.get(0).get(name)).get("总成本").toString());
        double minWeight = Double.parseDouble(((Map<String, Object>) radomList.get(0).get(name)).get("总重量").toString());
        double maxWeight = Double.parseDouble(((Map<String, Object>) radomList.get(0).get(name)).get("总重量").toString());
        double minLength = Double.parseDouble(((Map<String, Object>) radomList.get(0).get(name)).get("总长度").toString());
        double maxLength = Double.parseDouble(((Map<String, Object>) radomList.get(0).get(name)).get("总长度").toString());
//        首先最大最小值
        for (Map<String, Object> map : radomList) {
            if (minCost > Double.parseDouble(((Map<String, Object>) map.get(name)).get("总成本").toString())) {
                minCost = Double.parseDouble(((Map<String, Object>) map.get(name)).get("总成本").toString());
            }
            if (maxCost < Double.parseDouble(((Map<String, Object>) map.get(name)).get("总成本").toString())) {
                maxCost = Double.parseDouble(((Map<String, Object>) map.get(name)).get("总成本").toString());
            }
            if (minWeight > Double.parseDouble(((Map<String, Object>) map.get(name)).get("总重量").toString())) {
                minWeight = Double.parseDouble(((Map<String, Object>) map.get(name)).get("总重量").toString());
            }
            if (maxWeight < Double.parseDouble(((Map<String, Object>) map.get(name)).get("总重量").toString())) {
                maxWeight = Double.parseDouble(((Map<String, Object>) map.get(name)).get("总重量").toString());
            }

            if (minLength > Double.parseDouble(((Map<String, Object>) map.get(name)).get("总长度").toString())) {
                minLength = Double.parseDouble(((Map<String, Object>) map.get(name)).get("总长度").toString());
            }
            if (maxLength < Double.parseDouble(((Map<String, Object>) map.get(name)).get("总长度").toString())) {
                maxLength = Double.parseDouble(((Map<String, Object>) map.get(name)).get("总长度").toString());
            }
        }
//        对每一个list 添加一个评分
        for (Map<String, Object> map : radomList) {
            double allCost = Double.parseDouble(((Map<String, Object>) map.get(name)).get("总成本").toString());
            double weight = Double.parseDouble(((Map<String, Object>) map.get(name)).get("总重量").toString());
            double length = Double.parseDouble(((Map<String, Object>) map.get(name)).get("总长度").toString());
            double score = (allCost - minCost) / ((maxCost - minCost) + 0.0001) * 0.8 + (weight - minWeight) / ((maxWeight - minWeight) + 0.0001) * 0.5 + (length - minLength) / ((maxLength - minLength) + 0.0001) * 0.15;
            map.put("score", score);
        }
        List<Map<String, Object>> score = findTopTenMinDoubleMaps(radomList, "score");
        for (Map<String, Object> objectMap : score) {
            objectMap.remove("score");
        }
        return score;
    }


    public List<Map<String, Object>> findTopTenMinDoubleMaps(List<Map<String, Object>> maps, String key) {
        return maps.stream()
                .sorted((m1, m2) -> {
                    Double value1 = getDoubleValue(m1, key);
                    Double value2 = getDoubleValue(m2, key);
                    return value1.compareTo(value2);
                })
                .limit(TopNumber)
                .collect(Collectors.toList());
    }

    private Double getDoubleValue(Map<String, Object> map, String key) {
        Object value = map.get(key);
        if (value instanceof Double) {
            return (Double) value;
        } else {
            return Double.MAX_VALUE;
        }
    }


}

