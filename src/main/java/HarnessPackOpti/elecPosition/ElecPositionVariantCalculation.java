package HarnessPackOpti.elecPosition;

import HarnessPackOpti.Algorithm.ClassifyCircuit;
import HarnessPackOpti.Algorithm.GenerateTopoMatrix;
import HarnessPackOpti.Algorithm.SplitCircuitByInterDirectConn;
import HarnessPackOpti.InfoRead.ReadProjectInfo;
import HarnessPackOpti.InfoRead.ReadWireInfoLibrary;
import HarnessPackOpti.JsonToMap;
import HarnessPackOpti.directlyInterfaces.ProjectCircuitInfoOutput;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.File;
import java.nio.file.Files;
import java.util.*;
import java.util.stream.Collectors;

public class ElecPositionVariantCalculation {
    //    top20
    public static Integer TopNumber = 20;
    //    初始样本最少为多少
    public  static final  Integer LessRandomSamleNumber = 100;
    //    仓库
    public static List<List<String>> WareHouse = new ArrayList<>();
    //    自动补全的次数
    public static Integer AutoComplete = 30;
    //    每次迭代最优的成本
    public static Map<String, Double> BestCost = new HashMap<>();
    //    最优样本重复次数
    public static Integer BestRepetitionNumber = 0;
    //    迭代重复的次数限值
    public static Integer IterationRestrictNumber = 30;

    public static void main(String[] args) throws Exception {
        File file = new File("data/DataCoopWithEB/elec/1206.txt");
        String jsonContent = new String(Files.readAllBytes(file.toPath()));//将文件中内容转为字符串
        ElecPositionVariantCalculation elecPositionVariantCalculation = new ElecPositionVariantCalculation();
        elecPositionVariantCalculation.ElecPositionVariantCalculation(jsonContent);
    }

