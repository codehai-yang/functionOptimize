package HarnessPackOpti.optimize;

import HarnessPackOpti.Algorithm.GenerateTopoMatrix;
import HarnessPackOpti.InfoRead.ReadProjectInfo;
import HarnessPackOpti.JsonToMap;
import HarnessPackOpti.test.CircuitinfoOutPut;
import HarnessPackOpti.zc.ReadWireInfoLibrary;
import org.apache.commons.collections4.map.LinkedMap;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @ClassName Demo
 * @Description
 * @Author guochong.ye
 * @Date 2024/10/14/9:47
 */
public class FunctionOptimize {

    //    篮子数量
    public static final Integer ControllerNumber = 3;
    //    随机样本数量
    public static final Integer RandomSamleNumber = 100;
    //    变种数量
    public static final Integer VariantNumber = 100;
    //    杂家次数
    public static final Integer HybridizationNumber = 10;

    /**
     * @Description 主方法 经过一系列优化得到的top10
     * @input fileStringFormat  txt文件内容（没有进行任何的处理）
     * @Return
     */

    public List<Map<String, Object>> functionOptimize(String fileStringFormat) throws Exception {
//       首先对输入的txt文件进行处理
        JsonToMap jsonToMap = new JsonToMap();
        Map<String, Object> mapFile = jsonToMap.TransJsonToMap(fileStringFormat);
        ReadProjectInfo readProjectInfo = new ReadProjectInfo();
        Map<String, Object> projectInfo = readProjectInfo.getProjectInfo(mapFile);

        List<Map<String, String>> edges = (List<Map<String, String>>) projectInfo.get("所有分支信息");
//      读取导线选型的excel文件
        ReadWireInfoLibrary readWireInfoLibrary = new ReadWireInfoLibrary();
        Map<String, Map<String, String>> elecFixedLocationLibrary = readWireInfoLibrary.getElecFixedLocationLibrary();

//        创建拓扑图
        List<String> strPointName = new ArrayList<>();
        List<String> endPointName = new ArrayList<>();
        for (Map<String, String> k : edges) {
            strPointName.add(k.get("分支起点名称"));
            endPointName.add(k.get("分支终点名称"));
        }
        GenerateTopoMatrix adjacencyMatrixGraph = new GenerateTopoMatrix(strPointName, endPointName);//获取邻接矩阵基本信息
        adjacencyMatrixGraph.adjacencyMatrix();//构建邻接矩阵列表及数组
        adjacencyMatrixGraph.addEdge();//为邻接矩阵添加”边“元素
        adjacencyMatrixGraph.getAdj();

//        当前功能点的相关回路信息
        Map<String, Object> allFunctionalAssociation = funtionBlock((List<Map<String, Object>>) projectInfo.get("回路用电器信息"));
//        所有位置点的集合
        List<String> pointNameList = findAllPoints((List<Map<String, Object>>) projectInfo.get("所有端点信息"));
//        首先走一遍整车计算  获取当中的焊点等一系列信息
        CircuitinfoOutPut circuitinfoOutPut = new CircuitinfoOutPut();
        Map<String, Object> objectMap = circuitinfoOutPut.circuitinfoOutPut(projectInfo);
//       找出每个焊点对应的位置点
        Map<String, String> multiLoopAddress = new HashMap<>();
        Map<String, Object> multiLoopInfos = (Map<String, Object>) objectMap.get("multiLoopInfos");
        Set<String> stringSet = multiLoopInfos.keySet();
        for (String s : stringSet) {
//            当前焊点的详细信息
            Map<String, Object> solderJoint = (Map<String, Object>) multiLoopInfos.get(s);
            String centerPointName = solderJoint.get("中心点名称").toString();
            multiLoopAddress.put(s, centerPointName);
        }
        FunctionOptimize functionOptimize = new FunctionOptimize();
//        创建一个字典
        Map<String, Object> filtration = functionOptimize.filtration(projectInfo, adjacencyMatrixGraph, multiLoopAddress, elecFixedLocationLibrary, allFunctionalAssociation, pointNameList);
//        建立初始样本群
        List<Map<String, Object>> topTenList = functionOptimize.initialOptimize(projectInfo, allFunctionalAssociation, pointNameList, filtration);
//        对top10 进行交叉变
//        List<Map<String, Object>> variant = variant(topTenList, filtration, projectInfo, pointNameList);
//        return variant;
        List<Map<String, Object>> hybridization = functionOptimize.hybridization(topTenList, filtration, pointNameList);
        return hybridization;
    }

