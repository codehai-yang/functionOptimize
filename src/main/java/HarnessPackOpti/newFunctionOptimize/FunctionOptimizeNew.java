package HarnessPackOpti.newFunctionOptimize;

;
import HarnessPackOpti.Algorithm.GenerateTopoMatrix;
import HarnessPackOpti.InfoRead.ReadWireInfoLibrary;
import HarnessPackOpti.JsonToMap;
import HarnessPackOpti.directlyInterfaces.ProjectCircuitInfoOutput;
import HarnessPackOpti.topoOptimize.OptimizeStopStatusStore;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.commons.collections4.map.LinkedMap;

import java.io.File;
import java.nio.file.Files;
import java.util.*;
import java.util.stream.Collectors;

public class FunctionOptimizeNew {
    //    篮子数量
    public static Integer ControllerNumber = 0;
    //    初始样本数量
    public static final Integer RandomSamleNumber = 30;
    //    苹果对应篮子变种数量
    public static final Integer AppleVariantNumber = 40;

    //    篮子对应位置变种数量
    public static final Integer BasketVariantNumber = 5;
    //    top几的数量规定
    public static final Integer TopNumber = 4;
    //    定义一个仓库
    public static List<List<String>> WareHouse = new ArrayList<>();
    //    每次迭代最优的成本
    public static Map<String, Double> BestCost = new HashMap<>();
    //    最优样本重复次数
    public static Integer BestRepetitionNumber = 0;
    //    迭代重复的次数限值
    public static Integer IterationRestrictNumber = 30;
    //    自动补全上限次数
    public static Integer AutoComplete = 50;
    //    第一次迭代存放到仓库的数量
    public static Integer FirstIterationNumber = 0;
    //     功能点的集合（今后功能点在篮子中的位置就按照这个顺序）
    public static List<String> FunctionEmissionList = null;

    //    当前方案的id
    private static String CaseId = null;
    //    当前优化txt的id
    private static String optimizeRecordId = null;
    private final OptimizeStopStatusStore optimizeStopStatusStore;

    public FunctionOptimizeNew() {
        this.optimizeStopStatusStore = OptimizeStopStatusStore.getInstance(); // 使用Store的单例实例
    }


    public static void main(String[] args) throws Exception {
        File file = new File("data/DataCoopWithEB/假test.txt");
        String jsonContent = new String(Files.readAllBytes(file.toPath()));//将文件中内容转为字符串
        FunctionOptimizeNew projectCircuitInfoOutput = new FunctionOptimizeNew();
        projectCircuitInfoOutput.functionOptimize(jsonContent);

    }

