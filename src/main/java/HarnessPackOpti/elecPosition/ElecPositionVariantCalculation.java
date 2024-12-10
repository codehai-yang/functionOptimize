package HarnessPackOpti.elecPosition;

import HarnessPackOpti.Algorithm.ClassifyCircuit;
import HarnessPackOpti.Algorithm.SplitCircuitByInterDirectConn;
import HarnessPackOpti.InfoRead.ReadProjectInfo;
import HarnessPackOpti.InfoRead.ReadWireInfoLibrary;
import HarnessPackOpti.JsonToMap;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.File;
import java.nio.file.Files;
import java.util.*;
import java.util.stream.Collectors;

public class ElecPositionVariantCalculation {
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
        List<Map<String, Object>> loopInfos = (List<Map<String, Object>>) projectInfo.get("回路用电器信息");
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
                elecChangeablePosition.put(appName, changePosition);
            }
        }
        Set<String> elecChangeablePositionSet = new HashSet<>(elecChangeablePosition.keySet());

//        筛选出可变用电器的回路
        List<Map<String, Object>> changeableLoop = new ArrayList<>();
        ReadWireInfoLibrary readWireInfoLibrary = new ReadWireInfoLibrary();
        Map<String, Map<String, String>> elecFixedLocationLibrary = readWireInfoLibrary.getElecFixedLocationLibrary();
//        for (Map<String, Object> loopInfo : loopInfos) {
//            String startApp = loopInfo.get("回路起点用电器").toString();
//            String endApp = loopInfo.get("回路终点用电器").toString();
//            if (elecChangeablePositionSet.contains(startApp) || elecChangeablePositionSet.contains(endApp)) {
//                changeableLoop.add(loopInfo);
//            }
//        }
//       只根据用电器进行一个分类型
        Map<String, List<Map<String, Object>>> elecGroup = new HashMap<>();
        for (Map<String, Object> loopInfo : loopInfos) {
            String startApp = loopInfo.get("回路起点用电器").toString();
            String endApp = loopInfo.get("回路终点用电器").toString();
            if (elecChangeablePositionSet.contains(startApp) || elecChangeablePositionSet.contains(endApp)) {
                if (elecChangeablePosition.containsKey(startApp)) {
                    if (elecGroup.containsKey(startApp)) {
                        elecGroup.get(startApp).add(loopInfo);
                    } else {
                        List<Map<String, Object>> list = new ArrayList<>();
                        list.add(loopInfo);
                        elecGroup.put(startApp, list);
                    }
                }
                if (elecChangeablePosition.containsKey(endApp)) {
                    if (elecGroup.containsKey(endApp)) {
                        elecGroup.get(endApp).add(loopInfo);
                    } else {
                        List<Map<String, Object>> list = new ArrayList<>();
                        list.add(loopInfo);
                        elecGroup.put(endApp, list);
                    }
                }
            }
        }
//        判断组与里面是否可以合并    当这个组里面回路起点终点 都是到相同用电器的回路 看对应的用电器是包含还是被包含的关系
        for (String setName : elecGroup.keySet()) {
            List<Map<String, Object>> objects = elecGroup.get(setName);
//            首个用电器
            String firstElec = null;
            Map<String, Object> loopDetail = (Map<String, Object>) objects.get(0);
            if (loopDetail.get("回路起点用电器").toString().equals(setName)) {
                firstElec = loopDetail.get("回路终点用电器").toString();
            } else {
                firstElec = loopDetail.get("回路起点用电器").toString();
            }

//            当前的组里面是否只有一个用电器
            Boolean flag = true; //当前的回路是否只存在两个用电器
            for (Map<String, Object> object : objects) {
                String startApp = object.get("回路起点用电器").toString();
                String endApp = object.get("回路终点用电器").toString();
                if ((startApp.equals(setName) && !endApp.equals(firstElec)) || (endApp.equals(setName) && !startApp.equals(firstElec))) {
                    flag = false;
                }

                if (flag) {
                    if (elecGroup.containsKey(firstElec)) {
                        List<Map<String, Object>> mapList = elecGroup.get(firstElec);
                        if (objects.size() > mapList.size()) {
                            elecGroup.remove(firstElec);
                        }
                    }
                }
            }
        }

//        分组完成，计算每一组的所有可能性
        int totalNumberOption = 0;
        for (String setName : elecGroup.keySet()) {
            List<Map<String, Object>> objects = elecGroup.get(setName);
//            当前组里面存在的可变用电器
            Set<String> changeElec = new HashSet<>();
            for (Map<String, Object> object : objects) {
                if (elecChangeablePosition.containsKey(object.get("回路起点用电器").toString())) {
                    changeElec.add(object.get("回路起点用电器").toString());
                }
                if (elecChangeablePosition.containsKey(object.get("回路终点用电器").toString())) {
                    changeElec.add(object.get("回路终点用电器").toString());
                }
            }
            int currentOptionNumber = 1;
            for (String elec : changeElec) {
                List<String> changePosition = elecChangeablePosition.get(elec);
                currentOptionNumber = currentOptionNumber * changePosition.size();
            }
            totalNumberOption = totalNumberOption + currentOptionNumber;
        }


//        根据阈值进行分情况讨论
        if (totalNumberOption <= 100){

        }else if (totalNumberOption  >100000){
            return ;
        }else {
//
        }


        int a = 1;
//        Map<String, Object> group = group(projectInfo, elecChangeablePositionSet.stream().collect(Collectors.toList()), elecFixedLocationLibrary, functionPointSet);
//        List<List<Map<String, Object>>> grouplists = (List<List<Map<String, Object>>>) group.get("groupLoops");


//        首先计算一共回产生多少的方案
//        int totalNumberOption=0;
//        for (List<Map<String, Object>> grouplist : grouplists) {
//
////            首先找出这个组里面存在可变用电器的种类   接着找出这些可变的位置进行相乘  算出可能性
//            Set<String> changeElec=new HashSet<>();
//            for (List<Map<String, Object>> mapList : grouplists) {
////                if ()
//            }
//        }
//        int a=1;
    }
    public  void ElecPositionOptimize(){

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


}