    /**
     * @Description 递归进行杂交
     * @input  topTenList   随机样本的top10数据
     * @input pointNameList  所有的位置点名称集合
     * @input dictionary  生成的字典
     * @Return
     */
    public  List<Map<String, Object>> hybridization(List<Map<String, Object>> topTenList,
                                     Map<String, Object> filtrationResult,
                                     List<String> pointNameList) {
        Map<String, Object> twoRsult = (Map<String, Object>) filtrationResult.get("twoRsult");
        Map<String, Object> oneRsult = (Map<String, Object>) filtrationResult.get("oneRsult");
//        功能点排放顺序
        List<String> functionPointList =(List<String>)topTenList.get(0).get("功能点排放顺序") ;
//       篮子排放位置名称集合
        List<List<String>> localPoint = new ArrayList<>();
//        功能点对应的篮子位置集合
        List<List<String>> reflection = new ArrayList<>();
        for (Map<String, Object> objectMap : topTenList) {
            List<String> list = (List<String>) objectMap.get("功能点排放顺序");
            List<String> basketreflectionson = (List<String>) objectMap.get("功能点对应的篮子位置");
            List<String> basket = (List<String>) objectMap.get("篮子位置");
            localPoint.add(basket);
            if (list.equals(functionPointList)){
                reflection.add(basketreflectionson);
            }else {
                List<String> list1 = new ArrayList<>();
                for (String s : functionPointList) {
                    int i = list1.indexOf(s);
                    list1.add(basketreflectionson.get(i-1));
                }
                reflection.add(list1);
            }
        }
        //        进行交叉变化
        List<List<String>> reflectionIntersect = intersect(reflection);
        List<List<String>> localPointIntersect = intersect(localPoint);
//       变种的数据
        List<List<String>> variant = variant(localPoint, pointNameList);
        localPointIntersect.addAll(variant);
//        对两个list进行去重
        reflectionIntersect = reflectionIntersect.stream().distinct().collect(Collectors.toList());
        localPointIntersect = localPointIntersect.stream().distinct().collect(Collectors.toList());
        //       对篮子和功能点所在的篮子进行重新排列组合
        List<Map<String, Object>> maps = new ArrayList<>();
        for (List<String> list : localPointIntersect) {
            for (List<String> basketreflection : reflectionIntersect) {
                Map<String, Object> map = new LinkedMap<>();
                Map<String, Double> costFunctionData = new HashMap<>();
                costFunctionData.put("总成本", 0.0);
                costFunctionData.put("总长度", 0.0);
                costFunctionData.put("总重量", 0.0);
                map.put("篮子位置", list);
                map.put("功能点排放顺序", functionPointList);
                map.put("功能点对应的篮子位置", basketreflection);
//                计算一个功能点回路在当前篮子里面的成本
                Set<String> oneFuntionPoint = oneRsult.keySet();
                for (String s : oneFuntionPoint) {
//                    功能点在功能点排放顺序中第几个
                    int i = functionPointList.indexOf(s);
//                    找到的功能点对应的篮子
                    String addess = basketreflection.get(i);
//                    对应篮子的位置点名称
                    String basketPointName = list.get(Integer.parseInt(addess) - 1);
//                    获取该功能点的所有数据
                    Map<String, Object> objectMap = (Map<String, Object>) oneRsult.get(s);
//                    该功能点在basketPointName 位置时的数据
                    Map<String, Double> pointData = (Map<String, Double>) objectMap.get(basketPointName);
                    costFunctionData.put("总成本", costFunctionData.get("总成本") + pointData.get("总成本"));
                    costFunctionData.put("总长度", costFunctionData.get("总长度") + pointData.get("总长度"));
                    costFunctionData.put("总重量", costFunctionData.get("总重量") + pointData.get("总重量"));
                }
                Set<String> twoFuntionPoint = twoRsult.keySet();
                for (String s : twoFuntionPoint) {
                    String[] split = s.split("&");
//                    功能点在功能点排放顺序中第几个
                    int firstFunctionPoint = functionPointList.indexOf(split[0]);
//                    找到的功能点对应的篮子
                    String addess1 = basketreflection.get(firstFunctionPoint);
//                    对应篮子的位置点名称
                    String basketPointName1 = list.get(Integer.parseInt(addess1) - 1);
//                    功能点在功能点排放顺序中第几个
                    int secondFunctionPoint = functionPointList.indexOf(split[0]);
//                    找到的功能点对应的篮子
                    String addess2 = basketreflection.get(secondFunctionPoint);
//                    对应篮子的位置点名称
                    String basketPointName2 = list.get(Integer.parseInt(addess2) - 1);
                    Map<String, Object> objectMap = (Map<String, Object>) twoRsult.get(s);
                    Map<String, Object> data = (Map<String, Object>) objectMap.get(basketPointName1 + "->" + basketPointName2);
                    costFunctionData.put("总成本", costFunctionData.get("总成本") + (Double) data.get("回路总成本"));
                    costFunctionData.put("总长度", costFunctionData.get("总长度") + (Double) data.get("回路长度"));
                    costFunctionData.put("总重量", costFunctionData.get("总重量") + (Double) data.get("回路重量"));
                }
                map.put("成本", costFunctionData);
                maps.add(map);
            }
        }

        return findBest(maps, "成本");




    }