    public void functionOptimize(String fileStringFormat) throws Exception {
        //       首先对输入的txt文件进行处理
        JsonToMap jsonToMap = new JsonToMap();
        Map<String, Object> mapFile = jsonToMap.TransJsonToMap(fileStringFormat);
        List<Map<String, String>> edges = (List<Map<String, String>>) mapFile.get("edges");
        List<Map<String, String>> appPositions = (List<Map<String, String>>) mapFile.get("appPositions");
        List<Map<String, String>> points = (List<Map<String, String>>) mapFile.get("points");
        List<Map<String, String>> loopInfos = (List<Map<String, String>>) mapFile.get("loopInfos");
        Map<String, String> projectInfo = (Map<String, String>) mapFile.get("projectInfo");
        ControllerNumber = Integer.parseInt(projectInfo.get("optimizeRecord").toString());
//        整理txt文件中 ：位置点必须存在功能点、位置点不能存在功能点、回路之间的约束条件、功能点之间的互斥与合并
//        位置点必须存在功能点
        List<String> mustSelectPoint = new ArrayList<>();
        List<String> notOptional = new ArrayList<>();
//        可选的点
        List<String> pointList = new ArrayList<>();
//        功能点之间互斥的情况
        Map<String, List<String>> mutexMap = new HashMap<>();
//        功能点之间的合并
        Map<String, List<String>> together = new HashMap<>();

        List<String> functionName = new ArrayList<>();
        List<String> functionAllList = new ArrayList<>();
//        回路之间的约束条件
        for (Map<String, String> point : points) {
            if (point.get("mustSelect").equals("true")) {
                mustSelectPoint.add(point.get("pointName"));
                continue;
            }
            if (point.get("mustSelect").equals("false")) {
                notOptional.add(point.get("pointName"));
                continue;
            }
            if (point.get("mustSelect").equals("")) {
                pointList.add(point.get("pointName"));
                continue;
            }
        }
        for (Map<String, String> appPosition : appPositions) {
            if (appPosition.get("together") != null && !appPosition.get("together").toString().isEmpty()) {
                if (together.containsKey(appPosition.get("together").toString())) {
                    together.get(appPosition.get("together").toString()).add(appPosition.get("appName").toString());
                } else {
                    List<String> list = new ArrayList<>();
                    list.add(appPosition.get("appName").toString());
                    together.put(appPosition.get("together").toString(), list);
                }

            }
            if (appPosition.get("mutualExclusion") != null && !appPosition.get("mutualExclusion").toString().isEmpty()) {
                String mutexName = appPosition.get("mutualExclusion").toString();

                if (mutexMap.containsKey(mutexName)) {
                    mutexMap.get(mutexName).add(appPosition.get("appName").toString());
                } else {
                    List<String> idList = new ArrayList<>();
                    idList.add(appPosition.get("appName").toString());
                    mutexMap.put(mutexName, idList);
                }
            }
            if (appPosition.get("appName").startsWith("<") && (appPosition.get("together") == null || appPosition.get("together").toString().isEmpty())) {
                functionName.add(appPosition.get("appName"));
            }
            if (appPosition.get("appName").startsWith("<")) {
                functionAllList.add(appPosition.get("appName"));
            }
        }


        Map<String, Map<String, List<String>>> mutexLoop = new HashMap<>();
//        回路之间的互斥关系
        for (Map<String, String> loopInfo : loopInfos) {
            if (loopInfo.get("mutualExclusion") != null && !loopInfo.get("mutualExclusion").toString().isEmpty()) {
                String mutexName = loopInfo.get("mutualExclusion").toString();
                String[] split = mutexName.split("-");
                if (mutexLoop.containsKey(split[0])) {
                    Map<String, List<String>> map1 = mutexLoop.get(split[0]);
                    if (map1.containsKey(mutexName)) {
                        if (loopInfo.get("startApp").toString().startsWith("<") || loopInfo.get("endApp").toString().startsWith("<")) {
                            map1.get(mutexName).add(loopInfo.get("id").toString());
                        }
                    } else {
                        List<String> idList = new ArrayList<>();
                        if (loopInfo.get("startApp").toString().startsWith("<") || loopInfo.get("endApp").toString().startsWith("<")) {
                            idList.add(loopInfo.get("id").toString());
                            map1.put(mutexName, idList);
                        }
                    }
                } else {
                    Map<String, List<String>> sonMap = new HashMap<>();
                    List<String> idList = new ArrayList<>();
                    if (loopInfo.get("startApp").toString().startsWith("<") || loopInfo.get("endApp").toString().startsWith("<")) {
                        idList.add(loopInfo.get("id").toString());
                    }
                    sonMap.put(mutexName, idList);
                    mutexLoop.put(split[0], sonMap);
                }
            }
        }


        //      读取导线选型的excel文件
        ReadWireInfoLibrary readWireInfoLibrary = new ReadWireInfoLibrary();
        Map<String, Map<String, String>> elecFixedLocationLibrary = readWireInfoLibrary.getElecFixedLocationLibrary();
        Map<String, Double> elecBusinessPrice = readWireInfoLibrary.getElecBusinessPrice();

//        创建拓扑图
        List<String> strPointName = new ArrayList<>();
        List<String> endPointName = new ArrayList<>();
        for (Map<String, String> k : edges) {
            strPointName.add(k.get("startPointName"));
            endPointName.add(k.get("endPointName"));
        }
        List<List<String>> branchBreakList = new ArrayList<>();
        for (Map<String, String> edge : edges) {
            if (edge.get("topologyStatusCode").equals("B")) {
                List<String> interruptedEdgelist = new ArrayList<>();
                interruptedEdgelist.add(edge.get("startPointName").toString());
                interruptedEdgelist.add(edge.get("endPointName").toString());
                branchBreakList.add(interruptedEdgelist);
            }
        }
        GenerateTopoMatrix adjacencyMatrixGraph = new GenerateTopoMatrix(strPointName, endPointName, branchBreakList);//获取邻接矩阵基本信息
        adjacencyMatrixGraph.adjacencyMatrix();//构建邻接矩阵列表及数组
        adjacencyMatrixGraph.addEdge();//为邻接矩阵添加”边“元素
        adjacencyMatrixGraph.getAdj();

//        FirstIterationNumber = (int) (((functionPointNumber * TopNumber * TopNumber + 2 * TopNumber * AppleVariantNumber) * (ControllerNumber * TopNumber * TopNumber + 2 * TopNumber * BasketVariantNumber)) * 0.5);

//        创建一个字典
        FunctionFiltration functionFiltration = new FunctionFiltration();
        Map<String, Object> filtration = functionFiltration.filtration(adjacencyMatrixGraph, mapFile);
        initialOptimize(mapFile, functionName, pointList, mustSelectPoint, together, notOptional, mutexMap, functionAllList,filtration, elecFixedLocationLibrary, elecBusinessPrice, adjacencyMatrixGraph);

    }