    public void ElecPositionVariantCalculation(String jsonContent) throws Exception {
        JsonToMap jsonToMap = new JsonToMap();
        Map<String, Object> mapFile = jsonToMap.TransJsonToMap(jsonContent);
        ReadProjectInfo readProjectInfo = new ReadProjectInfo();
        Map<String, Object> projectInfo = readProjectInfo.getProjectInfo(mapFile);
        List<Map<String, Object>> appPositions = (List<Map<String, Object>>) mapFile.get("appPositions");
        List<Map<String, Object>> edges = (List<Map<String, Object>>) mapFile.get("edges");
        List<Map<String, Object>> loopInfos = (List<Map<String, Object>>) projectInfo.get("回路用电器信息");

        ReadWireInfoLibrary readWireInfoLibrary = new ReadWireInfoLibrary();
        Map<String, Map<String, String>> elecFixedLocationLibrary = readWireInfoLibrary.getElecFixedLocationLibrary();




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



//        首先找出当中位置不固定的用电器
        Map<String, List<String>> elecChangeablePosition = new HashMap<>();
        Set<String> functionPointSet = new HashSet<>();
        for (Map<String, Object> appPosition : appPositions) {
            String appName = appPosition.get("appName").toString();
            List<String> changePosition = (List<String>) appPosition.get("changeAddress");
            if (appName.startsWith("[")) {
                functionPointSet.add(appName);
            }
            if (changePosition.size() > 1) {
                elecChangeablePosition.put(appName, changePosition.stream()
                        .filter(allPoint::contains)
                        .collect(Collectors.toList()));
            }
        }
        Set<String> elecChangeablePositionSet = new HashSet<>(elecChangeablePosition.keySet());
//        筛选出可变的回路
        List<Map<String, Object>> unfixedLoopInfoList = new ArrayList<>();
        for (Map<String, Object> loopInfo : loopInfos) {
            String startApp = loopInfo.get("回路起点用电器").toString();
            String endApp = loopInfo.get("回路终点用电器").toString();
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
                    if ((map.get("回路起点用电器").equals(elec1) && map.get("回路终点用电器").equals(elec2))
                            || (map.get("回路起点用电器").equals(elec2) && map.get("回路终点用电器").equals(elec1))) {
                        group.add(map);
                    }
                }
//                计算当前是否达到一个阈值
                double costNumber = 0.0;
                for (Map<String, Object> map : group) {
                    String loopWireway = map.get("回路导线选型").toString();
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
        int possibilityNumber = 0;
        for (List<String> group : lists) {
            int currentPossibility = 1;
            for (String s : group) {
                currentPossibility *= elecChangeablePosition.get(s).size();
            }
            possibilityNumber += currentPossibility;
        }

        List<List<Map<String, Object>>> bestList=new ArrayList<>();
//        针对不同的阈值进行一个计算
        for (List<String> list : lists) {
//            对分组的进行一个计算   当这个组厘米那只有一个点的时候 直接计算     当数量达到一个量级进行一个迭代计算
            if (list.size() == 1) {
                TopNumber = 10;
                List<Map<String, Object>> best = findBestOneGroup(mapFile, list.get(0), elecChangeablePosition);
                bestList.add(best);
            }else {
//               计算一共可能存在多少可能性
                int currentPossibility = 1;
                for (String s : list) {
                    currentPossibility *= elecChangeablePosition.get(s).size();
                }
                if (currentPossibility<100){
                    List<Map<String, Object>> moreGroup = findMoreGroup(mapFile, elecChangeablePosition, list);
                    bestList.add(moreGroup);
                }else {
                    List<Map<String, Object>> optimizeList = optimizeIteration(mapFile, elecChangeablePosition, list);
                    bestList.add(optimizeList);
                }
            }
            WareHouse =new ArrayList<>();
            BestCost = new HashMap<>();
            BestRepetitionNumber=0;
        }
        int bestRepetitionNumber = 0;
    }

    //    当数量大到一定程度 进行优化
    public List<Map<String, Object>> optimizeIteration(Map<String, Object> mapFile, Map<String, List<String>> elecChangeablePosition, List<String> electricalList) throws Exception {

        List<Map<String, Object>> loopInfos = (List<Map<String, Object>>) mapFile.get("loopInfos");
        List<Map<String, Object>> result = new ArrayList<>();
//       首先对里面的每一个用电器的位置进行一个处理机 当用电器的可变数量在10以内最多取前五   用电器的位置在10-20之间取前10 用电器的位置在20-30之间取前15  用电器的位置在30以上取前百分之四十
        Map<String, List<String>> newElecChangeablePosition = new HashMap<>();
//        重新划定用电器可变的位置点
        for (String s : electricalList) {
            System.out.println(s);
            List<String> list = elecChangeablePosition.get(s);
            if (list.size() < 5) {
                newElecChangeablePosition.put(s, list);
            } else if (list.size() >= 5 && list.size() <= 10) {
                TopNumber = 5;
                List<Map<String, Object>> bestOneGroup = findBestOneGroup(mapFile, s, elecChangeablePosition);
                List<String> address = new ArrayList<>();
                for (Map<String, Object> map : bestOneGroup) {
                    Map<String, String> map1 = (Map<String, String>) map.get("address");
                    address.add(map1.get(s));
                }
                newElecChangeablePosition.put(s, address);
            } else if (list.size() > 10 && list.size() <= 20) {
                TopNumber = 10;
                List<Map<String, Object>> bestOneGroup = findBestOneGroup(mapFile, s, elecChangeablePosition);
                List<String> address = new ArrayList<>();
                for (Map<String, Object> map : bestOneGroup) {
                    Map<String, String> map1 = (Map<String, String>) map.get("address");
                    address.add(map1.get(s));
                }
                newElecChangeablePosition.put(s, address);
            } else if (list.size() > 20 && list.size() <= 30) {
                TopNumber = 15;
                List<Map<String, Object>> bestOneGroup = findBestOneGroup(mapFile, s, elecChangeablePosition);
                List<String> address = new ArrayList<>();
                for (Map<String, Object> map : bestOneGroup) {
                    Map<String, String> map1 = (Map<String, String>) map.get("address");
                    address.add(map1.get(s));
                }
                newElecChangeablePosition.put(s, address);
            } else {
                TopNumber = list.size() * 40/ 100;
                List<Map<String, Object>> bestOneGroup = findBestOneGroup(mapFile, s, elecChangeablePosition);
                List<String> address = new ArrayList<>();
                for (Map<String, Object> map : bestOneGroup) {
                    Map<String, String> map1 = (Map<String, String>) map.get("address");
                    address.add(map1.get(s));
                }
                newElecChangeablePosition.put(s, address);
            }
        }
//        按照新的位置点随机生成一批样本
        List<List<String>> possibilityLists = initialOptimize(newElecChangeablePosition, electricalList);
        WareHouse.addAll(possibilityLists);
//        找出这些可变用电器的相关回路
        List<Map<String, Object>> correlationLoopInfos = new ArrayList<>();
        for (Map<String, Object> loopInfo : loopInfos) {
            String startApp = loopInfo.get("startApp").toString();
            String endApp = loopInfo.get("endApp").toString();
            if (!(startApp.startsWith("[") || endApp.startsWith("[")) && (newElecChangeablePosition.containsKey(startApp) || newElecChangeablePosition.containsKey(endApp))) {
                correlationLoopInfos.add(loopInfo);
            }
        }

        mapFile.put("loopInfos", correlationLoopInfos);
//        计算在当前的方案下面筛选出来的回路成本:直接将要的回路放在里面   替换位置点的信息
        List<Map<String, Object>> findBest = compute(possibilityLists, mapFile, electricalList);
//        开始进行一个迭代

        int hybridizationNumber = 1;
        while (true) {
            System.out.println("第" + hybridizationNumber + "次迭代");
            findBest = hybridization(findBest, mapFile, electricalList, newElecChangeablePosition);
            if (hybridizationNumber == 1) {
                double costTotal = Double.parseDouble(((Map<String, Object>) findBest.get(0).get("成本")).get("总成本").toString());
                double costLenth = Double.parseDouble(((Map<String, Object>) findBest.get(0).get("成本")).get("总长度").toString());
                double costWeight = Double.parseDouble(((Map<String, Object>) findBest.get(0).get("成本")).get("总重量").toString());
                BestCost.put("总成本", costTotal);
                BestCost.put("总长度", costLenth);
                BestCost.put("总重量", costWeight);
            } else {
                double costTotal = Double.parseDouble(((Map<String, Object>) findBest.get(0).get("成本")).get("总成本").toString());
                double costLenth = Double.parseDouble(((Map<String, Object>) findBest.get(0).get("成本")).get("总长度").toString());
                double costWeight = Double.parseDouble(((Map<String, Object>) findBest.get(0).get("成本")).get("总重量").toString());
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
    public List<Map<String, Object>> hybridization(List<Map<String, Object>> compute, Map<String, Object> mapFile, List<String> electricalList, Map<String, List<String>> newElecChangeablePosition) throws Exception {
        List<Map<String, Object>> result = new ArrayList<>();
//        首先提取出中每一个用电器对应的位置

        List<List<String>> electricalAddressList = new ArrayList<>();
        for (Map<String, Object> map : compute) {
            List<String> electricalAddress = new ArrayList<>();
            Map<String, String> address = (Map<String, String>) map.get("address");
            for (String s : electricalList) {
                electricalAddress.add(address.get(s));
            }
            electricalAddressList.add(electricalAddress);
        }
        List<List<String>> intersect = intersect(electricalAddressList);
        List<List<String>> variation = variation(electricalAddressList, electricalList, newElecChangeablePosition);
        List<List<String>> allPossibilityLists = new ArrayList<>();
        allPossibilityLists.addAll(intersect);
        allPossibilityLists.addAll(variation);
        allPossibilityLists.addAll(electricalAddressList);

        int IterationNumber = 1;
        while (allPossibilityLists.size() < 500) {
            List<List<String>> lists = initialOptimize(newElecChangeablePosition, electricalList);
            for (List<String> list : lists) {
                if (!containsList(list, WareHouse)) {
                    allPossibilityLists.add(list);
                }
            }
            IterationNumber++;
            if (IterationNumber > AutoComplete) {
                break;
            }

        }
        System.out.println("最终方案数量：" + allPossibilityLists.size());
        List<Map<String, Object>> hybridizationcompute = compute(allPossibilityLists, mapFile, electricalList);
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
                    WareHouse.add(collect);
                }
            }
        }
        return result;
    }


    //    交叉方法
    public List<List<String>> intersect(List<List<String>> list) {
        List<List<String>> result = new ArrayList<>();
        List<String> firstList = list.get(0);
        for (int i = 1; i < list.size(); i++) {
            List<String> comparisonList = list.get(i);
//           将第一个与第二个进行比较
            for (int j = 0; j < firstList.size(); j++) {
                List<String> firstListCopy = new ArrayList<>(firstList);
                if (!firstList.get(j).equals(comparisonList.get(j))) {
                    firstListCopy.set(j, comparisonList.get(j));
                    if (!containsList(firstListCopy, result) && !containsList(firstListCopy, WareHouse)) {
                        result.add(firstListCopy);
                        WareHouse.add(firstListCopy);
                    }
                }
            }
        }
        return result;
    }


    //    根据给定的位置进行计算 取前面最优的几个
    public List<Map<String, Object>> compute(List<List<String>> lists, Map<String, Object> mapFile, List<String> electricalList) throws Exception {
        List<Map<String, Object>> result = new ArrayList<>();
        List<Map<String, Object>> appPositions = (List<Map<String, Object>>) mapFile.get("appPositions");
        ProjectCircuitInfoOutput projectCircuitInfoOutput = new ProjectCircuitInfoOutput();
        ObjectMapper objectMapper = new ObjectMapper();
        JsonToMap jsonToMap = new JsonToMap();
        System.out.println("开始计算,数量："+lists.size());
        int number = 0;
        for (List<String> list : lists) {
            System.out.println("当前计算方案：" + number);
            number++;
            Map<String, Object> map = new HashMap<>();
            List<Map<String, Object>> copyAppPositions = appPositions.stream().collect(Collectors.toList());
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
            cost.put("总成本", (Double) projectCircuitInfo.get("总成本"));
            cost.put("总重量", (Double) projectCircuitInfo.get("回路总重量"));
            cost.put("总长度", (Double) projectCircuitInfo.get("回路总长度"));
            map.put("成本", cost);
            Map<String, String> address = new HashMap<>();
            for (String s : electricalList) {
                address.put(s, list.get(electricalList.indexOf(s)));
            }
            map.put("address", address);
            result.add(map);
        }
        return findTopTenMinDoubleMaps(result, "成本");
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

    //    当组里面不止一个同电器，但是可变
    public List<Map<String, Object>> findMoreGroup(Map<String, Object> mapFile, Map<String, List<String>> elecChangeablePosition, List<String> electricalList) throws Exception {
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
        List<Map<String, Object>> appPositions = (List<Map<String, Object>>) mapFile.get("appPositions");

        for (List<String> allArrangement : allArrangements) {
            Map<String, Object> map = new HashMap<>();
            List<Map<String, Object>> copyAppPositions = appPositions.stream().collect(Collectors.toList());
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
            cost.put("总成本", (Double) projectCircuitInfo.get("总成本"));
            cost.put("总重量", (Double) projectCircuitInfo.get("回路总重量"));
            cost.put("总长度", (Double) projectCircuitInfo.get("回路总长度"));
            map.put("成本", cost);
            Map<String, String> address = new HashMap<>();
            for (String s : electricalList) {
                address.put(s, allArrangement.get(electricalList.indexOf(s)));
            }
            map.put("address", address);
            result.add(map);
        }
        List<Map<String, Object>> cost = findBest(result, "成本");
        return cost;
    }

    //    当组里面只有一个用电器的时候
    public List<Map<String, Object>> findBestOneGroup(Map<String, Object> mapFile, String name, Map<String, List<String>> elecChangeablePosition) throws Exception {
        List<String> list = elecChangeablePosition.get(name);
        List<Map<String, Object>> appPositions = (List<Map<String, Object>>) mapFile.get("appPositions");
        List<Map<String, Object>> edges = (List<Map<String, Object>>) mapFile.get("edges");



        ProjectCircuitInfoOutput projectCircuitInfoOutput = new ProjectCircuitInfoOutput();
        ObjectMapper objectMapper = new ObjectMapper();
        JsonToMap jsonToMap = new JsonToMap();
        List<Map<String, Object>> recordsList = new ArrayList<>();
        for (String s : list) {
            System.out.println(s);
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

    public Map<String, Object> group(Map<String, Object> projectInfo, List<String> electricalSet, Map<String,
            Map<String, String>> elecFixedLocationLibrary, Set<String> functionPointSet) throws JsonProcessingException {

        Map<String, Object> resultMap = new HashMap<>();
        //        对集合里面的回路进行一个分类 一类是可变的  一类是不可变的
        ClassifyCircuit classifyCircuit = new ClassifyCircuit();
        Map<String, Object> projectMap = classifyCircuit.classifyCircuit(projectInfo);
//        不固定回路参与分组
        List<Map<String, Object>> nonfixedLoops = new ArrayList<>();
//        不固定回路不参与分组
        List<Map<String, Object>> nonfixedNotGroupLoops = new ArrayList<>();
//        固定回路
        List<Map<String, Object>> fixedLoops = new ArrayList<>();
        List<Map<String, Object>> twoPointMaps = (List<Map<String, Object>>) projectMap.get("twoPoint");
        Map<String, Object> multiLoopInfos = (Map<String, Object>) projectMap.get("multiLoopInfos");
        Set<String> multiLoopInfosSet = multiLoopInfos.keySet();
//        所有不固定回路
        List<Map<String, Object>> allNonfixedLoops = new ArrayList<>();
//
        Map<String, Object> circuitProjectInfo = new HashMap<>();
//        筛选出当中需要进行分组分的回路 1、起点用电器和终点电器 以及接口编号都一样的 的所有回路  单位价格总和大于三块   2、焊点的单条回路单位价格大于三块  也进行保留
        for (Map<String, Object> objectMap : twoPointMaps) {
            if (electricalSet.contains(objectMap.get("回路起点用电器").toString()) || electricalSet.contains(objectMap.get("回路终点用电器").toString())) {
                allNonfixedLoops.add(objectMap);
                if (electricalSet.contains(objectMap.get("回路起点用电器").toString()) && electricalSet.contains(objectMap.get("回路终点用电器").toString())) {
                    String startApp = objectMap.get("回路起点用电器").toString();
                    String endApp = objectMap.get("回路终点用电器").toString();
                    String startAppPort = objectMap.get("回路起点用电器接口编号") == null ? "" : objectMap.get("回路起点用电器接口编号").toString();
                    String endAppPort = objectMap.get("回路终点用电器接口编号") == null ? "" : objectMap.get("回路终点用电器接口编号").toString();
                    if (circuitProjectInfo.containsKey(startApp + startAppPort + "-" + endApp + endAppPort)) {
                        List<Map<String, Object>> mapList1 = (List<Map<String, Object>>) circuitProjectInfo.get(startApp + startAppPort + "-" + endApp + endAppPort);
                        mapList1.add(objectMap);
                    } else if (circuitProjectInfo.containsKey(endApp + endAppPort + "-" + startApp + startAppPort)) {
                        List<Map<String, Object>> mapList1 = (List<Map<String, Object>>) circuitProjectInfo.get(endApp + endAppPort + "-" + startApp + startAppPort);
                        mapList1.add(objectMap);
                    } else {
                        String key = startApp + startAppPort + "-" + endApp + endAppPort;
                        List<Map<String, Object>> mapList1 = new ArrayList<>();
                        mapList1.add(objectMap);
                        circuitProjectInfo.put(key, mapList1);
                    }
                }
            } else {
                fixedLoops.add(objectMap);
            }
        }
//            对回路两端都是可变用电器的回路单位成本进行检查
        List<String> withoutRegardIDList = new ArrayList<>();
        for (String s : circuitProjectInfo.keySet()) {
            List<Map<String, Object>> circuitProjectInfoList = (List<Map<String, Object>>) circuitProjectInfo.get(s);
            Double degression = 0.0;
            List<String> idList = new ArrayList<>();
            for (Map<String, Object> map : circuitProjectInfoList) {
                idList.add(map.get("回路id").toString());
                String loopWireway = map.get("回路导线选型").toString();
                Map<String, String> map1 = elecFixedLocationLibrary.get(loopWireway);
                degression = degression + Double.parseDouble(map1.get("导线单位商务价（元/米）"));
            }
            if (degression < 5) {
                withoutRegardIDList.addAll(idList);
            }
        }
//     将符合要求的分支添加里面进行分组
        for (Map<String, Object> allNonfixedLoop : allNonfixedLoops) {
            if (withoutRegardIDList.contains(allNonfixedLoop.get("回路id").toString())) {
                nonfixedNotGroupLoops.add(allNonfixedLoop);
            } else {
                nonfixedLoops.add(allNonfixedLoop);
            }
        }
        for (String s : multiLoopInfosSet) {

//            flag   组团里面是否存在可变的点 存在整个团都扔进去
            Boolean flag = false;
            List<Map<String, Object>> multiLoopInfoDetails = (List<Map<String, Object>>) multiLoopInfos.get(s);
            for (Map<String, Object> objectMap : multiLoopInfoDetails) {
                if (electricalSet.contains(objectMap.get("回路起点用电器").toString()) || electricalSet.contains(objectMap.get("回路终点用电器").toString())) {
                    flag = true;
                }
            }
            if (flag) {
//                nonfixedLoops.addAll(multiLoopInfoDetails);
//                对每一个存在焊点的回路还要具体的查看  当成本大于3的时候再添加进行
                for (Map<String, Object> multiLoopInfoDetail : multiLoopInfoDetails) {
                    String loopWireway = multiLoopInfoDetail.get("回路导线选型").toString();
                    Map<String, String> map1 = elecFixedLocationLibrary.get(loopWireway);
                    if (Double.parseDouble(map1.get("导线单位商务价（元/米）")) > 5) {
                        nonfixedLoops.add(multiLoopInfoDetail);

                    } else {
                        nonfixedNotGroupLoops.add(multiLoopInfoDetail);
                    }
                }

            } else {
                fixedLoops.addAll(multiLoopInfoDetails);
            }
        }

        SplitCircuitByInterDirectConn splitCircuitByInterDirectConn = new SplitCircuitByInterDirectConn();
        Set<String> allElecSet = new HashSet<>();
        allElecSet.addAll(functionPointSet);
        allElecSet.addAll(electricalSet);
        List<List<Map<String, Object>>> grouplists = splitCircuitByInterDirectConn.groupLoops(nonfixedLoops, new ArrayList<>(allElecSet));
        resultMap.put("groupLoops", grouplists);
        resultMap.put("fixedLoops", fixedLoops);
        resultMap.put("nonfixedNotGroupLoops", nonfixedNotGroupLoops);
        return resultMap;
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
}