    /**
     * @Description 初始化一定数量的的样本 取top
     * @input projectInfo  解析完成的txt文件
     * @input allFunctionalAssociation   所有功能点以及关联的回路
     * @input pointNameList  所有的位置点名称集合
     * @input dictionary  生成的字典
     * @inputExample
     * @Return
     */
    public static List<Map<String, Object>> initialOptimize(Map<String, Object> projectInfo, Map<String, Object> functionPointList, List<String> pointNameList, Map<String, Object> dictionary) {
//      获取素有的用电器位置信息
        List<Map<String, Object>> appPositions = (List<Map<String, Object>>) projectInfo.get("用电器信息");

        List<Map<String, Object>> radomList = new LinkedList<>();
//      获取所有的功能点
        Map<String, List> oneFunctionalAssociation = (Map<String, List>) functionPointList.get("oneloopInfoList");
        List<Map<String, Object>> twoFunctionalAssociation = (List<Map<String, Object>>) functionPointList.get("twoloopInfoList");

//        字典的内容
        Map<String, Object> twoRsult = (Map<String, Object>) dictionary.get("twoRsult");
        Map<String, Object> oneRsult = (Map<String, Object>) dictionary.get("oneRsult");
//     所有的功能点集合
//        获取单个功能点的所有功能点名称
        Set<String> keySet = oneFunctionalAssociation.keySet();
        Set<String> functionSet = new HashSet<>(keySet);
        for (Map<String, Object> objectMap : twoFunctionalAssociation) {
            if (objectMap.get("回路起点用电器").toString().startsWith("<")) {
                functionSet.add(objectMap.get("回路起点用电器").toString());
            }
            if (objectMap.get("回路终点用电器").toString().startsWith("<")) {
                functionSet.add(objectMap.get("回路终点用电器").toString());
            }
        }
        List<String> functionList = functionSet.stream().collect(Collectors.toList());
//       循环一定的次数
        for (int i = 0; i < RandomSamleNumber; i++) {
            Map<String, Object> basket = findBasket(functionList, pointNameList);
//            根据现在篮子对应的位置点  计算当前情况下回路的成本情况
            Map<String, Object> map = new LinkedMap<>();
            Map<String, Double> costFunctionData = new HashMap<>();
            costFunctionData.put("总成本", 0.0);
            costFunctionData.put("总长度", 0.0);
            costFunctionData.put("总重量", 0.0);
//                计算一个功能点回路在当前篮子里面的成本
            Set<String> oneFuntionPoint = oneFunctionalAssociation.keySet();
            for (String s : oneFuntionPoint) {
                Set<String> basketAddress = basket.keySet();
                Map<String, Object> pointCost = (Map<String, Object>) oneRsult.get(s);
                for (String address : basketAddress) {
                    Map<String, Object> objectMap = (Map<String, Object>) basket.get(address);
                    List<String> list = (List<String>) objectMap.get("functionPoint");
                    if (list.contains(s)) {
                        Map<String, Double> pointData = (Map<String, Double>) pointCost.get(objectMap.get("adress").toString());
                        costFunctionData.put("总成本", costFunctionData.get("总成本") + pointData.get("总成本"));
                        costFunctionData.put("总长度", costFunctionData.get("总长度") + pointData.get("总长度"));
                        costFunctionData.put("总重量", costFunctionData.get("总重量") + pointData.get("总重量"));
                    }
                }
            }
//           计算两个两个功能点回路在当前篮子里面的成本
            Set<String> twoRsultName = twoRsult.keySet();
            for (String s : twoRsultName) {
                String[] split = s.split("&");
                String startPoint = "";
                String endPoint = "";
//                当前功能点对应的位置点
                Set<String> basketAddress = basket.keySet();
                for (String address : basketAddress) {
                    Map<String, Object> objectMap = (Map<String, Object>) basket.get(address);
                    List<String> list = (List<String>) objectMap.get("functionPoint");
                    if (list.contains(split[0])) {
                        startPoint = objectMap.get("adress").toString();
                    }
                    if (list.contains(split[1])) {
                        endPoint = objectMap.get("adress").toString();
                    }
                }
                Map<String, Object> objectMap = (Map<String, Object>) twoRsult.get(s);
                Map<String, Double> pointData = (Map<String, Double>) objectMap.get(startPoint + "->" + endPoint);
                costFunctionData.put("总成本", costFunctionData.get("总成本") + (Double) pointData.get("回路总成本"));
                costFunctionData.put("总长度", costFunctionData.get("总长度") + (Double) pointData.get("回路长度"));
                costFunctionData.put("总重量", costFunctionData.get("总重量") + (Double) pointData.get("回路重量"));
            }

            Map<String, Object> projectDataInfo = new HashMap<>();
            projectDataInfo.put("basket", basket);
            projectDataInfo.put("projectInfo", costFunctionData);
            projectDataInfo.put("radomNumber", "第" + (i + 1) + "样本数量");
            radomList.add(projectDataInfo);
        }
//       找出当中最优的十条样本信息
        List<Map<String, Object>> best = findBest(radomList, "projectInfo");
//       结构进行处理
        List<Map<String, Object>> result = new ArrayList<>();
//        功能点的排放顺序
        List<String> allFunctionPoint = new ArrayList<>();
        Map<String, Object> firstMap = best.get(0);
        Map<String, Object> object = (Map<String, Object>) firstMap.get("basket");
        Set<String> stringSet = object.keySet();
        for (String s : stringSet) {
            Map<String, Object> objectMap = (Map<String, Object>) object.get(s);
            List<String> list = (List<String>) objectMap.get("functionPoint");
            allFunctionPoint.addAll(list);
        }
        for (Map<String, Object> objectMap : best) {
            List<String> localReflection = new ArrayList<>();
            List<String> basketAddress = new ArrayList<>();
            Map<String, Object> basket = (Map<String, Object>) objectMap.get("basket");
            Set<String> basketname = basket.keySet();
            for (String s : allFunctionPoint) {
                for (String string : basketname) {
                    Map<String, Object> basketContent = (Map<String, Object>) basket.get(string);
                    List<String> list = (List<String>) basketContent.get("functionPoint");
                    if (list.contains(s)) {
                        localReflection.add(String.valueOf(string.replaceAll("[^0-9]", "")));
                    }
                }
            }

            for (String string : basketname) {
                Map<String, Object> basketContent = (Map<String, Object>) basket.get(string);
                basketAddress.add(basketContent.get("adress").toString());
            }
            Map<String, Object> map = new LinkedMap<>();
            map.put("篮子位置", basketAddress);
            map.put("功能点排放顺序", allFunctionPoint);
            map.put("功能点对应的篮子位置", localReflection);
            map.put("成本", objectMap.get("projectInfo"));
            result.add(map);
        }
        return result;
    }