    /**
     * @Description 初始化一定数量的的样本 取top
     * @input mapFile  解析完成的txt文件
     * @input: functionPointList   需要分配位置的功能点（不存在组团的情况）
     * @input: pointNameList    可选的位置点集合
     * @input: mustSelectPoint  必须使用的位置点集合
     * @input: together 需要一起变化的功能点集合
     * @input: notOptional  不可选的位置点
     * @input: mutexMap   功能点之间不可合并
     * @input: functionAllList   所有的功能点集合
     * @input: elecFixedLocationLibrary
     * @input: elecBusinessPrice
     * @Return adjacencyMatrixGraph
     */
    public List<Map<String, Object>> initialOptimize(Map<String, Object> mapFile,
                                                     List<String> functionPointList,
                                                     List<String> pointNameList,
                                                     List<String> mustSelectPoint,
                                                     Map<String, List<String>> together,
                                                     List<String> notOptional,
                                                     Map<String, List<String>> mutexMap,
                                                     List<String> functionAllList,
                                                     Map<String, Object> filtration,
                                                     Map<String, Map<String, String>> elecFixedLocationLibrary,
                                                     Map<String, Double> elecBusinessPrice,
                                                     GenerateTopoMatrix adjacencyMatrixGraph) throws Exception {
        ProjectFunctionOutput projectFunctionOutput = new ProjectFunctionOutput();
        Map<String, Object> projectInfo = deepCopy(mapFile);
        List<Map<String, String>> loopInfos = (List<Map<String, String>>) projectInfo.get("loopInfos");
        ObjectMapper objectMapper = new ObjectMapper();
        //      获取素有的用电器位置信息
        List<Map<String, Object>> result = new ArrayList<>();

        Map<String, List<List<Integer>>> ware = new HashMap<>();
        int total = 0;
        while (total < RandomSamleNumber) {
            Map<String, Object> basket = findBasket(functionPointList, pointNameList, mustSelectPoint, together);
//           检查生成的方案是否符合要求
            if (checkFirstOption(basket, mustSelectPoint, notOptional, mutexMap, together)) {
                List<Integer> mutableList = new ArrayList<>(Collections.nCopies(functionAllList.size(), -1));
                List<String> basketset = new ArrayList<>(basket.keySet());
                StringBuilder addressString = new StringBuilder();
                for (int i = 0; i < basketset.size(); i++) {
                    int local = i + 1;
                    Map<String, Object> map = (Map<String, Object>) basket.get("第" + local + "位置点");
                    String adress = (String) map.get("adress");
                    List<String> functionPartList = (List<String>) map.get("functionPoint");
                    addressString.append(adress); // 追加当前字符串
                    if (i < basketset.size() - 1) {
                        addressString.append(","); // 如果不是最后一个元素，追加逗号和空格
                    }
                    for (String functionPart : functionPartList) {
                        mutableList.set(functionAllList.indexOf(functionPart), local);
                    }
                }
                if (ware.containsKey(String.valueOf(addressString))) {
                    List<List<Integer>> lists = ware.get(String.valueOf(addressString));
                    if (!lists.contains(mutableList)) {
                        lists.add(mutableList);
                        total++;
                    }
                } else {
                    List<List<Integer>> lists = new ArrayList<>();
                    lists.add(mutableList);
                    ware.put(String.valueOf(addressString), lists);
                    total++;
                }
            }
        }
//        开始对每一个方案进行计算
        Set<String> set = ware.keySet();
        for (String s : set) {
            List<List<Integer>> lists = ware.get(s);
            String[] split = s.split(",");
            for (List<Integer> list : lists) {
                List<Map<String, String>> loopInfosCopy = deepCopy(loopInfos);
                for (Map<String, String> map : loopInfosCopy) {
                    String appName = map.get("appName");
                    map.put("unregularPointName", split[list.indexOf(functionAllList.indexOf(appName))]);
                }
                Map<String, Object> map = projectFunctionOutput.projectCircuitInfoOutput(mapFile, filtration, elecFixedLocationLibrary, elecBusinessPrice, adjacencyMatrixGraph);
            }
        }


////       循环一定的次数
//        List<List<String>> simple = new ArrayList<>();
//        for (int i = 0; i < RandomSamleNumber; i++) {
//            List<String> basket = findBasket(FunctionEmissionList, pointNameList);
//            if (!containsList(simple, basket) && !containsList(WareHouse, basket)) {
//                simple.add(basket);
//            }
//        }
//
//
//        for (List<String> basket : simple) {
//            List<Map<String, String>> list = deepCopy(functionAPPpositions);
//            for (Map<String, String> map : list) {
//                String appName = map.get("appName");
//                map.put("unregularPointName", basket.get(FunctionEmissionList.indexOf(appName)));
//            }
//            List<Map<String, String>> appPositions = new ArrayList<>();
//            appPositions.addAll(functionAPPpositions);
//            appPositions.addAll(fixedAPPpositions);
//            projectInfo.put("appPositions", appPositions);
//            Map<String, Object> circuitInfoOutput = projectFunctionOutput.projectCircuitInfoOutput(objectMapper.writeValueAsString(projectInfo), filtration, elecFixedLocationLibrary, elecBusinessPrice, adjacencyMatrixGraph);
//            Map<String, Object> projectCircuitInfo = (Map<String, Object>) circuitInfoOutput.get("projectCircuitInfo");
//            Map<String, Object> map = new LinkedMap<>();
//            map.put("篮子位置", basket);
//            map.put("成本", projectCircuitInfo);
//            result.add(map);
//        }
//       找出当中最优的十条样本信息
        List<Map<String, Object>> best = findBest(result, "成本");
        return best;
    }

//    对生成的方案进行检查

