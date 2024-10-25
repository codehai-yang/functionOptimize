//package HarnessPackOpti.optimize;
//
//import HarnessPackOpti.Algorithm.GenerateTopoMatrix;
//import HarnessPackOpti.InfoRead.ReadProjectInfo;
//import HarnessPackOpti.JsonToMap;
//import HarnessPackOpti.ProjectInfoOutPut.CircuitinfoOutPut;
//import HarnessPackOpti.InfoRead.ReadWireInfoLibrary;
//import com.fasterxml.jackson.databind.ObjectMapper;
//import org.apache.commons.collections4.map.LinkedMap;
//
//import java.io.BufferedWriter;
//import java.io.File;
//import java.io.FileWriter;
//import java.io.IOException;
//import java.math.BigDecimal;
//import java.nio.file.Files;
//import java.text.DecimalFormat;
//import java.util.*;
//import java.util.stream.Collectors;
//
///**
// * @ClassName Demo
// * @Description
// * @Author guochong.ye
// * @Date 2024/10/14/9:47
// */
//public class FunctionOptimize {
//
//    //    篮子数量
//    public static final Integer ControllerNumber = 3;
//    //    初始样本数量
//    public static final Integer RandomSamleNumber = 100000;
//    //    变种数量
//    public static final Integer VariantNumber = 3;
//    //    迭代次数
//    public static final Integer HybridizationNumber = 100;
//    //    top几的数量规定
//    public static final Integer TopNumber = 5;
//    //    定义一个仓库
//    public static Map<String, List<List<String>>> WareHouse = new HashMap<>();
//    //    每次迭代最优的成本
//    public static Map<String, Double> BestCost = new HashMap<>();
//    //    最优样本重复次数
//    public static Integer BestRepetitionNumber = 0;
//    //    迭代重复的次数限值
//    public static Integer IterationRestrictNumber = 15;
//    //    自动补全上限次数
//    public static Integer AutoComplete = 50;
//    //    第一次迭代存放到仓库的数量
//    public static Integer FirstIterationNumber = 0;
//
//
//    /**
//     * @Description 主方法 经过一系列优化得到的top10
//     * @input fileStringFormat  txt文件内容（没有进行任何的处理）
//     * @Return
//     */
//    public List<Map<String, Object>> functionOptimize(String fileStringFormat) throws Exception {
////       首先对输入的txt文件进行处理
//        JsonToMap jsonToMap = new JsonToMap();
//        Map<String, Object> mapFile = jsonToMap.TransJsonToMap(fileStringFormat);
//        ReadProjectInfo readProjectInfo = new ReadProjectInfo();
//        Map<String, Object> projectInfo = readProjectInfo.getProjectInfo(mapFile);
//
//        List<Map<String, String>> edges = (List<Map<String, String>>) projectInfo.get("所有分支信息");
////      读取导线选型的excel文件
//        ReadWireInfoLibrary readWireInfoLibrary = new ReadWireInfoLibrary();
//        Map<String, Map<String, String>> elecFixedLocationLibrary = readWireInfoLibrary.getElecFixedLocationLibrary();
//
//
////        创建拓扑图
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
//
////        当前功能点的相关回路信息
//        Map<String, Object> allFunctionalAssociation = funtionBlock((List<Map<String, Object>>) projectInfo.get("回路用电器信息"));
////        所有位置点的集合
//        List<String> pointNameList = adjacencyMatrixGraph.getAllPoint();
////        首先走一遍整车计算  获取当中的焊点等一系列信息
//        CircuitinfoOutPut circuitinfoOutPut = new CircuitinfoOutPut();
//        Map<String, Object> objectMap = circuitinfoOutPut.circuitinfoOutPut(projectInfo,elecFixedLocationLibrary);
////       找出每个焊点对应的位置点
//        Map<String, String> multiLoopAddress = new HashMap<>();
//        Map<String, Object> multiLoopInfos = (Map<String, Object>) objectMap.get("multiLoopInfos");
//        Set<String> stringSet = multiLoopInfos.keySet();
//        for (String s : stringSet) {
////            当前焊点的详细信息
//            Map<String, Object> solderJoint = (Map<String, Object>) multiLoopInfos.get(s);
//            String centerPointName = solderJoint.get("中心点名称").toString();
//            multiLoopAddress.put(s, centerPointName);
//        }
//        FunctionOptimize functionOptimize = new FunctionOptimize();
////        创建一个字典
//        Map<String, Object> filtration = functionOptimize.filtration(projectInfo, adjacencyMatrixGraph, multiLoopAddress, elecFixedLocationLibrary, allFunctionalAssociation, pointNameList);
//
//        System.out.println("优化开始");
//        //        建立初始样本群
//        List<Map<String, Object>> topTenList = functionOptimize.initialOptimize(projectInfo, allFunctionalAssociation, pointNameList, filtration);
//        WriteExcel writeExcel = new WriteExcel();
//        writeExcel.writeExcel(topTenList,projectInfo,0);
//        writeExcel=null;
//        //        进行不断的杂交变异
//        List<Map<String, Object>> hybridization = functionOptimize.hybridization(topTenList, filtration, pointNameList, HybridizationNumber - 1, projectInfo);
//        System.out.println("最终最优样本的总成本：" + ((Map<String, Double>) hybridization.get(0).get("成本")).get("总成本") + ",总长度:" + ((Map<String, Double>) hybridization.get(0).get("成本")).get("总长度") + "，总重量:" + ((Map<String, Double>) hybridization.get(0).get("成本")).get("总重量"));
//        return hybridization;
//    }
//
//    /**
//     * @Description 递归进行杂交
//     * @input topTenList   随机样本的top10数据
//     * @input pointNameList  所有的位置点名称集合
//     * @input dictionary  生成的字典
//     * @Return
//     */
//    public List<Map<String, Object>> hybridization(List<Map<String, Object>> topTenList,
//                                                   Map<String, Object> filtrationResult,
//                                                   List<String> pointNameList, int hybridizationNumber,
//                                                   Map<String, Object> projectInfo) throws Exception {
//
//
//
//        long l = System.currentTimeMillis();
//        long localPointIntersectSetTime= 0L;
//
//        System.out.println("第" + (HybridizationNumber - hybridizationNumber) + "代优化开始");
//
//
//        Map<String, Object> twoRsult = (Map<String, Object>) filtrationResult.get("twoRsult");
//        Map<String, Object> oneRsult = (Map<String, Object>) filtrationResult.get("oneRsult");
////        功能点排放顺序
//        List<String> functionPointList = (List<String>) topTenList.get(0).get("功能点排放顺序");
////       篮子排放位置名称集合
//        List<List<String>> localPoint = new ArrayList<>();
////        功能点对应的篮子位置集合
//        List<List<String>> reflection = new ArrayList<>();
//        for (Map<String, Object> objectMap : topTenList) {
//            List<String> list = (List<String>) objectMap.get("功能点排放顺序");
//            List<String> basketreflectionson = (List<String>) objectMap.get("功能点对应的篮子位置");
//            List<String> basket = (List<String>) objectMap.get("篮子位置");
//            localPoint.add(basket);
//            if (list.equals(functionPointList)) {
//                reflection.add(basketreflectionson);
//            } else {
//                List<String> list1 = new ArrayList<>();
//                for (String s : functionPointList) {
//                    int i = list1.indexOf(s);
//                    list1.add(basketreflectionson.get(i - 1));
//                }
//                reflection.add(list1);
//            }
//            list=null;
//            basketreflectionson=null;
//            basket=null;
//        }
//        //        进行交叉变化
//        List<List<String>> reflectionIntersect = new ArrayList<>();
//        List<List<String>> localPointIntersect = new ArrayList<>();
////        对两个list进行去重
//        List<List<String>> reflectionIntersectSet = new ArrayList<>();
//        List<List<String>> localPointIntersectSet = new ArrayList<>();
////       是都结束递归
//        Boolean finishRecursion = false;
//
////        如果这是第一代的直接将当前样本呢存入到WareHouse中 接下来的几代去重查看是否
//        int duplication=0;
//        if (HybridizationNumber - 1 == hybridizationNumber) {
////        进行交叉变化
//            reflectionIntersect.addAll(functionPointIntersect(reflection));
//            reflectionIntersect.addAll(functionPointVariation(reflection));
//            long reflectionIntersectTime= System.currentTimeMillis();
//            System.out.println("生成苹果对应篮子数量" + reflectionIntersect.size() + ",耗时：" + (reflectionIntersectTime - l));
//            localPointIntersect.addAll(intersect(localPoint));
////       变种的数据
//            localPointIntersect.addAll( variant(localPoint, pointNameList));
//            long localPointIntersectTime= System.currentTimeMillis();
//            System.out.println("生成篮子对应位置" + localPointIntersect.size() + ",耗时：" + (localPointIntersectTime - reflectionIntersectTime));
/////        对两个list进行去重
//            reflectionIntersectSet = reflectionIntersect.stream().distinct().collect(Collectors.toList());
//            long reflectionIntersectSetTime= System.currentTimeMillis();
//            System.out.println("生成苹果对应篮子去重后数量" + reflectionIntersectSet.size() + ",耗时：" + (reflectionIntersectSetTime - localPointIntersectTime));
//            localPointIntersectSet = localPointIntersect.stream().distinct().collect(Collectors.toList());
//             localPointIntersectSetTime= System.currentTimeMillis();
//            System.out.println("生成篮子对应位置去重后数量" + localPointIntersectSet.size() + ",耗时：" + (localPointIntersectSetTime - reflectionIntersectSetTime));
//            //      对篮子和苹果进行一个排列组合
//            Map<String, List<List<String>>> assembly = new HashMap<>();
//            for (List<String> list : localPointIntersectSet) {
//                String name = String.join("-", list);
//                assembly.put(name, reflectionIntersect);
//            }
//            Set<String> stringSet = assembly.keySet();
//            for (String s : stringSet) {
//                if (WareHouse.containsKey(s)) {
//                    List<List<String>> wareHouseList = (List<List<String>>)WareHouse.get(s);
//                    List<List<String>> sampleList = assembly.get(s);
//                    for (List<String> list : sampleList) {
//                        if (! containsList(wareHouseList, list)) {
////                            WareHouse.get(s).add(list);
//                            wareHouseList.add(list);
//                            WareHouse.put(s, wareHouseList);
//                            FirstIterationNumber++;
//                        }
//                    }
//                } else {
//                    WareHouse.put(s, assembly.get(s));
//                    FirstIterationNumber = FirstIterationNumber + assembly.get(s).size();
//                }
//            }
//
//
//            duplication=FirstIterationNumber;
//        } else {
////           第二代开始首先检查样本不重复的数量，如果大于等于IterationRestrictNumber则直接返回，否则继续进行杂交变异
//            duplication=0;
//            int variationNumber = 0;
//
//            reflectionIntersect.addAll(functionPointIntersect(reflection));
//            localPointIntersect.addAll(intersect(localPoint));
//            while (true) {
////        进行交叉变化
//                reflectionIntersect.addAll(functionPointVariation(reflection));
//                long reflectionIntersectTime= System.currentTimeMillis();
//                reflectionIntersectSet.addAll(reflectionIntersect);
//                System.out.println("生成苹果对应篮子数量" + reflectionIntersect.size() + ",耗时：" + (reflectionIntersectTime - l));
////       变种的数据
//                 ;
//                localPointIntersect.addAll(variant(localPoint, pointNameList));
//                localPointIntersectSet.addAll(localPointIntersect);
//                long localPointIntersectTime= System.currentTimeMillis();
//                System.out.println("生成篮子对应位置" + localPointIntersect.size() + ",耗时：" + (localPointIntersectTime - reflectionIntersectTime));
//
//
/////        对两个list进行去重
//                reflectionIntersectSet = reflectionIntersectSet.stream().distinct().collect(Collectors.toList());
//                long reflectionIntersectSetTime= System.currentTimeMillis();
//                System.out.println("生成苹果对应篮子去重后数量" + reflectionIntersectSet.size() + ",耗时：" + (reflectionIntersectSetTime - localPointIntersectTime));
//                localPointIntersectSet = localPointIntersectSet.stream().distinct().collect(Collectors.toList());
//                localPointIntersectSetTime= System.currentTimeMillis();
//                System.out.println("生成篮子对应位置去重后数量" + localPointIntersectSet.size() + ",耗时：" + (localPointIntersectSetTime - reflectionIntersectSetTime));
//                System.out.println("生成样本总量为："+(reflectionIntersectSet.size()*localPointIntersectSet.size()));
//                //      对篮子和苹果进行一个排列组合
//                Map<String, List<List<String>>> assembly = new HashMap<>();
//                for (List<String> list : localPointIntersectSet) {
//                    String name = String.join("-", list);
//                    assembly.put(name, reflectionIntersectSet);
//                }
////                计算不重复的数量
//                int repetition = 0;
//                int repetitionNumber = 0;
//
//                for (String s : assembly.keySet()) {
//                    List<List<String>> sampleList = assembly.get(s);
//                    if (WareHouse.containsKey(s)) {
//                        List<List<String>> wareHouseList =WareHouse.get(s);
//                        for (List<String> list : sampleList) {
//                            if (!containsList(wareHouseList, list)) {
//                                repetition++;
//                                repetitionNumber++;
//                            }
//                        }
//                    } else {
//                        repetition =repetition+ sampleList.size();
//                        repetitionNumber=repetitionNumber+ sampleList.size();
//                    }
//                }
//                duplication=repetition;
//                if (repetition < FirstIterationNumber) {
//                    System.out.println("生成样本：" + (repetitionNumber) + ",耗时:" + (System.currentTimeMillis() - localPointIntersectSetTime) + "，与库中已有样本进行对比不足：" + FirstIterationNumber + "继续补全");
//                    variationNumber++;
//                } else {
//                    break;
//                }
//
//                if (variationNumber >= AutoComplete) {
//                    finishRecursion = true;
//                    Set<String> stringSet = assembly.keySet();
//                    for (String s : stringSet) {
//                        if (WareHouse.containsKey(s)) {
//                            List<List<String>> wareHouseList = WareHouse.get(s);
//                            List<List<String>> sampleList = assembly.get(s);
//                            for (List<String> list : sampleList) {
//                                if (! containsList(wareHouseList, list)) {
//                                    wareHouseList.add(list);
//                                    WareHouse.get(s).add(list);
//                                }
//                            }
//                        } else {
//                            WareHouse.put(s, assembly.get(s));
//                        }
//                    }
//
//                    break;
//                }
//
//                System.out.println("-----------------------------------------------------");
//            }
//        }
//        DecimalFormat df = new DecimalFormat("0.00");
//        //       对篮子和功能点所在的篮子进行重新排列组合
//        List<Map<String, Object>> maps = new ArrayList<>();
//        for (List<String> list : localPointIntersectSet) {
//            for (List<String> basketreflection : reflectionIntersectSet) {
//                Map<String, Object> map = new LinkedMap<>();
//                Map<String, Object> costFunctionData = new HashMap<>();
//                costFunctionData.put("总成本", 0.0);
//                costFunctionData.put("总长度", 0.0);
//                costFunctionData.put("总重量", 0.0);
//                map.put("篮子位置", list);
//                map.put("功能点排放顺序", functionPointList);
//                map.put("功能点对应的篮子位置", basketreflection);
////                计算一个功能点回路在当前篮子里面的成本
//                Set<String> oneFuntionPoint = oneRsult.keySet();
//                for (String s : oneFuntionPoint) {
////                    功能点在功能点排放顺序中第几个
//                    int i = functionPointList.indexOf(s);
////                    找到的功能点对应的篮子
//                    String addess = basketreflection.get(i);
////                    对应篮子的位置点名称
//                    String basketPointName = list.get(Integer.parseInt(addess) - 1);
////                    获取该功能点的所有数据
//                    Map<String, Object> objectMap = (Map<String, Object>) oneRsult.get(s);
////                    该功能点在basketPointName 位置时的数据
//                    Map<String, Object> pointData = (Map<String, Object>) objectMap.get(basketPointName);
//                    costFunctionData.put("总成本", df.format(Double.parseDouble(costFunctionData.get("总成本").toString()) + Double.parseDouble(pointData.get("总成本").toString())));
//                    costFunctionData.put("总长度", df.format(Double.parseDouble(costFunctionData.get("总长度").toString()) + Double.parseDouble(pointData.get("总长度").toString())));
//                    costFunctionData.put("总重量", df.format(Double.parseDouble(costFunctionData.get("总重量").toString()) + Double.parseDouble(pointData.get("总重量").toString())));
//                }
//                Set<String> twoFuntionPoint = twoRsult.keySet();
//                for (String s : twoFuntionPoint) {
//                    String[] split = s.split("&");
////                    功能点在功能点排放顺序中第几个
//                    int firstFunctionPoint = functionPointList.indexOf(split[0]);
////                    找到的功能点对应的篮子
//                    String addess1 = basketreflection.get(firstFunctionPoint);
////                    对应篮子的位置点名称
//                    String basketPointName1 = list.get(Integer.parseInt(addess1) - 1);
////                    功能点在功能点排放顺序中第几个
//                    int secondFunctionPoint = functionPointList.indexOf(split[0]);
////                    找到的功能点对应的篮子
//                    String addess2 = basketreflection.get(secondFunctionPoint);
////                    对应篮子的位置点名称
//                    String basketPointName2 = list.get(Integer.parseInt(addess2) - 1);
//                    Map<String, Object> objectMap = (Map<String, Object>) twoRsult.get(s);
//                    Map<String, Object> data = (Map<String, Object>) objectMap.get(basketPointName1 + "->" + basketPointName2);
//                    costFunctionData.put("总成本", df.format(Double.parseDouble(costFunctionData.get("总成本").toString()) + Double.parseDouble(data.get("回路总成本").toString())));
//                    costFunctionData.put("总长度", df.format(Double.parseDouble(costFunctionData.get("总长度").toString()) + Double.parseDouble(data.get("回路长度").toString())));
//                    costFunctionData.put("总重量", df.format(Double.parseDouble(costFunctionData.get("总重量").toString()) + Double.parseDouble(data.get("回路重量").toString())));
//                }
//                map.put("成本", costFunctionData);
//                maps.add(map);
//            }
//        }
//        List<Map<String, Object>> findBest = findBest(maps, "成本");
//        WriteExcel writeExcel = new WriteExcel();
//        writeExcel.writeExcel(topTenList,projectInfo,HybridizationNumber - hybridizationNumber);
//        System.out.println("总共生成原方案：" + reflectionIntersect.size() * localPointIntersect.size());
//        System.out.println("与库中已有样本对比去重后："+duplication+",耗时："+(System.currentTimeMillis() - localPointIntersectSetTime));
//        System.out.println("最优样本的总成本：" + ((Map<String, Double>) findBest.get(0).get("成本")).get("总成本") + ",总长度:" + ((Map<String, Double>) findBest.get(0).get("成本")).get("总长度") + "，总重量:" + ((Map<String, Double>) findBest.get(0).get("成本")).get("总重量"));
//        System.out.println("第" + (HybridizationNumber - hybridizationNumber) + "代结束，总耗时："+(System.currentTimeMillis()-l));
//        System.out.println("===============================================================================================");
//
////      将最优的样本结果传到当中去
//        if (HybridizationNumber - hybridizationNumber == 1) {
//            double costTotal = Double.parseDouble(((Map<String, Object>) findBest.get(0).get("成本")).get("总成本").toString());
//            double costLenth = Double.parseDouble(((Map<String, Object>) findBest.get(0).get("成本")).get("总长度").toString());
//            double costWeight = Double.parseDouble(((Map<String, Object>) findBest.get(0).get("成本")).get("总重量").toString());
//            BestCost.put("总成本", costTotal);
//            BestCost.put("总长度", costLenth);
//            BestCost.put("总重量", costWeight);
//        } else {
//            double costTotal = Double.parseDouble(((Map<String, Object>) findBest.get(0).get("成本")).get("总成本").toString());
//            double costLenth = Double.parseDouble(((Map<String, Object>) findBest.get(0).get("成本")).get("总长度").toString());
//            double costWeight = Double.parseDouble(((Map<String, Object>) findBest.get(0).get("成本")).get("总重量").toString());
////            当前最优解中的长度判断当前的成本、长度、重量是都一样
//            if (Math.abs(BestCost.get("总成本") - costTotal) <  0.000001
//                    && Math.abs(BestCost.get("总长度") - costLenth) < 0.000001
//                    && Math.abs(BestCost.get("总重量") - costWeight) < 0.000001) {
//                BestRepetitionNumber = BestRepetitionNumber + 1;
//            } else {
//                BestRepetitionNumber = 0;
//                BestCost.put("总成本", costTotal);
//                BestCost.put("总长度", costLenth);
//                BestCost.put("总重量", costWeight);
//            }
//        }
////        当重复次数达到每一个值的时候 推出迭代
//        if (BestRepetitionNumber == IterationRestrictNumber) {
//            return findBest;
//        }
//        if (finishRecursion) {
//            return findBest;
//        }
//
//        System.gc();
//
//        if (hybridizationNumber > 0) {
//            findBest = hybridization(findBest, filtrationResult, pointNameList, hybridizationNumber - 1, projectInfo);
//        }
//        return findBest;
//    }
//
//    /**
//     * @Description 初始化一定数量的的样本 取top
//     * @input projectInfo  解析完成的txt文件
//     * @input allFunctionalAssociation   所有功能点以及关联的回路
//     * @input pointNameList  所有的位置点名称集合
//     * @input dictionary  生成的字典
//     * @inputExample
//     * @Return
//     */
//    public  List<Map<String, Object>> initialOptimize(Map<String, Object> projectInfo, Map<String, Object> functionPointList, List<String> pointNameList, Map<String, Object> dictionary) throws Exception {
//
//
//
//
//        long l = System.currentTimeMillis();
//
//        //      获取素有的用电器位置信息
//        List<Map<String, Object>> appPositions = (List<Map<String, Object>>) projectInfo.get("用电器信息");
//
//        List<Map<String, Object>> radomList = new LinkedList<>();
////      获取所有的功能点
//        Map<String, List> oneFunctionalAssociation = (Map<String, List>) functionPointList.get("oneloopInfoList");
//        List<Map<String, Object>> twoFunctionalAssociation = (List<Map<String, Object>>) functionPointList.get("twoloopInfoList");
//
////        字典的内容
//        Map<String, Object> twoRsult = (Map<String, Object>) dictionary.get("twoRsult");
//        Map<String, Object> oneRsult = (Map<String, Object>) dictionary.get("oneRsult");
////     所有的功能点集合
////        获取单个功能点的所有功能点名称
//        Set<String> keySet = oneFunctionalAssociation.keySet();
//        Set<String> functionSet = new HashSet<>(keySet);
//        for (Map<String, Object> objectMap : twoFunctionalAssociation) {
//            if (objectMap.get("回路起点用电器").toString().startsWith("<")) {
//                functionSet.add(objectMap.get("回路起点用电器").toString());
//            }
//            if (objectMap.get("回路终点用电器").toString().startsWith("<")) {
//                functionSet.add(objectMap.get("回路终点用电器").toString());
//            }
//        }
//        List<String> functionList = functionSet.stream().collect(Collectors.toList());
////       循环一定的次数
//        DecimalFormat df = new DecimalFormat("0.00");
//        for (int i = 0; i < RandomSamleNumber; i++) {
//            Map<String, Object> basket =findBasket(functionList, pointNameList);
////            根据现在篮子对应的位置点  计算当前情况下回路的成本情况
//            Map<String, Object> map = new LinkedMap<>();
//            Map<String, Object> costFunctionData = new HashMap<>();
//            costFunctionData.put("总成本", 0.0);
//            costFunctionData.put("总长度", 0.0);
//            costFunctionData.put("总重量", 0.0);
////                计算一个功能点回路在当前篮子里面的成本
//            Set<String> oneFuntionPoint = oneFunctionalAssociation.keySet();
//            for (String s : oneFuntionPoint) {
//                Set<String> basketAddress = basket.keySet();
//                Map<String, Object> pointCost = (Map<String, Object>) oneRsult.get(s);
//                for (String address : basketAddress) {
//                    Map<String, Object> objectMap = (Map<String, Object>) basket.get(address);
//                    List<String> list = (List<String>) objectMap.get("functionPoint");
//                    if (list.contains(s)) {
//                        Map<String, Object> pointData = (Map<String, Object>) pointCost.get(objectMap.get("adress").toString());
//                        costFunctionData.put("总成本", df.format(Double.parseDouble(costFunctionData.get("总成本").toString()) + Double.parseDouble(pointData.get("总成本").toString())));
//                        costFunctionData.put("总长度", df.format(Double.parseDouble(costFunctionData.get("总长度").toString()) + Double.parseDouble(pointData.get("总长度").toString())));
//                        costFunctionData.put("总重量", df.format(Double.parseDouble(costFunctionData.get("总重量").toString()) + Double.parseDouble(pointData.get("总重量").toString())));
//                    }
//                }
//            }
////           计算两个两个功能点回路在当前篮子里面的成本
//            Set<String> twoRsultName = twoRsult.keySet();
//            for (String s : twoRsultName) {
//                String[] split = s.split("&");
//                String startPoint = "";
//                String endPoint = "";
////                当前功能点对应的位置点
//                Set<String> basketAddress = basket.keySet();
//                for (String address : basketAddress) {
//                    Map<String, Object> objectMap = (Map<String, Object>) basket.get(address);
//                    List<String> list = (List<String>) objectMap.get("functionPoint");
//                    if (list.contains(split[0])) {
//                        startPoint = objectMap.get("adress").toString();
//                    }
//                    if (list.contains(split[1])) {
//                        endPoint = objectMap.get("adress").toString();
//                    }
//                }
//                Map<String, Object> objectMap = (Map<String, Object>) twoRsult.get(s);
//                Map<String, Object> pointData = (Map<String, Object>) objectMap.get(startPoint + "->" + endPoint);
//                costFunctionData.put("总成本", df.format(Double.parseDouble(costFunctionData.get("总成本").toString()) + Double.parseDouble(pointData.get("回路总成本").toString())));
//                costFunctionData.put("总长度", df.format(Double.parseDouble(costFunctionData.get("总长度").toString()) + Double.parseDouble(pointData.get("回路长度").toString())));
//                costFunctionData.put("总重量", df.format(Double.parseDouble(costFunctionData.get("总重量").toString()) + Double.parseDouble(pointData.get("回路重量").toString())));
//            }
//            Map<String, Object> projectDataInfo = new HashMap<>();
//            projectDataInfo.put("basket", basket);
//            projectDataInfo.put("projectInfo", costFunctionData);
//            projectDataInfo.put("radomNumber", "第" + (i + 1) + "样本数量");
//            radomList.add(projectDataInfo);
//        }
//
//        System.out.println("优化样本数量：" + RandomSamleNumber + "，耗时：" + (System.currentTimeMillis() - l));
//        //       结构进行处理
//        List<Map<String, Object>> result = new ArrayList<>();
////        功能点的排放顺序
//        List<String> allFunctionPoint = new ArrayList<>();
//        Map<String, Object> firstMap = radomList.get(0);
//        Map<String, Object> object = (Map<String, Object>) firstMap.get("basket");
//        Set<String> stringSet = object.keySet();
//        for (String s : stringSet) {
//            Map<String, Object> objectMap = (Map<String, Object>) object.get(s);
//            List<String> list = (List<String>) objectMap.get("functionPoint");
//            allFunctionPoint.addAll(list);
//        }
//        for (Map<String, Object> objectMap : radomList) {
//            List<String> localReflection = new ArrayList<>();
//            List<String> basketAddress = new ArrayList<>();
//            Map<String, Object> basket = (Map<String, Object>) objectMap.get("basket");
//            Set<String> basketname = basket.keySet();
//            for (String s : allFunctionPoint) {
//                for (String string : basketname) {
//                    Map<String, Object> basketContent = (Map<String, Object>) basket.get(string);
//                    List<String> list = (List<String>) basketContent.get("functionPoint");
//                    if (list.contains(s)) {
//                        localReflection.add(String.valueOf(string.replaceAll("[^0-9]", "")));
//                    }
//                }
//            }
//
//            for (String string : basketname) {
//                Map<String, Object> basketContent = (Map<String, Object>) basket.get(string);
//                basketAddress.add(basketContent.get("adress").toString());
//            }
//            Map<String, Object> map = new LinkedMap<>();
//            map.put("篮子位置", basketAddress);
//            map.put("功能点排放顺序", allFunctionPoint);
//            map.put("功能点对应的篮子位置", localReflection);
//            map.put("成本", objectMap.get("projectInfo"));
//            result.add(map);
//        }
//
////        生成的结果存入到 WareHouse中
//        for (Map<String, Object> objectMap : result) {
//            List<String> addressList = (List<String>) objectMap.get("篮子位置");
//            String name = String.join("-", addressList);
//            if (WareHouse.containsKey(name)) {
//                List<List<String>> list = WareHouse.get(name);
//                boolean flag = containsList(list, (List<String>) objectMap.get("功能点对应的篮子位置"));
//                if (!flag) {
//                    WareHouse.get(name).add((List<String>) objectMap.get("功能点对应的篮子位置"));
//                }
//            } else {
//                WareHouse.put(name, new ArrayList<>());
//                WareHouse.get(name).add((List<String>) objectMap.get("功能点对应的篮子位置"));
//            }
//        }
//
//
//
////       找出当中最优的十条样本信息
//        List<Map<String, Object>> best = findBest(result, "成本");
//        System.out.println("最优样本的总成本：" + ((Map<String, Double>) result.get(0).get("成本")).get("总成本") + ",总长度:" + ((Map<String, Double>) result.get(0).get("成本")).get("总长度") + "，总重量:" + ((Map<String, Double>) result.get(0).get("成本")).get("总重量") + ",耗时：" + (System.currentTimeMillis() - l));
//        return best;
//    }
//
//    /**
//     * @Description 创建数据字典
//     * @input projectInfo 解析完成的txt文件
//     * @input adjacencyMatrixGraph  构成的拓扑图
//     * @input multiLoopAddress  焊点对应的位置点
//     * @input elecFixedLocationLibrary 读取的excel内容
//     * @input allFunctionalAssociation  回路中存在一个功能点和两个功能点的情况
//     * @inputExample
//     * @Return
//     */
//    public Map<String, Object> filtration(Map<String, Object> projectInfo,
//                                          GenerateTopoMatrix adjacencyMatrixGraph,
//                                          Map<String, String> multiLoopAddress,
//                                          Map<String, Map<String, String>> elecFixedLocationLibrary,
//                                          Map<String, Object> allFunctionalAssociation,
//                                          List<String> pointNameList) {
//        List<Map<String, String>> appPositions = (List<Map<String, String>>) projectInfo.get("用电器信息");
////        找出所有的功能点
//        Map<String, List> oneFunctionalAssociation = (Map<String, List>) allFunctionalAssociation.get("oneloopInfoList");
//        List<Map<String, Object>> twoFunctionalAssociation = (List<Map<String, Object>>) allFunctionalAssociation.get("twoloopInfoList");
////        开始遍历每一个功能点
//        Set<String> functionNameList = oneFunctionalAssociation.keySet();
////        最总呈现的结果
//        Map<String, Object> oneRsult = new HashMap<>();
//        CalculateCircuitCostWeight generalMethod = new CalculateCircuitCostWeight();
//        DecimalFormat df = new DecimalFormat("0.00");
//        for (String functionName : functionNameList) {
//            List<Map<String, Object>> functionPointList = oneFunctionalAssociation.get(functionName);
////                 每一个功能点在不同位置的最终的长度、重量、成本
//            Map<String, Object> everyPointDataMap = new HashMap<>();
//
//            for (String s : pointNameList) {
//                Map<String, Object> singleFunctionData = new HashMap<>();
//                singleFunctionData.put("总成本", 0.0);
//                singleFunctionData.put("总长度", 0.0);
//                singleFunctionData.put("总重量", 0.0);
//                for (Map<String, Object> stringObjectMap : functionPointList) {
//                    String materials = stringObjectMap.get("回路导线选型").toString();
////                不是功能点用电器名称
//                    String nofunctionName = "";
////                不是功能点用电器位置
//                    String nofunctionPoint = "";
////                获取非功能点位置信息
//                    if (stringObjectMap.get("回路起点用电器").toString().startsWith("<")) {
//                        nofunctionName = stringObjectMap.get("回路终点用电器").toString();
//                    } else {
//                        nofunctionName = stringObjectMap.get("回路起点用电器").toString();
//                    }
////               对应的用电器名称对应的位置信息
//                    if (nofunctionName.startsWith("[")) {
//                        nofunctionPoint = multiLoopAddress.get(nofunctionName);
//                    } else {
//                        nofunctionPoint = findNode(nofunctionName, appPositions);
//                    }
////                      对当前的路径取最优的一种情况
//                    Map<String, Object> bestMap = generalMethod.findTwoPointInfo(projectInfo, s, nofunctionPoint, adjacencyMatrixGraph, nofunctionName.startsWith("["), elecFixedLocationLibrary, materials);
//                    singleFunctionData.put("总成本", df.format(Double.parseDouble(singleFunctionData.get("总成本").toString()) + Double.parseDouble(bestMap.get("回路总成本").toString())));
//                    singleFunctionData.put("总长度", df.format(Double.parseDouble(singleFunctionData.get("总长度").toString()) + Double.parseDouble(bestMap.get("回路长度").toString())));
//                    singleFunctionData.put("总重量", df.format(Double.parseDouble(singleFunctionData.get("总重量").toString()) + Double.parseDouble(bestMap.get("回路重量").toString())));
//
//                }
//                everyPointDataMap.put(s, singleFunctionData);
//            }
//            oneRsult.put(functionName, everyPointDataMap);
//        }
//        Map<String, Object> twoRsult = new HashMap<>();
////        对两端都是功能点的状况进行计算
//        for (Map<String, Object> stringObjectMap : twoFunctionalAssociation) {
//            String start = stringObjectMap.get("回路起点用电器").toString();
//            String end = stringObjectMap.get("回路终点用电器").toString();
//            String materials = stringObjectMap.get("回路导线选型").toString();
//            Map<String, Object> funtionCirut = new HashMap<>();
//            for (String startPoint : pointNameList) {
//                for (String endPoint : pointNameList) {
//                    Map<String, Object> bestMap = generalMethod.findTwoPointInfo(projectInfo, startPoint, endPoint, adjacencyMatrixGraph, false, elecFixedLocationLibrary, materials);
//                    funtionCirut.put(startPoint + "->" + endPoint, bestMap);
//                }
//            }
//            twoRsult.put(start + "&" + end, funtionCirut);
//        }
//        Map<String, Object> result = new HashMap<>();
//        result.put("oneRsult", oneRsult);
//        result.put("twoRsult", twoRsult);
//        return result;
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
//    public  String findNode(String appName, List<Map<String, String>> appPositions) {
//
//        for (Map<String, String> appPosition : appPositions) {
//            if (appPosition.get("用电器名称").equals(appName)) {
//                if (appPosition.get("用户更改后用电器位置名称") != null) {
//                    return appPosition.get("用户更改后用电器位置名称");
//                } else if (appPosition.get("用户更改后用电器位置名称") == null && appPosition.get("用电器固化位置点名称") != null) {
//                    return appPosition.get("用电器固化位置点名称");
//                } else if (appPosition.get("用户更改后用电器位置名称") == null && appPosition.get("用电器固化位置点名称") == null) {
//                    return "";
//                }
//            }
//        }
//        return "";
//    }
//
//    //    对交叉变化后每个样本进行计算找出当中最优的是个值
//    public  List<Map<String, Object>> findBest(List<Map<String, Object>> radomList, String name) {
////       找出当中的最大值最小值
//        double minCost = Double.parseDouble(((Map<String, Object>) radomList.get(0).get(name)).get("总成本").toString());
//        double maxCost = Double.parseDouble(((Map<String, Object>) radomList.get(0).get(name)).get("总成本").toString());
//        double minWeight = Double.parseDouble(((Map<String, Object>) radomList.get(0).get(name)).get("总重量").toString());
//        double maxWeight = Double.parseDouble(((Map<String, Object>) radomList.get(0).get(name)).get("总重量").toString());
//        double minLength = Double.parseDouble(((Map<String, Object>) radomList.get(0).get(name)).get("总长度").toString());
//        double maxLength = Double.parseDouble(((Map<String, Object>) radomList.get(0).get(name)).get("总长度").toString());
////        首先最大最小值
//        for (Map<String, Object> map : radomList) {
//            if (minCost > Double.parseDouble(((Map<String, Object>) map.get(name)).get("总成本").toString())) {
//                minCost = Double.parseDouble(((Map<String, Object>) map.get(name)).get("总成本").toString());
//            }
//            if (maxCost < Double.parseDouble(((Map<String, Object>) map.get(name)).get("总成本").toString())) {
//                maxCost = Double.parseDouble(((Map<String, Object>) map.get(name)).get("总成本").toString());
//            }
//            if (minWeight > Double.parseDouble(((Map<String, Object>) map.get(name)).get("总重量").toString())) {
//                minWeight = Double.parseDouble(((Map<String, Object>) map.get(name)).get("总重量").toString());
//            }
//            if (maxWeight < Double.parseDouble(((Map<String, Object>) map.get(name)).get("总重量").toString())) {
//                maxWeight = Double.parseDouble(((Map<String, Object>) map.get(name)).get("总重量").toString());
//            }
//
//            if (minLength > Double.parseDouble(((Map<String, Object>) map.get(name)).get("总长度").toString())) {
//                minLength = Double.parseDouble(((Map<String, Object>) map.get(name)).get("总长度").toString());
//            }
//            if (maxLength < Double.parseDouble(((Map<String, Object>) map.get(name)).get("总长度").toString())) {
//                maxLength = Double.parseDouble(((Map<String, Object>) map.get(name)).get("总长度").toString());
//            }
//        }
////        对每一个list 添加一个评分
//        for (Map<String, Object> map : radomList) {
//            double allCost = Double.parseDouble(((Map<String, Object>) map.get(name)).get("总成本").toString());
//            double weight = Double.parseDouble(((Map<String, Object>) map.get(name)).get("总重量").toString());
//            double length = Double.parseDouble(((Map<String, Object>) map.get(name)).get("总长度").toString());
//            double score = (allCost - minCost) / ((maxCost - minCost) + 0.0001) * 0.6 + (weight - minWeight) / ((maxWeight - minWeight) + 0.0001) * 0.3 + (length - minLength) / ((maxLength - minLength) + 0.0001) * 0.1;
//            map.put("score", score);
//        }
//        List<Map<String, Object>> score = findTopTenMinDoubleMaps(radomList, "score");
//        for (Map<String, Object> objectMap : score) {
//            objectMap.remove("score");
//        }
//        return score;
//    }
//
//
//    //    功能点对应的位置点进行交叉变异
//    public  List<List<String>> functionPointIntersect(List<List<String>> list) {
//        Random random = new Random();
//        List<List<String>> result = new ArrayList<>();
////        以一个点为例全部进行交叉遍历
//        for (int i = 0; i < list.size(); i++) {
//            List<String> firstList = list.get(i);
//            for (int j = 0; j < list.size(); j++) {
//                if (i != j) {
//                    List<String> comparisonList = list.get(j);
//                    for (int g = 0; g < firstList.size(); g++) {
//                        List<String> firstListCopy = new ArrayList<>(firstList);
//                        if (!firstList.get(g).equals(comparisonList.get(g))) {
//                            firstListCopy.set(g, comparisonList.get(g));
//                            result.add(firstListCopy);
//                        }
//                    }
//                }
//            }
//        }
////        以连续的两个点为例全部进行交叉遍历
//        for (int i = 0; i < list.size(); i++) {
//            List<String> firstList = list.get(i);
//            for (int j = 0; j < list.size(); j++) {
//                if (i != j) {
//                    List<String> comparisonList = list.get(j);
//                    for (int g = 0; g < firstList.size() - 1; g++) {
//                        List<String> firstListCopy = new ArrayList<>(firstList);
//                        if (!firstList.get(g).equals(comparisonList.get(g)) && !firstList.get(g + 1).equals(comparisonList.get(g + 1))) {
//                            firstListCopy.set(g, comparisonList.get(g));
//                            firstListCopy.set(g + 1, comparisonList.get(g + 1));
//                            result.add(firstListCopy);
//                        }
//                    }
//                }
//            }
//        }
//        return result;
//    }
//
//
//
//    public  List<List<String>> functionPointVariation(List<List<String>> list) {
//        Random random = new Random();
//        List<List<String>> result = new ArrayList<>();
////        对一个位置点进行变异
//        for (int i = 0; i < VariantNumber; i++) {
//            for (List<String> strings : list) {
//                List<String> copyList = new ArrayList<>(strings);
//                copyList.set(random.nextInt(copyList.size()), Integer.toString(random.nextInt(ControllerNumber) + 1));
//                result.add(copyList);
//            }
//        }
////        对两个位置点进行变异
//        for (int i = 0; i < VariantNumber; i++) {
//            for (List<String> strings : list) {
//                List<String> copyList = new ArrayList<>(strings);
//                copyList.set(random.nextInt(copyList.size()), Integer.toString(random.nextInt(ControllerNumber) + 1));
//                copyList.set(random.nextInt(copyList.size()), Integer.toString(random.nextInt(ControllerNumber) + 1));
//                result.add(copyList);
//            }
//        }
//        return result;
//    }
//
//
//    //    篮子对应的位置点名称交叉方法
//    public  List<List<String>> intersect(List<List<String>> list) {
//        List<List<String>> result = new ArrayList<>();
//        List<String> firstList = list.get(0);
//        for (int i = 1; i < list.size(); i++) {
//            List<String> comparisonList = list.get(i);
////           将第一个与第二个进行比较
//            for (int j = 0; j < firstList.size(); j++) {
//                List<String> firstListCopy = new ArrayList<>(firstList);
//                if (!firstList.get(j).equals(comparisonList.get(j))) {
//                    firstListCopy.set(j, comparisonList.get(j));
//                    result.add(firstListCopy);
//                }
//            }
//        }
//        return result;
//    }
//
//    //    篮子对应的位置点名称变种
//    public  List<List<String>> variant(List<List<String>> list, List<String> points) {
//        Random random = new Random();
//        List<List<String>> result = new ArrayList<>();
////        一个点进行变换
//        for (int i = 0; i < VariantNumber; i++) {
//
//            for (List<String> strings : list) {
//                for (int j = 0; j < strings.size(); j++) {
//                    List<String> stringsCopy = new ArrayList<>(strings);
//                    stringsCopy.set(j, points.get(random.nextInt(points.size())));
//                    result.add(stringsCopy);
//                }
//            }
////            随机改变点的个数(两个点起步)
//            for (int integer = 2; integer <= ControllerNumber; integer++) {
//                for (List<String> strings : list) {
//                    List<String> stringsCopy = new ArrayList<>(strings);
//                    for (int j = 0; j < integer; j++) {
//                        stringsCopy.set(random.nextInt(strings.size()), points.get(random.nextInt(points.size())));
//                    }
//                    result.add(stringsCopy);
//                }
//            }
//        }
//        return result;
//    }
//
//    public  List<Map<String, Object>> findTopTenMinDoubleMaps(List<Map<String, Object>> maps, String key) {
//        return maps.stream()
//                .sorted((m1, m2) -> {
//                    Double value1 = getDoubleValue(m1, key);
//                    Double value2 = getDoubleValue(m2, key);
//                    return value1.compareTo(value2);
//                })
//                .limit(TopNumber)
//                .collect(Collectors.toList());
//    }
//
//    private  Double getDoubleValue(Map<String, Object> map, String key) {
//        Object value = map.get(key);
//        if (value instanceof Double) {
//            return (Double) value;
//        } else {
//            return Double.MAX_VALUE;
//        }
//    }
//
//    //   寻找篮子和分配功能点所在的篮子
//    public  Map<String, Object> findBasket(List<String> functionPointList, List<String> pointNameList) {
//        Map<String, Object> map = new HashMap<>();
//        Random random = new Random();
////       分配篮子的位置
//        for (int i = 0; i < ControllerNumber; i++) {
//            Map<String, Object> basketMap = new HashMap<>();
//            basketMap.put("adress", pointNameList.get(random.nextInt(pointNameList.size())));
//            basketMap.put("functionPoint", new ArrayList<String>());
//            map.put("第" + (i + 1) + "位置点", basketMap);
//        }
////        分配功能点在哪一个篮子里面
//        for (int i = 0; i < functionPointList.size(); i++) {
//            int controllerQuantity = random.nextInt(ControllerNumber);
//            Map<String, Object> objectMap = (Map<String, Object>) map.get("第" + (controllerQuantity + 1) + "位置点");
//            List<String> list = (List<String>) objectMap.get("functionPoint");
//            list.add(functionPointList.get(i));
//            objectMap.put("functionPoint", list);
//        }
//        return map;
//    }
//
//    //    查找所有的功能点
//    public  Map<String, Object> funtionBlock(List<Map<String, Object>> mapList) {
//        Map<String, Object> resultMap = new HashMap<>();
////        功能点名称
//        Set<String> nameList = new HashSet<>();
////        存在一个功能点的回路
//        List<Map<String, Object>> oneloopInfoList = new ArrayList<>();
////        存在两个功能点的回路
//        List<Map<String, Object>> twoloopInfoList = new ArrayList<>();
//        for (Map<String, Object> map : mapList) {
//
//            if (map.get("回路起点用电器").toString().startsWith("<")) {
//                nameList.add(map.get("回路起点用电器").toString());
//            }
//            if (map.get("回路终点用电器").toString().startsWith("<")) {
//                nameList.add(map.get("回路终点用电器").toString());
//            }
//
//
//            if (map.get("回路起点用电器").toString().startsWith("<") && map.get("回路终点用电器").toString().startsWith("<")) {
//                twoloopInfoList.add(map);
//                continue;
//            }
//            if (map.get("回路起点用电器").toString().startsWith("<") || map.get("回路终点用电器").toString().startsWith("<")) {
//                oneloopInfoList.add(map);
//            }
//        }
//        Map<String, List> map = new HashMap<>();
//        //        找出功能点相关的回路
//        for (String name : nameList) {
//            for (Map<String, Object> objectMap : oneloopInfoList) {
//                if (objectMap.get("回路起点用电器").toString().equals(name) || objectMap.get("回路终点用电器").toString().equals(name)) {
//                    if (map.containsKey(name)) {
//                        map.get(name).add(objectMap);
//                    } else {
//                        List list = new ArrayList();
//                        list.add(objectMap);
//                        map.put(name, list);
//                    }
//                }
//            }
//        }
//        resultMap.put("oneloopInfoList", map);
//        resultMap.put("twoloopInfoList", twoloopInfoList);
//
//
//        return resultMap;
//    }
//
//    //    获取所有的端点信息
//    public  List<String> findAllPoints(List<Map<String, Object>> mapList) {
//        Set<String> set = new HashSet<>();
//        for (Map<String, Object> objectMap : mapList) {
//            set.add(objectMap.get("端点名称").toString());
//        }
//        return set.stream().collect(Collectors.toList());
//    }
//
//
//    //    判断一个List<String>是否在List<List<String>>中
//    public  boolean containsList(List<List<String>> lists, List<String> targetList) {
//        for (List<String> list : lists) {
//            if (list.equals(targetList)) {
//                return true;
//            }
//        }
//        return false;
//    }
//
//}