    /**
     * @Description
     * @input topTenList   随机样本的top10数据
     * @input filtrationResult  过滤器中
     * @input mapFile 解析完成的txt文件
     * @input pointNameList 所有的位置点名称
     * @inputExample
     * @Return
     */
    public List<Map<String, Object>> variant(List<Map<String, Object>> topTenList,
                                             Map<String, Object> filtrationResult,
                                             Map<String, Object> mapFile,
                                             List<String> pointNameList) {


        Map<String, Object> twoRsult = (Map<String, Object>) filtrationResult.get("twoRsult");
        Map<String, Object> oneRsult = (Map<String, Object>) filtrationResult.get("oneRsult");
//        找出所有的功能点
        List<String> allFunctionPoint = new ArrayList<>();
        Map<String, Object> firstMap = topTenList.get(0);
        Map<String, Object> object = (Map<String, Object>) firstMap.get("basket");
        Set<String> stringSet = object.keySet();
        for (String s : stringSet) {
            Map<String, Object> objectMap = (Map<String, Object>) object.get(s);
            List<String> list = (List<String>) objectMap.get("functionPoint");
            allFunctionPoint.addAll(list);
        }
//       按照这个顺序找出前十个最优解中每个功能点对应的篮子
        List<List<String>> reflection = new ArrayList<>();
//        按照这个顺序找出前十个最优解中每个篮子对应的位置点
        List<List<String>> localPoint = new ArrayList<>();
        for (Map<String, Object> objectMap : topTenList) {
            List<String> localReflection = new ArrayList<>();
            Map<String, Object> basket = (Map<String, Object>) objectMap.get("basket");
            Set<String> basketname = basket.keySet();
            for (String s : allFunctionPoint) {
                for (String string : basketname) {
                    Map<String, Object> basketContent = (Map<String, Object>) basket.get(string);
                    List<String> list = (List<String>) basketContent.get("functionPoint");
                    if (list.contains(s)) {
                        localReflection.add(String.valueOf(string.replaceAll("[^0-9]", "")));
                    }
                }
            }
            reflection.add(localReflection);
        }
        for (Map<String, Object> objectMap : topTenList) {
            List<String> localReflection = new ArrayList<>();
            Map<String, Object> basket = (Map<String, Object>) objectMap.get("basket");
            Set<String> basketname = basket.keySet();
            for (String string : basketname) {
                Map<String, Object> basketContent = (Map<String, Object>) basket.get(string);
                localReflection.add(basketContent.get("adress").toString());
            }
            localPoint.add(localReflection);
        }

//        进行交叉变化
        List<List<String>> reflectionIntersect = intersect(reflection);
        List<List<String>> localPointIntersect = intersect(localPoint);
//       变种的数据
        List<List<String>> variant = variant(localPoint, pointNameList);
        localPointIntersect.addAll(variant);
//        对两个list进行去重
        reflectionIntersect = reflectionIntersect.stream().distinct().collect(Collectors.toList());
        localPointIntersect = localPointIntersect.stream().distinct().collect(Collectors.toList());
//       对篮子和功能点所在的篮子进行重新排列组合
        List<Map<String, Object>> maps = new ArrayList<>();
        for (List<String> list : localPointIntersect) {
            for (List<String> basketreflection : reflectionIntersect) {
                Map<String, Object> map = new LinkedMap<>();
                Map<String, Double> costFunctionData = new HashMap<>();
                costFunctionData.put("总成本", 0.0);
                costFunctionData.put("总长度", 0.0);
                costFunctionData.put("总重量", 0.0);
                map.put("篮子位置", list);
                map.put("功能点排放顺序", allFunctionPoint);
                map.put("功能点对应的篮子位置", basketreflection);
//                计算一个功能点回路在当前篮子里面的成本
                Set<String> oneFuntionPoint = oneRsult.keySet();
                for (String s : oneFuntionPoint) {
//                    功能点在功能点排放顺序中第几个
                    int i = allFunctionPoint.indexOf(s);
//                    找到的功能点对应的篮子
                    String addess = basketreflection.get(i);
//                    对应篮子的位置点名称
                    String basketPointName = list.get(Integer.parseInt(addess) - 1);
//                    获取该功能点的所有数据
                    Map<String, Object> objectMap = (Map<String, Object>) oneRsult.get(s);
//                    该功能点在basketPointName 位置时的数据
                    Map<String, Double> pointData = (Map<String, Double>) objectMap.get(basketPointName);
                    costFunctionData.put("总成本", costFunctionData.get("总成本") + pointData.get("总成本"));
                    costFunctionData.put("总长度", costFunctionData.get("总长度") + pointData.get("总长度"));
                    costFunctionData.put("总重量", costFunctionData.get("总重量") + pointData.get("总重量"));
                }
                Set<String> twoFuntionPoint = twoRsult.keySet();
                for (String s : twoFuntionPoint) {
                    String[] split = s.split("&");
//                    功能点在功能点排放顺序中第几个
                    int firstFunctionPoint = allFunctionPoint.indexOf(split[0]);
//                    找到的功能点对应的篮子
                    String addess1 = basketreflection.get(firstFunctionPoint);
//                    对应篮子的位置点名称
                    String basketPointName1 = list.get(Integer.parseInt(addess1) - 1);
//                    功能点在功能点排放顺序中第几个
                    int secondFunctionPoint = allFunctionPoint.indexOf(split[0]);
//                    找到的功能点对应的篮子
                    String addess2 = basketreflection.get(secondFunctionPoint);
//                    对应篮子的位置点名称
                    String basketPointName2 = list.get(Integer.parseInt(addess2) - 1);
                    Map<String, Object> objectMap = (Map<String, Object>) twoRsult.get(s);
                    Map<String, Object> data = (Map<String, Object>) objectMap.get(basketPointName1 + "->" + basketPointName2);
                    costFunctionData.put("总成本", costFunctionData.get("总成本") + (Double) data.get("回路总成本"));
                    costFunctionData.put("总长度", costFunctionData.get("总长度") + (Double) data.get("回路长度"));
                    costFunctionData.put("总重量", costFunctionData.get("总重量") + (Double) data.get("回路重量"));
                }
                map.put("成本", costFunctionData);
                maps.add(map);
            }
        }

        return findBest(maps, "成本");
    }

