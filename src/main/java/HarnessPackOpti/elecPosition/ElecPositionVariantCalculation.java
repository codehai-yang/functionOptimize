package HarnessPackOpti.elecPosition;


import HarnessPackOpti.Algorithm.GenerateTopoMatrix;

import HarnessPackOpti.InfoRead.ReadWireInfoLibrary;
import HarnessPackOpti.JsonToMap;
import HarnessPackOpti.directlyInterfaces.ProjectCircuitInfoOutput;
import HarnessPackOpti.topoOptimize.OptimizeStopStatusStore;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.io.*;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.util.*;
import java.util.stream.Collectors;

public class ElecPositionVariantCalculation {
    //    top20
    public static Integer TopNumber = 0;
    public static Integer PointNumber = 0;
    //    初始样本最少为多少
    public static final Integer LessRandomSamleNumber = 100;
    //    仓库
    public static List<List<String>> WareHouse = new ArrayList<>();
    //    自动补全的次数
    public static Integer AutoComplete = 30;
    //    每次迭代最优的成本
    public static Map<String, Double> BestCost = new HashMap<>();
    //    最优样本重复次数
    public static Integer BestRepetitionNumber = 0;
    //    迭代重复的次数限值
    public static Integer IterationRestrictNumber = 20;
    //    初代样本量
    public static Integer InitialSampleNumber = 50;


    private final OptimizeStopStatusStore optimizeStopStatusStore;

    public ElecPositionVariantCalculation() {
        this.optimizeStopStatusStore = OptimizeStopStatusStore.getInstance(); // 使用Store的单例实例
    }

    //    当前方案的id
    private static String CaseId = null;
    private static String TopoId = null;
    private static String optimizeRecordId = null;

    public static void main(String[] args) throws Exception {
        File file = new File("data/DataCoopWithEB/elec/1206.txt");
        String jsonContent = new String(Files.readAllBytes(file.toPath()));//将文件中内容转为字符串
        ElecPositionVariantCalculation elecPositionVariantCalculation = new ElecPositionVariantCalculation();
        elecPositionVariantCalculation.ElecPositionVariantCalculation(jsonContent);
    }

