package HarnessPackOpti.directlyInterfaces;

import HarnessPackOpti.Algorithm.FindElecLocation;
import HarnessPackOpti.InfoRead.ReadProjectInfo;
import HarnessPackOpti.InfoRead.ReadWireInfoLibrary;
import HarnessPackOpti.JsonToMap;
import HarnessPackOpti.ProjectInfoOutPut.CircuitinfoOutPut;

import java.util.*;

public class OptimizeInterfaces {
    public static String getOptimizeInterfaces(String fileStringFormat) throws Exception {
        JsonToMap jsonToMap = new JsonToMap();
        Map<String, Object> mapFile = jsonToMap.TransJsonToMap(fileStringFormat);
        ReadProjectInfo readProjectInfo = new ReadProjectInfo();
        Map<String, Object> projectInfo = readProjectInfo.getProjectInfo(mapFile);
        List<Map<String, Object>> points = (List<Map<String, Object>>) projectInfo.get("所有端点信息");
        List<Map<String, Object>> loopInfos = (List<Map<String, Object>>) projectInfo.get("回路用电器信息");
        //      读取线径excel文件
        ReadWireInfoLibrary readWireInfoLibrary = new ReadWireInfoLibrary();
        Map<String, Map<String, String>> elecFixedLocationLibrary = readWireInfoLibrary.getElecFixedLocationLibrary();
        CircuitinfoOutPut circuitinfoOutPut = new CircuitinfoOutPut();
        Map<String, Object> objectMap = circuitinfoOutPut.circuitinfoOutPut(projectInfo, elecFixedLocationLibrary);
//        首先是对整车进行一个计算 主要是为了获取焊点对应的位置信息
        Map<String, String> multiLoopAddress = new HashMap<>();
        Map<String, Object> multiLoopInfos = (Map<String, Object>) objectMap.get("multiLoopInfos");
        Set<String> multiLoopSet = multiLoopInfos.keySet();
        for (String s : multiLoopSet) {
//            当前焊点的详细信息
            Map<String, Object> solderJoint = (Map<String, Object>) multiLoopInfos.get(s);
            String centerPointName = solderJoint.get("中心点名称").toString();
            multiLoopAddress.put(s, centerPointName);
        }

//       在points 找出所有可能发生变化点   并且将同一组的放在一起
        Map<String, List<String>> interfaceCodegroup = new HashMap<>();
        Set<String> pointNameSet = new HashSet<>();
        for (Map<String, Object> point : points) {
            if (!point.get("端点接口直连编号").toString().isEmpty()) {
                String interfaceCode = point.get("端点接口直连编号").toString();
                String pointName = point.get("端点名称").toString();
                interfaceCode = interfaceCode.substring(0, interfaceCode.length() - 1);
                if (interfaceCodegroup.containsKey(interfaceCode)) {
                    interfaceCodegroup.get(interfaceCode).add(pointName);
                } else {
                    List<String> pointNames = new ArrayList<>();
                    pointNames.add(pointName);
                    interfaceCodegroup.put(interfaceCode, pointNames);
                }
                pointNameSet.add(pointName);
            }
        }
//        找出所有在这些点的用电器
        List<String> elecNames = new ArrayList<>();
        FindElecLocation findElecLocation = new FindElecLocation();
        List<Map<String, String>> mapList = findElecLocation.getEleclection(projectInfo);
        for (Map<String, String> map : mapList) {
            if (map.get("value") != null && pointNameSet.contains(map.get("key").toString())) {
                elecNames.add(map.get("key"));
            }
        }

//        对回路进行一个分类
        List<Map<String, Object>> fixedLoopList = new ArrayList<>();
        List<Map<String, Object>> nonFixedLoopList = new ArrayList<>();
        for (Map<String, Object> loopInfo : loopInfos) {
            if (pointNameSet.contains(loopInfo.get("回路起点用电器").toString()) || pointNameSet.contains(loopInfo.get("回路终点用电器").toString())){
                if ((Boolean) loopInfo.get("回路是否固定")){
                    fixedLoopList.add(loopInfo);
                }else{
                    nonFixedLoopList.add(loopInfo);
                }
            }else {
                 nonFixedLoopList.add(loopInfo);
            }

        }


//                 用电器 接口
        Map<String, Map<String, Object>> appMap = new HashMap<>();

        for (Map<String, Object> loopInfo : loopInfos) {

//            分别查看起点用电器和终点用电器
//            首先判断这个用电器是否是一个焊点
//            不是的情况下查看集合中是否存在这样的用电器 有的情况下直接回路id添加进去  没有创建list 将id添加进去
//            接着查看用电器接口是否为空  不为空的情况下  判断是否存在这个接口名称 存在直接将id添加进去 不存在新建添加进去
            String startApp = "";
            String endApp = "";
            if (!loopInfo.get("回路起点用电器").toString().startsWith("[")) {
                startApp = loopInfo.get("回路起点用电器").toString();
            }
            if (!loopInfo.get("回路终点用电器").toString().startsWith("[")) {
                endApp = loopInfo.get("回路终点用电器").toString();
            }

            if (!startApp.isEmpty()) {
//                集合中还不存在该用电器的情况
                if (!appMap.containsKey(startApp)) {
                    Map<String, Object> electricalMap = new HashMap<>();
//                   用电器接口id
                    Set<String> electricalId = new HashSet<>();
//                    用电器接口集合
                    Map<String, Set<String>> interfaceMap = new HashMap<>();
                    electricalId.add(loopInfo.get("回路id").toString());
//                    用电器接口
                    String startAppPort = "";
                    if (loopInfo.get("回路起点用电器接口编号") != null) {
                        startAppPort = loopInfo.get("回路起点用电器接口编号").toString();
                    }

                    if (!startAppPort.isEmpty()) {
                        Map<String, Set<String>> idList = new HashMap<>();
                        Set<String> list1 = new HashSet<>();
                        list1.add(loopInfo.get("回路id").toString());
                        interfaceMap.put(startAppPort, list1);
                    }
                    electricalMap.put("electricalList", electricalId);
                    electricalMap.put("interfaceMap", interfaceMap);
                    appMap.put(startApp, electricalMap);
                } else {
//                    找出该用电器集合
                    Set<String> stringSet = (Set<String>) appMap.get(startApp).get("electricalList");
                    stringSet.add(loopInfo.get("回路id").toString());
//                    String startAppPort = loopInfo.get("回路起点用电器接口编号").toString();
                    String startAppPort = "";
                    if (loopInfo.get("回路起点用电器接口编号") != null) {
                        startAppPort = loopInfo.get("回路起点用电器接口编号").toString();
                    }
                    if (!startAppPort.isEmpty()) {
//                        找到用电器接口对应的map集合
                        Map<String, Set<String>> interfaceMap = (Map<String, Set<String>>) appMap.get(startApp).get("interfaceMap");
                        if (interfaceMap.containsKey(startAppPort)) {
                            Set<String> stringSet1 = interfaceMap.get(startAppPort);
                            stringSet1.add(loopInfo.get("回路id").toString());
                        } else {
                            Map<String, Set<String>> idList = new HashMap<>();
                            Set<String> list1 = new HashSet<>();
                            list1.add(loopInfo.get("回路id").toString());
                            idList.put(startAppPort, list1);
                            interfaceMap.putAll(idList);
                        }
                    }
                }
            }
            if (!endApp.isEmpty()) {
                if (!appMap.containsKey(endApp)) {
                    Map<String, Object> electricalMap = new HashMap<>();
//                   用电器接口id
                    Set<String> electricalId = new HashSet<>();
//                    用电器接口集合
                    Map<String, Set<String>> interfaceMap = new HashMap<>();
                    electricalId.add(loopInfo.get("回路id").toString());
//                    用电器接口
//                    String startAppPort = loopInfo.get("回路终点用电器接口编号").toString();
                    String startAppPort = "";
                    if (loopInfo.get("回路终点用电器接口编号") != null) {
                        startAppPort = loopInfo.get("回路终点用电器接口编号").toString();
                    }

                    if (!startAppPort.isEmpty()) {
                        Map<String, Set<String>> idList = new HashMap<>();
                        Set<String> list1 = new HashSet<>();
                        list1.add(loopInfo.get("回路id").toString());
                        interfaceMap.put(startAppPort, list1);
                    }
                    electricalMap.put("electricalList", electricalId);
                    electricalMap.put("interfaceMap", interfaceMap);
                    appMap.put(endApp, electricalMap);
                } else {
                    Set<String> stringSet = (Set<String>) appMap.get(endApp).get("electricalList");
                    stringSet.add(loopInfo.get("回路id").toString());
//                    String endAppPort = loopInfo.get("回路终点用电器接口编号").toString();
                    String endAppPort = "";
                    if (loopInfo.get("回路终点用电器接口编号") != null) {
                        endAppPort = loopInfo.get("回路终点用电器接口编号").toString();
                    }
                    if (!endAppPort.isEmpty()) {
                        Map<String, Set<String>> interfaceMap = (Map<String, Set<String>>) appMap.get(endApp).get("interfaceMap");
                        if (interfaceMap.containsKey(endAppPort)) {
                            Set<String> stringSet1 = interfaceMap.get(endAppPort);
                            stringSet1.add(loopInfo.get("回路id").toString());
                        } else {
                            Map<String, Set<String>> idList = new HashMap<>();
                            Set<String> list1 = new HashSet<>();
                            list1.add(loopInfo.get("回路id").toString());
                            idList.put(endAppPort, list1);
                            interfaceMap.putAll(idList);
                        }
                    }
                }
            }
        }


//        所有可能出现的情况
//        1、整理用电对应的接口集合  {BCM:[J1,J2],CPM:[K1,L1]}
       Map<String,List<String>> nonFixedElecInterfaceMap = new HashMap<>();
        for (String s : pointNameSet) {
            Map<String, Object> objectMap1 = appMap.get(s);
            Map<String, Object> objectMap2 = (Map<String, Object>) objectMap1.get("interfaceMap");
            Set<String> set = objectMap2.keySet();
            nonFixedElecInterfaceMap.put(s,new ArrayList<String>(set));
        }






        return null;
    }
}