    /**
     * @Description 创建数据字典
     * @input projectInfo 解析完成的txt文件
     * @input adjacencyMatrixGraph  构成的拓扑图
     * @input multiLoopAddress  焊点对应的位置点
     * @input elecFixedLocationLibrary 读取的excel内容
     * @input allFunctionalAssociation  回路中存在一个功能点和两个功能点的情况
     * @inputExample
     * @Return
     */
    public Map<String, Object> filtration(Map<String, Object> projectInfo,
                                          GenerateTopoMatrix adjacencyMatrixGraph,
                                          Map<String, String> multiLoopAddress,
                                          Map<String, Map<String, String>> elecFixedLocationLibrary,
                                          Map<String, Object> allFunctionalAssociation,
                                          List<String> pointNameList) {
        List<Map<String, String>> appPositions = (List<Map<String, String>>) projectInfo.get("用电器信息");
//        找出所有的功能点
        Map<String, List> oneFunctionalAssociation = (Map<String, List>) allFunctionalAssociation.get("oneloopInfoList");
        List<Map<String, Object>> twoFunctionalAssociation = (List<Map<String, Object>>) allFunctionalAssociation.get("twoloopInfoList");
//        开始遍历每一个功能点
        Set<String> functionNameList = oneFunctionalAssociation.keySet();
//        最总呈现的结果
        Map<String, Object> oneRsult = new HashMap<>();
        CalculateCircuitCostWeight generalMethod = new CalculateCircuitCostWeight();
        for (String functionName : functionNameList) {
            List<Map<String, Object>> functionPointList = oneFunctionalAssociation.get(functionName);
//                 每一个功能点在不同位置的最终的长度、重量、成本
            Map<String, Object> everyPointDataMap = new HashMap<>();

            for (String s : pointNameList) {
                Map<String, Double> singleFunctionData = new HashMap<>();
                singleFunctionData.put("总成本", 0.0);
                singleFunctionData.put("总长度", 0.0);
                singleFunctionData.put("总重量", 0.0);
                for (Map<String, Object> stringObjectMap : functionPointList) {
                    String materials = stringObjectMap.get("回路导线选型").toString();
//                不是功能点用电器名称
                    String nofunctionName = "";
//                不是功能点用电器位置
                    String nofunctionPoint = "";
//                获取非功能点位置信息
                    if (stringObjectMap.get("回路起点用电器").toString().startsWith("<")) {
                        nofunctionName = stringObjectMap.get("回路终点用电器").toString();
                    } else {
                        nofunctionName = stringObjectMap.get("回路起点用电器").toString();
                    }
//               对应的用电器名称对应的位置信息
                    if (nofunctionName.startsWith("[")) {
                        nofunctionPoint = multiLoopAddress.get(nofunctionName);
                    } else {
                        nofunctionPoint = findNode(nofunctionName, appPositions);
                    }
//                      对当前的路径取最优的一种情况
                    Map<String, Object> bestMap = generalMethod.findTwoPointInfo(projectInfo, s, nofunctionPoint, adjacencyMatrixGraph, nofunctionName.startsWith("["), elecFixedLocationLibrary, materials);
                    singleFunctionData.put("总成本", singleFunctionData.get("总成本") + (Double) bestMap.get("回路总成本"));
                    singleFunctionData.put("总长度", singleFunctionData.get("总长度") + (Double) bestMap.get("回路长度"));
                    singleFunctionData.put("总重量", singleFunctionData.get("总重量") + (Double) bestMap.get("回路重量"));
                }
                everyPointDataMap.put(s, singleFunctionData);
            }
            oneRsult.put(functionName, everyPointDataMap);
        }
        Map<String, Object> twoRsult = new HashMap<>();
//        对两端都是功能点的状况进行计算
        for (Map<String, Object> stringObjectMap : twoFunctionalAssociation) {
            String start = stringObjectMap.get("回路起点用电器").toString();
            String end = stringObjectMap.get("回路终点用电器").toString();
            String materials = stringObjectMap.get("回路导线选型").toString();
            Map<String, Object> funtionCirut = new HashMap<>();
            for (String startPoint : pointNameList) {
                for (String endPoint : pointNameList) {
                    Map<String, Object> bestMap = generalMethod.findTwoPointInfo(projectInfo, startPoint, endPoint, adjacencyMatrixGraph, false, elecFixedLocationLibrary, materials);
                    funtionCirut.put(startPoint + "->" + endPoint, bestMap);
                }
            }
            twoRsult.put(start + "&" + end, funtionCirut);
        }
        Map<String, Object> result = new HashMap<>();
        result.put("oneRsult", oneRsult);
        result.put("twoRsult", twoRsult);
        return result;
    }