    public String ElecPositionVariantCalculation(String jsonContent) throws Exception {
        JsonToMap jsonToMap = new JsonToMap();
        ObjectMapper objectMapper = new ObjectMapper();
        Map<String, Object> initmapFile = jsonToMap.TransJsonToMap(jsonContent);
        List<Map<String, Object>> appPositions = (List<Map<String, Object>>) initmapFile.get("appPositions");
        List<Map<String, Object>> edges = (List<Map<String, Object>>) initmapFile.get("edges");
        List<Map<String, Object>> loopInfos = (List<Map<String, Object>>) initmapFile.get("loopInfos");
        Map<String, Object> caseInfo = (Map<String, Object>) initmapFile.get("caseInfo");
        Map<String, Object> topoInfo = (Map<String, Object>) initmapFile.get("topoInfo");
        Map<String, Object> optimizeRecord = (Map<String, Object>) initmapFile.get("optimizeRecord");
        CaseId = caseInfo.get("id").toString();
        TopoId = topoInfo.get("id").toString();
        optimizeRecordId = optimizeRecord.get("id").toString();
        optimizeStopStatusStore.setKey(optimizeRecordId);
//        读取excel中的导线成本
        ReadWireInfoLibrary readWireInfoLibrary = new ReadWireInfoLibrary();
        Map<String, Map<String, String>> elecFixedLocationLibrary = readWireInfoLibrary.getElecFixedLocationLibrary();

//       主要是为了获得当前打断状况下  可用的位置点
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
        TopNumber=allPoint.size();
        PointNumber=allPoint.size();

//        首先找出当中位置不固定的用电器
        Map<String, List<String>> elecChangeablePosition = new HashMap<>();
        for (Map<String, Object> appPosition : appPositions) {
            if ( appPosition.get("changeAddressStatus").toString().equals("1")) {
                String appName = appPosition.get("appName").toString();
                List<String> list = (List<String>) appPosition.get("changeAddress");
                list.retainAll(allPoint);
                elecChangeablePosition.put(appName, list);
            }else if (appPosition.get("changeAddressStatus").toString().equals("2")){
                String appName = appPosition.get("appName").toString();
                elecChangeablePosition.put(appName, allPoint);
            }
        }
        Set<String> elecChangeablePositionSet = new HashSet<>(elecChangeablePosition.keySet());

//        计算每个用电器在所有点的成本计算
       List<Map<String, Object>> elecInAllAddress = new ArrayList<>();
        for (String s : elecChangeablePositionSet) {
            if (optimizeStopStatusStore.get(optimizeRecordId) == false) {
                return objectMapper.writeValueAsString(elecInAllAddress);
            }
            Map<String, Object> elecInAllAddressDetail=new HashMap<>();
            Map<String, Object> mapFile = deepCopy(initmapFile);
            List<Map<String, Object>> best = findOneGroup(mapFile, s, allPoint, "0");
            elecInAllAddressDetail.put("group", s);
            elecInAllAddressDetail.put("detail", best);
            elecInAllAddress.add(elecInAllAddressDetail);
        }

        if (optimizeStopStatusStore.get(optimizeRecordId) == false) {
            return objectMapper.writeValueAsString(elecInAllAddress);
        }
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

//        int possibilityNumber = 0;
//        for (List<String> group : lists) {
//            int currentPossibility = 1;
//            for (String s : group) {
//                currentPossibility *= elecChangeablePosition.get(s).size();
//            }
//            possibilityNumber += currentPossibility;
//        }
        List<Map<String, Object>> bestList = new ArrayList<>();
        ElecWriterToCSV writerToCSV = new ElecWriterToCSV();
//        针对不同的阈值进行一个计算
        for (List<String> list : lists) {

            if (optimizeStopStatusStore.get(optimizeRecordId) == false) {
                break;
            }
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < list.size(); i++) {
                sb.append(list.get(i));
                if (i < list.size() - 1) {
                    sb.append("&");
                }
            }
            String result = sb.toString();
            Map<String, Object> mapFile = new HashMap<>(initmapFile);
            Map<String,Object> groupResult=new HashMap<>();

//            对分组的进行一个计算   当这个组厘米那只有一个点的时候 直接计算     当数量达到一个量级进行一个迭代计算
            if (list.size() == 1) {
                List<Map<String, Object>> best=new ArrayList<>();
                for (Map<String, Object> inAllAddress : elecInAllAddress) {
                    if (inAllAddress.get("group").equals(list.get(0))) {
                        List<Map<String, Object>> detail = (List<Map<String, Object>>) inAllAddress.get("detail");
                        for (Map<String, Object> map : detail) {
                            Map<String, Object> elecOptimizeResult = (Map<String, Object>) map.get("elecOptimizeResult");
                            Map<String, String> address = (Map<String, String>) elecOptimizeResult.get("address");
                            List<String> addressList = address.keySet().stream().collect(Collectors.toList());
                            String addressName = address.get(addressList.get(0));
                            if (elecChangeablePosition.get(result).contains(addressName)){
                                best.add(map);
                            }
                        }
                    }
                }
                groupResult.put("group",  result);
                groupResult.put("detail", best);
                bestList.add(groupResult);
                writerToCSV.writeToExcel(best, result);
            } else {
//               计算一共可能存在多少可能性
                int currentPossibility = 1;
                for (String s : list) {
                    currentPossibility *= elecChangeablePosition.get(s).size();
                }
                if (currentPossibility < 100) {
                    List<Map<String, Object>> moreGroup = findMoreGroup(mapFile, elecChangeablePosition, list);
                    groupResult.put("group",  result);
                    groupResult.put("detail", moreGroup);
                    bestList.add(groupResult);
                    writerToCSV.writeToExcel(moreGroup, result);
                } else {
                    List<Map<String, Object>> optimizeList = optimizeIteration(mapFile, elecChangeablePosition, list);
                    groupResult.put("group",  result);
                    groupResult.put("detail", optimizeList);
                    bestList.add(groupResult);
                }
            }
            WareHouse = new ArrayList<>();
            BestCost = new HashMap<>();
            BestRepetitionNumber = 0;
        }

        Set<String> groupSet=new HashSet<>();
        for (Map<String, Object> map : bestList) {
            String group = map.get("group").toString();
            groupSet.add(group);
        }
        for (Map<String, Object> inAllAddress : elecInAllAddress) {
            String group = inAllAddress.get("group").toString();
            if (!groupSet.contains(group)){
                bestList.add(inAllAddress);
            }
        }