    /**
     * @Description: 检查生成的方案是否符合要求
     * @input: basket 生成的方案
     * @input: mustSelectPoint 必须使用的位置点集合
     * @input: notOptional 不可选的位置点
     * @input: mutexMap   功能点之间不可合并
     * @input: together 需要一起变化的功能点集合
     * @input:
     * @inputExample:
     * @Return:
     */
    public boolean checkFirstOption(Map<String, Object> basket,
                                    List<String> mustSelectPoint,
                                    List<String> notOptional,
                                    Map<String, List<String>> mutexMap,
                                    Map<String, List<String>> together) {
        Set<String> basketKeySet = basket.keySet();
        Set<String> mutexKeySet = mutexMap.keySet();
        Set<String> togetKeySet = together.keySet();
//       1、 位置点检查: 1.1 是否存在 必须存在功能点   1.2 是否存在 不能存在功能点
        for (String s : mustSelectPoint) {
//            是否存在这样一个固定点
            boolean found = false;
            for (String basketset : basketKeySet) {
                Map<String, Object> map = (Map<String, Object>) basket.get(basketset);
                String adress = (String) map.get("adress");
                if (adress.equals(s)) {
                    found = true;
                }
                if (notOptional.contains(s)) {
                    return false;
                }
            }
            if (!found) {
                return false;
            }

        }
//       2、 功能点检查   2.1 不可合并   2.2 可合并检查
        for (String s : basketKeySet) {
            Map<String, Object> map = (Map<String, Object>) (Map<String, Object>) basket.get(s);
            List<String> list = (List<String>) map.get("functionPoint");
            for (String s1 : mutexKeySet) {
                List<String> mutexList = mutexMap.get(s1);
                if (list.containsAll(mutexList)) {
                    return false;
                }
            }
        }

        for (String togetherName : togetKeySet) {
            List<String> list = together.get(togetherName);
            boolean found = false;

            for (String basketName : basketKeySet) {
                Map<String, Object> map = (Map<String, Object>) (Map<String, Object>) basket.get(basketName);
                List<String> functionPointlist = (List<String>) map.get("functionPoint");
                if (functionPointlist.containsAll(list)) {
                    found = true;
                }
            }
            if (!found) {
                return false;
            }
        }
//        回路检查


        return true;

    }