    public static List<Map<String, Object>> findTopTenMinDoubleMaps(List<Map<String, Object>> maps, String key) {
        return maps.stream()
                .sorted((m1, m2) -> {
                    Double value1 = getDoubleValue(m1, key);
                    Double value2 = getDoubleValue(m2, key);
                    return value1.compareTo(value2);
                })
                .limit(10)
                .collect(Collectors.toList());
    }

    private static Double getDoubleValue(Map<String, Object> map, String key) {
        Object value = map.get(key);
        if (value instanceof Double) {
            return (Double) value;
        } else {
            return Double.MAX_VALUE;
        }
    }

    //   寻找篮子和分配功能点所在的篮子
    public static Map<String, Object> findBasket(List<String> functionPointList, List<String> pointNameList) {
        Map<String, Object> map = new HashMap<>();
        Random random = new Random();
//       分配篮子的位置
        for (int i = 0; i < ControllerNumber; i++) {
            Map<String, Object> basketMap = new HashMap<>();
            basketMap.put("adress", pointNameList.get(random.nextInt(pointNameList.size())));
            basketMap.put("functionPoint", new ArrayList<String>());
            map.put("第" + (i + 1) + "位置点", basketMap);
        }
//        分配功能点在哪一个篮子里面
        for (int i = 0; i < functionPointList.size(); i++) {
            int controllerQuantity = random.nextInt(ControllerNumber);
            Map<String, Object> objectMap = (Map<String, Object>) map.get("第" + (controllerQuantity + 1) + "位置点");
            List<String> list = (List<String>) objectMap.get("functionPoint");
            list.add(functionPointList.get(i));
            objectMap.put("functionPoint", list);
        }
        return map;
    }