        String json = objectMapper.writeValueAsString(bestList);
        System.out.println(json);
        return json;
    }

    //    当数量大到一定程度 进行优化
    public List<Map<String, Object>> optimizeIteration(Map<String, Object> initMapFile,
                                                       Map<String, List<String>> elecChangeablePosition,
                                                       List<String> electricalList) throws Exception {
        List<Map<String, Object>> appPositions = (List<Map<String, Object>>) initMapFile.get("appPositions");
        ElecWriterToCSV writerToCSV = new ElecWriterToCSV();
        List<Map<String, Object>> result = new ArrayList<>();
        ProjectCircuitInfoOutput projectCircuitInfoOutput = new ProjectCircuitInfoOutput();
        ObjectMapper objectMapper = new ObjectMapper();
        JsonToMap jsonToMap = new JsonToMap();
//       首先对里面的每一个用电器的位置进行一个处理机 当用电器的可变数量在10以内最多取前五    用电器的位置在10-20之间取前10 用电器的位置在20-30之间取前15  用电器的位置在30以上取前百分之四十
        Map<String, List<String>> newElecChangeablePosition =new HashMap<>();
//        重新划定用电器可变的位置点
        for (String s : electricalList) {
            if (optimizeStopStatusStore.get(optimizeRecordId) == false) {
               return  null;
            }
            Map<String, Object> deepCopyMap = deepCopy(initMapFile);
            System.out.println(s);
            List<String> list = elecChangeablePosition.get(s);
            if (list.size() < 5) {
                newElecChangeablePosition.put(s, list);
            } else if (list.size() >= 5 && list.size() <= 10) {
                TopNumber = 5;
                List<Map<String, Object>> bestOneGroup = findOneGroup(deepCopyMap, s, elecChangeablePosition.get(s), "1");
                List<String> address = new ArrayList<>();
                for (Map<String, Object> bestOnemap : bestOneGroup) {
                    Map<String, Object> map = (Map<String, Object>) bestOnemap.get("elecOptimizeResult");
                    Map<String, String> map1 = (Map<String, String>) map.get("address");
                    address.add(map1.get(s));
                }
                newElecChangeablePosition.put(s, address);
            } else if (list.size() > 10 && list.size() <= 20) {
                TopNumber = 10;
                List<Map<String, Object>> bestOneGroup = findOneGroup(deepCopyMap, s, elecChangeablePosition.get(s), "1");
                List<String> address = new ArrayList<>();
                for (Map<String, Object> bestOnemap : bestOneGroup) {
                    Map<String, Object> map = (Map<String, Object>) bestOnemap.get("elecOptimizeResult");
                    Map<String, String> map1 = (Map<String, String>) map.get("address");
                    address.add(map1.get(s));
                }
                newElecChangeablePosition.put(s, address);
            } else if (list.size() > 20 && list.size() <= 30) {
                TopNumber = 15;
                List<Map<String, Object>> bestOneGroup = findOneGroup(deepCopyMap, s, elecChangeablePosition.get(s), "1");
                List<String> address = new ArrayList<>();
                for (Map<String, Object> bestOnemap : bestOneGroup) {
                    Map<String, Object> map = (Map<String, Object>) bestOnemap.get("elecOptimizeResult");
                    Map<String, String> map1 = (Map<String, String>) map.get("address");
                    address.add(map1.get(s));
                }
                newElecChangeablePosition.put(s, address);
            } else {
                TopNumber = list.size() * 40 / 100;
                List<Map<String, Object>> bestOneGroup =findOneGroup(deepCopyMap, s, elecChangeablePosition.get(s), "1");
                List<String> address = new ArrayList<>();
                for (Map<String, Object> bestOnemap : bestOneGroup) {
                    Map<String, Object> map = (Map<String, Object>) bestOnemap.get("elecOptimizeResult");
                    Map<String, String> map1 = (Map<String, String>) map.get("address");
                    address.add(map1.get(s));
                }
                newElecChangeablePosition.put(s, address);
            }
        }
        TopNumber=10;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < electricalList.size(); i++) {
            sb.append(electricalList.get(i));
            if (i < electricalList.size() - 1) {
                sb.append("&");
            }
        }
        String resultElectrical = sb.toString();
//        计算处理处理后的样本数量
        long possibilityNumber = 1;
        for (String name : newElecChangeablePosition.keySet()) {
            possibilityNumber = possibilityNumber*newElecChangeablePosition.get(name).size();
        }
        Map<String, Object> mapFile =deepCopy(initMapFile);
//        当前的可能性与初代样本数量进行一个比较：   初代样本*10   是否大于possibilityNumber   大于直接进行计算      小于则进行一个优化
        if (possibilityNumber < InitialSampleNumber*10){
            List<Map<String, Object>> bestList = findMoreGroup(mapFile, newElecChangeablePosition, newElecChangeablePosition.keySet().stream().collect(Collectors.toList()));
            writerToCSV.writeToExcel(bestList, resultElectrical);
            return bestList;
        }

//        按照新的位置点随机生成一批样本
        List<List<String>> possibilityLists = initialOptimize(newElecChangeablePosition, electricalList);
        WareHouse.addAll(possibilityLists);
//        找出这些可变用电器的相关回路
        List<Map<String, Object>> loopInfos = (List<Map<String, Object>>) mapFile.get("loopInfos");
        List<Map<String, Object>> correlationLoopInfos = new ArrayList<>();
        List<String> correlationId = new ArrayList<>();
        for (Map<String, Object> loopInfo : loopInfos) {
            String startApp = loopInfo.get("startApp").toString();
            String endApp = loopInfo.get("endApp").toString();
            if (!(startApp.startsWith("[") || endApp.startsWith("[")) && (newElecChangeablePosition.containsKey(startApp) || newElecChangeablePosition.containsKey(endApp))) {
                correlationLoopInfos.add(loopInfo);
                correlationId.add(loopInfo.get("id").toString());
            }
        }

        mapFile.put("loopInfos", correlationLoopInfos);

        String baseJson = projectCircuitInfoOutput.projectCircuitInfoOutput(objectMapper.writeValueAsString(mapFile));
        Map<String, Object> baseCalculateMap = jsonToMap.TransJsonToMap(baseJson);
        Map<String, Object> baseProjectCircuitInfo = (Map<String, Object>) baseCalculateMap.get("projectCircuitInfo");
        baseCalculateMap.put("topoId", TopoId);
        baseCalculateMap.put("caseId", CaseId);
        double baseCost = (Double) baseProjectCircuitInfo.get("总成本");
        double baseWeight = (Double) baseProjectCircuitInfo.get("回路总重量");
        double baseLength = (Double) baseProjectCircuitInfo.get("回路总长度");
        Map<String, Double> baseCostMap = new HashMap<>();
        baseCostMap.put("总成本", baseCost);
        baseCostMap.put("总重量", baseWeight);
        baseCostMap.put("总长度", baseLength);
        Map<String, String> baaseAddress = new HashMap<>();
        for (String s : electricalList) {
            baaseAddress.put(s, findNode(s, appPositions));
        }
        Map<String, Object> baseMap = new HashMap<>();
        baseMap.put("成本", baseCostMap);
        baseMap.put("address", baaseAddress);
        baseMap.put("number", "base");
        baseCalculateMap.put("elecOptimizeResult", baseMap);
        result.add(baseCalculateMap);