    /**
     * @Description: 寻找篮子和分配功能点所在的篮子
     * @input: functionPointList   需要分配位置的功能点（不存在组团的情况）
     * @input: pointNameList    可选的位置点集合
     * @input: mustSelectPoint  必须使用的位置点集合
     * @input: mutiPointList    不可合并的功能点集合
     * @input: together 需要一起变化的功能点集合
     * @Return:
     */
    public Map<String, Object> findBasket(List<String> functionPointList,
                                          List<String> pointNameList,
                                          List<String> mustSelectPoint,
                                          Map<String, List<String>> together) {
        Map<String, Object> map = new HashMap<>();
        Random random = new Random();
        int selectNumber = ControllerNumber - mustSelectPoint.size();
//       分配篮子的位置

        List<Integer> randomBasketList = new ArrayList<>();
        for (int i = 0; i < selectNumber; i++) {
            Map<String, Object> basketMap = new HashMap<>();
            int randomBasket = random.nextInt(pointNameList.size());
            while (randomBasketList.contains(randomBasket)) {
                randomBasket = random.nextInt(pointNameList.size());
            }
            randomBasketList.add(randomBasket);
            basketMap.put("adress", pointNameList.get(randomBasket));
            basketMap.put("functionPoint", new ArrayList<String>());
            map.put("第" + (i + 1) + "位置点", basketMap);
        }


        for (int i = 0; i < mustSelectPoint.size(); i++) {
            Map<String, Object> basketMap = new HashMap<>();
            basketMap.put("adress", mustSelectPoint.get(i));
            basketMap.put("functionPoint", new ArrayList<String>());
            map.put("第" + (i + selectNumber + 1) + "位置点", basketMap);
        }

        List<String> addressResult = new ArrayList<>();
//        分配功能点在哪一个篮子里面
        for (int i = 0; i < functionPointList.size(); i++) {
            int controllerQuantity = random.nextInt(ControllerNumber) + 1;
            Map<String, Object> objectMap = (Map<String, Object>) map.get("第" + (controllerQuantity) + "位置点");
            List<String> list = (List<String>) objectMap.get("functionPoint");
            list.add(functionPointList.get(i));
        }
//        将需要合并的存放进
        Set<String> set = together.keySet();
        for (String s : set) {
            int controllerQuantity = random.nextInt(ControllerNumber) + 1;
            Map<String, Object> objectMap = (Map<String, Object>) map.get("第" + (controllerQuantity) + "位置点");
            List<String> address = (List<String>) together.get(s);
            List<String> list = (List<String>) objectMap.get("functionPoint");
            list.addAll(address);
        }


        return map;
    }