    //    查找所有的功能点
    public static Map<String, Object> funtionBlock(List<Map<String, Object>> mapList) {
        Map<String, Object> resultMap = new HashMap<>();
//        功能点名称
        Set<String> nameList = new HashSet<>();
//        存在一个功能点的回路
        List<Map<String, Object>> oneloopInfoList = new ArrayList<>();
//        存在两个功能点的回路
        List<Map<String, Object>> twoloopInfoList = new ArrayList<>();
        for (Map<String, Object> map : mapList) {

            if (map.get("回路起点用电器").toString().startsWith("<")) {
                nameList.add(map.get("回路起点用电器").toString());
            }
            if (map.get("回路终点用电器").toString().startsWith("<")) {
                nameList.add(map.get("回路终点用电器").toString());
            }


            if (map.get("回路起点用电器").toString().startsWith("<") && map.get("回路终点用电器").toString().startsWith("<")) {
                twoloopInfoList.add(map);
                continue;
            }
            if (map.get("回路起点用电器").toString().startsWith("<") || map.get("回路终点用电器").toString().startsWith("<")) {
                oneloopInfoList.add(map);
            }
        }
        Map<String, List> map = new HashMap<>();
        //        找出功能点相关的回路
        for (String name : nameList) {
            for (Map<String, Object> objectMap : oneloopInfoList) {
                if (objectMap.get("回路起点用电器").toString().equals(name) || objectMap.get("回路终点用电器").toString().equals(name)) {
                    if (map.containsKey(name)) {
                        map.get(name).add(objectMap);
                    } else {
                        List list = new ArrayList();
                        list.add(objectMap);
                        map.put(name, list);
                    }
                }
            }
        }
        resultMap.put("oneloopInfoList", map);
        resultMap.put("twoloopInfoList", twoloopInfoList);


        return resultMap;
    }

    //    获取所有的端点信息
    public static List<String> findAllPoints(List<Map<String, Object>> mapList) {
        Set<String> set = new HashSet<>();
        for (Map<String, Object> objectMap : mapList) {
            set.add(objectMap.get("端点名称").toString());
        }
        return set.stream().collect(Collectors.toList());
    }