//        计算在当前的方案下面筛选出来的回路成本:直接将要的回路放在里面   替换位置点的信息
        List<Map<String, Object>> findBest = compute(possibilityLists, mapFile, electricalList, "0");
        result.addAll(findBest);
        writerToCSV.writeToExcel(result, resultElectrical);
//        开始进行一个迭代
        int hybridizationNumber = 1;
        while (true) {
            if (optimizeStopStatusStore.get(optimizeRecordId) == false) {
                return result;
            }
            System.out.println("第" + hybridizationNumber + "次迭代");
            findBest = hybridization(findBest, mapFile, electricalList, newElecChangeablePosition, hybridizationNumber);
            result = findBest;
            writerToCSV.writeToExcel(result, resultElectrical);
            if (hybridizationNumber == 1) {
                Map<String, Object> map = (Map<String, Object>) findBest.get(0).get("elecOptimizeResult");
                Map<String, Object> cost = (Map<String, Object>) map.get("成本");
                double costTotal = Double.parseDouble(cost.get("总成本").toString());
                double costLenth = Double.parseDouble(cost.get("总长度").toString());
                double costWeight = Double.parseDouble(cost.get("总重量").toString());
                BestCost.put("总成本", costTotal);
                BestCost.put("总长度", costLenth);
                BestCost.put("总重量", costWeight);
            } else {
                Map<String, Object> map = (Map<String, Object>) findBest.get(0).get("elecOptimizeResult");
                Map<String, Object> cost = (Map<String, Object>) map.get("成本");
                double costTotal = Double.parseDouble(cost.get("总成本").toString());
                double costLenth = Double.parseDouble(cost.get("总长度").toString());
                double costWeight = Double.parseDouble(cost.get("总重量").toString());
//            当前最优解中的长度判断当前的成本、长度、重量是都一样
                if (Math.abs(BestCost.get("总成本") - costTotal) < 0.000001
                        && Math.abs(BestCost.get("总长度") - costLenth) < 0.000001
                        && Math.abs(BestCost.get("总重量") - costWeight) < 0.000001) {
                    BestRepetitionNumber = BestRepetitionNumber + 1;
                } else {
                    BestRepetitionNumber = 0;
                    BestCost.put("总成本", costTotal);
                    BestCost.put("总长度", costLenth);
                    BestCost.put("总重量", costWeight);
                }
            }
            if (BestRepetitionNumber == IterationRestrictNumber) {
                break;
            }
            hybridizationNumber++;
        }
        return result;
    }

    //    迭代的方案
    public List<Map<String, Object>> hybridization(List<Map<String, Object>> compute,
                                                   Map<String, Object> initMapFile,
                                                   List<String> electricalList,
                                                   Map<String, List<String>> newElecChangeablePosition,
                                                   int hybridizationNumber) throws Exception {


//        首先提取出中每一个用电器对应的位置
        List<List<String>> electricalAddressList = new ArrayList<>();
        for (Map<String, Object> computeMap : compute) {
            Map<String, Object> map = (Map<String, Object>) computeMap.get("elecOptimizeResult");
            List<String> electricalAddress = new ArrayList<>();
            Map<String, String> address = (Map<String, String>) map.get("address");
            for (String s : electricalList) {
                electricalAddress.add(address.get(s));
            }
            electricalAddressList.add(electricalAddress);
        }

        if (optimizeStopStatusStore.get(optimizeRecordId) == false) {
            return null;
        }
//        首先进行交叉   计算出所有的可能性，在交叉的基础上面进行一个变异
        List<List<String>> intersect = intersect(electricalAddressList);
        WareHouse.addAll(intersect);
        intersect.addAll(electricalAddressList);
        intersect = intersect.stream().distinct().collect(Collectors.toList());

        if (optimizeStopStatusStore.get(optimizeRecordId) == false) {
            return null;
        }

        List<List<String>> allPossibilityLists = new ArrayList<>();
        allPossibilityLists.addAll(intersect);
        int IterationNumber = 1;
        while (allPossibilityLists.size() < InitialSampleNumber && IterationNumber < AutoComplete) {
            if (optimizeStopStatusStore.get(optimizeRecordId) == false) {
                return null;
            }
            List<List<String>> variation = variation(intersect, electricalList, newElecChangeablePosition);
            allPossibilityLists.addAll(variation);
            allPossibilityLists = allPossibilityLists.stream().distinct().collect(Collectors.toList());
            IterationNumber++;
        }
        System.out.println("最终方案数量：" + allPossibilityLists.size());
        Map<String, Object> mapFile=new HashMap<>(initMapFile);
        List<Map<String, Object>> hybridizationcompute = compute(allPossibilityLists, mapFile, electricalList, String.valueOf(hybridizationNumber));
        return hybridizationcompute;
    }

    public List<List<String>> variation(List<List<String>> electricalAddressList, List<String> points, Map<String, List<String>> newElecChangeablePosition) {
        Random random = new Random();
        List<List<String>> result = new ArrayList<>();
        for (List<String> list : electricalAddressList) {
            for (String s : points) {
                List<String> address = newElecChangeablePosition.get(s);
                List<String> collect = list.stream().collect(Collectors.toList());
                collect.set(points.indexOf(s), address.get(random.nextInt(address.size())));
                if (!containsList(collect, result) && !containsList(collect, WareHouse)) {
                    result.add(collect);
                }
            }
        }
        return result;
    }

    //    交叉方法
    public List<List<String>> intersect(List<List<String>> list) {
        List<List<String>> result = new ArrayList<>();
        for (int i = 0; i < list.size(); i++) {
            List<String> firstList = list.get(i);
            for (int j = 0; j < list.size(); j++) {
                if (i != j) {
                    List<String> comparisonList = list.get(j);
                    for (int g = 0; g < firstList.size(); g++) {
                        List<String> firstListCopy = new ArrayList<>(firstList);
                        if (!firstList.get(g).equals(comparisonList.get(g))) {
                            firstListCopy.set(g, comparisonList.get(g));
                            if (!containsList(firstListCopy, result) && !containsList(firstListCopy, WareHouse)) {
                                result.add(firstListCopy);
                            }
                        }
                    }
                }
            }
        }
        return result;
    }

    //    根据给定的位置进行计算 取前面最优的几个
    public List<Map<String, Object>> compute(List<List<String>> lists, Map<String, Object> initMapFile, List<String> electricalList, String number) throws Exception {
        List<Map<String, Object>> result = new ArrayList<>();
        List<Map<String, Object>> appPositions = (List<Map<String, Object>>) initMapFile.get("appPositions");
        ProjectCircuitInfoOutput projectCircuitInfoOutput = new ProjectCircuitInfoOutput();
        ObjectMapper objectMapper = new ObjectMapper();
        JsonToMap jsonToMap = new JsonToMap();



        String baseJson = projectCircuitInfoOutput.projectCircuitInfoOutput(objectMapper.writeValueAsString(initMapFile));
        Map<String, Object> baseCalculateMap = jsonToMap.TransJsonToMap(baseJson);
        Map<String, Object> baseProjectCircuitInfo = (Map<String, Object>) baseCalculateMap.get("projectCircuitInfo");
        baseCalculateMap.put("topoId", TopoId);
        baseCalculateMap.put("caseId", CaseId);
        double baseCost = (Double) baseProjectCircuitInfo.get("总成本");
        double baseWeight = (Double) baseProjectCircuitInfo.get("回路总重量");
        double baseLength = (Double) baseProjectCircuitInfo.get("回路总长度");

        System.out.println("lists:" + lists.size() + "个方案");
        int numbber=1;
        for (List<String> list : lists) {
            Map<String, Object> mapFile = deepCopy(initMapFile);
            System.out.println("第" + numbber + "个方案");
            numbber++;
            if (optimizeStopStatusStore.get(optimizeRecordId) == false) {
                break;
            }
            Map<String, Object> map = new HashMap<>();
            List<Map<String, Object>> copyAppPositions =(List<Map<String, Object>>) mapFile.get("appPositions");
            for (String s : electricalList) {
                for (Map<String, Object> copyAppPosition : copyAppPositions) {
                    if (copyAppPosition.get("appName").toString().equals(s)) {
                        copyAppPosition.put("unregularPointName", list.get(electricalList.indexOf(s)));
                        continue;
                    }
                }
            }
            mapFile.put("appPositions", copyAppPositions);
            String json = projectCircuitInfoOutput.projectCircuitInfoOutput(objectMapper.writeValueAsString(mapFile));
            Map<String, Object> calculatemap = jsonToMap.TransJsonToMap(json);
            Map<String, Double> cost = new HashMap<>();
            Map<String, Object> projectCircuitInfo = (Map<String, Object>) calculatemap.get("projectCircuitInfo");
            calculatemap.put("topoId", TopoId);
            calculatemap.put("caseId", CaseId);
            cost.put("总成本", (Double) projectCircuitInfo.get("总成本") - baseCost);
            cost.put("总重量", (Double) projectCircuitInfo.get("回路总重量") - baseWeight);
            cost.put("总长度", (Double) projectCircuitInfo.get("回路总长度") - baseLength);
            map.put("成本", cost);
            Map<String, String> address = new HashMap<>();
            for (String s : electricalList) {
                address.put(s, list.get(electricalList.indexOf(s)));
            }
            map.put("address", address);
            map.put("number", number);
            calculatemap.put("成本", cost);
            calculatemap.put("elecOptimizeResult", map);
            result.add(calculatemap);
        }
        return findBest(result, "成本");
    }

    public List<List<String>> initialOptimize(Map<String, List<String>> newElecChangeablePosition, List<String> electricalList) {
        Random random = new Random();
        List<List<String>> result = new ArrayList<>();
        while (result.size() < LessRandomSamleNumber) {
            List<String> caseList = new ArrayList<>();
            for (String s : electricalList) {
                List<String> list = newElecChangeablePosition.get(s);
                caseList.add(list.get(random.nextInt(list.size())));
            }
            if (!containsList(caseList, result) && !containsList(caseList, WareHouse)) {
                result.add(caseList);
            }
        }
        return result;
    }

    /**
     * @Description: 当一个用电器的时候  找到他像关联的回路然后进行一个计算并且返回最优的一个结果
     * @input: mapFile
     * @input: name    用电器名称
     * @input: list     用电器可能存在的位置点
     * @input: number   number   迭代
     * @inputExample:
     * @Return:
     */
    public List<Map<String, Object>> findOneGroup(Map<String, Object> mapFile, String name, List<String> list, String number) throws Exception {

        List<Map<String, Object>> loopInfos = (List<Map<String, Object>>) mapFile.get("loopInfos");
        List<Map<String, Object>> appPositions = (List<Map<String, Object>>) mapFile.get("appPositions");
        ProjectCircuitInfoOutput projectCircuitInfoOutput = new ProjectCircuitInfoOutput();
        ObjectMapper objectMapper = new ObjectMapper();
        JsonToMap jsonToMap = new JsonToMap();


//        找到他相关的回路
        List<Map<String, Object>> correlationLoopInfos = new ArrayList<>();
        List<String> correlationId = new ArrayList<>();
        for (Map<String, Object> loopInfo : loopInfos) {
            String startApp = loopInfo.get("startApp").toString();
            String endApp = loopInfo.get("endApp").toString();
            if (!(startApp.startsWith("[") && endApp.startsWith("[")) && (startApp.equals(name) || endApp.equals(name))) {
                correlationLoopInfos.add(loopInfo);
                correlationId.add(loopInfo.get("id").toString());
            }
        }
        List<Map<String, Object>> recordsList = new ArrayList<>();
//        首先计算出当前方案的成本重量长度
        mapFile.put("loopInfos", correlationLoopInfos);
        String baseJson = projectCircuitInfoOutput.projectCircuitInfoOutput(objectMapper.writeValueAsString(mapFile));
        Map<String, Object> baseCalculateMap = jsonToMap.TransJsonToMap(baseJson);
        Map<String, Object> baseProjectCircuitInfo = (Map<String, Object>) baseCalculateMap.get("projectCircuitInfo");
        baseCalculateMap.put("topoId", TopoId);
        baseCalculateMap.put("caseId", CaseId);
        double baseCost = (Double) baseProjectCircuitInfo.get("总成本");
        double baseWeight = (Double) baseProjectCircuitInfo.get("回路总重量");
        double baseLength = (Double) baseProjectCircuitInfo.get("回路总长度");
        Map<String, Double> baseCostMap = new HashMap<>();
        baseCostMap.put("总成本", baseCost);
        baseCostMap.put("总重量", baseWeight);
        baseCostMap.put("总长度", baseLength);
        Map<String, String> baaseAddress = new HashMap<>();
        baaseAddress.put(name, findNode(name, appPositions));
        Map<String, Object> baseMap = new HashMap<>();
        baseMap.put("成本", baseCostMap);
        baseMap.put("address", baaseAddress);
        baseMap.put("number", "base");
        baseCalculateMap.put("elecOptimizeResult", baseMap);
        recordsList.add(baseCalculateMap);
        List<Map<String, Object>> allArrangementList = new ArrayList<>();
        for (String s : list) {
            Map<String, Object> map = new HashMap<>();
            for (Map<String, Object> appPosition : appPositions) {
                if (appPosition.get("appName").toString().equals(name)) {
                    appPosition.put("unregularPointName", s);
                }
            }
            String json = projectCircuitInfoOutput.projectCircuitInfoOutput(objectMapper.writeValueAsString(mapFile));
            Map<String, Object> calculatemap = jsonToMap.TransJsonToMap(json);
            Map<String, Double> cost = new HashMap<>();
            Map<String, Object> projectCircuitInfo = (Map<String, Object>) calculatemap.get("projectCircuitInfo");
            calculatemap.put("topoId", TopoId);
            calculatemap.put("caseId", CaseId);
            cost.put("总成本", (Double) projectCircuitInfo.get("总成本") - baseCost);
            cost.put("总重量", (Double) projectCircuitInfo.get("回路总重量") - baseWeight);
            cost.put("总长度", (Double) projectCircuitInfo.get("回路总长度") - baseLength);

            Map<String, String> address = new HashMap<>();
            address.put(name, s);
            map.put("成本", cost);
            map.put("address", address);
            map.put("number", number);
            calculatemap.put("elecOptimizeResult", map);
            calculatemap.put("成本", cost);
            allArrangementList.add(calculatemap);
        }
        List<Map<String, Object>> cost = findBest(allArrangementList, "成本");
        recordsList.addAll(cost);
        return recordsList;
    }


    //    当组里面不止一个同电器，但是可变
    public List<Map<String, Object>> findMoreGroup(Map<String, Object> initmapFile, Map<String, List<String>> elecChangeablePosition, List<String> electricalList) throws Exception {
        ProjectCircuitInfoOutput projectCircuitInfoOutput = new ProjectCircuitInfoOutput();
        ObjectMapper objectMapper = new ObjectMapper();
        JsonToMap jsonToMap = new JsonToMap();
        List<Map<String, Object>> result = new ArrayList<>();
        // 找出所有用电器存在的位置并进行排列
        List<List<String>> allArrangements = new ArrayList<>();
        // 用于存储当前排列
        List<String> currentArrangement = new ArrayList<>();
        // 递归生成所有排列
        arrange(electricalList, elecChangeablePosition, 0, currentArrangement, allArrangements);
//        计算每个方案的结果
        List<Map<String, Object>> loopInfos = (List<Map<String, Object>>) initmapFile.get("loopInfos");
        List<Map<String, Object>> appPositions = (List<Map<String, Object>>) initmapFile.get("appPositions");

        //        找出这些可变用电器的相关回路
        List<Map<String, Object>> correlationLoopInfos = new ArrayList<>();
        List<String> correlationId = new ArrayList<>();
        for (Map<String, Object> loopInfo : loopInfos) {
            String startApp = loopInfo.get("startApp").toString();
            String endApp = loopInfo.get("endApp").toString();
            if (!(startApp.startsWith("[") || endApp.startsWith("[")) && (elecChangeablePosition.containsKey(startApp) || elecChangeablePosition.containsKey(endApp))) {
                correlationLoopInfos.add(loopInfo);
                correlationId.add(loopInfo.get("id").toString());
            }
        }
        Map<String, Object> mapFile = deepCopy(initmapFile);
        mapFile.put("loopInfos", correlationLoopInfos);

        String baseJson = projectCircuitInfoOutput.projectCircuitInfoOutput(objectMapper.writeValueAsString(mapFile));
        Map<String, Object> baseCalculateMap = jsonToMap.TransJsonToMap(baseJson);
        Map<String, Object> baseProjectCircuitInfo = (Map<String, Object>) baseCalculateMap.get("projectCircuitInfo");
        baseCalculateMap.put("topoId", TopoId);
        baseCalculateMap.put("caseId", CaseId);
        double baseCost = (Double) baseProjectCircuitInfo.get("总成本");
        double baseWeight = (Double) baseProjectCircuitInfo.get("回路总重量");
        double baseLength = (Double) baseProjectCircuitInfo.get("回路总长度");

        Map<String, Double> baseCostMap = new HashMap<>();
        baseCostMap.put("总成本", baseCost);
        baseCostMap.put("总重量", baseWeight);
        baseCostMap.put("总长度", baseLength);
        Map<String, String> baaseAddress = new HashMap<>();
        for (String s : electricalList) {
            baaseAddress.put(s, findNode(s, appPositions));
        }
        Map<String, Object> baseMap = new HashMap<>();
        baseMap.put("成本", baseCostMap);
        baseMap.put("address", baaseAddress);
        baseMap.put("number", "base");
        baseCalculateMap.put("elecOptimizeResult", baseMap);
        result.add(baseCalculateMap);


        System.out.println(allArrangements.size());
        int i = 0;


        List<Map<String, Object>> allArrangementList = new ArrayList<>();
        for (List<String> allArrangement : allArrangements) {
            if (optimizeStopStatusStore.get(optimizeRecordId) == false) {
                break;
            }

            System.out.println(i++);
            Map<String, Object> map = new HashMap<>();
            List<Map<String, Object>> copyAppPositions =(List<Map<String, Object>>) mapFile.get("appPositions");
            for (String s : electricalList) {
                for (Map<String, Object> copyAppPosition : copyAppPositions) {
                    if (copyAppPosition.get("appName").toString().equals(s)) {
                        copyAppPosition.put("unregularPointName", allArrangement.get(electricalList.indexOf(s)));
                        continue;
                    }
                }
            }
            mapFile.put("appPositions", copyAppPositions);
            String json = projectCircuitInfoOutput.projectCircuitInfoOutput(objectMapper.writeValueAsString(mapFile));
            Map<String, Object> calculatemap = jsonToMap.TransJsonToMap(json);
            Map<String, Double> cost = new HashMap<>();
            Map<String, Object> projectCircuitInfo = (Map<String, Object>) calculatemap.get("projectCircuitInfo");
            calculatemap.put("topoId", TopoId);
            calculatemap.put("caseId", CaseId);
            cost.put("总成本", (Double) projectCircuitInfo.get("总成本") - baseCost);
            cost.put("总重量", (Double) projectCircuitInfo.get("回路总重量") - baseWeight);
            cost.put("总长度", (Double) projectCircuitInfo.get("回路总长度") - baseLength);
            Map<String, String> address = new HashMap<>();
            for (String s : electricalList) {
                address.put(s, allArrangement.get(electricalList.indexOf(s)));
            }
            map.put("address", address);
            map.put("number", "0");
            map.put("成本", cost);
            calculatemap.put("elecOptimizeResult", map);
            calculatemap.put("成本", cost);
            allArrangementList.add(calculatemap);
        }
        List<Map<String, Object>> cost = findBest(allArrangementList, "成本");
        result.addAll(cost);
        return result;
    }

    //    当组里面只有一个用电器的时候
    public List<Map<String, Object>> findBestOneGroup(Map<String, Object> mapFile, String name, Map<String, List<String>> elecChangeablePosition) throws Exception {
        List<String> list = elecChangeablePosition.get(name);
        List<Map<String, Object>> appPositions = (List<Map<String, Object>>) mapFile.get("appPositions");


        ProjectCircuitInfoOutput projectCircuitInfoOutput = new ProjectCircuitInfoOutput();
        ObjectMapper objectMapper = new ObjectMapper();
        JsonToMap jsonToMap = new JsonToMap();
        List<Map<String, Object>> recordsList = new ArrayList<>();
        System.out.println("list.size()"+list.size());
        int i = 0;
        for (String s : list) {
            System.out.println(i++);
            Map<String, Object> map = new HashMap<>();
            for (Map<String, Object> appPosition : appPositions) {
                if (appPosition.get("appName").toString().equals(name)) {
                    appPosition.put("unregularPointName", s);
                }
            }
            String json = projectCircuitInfoOutput.projectCircuitInfoOutput(objectMapper.writeValueAsString(mapFile));
            Map<String, Object> calculatemap = jsonToMap.TransJsonToMap(json);
            Map<String, Double> cost = new HashMap<>();
            Map<String, Object> projectCircuitInfo = (Map<String, Object>) calculatemap.get("projectCircuitInfo");
            calculatemap.put("topoId", TopoId);
            calculatemap.put("caseId", CaseId);
            cost.put("总成本", (Double) projectCircuitInfo.get("总成本"));
            cost.put("总重量", (Double) projectCircuitInfo.get("回路总重量"));
            cost.put("总长度", (Double) projectCircuitInfo.get("回路总长度"));
            map.put("成本", cost);
            Map<String, String> address = new HashMap<>();
            address.put(name, s);
            map.put("address", address);
            recordsList.add(map);
        }
        List<Map<String, Object>> cost = findBest(recordsList, "成本");
        return cost;
    }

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
            objectMap.remove("成本");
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


    //    对用电器进行一个分组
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


    public boolean containsList(List<String> targetList, List<List<String>> listOfLists) {
        for (List<String> list : listOfLists) {
            if (list.equals(targetList)) {
                return true;
            }
        }
        return false;
    }

    // 递归方法进行排列
    private static void arrange(List<String> electricalList, Map<String, List<String>> elecChangeablePosition, int index, List<String> currentArrangement, List<List<String>> allArrangements) {
        if (index == electricalList.size()) {
            allArrangements.add(new ArrayList<>(currentArrangement));
            return;
        }
        // 获取当前电器可能的位置列表
        List<String> positions = elecChangeablePosition.get(electricalList.get(index));
        for (String position : positions) {
            currentArrangement.add(position);
            arrange(electricalList, elecChangeablePosition, index + 1, currentArrangement, allArrangements);
            currentArrangement.remove(currentArrangement.size() - 1);
        }
    }

    public static Map<String, Object> deepCopy(Map<String, Object> originalMap) throws Exception {
        Gson gson = new Gson();
        String json= gson.toJson(originalMap);
        Type type = new TypeToken<Map<String, Object>>() {}.getType();
        return gson.fromJson(json, type);
    }


    public String findNode(String appName, List<Map<String, Object>> appPositions) {

        for (Map<String, Object> appPosition : appPositions) {
            if (appPosition.get("appName").toString().equals(appName)) {
                if (appPosition.get("unregularPointName") != null) {
                    return appPosition.get("unregularPointName").toString();
                } else if (appPosition.get("unregularPointName") == null && appPosition.get("regularPointName") != null) {
                    return appPosition.get("regularPointName").toString();
                } else if (appPosition.get("unregularPointName") == null && appPosition.get("regularPointName") == null) {
                    return "";
                }
            }
        }
        return "";
    }
}