    /**
     * @Description: 判断一个List<String>是否在List<List<String>>中
     * @input: lists  仓库
     * @input: targetList  单个样本
     * @inputExample:
     * @Return:
     */
    public boolean containsList(List<List<String>> lists, List<String> targetList) {
        for (List<String> list : lists) {
            if (list.equals(targetList)) {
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
            double score = (allCost - minCost) / ((maxCost - minCost) + 0.0001) * 0.6 + (weight - minWeight) / ((maxWeight - minWeight) + 0.0001) * 0.3 + (length - minLength) / ((maxLength - minLength) + 0.0001) * 0.1;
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

    /**
     * @Description 根据app名称找到对应的节点
     * @input 用电器名称
     * @inputExample BMS
     * @input appPositions 用电器位置信息
     * @Return 电器id->用电器id   用电器位置名称->用电器位置名称   {电器位置名称=前围板外中点, 用电器id=ee8600dc-1ab6-4fa2-a043-1e0a0cb1c6d7}
     */
    public String findNode(String appName, List<Map<String, String>> appPositions) {

        for (Map<String, String> appPosition : appPositions) {
            if (appPosition.get("用电器名称").equals(appName)) {
                if (appPosition.get("用户更改后用电器位置名称") != null) {
                    return appPosition.get("用户更改后用电器位置名称");
                } else if (appPosition.get("用户更改后用电器位置名称") == null && appPosition.get("用电器固化位置点名称") != null) {
                    return appPosition.get("用电器固化位置点名称");
                } else if (appPosition.get("用户更改后用电器位置名称") == null && appPosition.get("用电器固化位置点名称") == null) {
                    return "";
                }
            }
        }
        return "";
    }


    /**
     * @Description: 对List<Map < String, String>>对象进行一个深拷贝
     * @Return: 返回完成一个拷贝完成的List<Map < String, String>>对象
     */
    public List<Map<String, String>> deepCopy(List<Map<String, String>> original) {
        List<Map<String, String>> copy = new ArrayList<>();
        for (Map<String, String> map : original) {
            Map<String, String> mapCopy = new HashMap<>();
            for (Map.Entry<String, String> entry : map.entrySet()) {
                mapCopy.put(entry.getKey(), entry.getValue());
            }
            copy.add(mapCopy);
        }
        return copy;
    }

    public Map<String, Object> deepCopy(Map<String, Object> original) {
        Map<String, Object> copy = new HashMap<>();
        for (Map.Entry<String, Object> entry : original.entrySet()) {
            Object value = entry.getValue();
            if (value instanceof Map) {
                // 递归拷贝 Map
                copy.put(entry.getKey(), deepCopy((Map<String, Object>) value));
            } else if (value instanceof List) {
                // 递归拷贝 List
                copy.put(entry.getKey(), deepCopyList((List<?>) value));
            } else {
                // 基本类型、String 等直接赋值
                copy.put(entry.getKey(), value);
            }
        }
        return copy;
    }

    private List<?> deepCopyList(List<?> original) {
        List<Object> copy = new ArrayList<>();
        for (Object item : original) {
            if (item instanceof Map) {
                // 递归拷贝 Map
                copy.add(deepCopy((Map<String, Object>) item));
            } else if (item instanceof List) {
                // 递归拷贝 List
                copy.add(deepCopyList((List<?>) item));
            } else {
                // 基本类型、String 等直接赋值
                copy.add(item);
            }
        }
        return copy;
    }


}