    /**
     * @Description 根据app名称找到对应的节点
     * @input 用电器名称
     * @inputExample BMS
     * @input appPositions 用电器位置信息
     * @Return 电器id->用电器id   用电器位置名称->用电器位置名称   {电器位置名称=前围板外中点, 用电器id=ee8600dc-1ab6-4fa2-a043-1e0a0cb1c6d7}
     */
    public static String findNode(String appName, List<Map<String, String>> appPositions) {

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

    //    对交叉变化后每个样本进行计算找出当中最优的是个值
    public static List<Map<String, Object>> findBest(List<Map<String, Object>> radomList, String name) {
//       找出当中的最大值最小值
        Double minCost = (Double) ((Map<String, Object>) radomList.get(0).get(name)).get("总成本");
        Double maxCost = (Double) ((Map<String, Object>) radomList.get(0).get(name)).get("总成本");
        Double minWeight = (Double) ((Map<String, Object>) radomList.get(0).get(name)).get("总重量");
        Double maxWeight = (Double) ((Map<String, Object>) radomList.get(0).get(name)).get("总重量");
        Double minLength = (Double) ((Map<String, Object>) radomList.get(0).get(name)).get("总长度");
        Double maxLength = (Double) ((Map<String, Object>) radomList.get(0).get(name)).get("总长度");
//        首先最大最小值
        for (Map<String, Object> map : radomList) {
            if (minCost > (Double) ((Map<String, Object>) map.get(name)).get("总成本")) {
                minCost = (Double) ((Map<String, Object>) map.get(name)).get("总成本");
            }
            if (maxCost < (Double) ((Map<String, Object>) map.get(name)).get("总成本")) {
                maxCost = (Double) ((Map<String, Object>) map.get(name)).get("总成本");
            }
            if (minWeight > (Double) ((Map<String, Object>) map.get(name)).get("总重量")) {
                minWeight = (Double) ((Map<String, Object>) map.get(name)).get("总重量");
            }
            if (maxWeight < (Double) ((Map<String, Object>) map.get(name)).get("总重量")) {
                maxWeight = (Double) ((Map<String, Object>) map.get(name)).get("总重量");
            }

            if (minLength > (Double) ((Map<String, Object>) map.get(name)).get("总长度")) {
                minLength = (Double) ((Map<String, Object>) map.get(name)).get("总长度");
            }
            if (maxLength < (Double) ((Map<String, Object>) map.get(name)).get("总长度")) {
                maxLength = (Double) ((Map<String, Object>) map.get(name)).get("总长度");
            }
        }
//        对每一个list 添加一个评分
        for (Map<String, Object> map : radomList) {
            Double allCost = (Double) ((Map<String, Object>) map.get(name)).get("总成本");
            Double weight = (Double) ((Map<String, Object>) map.get(name)).get("总重量");
            Double length = (Double) ((Map<String, Object>) map.get(name)).get("总长度");
            Double score = (allCost - minCost) / (maxCost - minCost) * 0.6 + (weight - minWeight) / (maxWeight - minWeight) * 0.3 + (length - minLength) / (maxLength - minLength) * 0.1;
            map.put("score", score);
        }
        List<Map<String, Object>> score = findTopTenMinDoubleMaps(radomList, "score");
        for (Map<String, Object> objectMap : score) {
            objectMap.remove("score");
        }
        return score;
    }

    //    交叉方法
    public static List<List<String>> intersect(List<List<String>> list) {
        List<List<String>> result = new ArrayList<>();
        List<String> firstList = list.get(0);
        for (int i = 1; i < list.size(); i++) {

            List<String> comparisonList = list.get(i);
//           将第一个与第二个进行比较
            for (int j = 0; j < firstList.size(); j++) {
                List<String> firstListCopy = new ArrayList<>(firstList);
                if (!firstList.get(j).equals(comparisonList.get(j))) {
                    firstListCopy.set(j, comparisonList.get(j));
                    result.add(firstListCopy);
                }
            }
        }
        return result;
    }

    //    变种
    public static List<List<String>> variant(List<List<String>> list, List<String> points) {
        Random random = new Random();
        List<List<String>> result = new ArrayList<>();
        for (int i = 0; i < VariantNumber; i++) {
            for (List<String> strings : list) {
                for (int j = 0; j < strings.size(); j++) {
                    List<String> stringsCopy = new ArrayList<>(strings);
                    stringsCopy.set(j, points.get(random.nextInt(points.size())));
                    result.add(stringsCopy);
                }
            }
        }
        return result;
    }

//    判断两个list是否相同
    public static boolean areListsEqual(List<String> list1, List<String> list2) {
        if (list1.size()!= list2.size()) {
            return false;
        }
        for (String str : list1) {
            if (!list2.contains(str)) {
                return false;
            }
        }
        return true;
    }

}
