package HarnessPackOpti.directlyInterfaces;

import HarnessPackOpti.Algorithm.FindAllPath;
import HarnessPackOpti.Algorithm.FindElecLocation;
import HarnessPackOpti.Algorithm.GenerateTopoMatrix;
import HarnessPackOpti.CircuitInfoCalculate.CalculateCircuitInfo;
import HarnessPackOpti.InfoRead.ReadProjectInfo;
import HarnessPackOpti.InfoRead.ReadWireInfoLibrary;
import HarnessPackOpti.JsonToMap;
import HarnessPackOpti.ProjectInfoOutPut.CircuitinfoOutPut;
import org.apache.commons.collections4.map.LinkedMap;

import java.text.DecimalFormat;
import java.util.*;

public class OptimizeInterfaces {
    public String getOptimizeInterfaces(String fileStringFormat) throws Exception {
        JsonToMap jsonToMap = new JsonToMap();
        Map<String, Object> mapFile = jsonToMap.TransJsonToMap(fileStringFormat);
        ReadProjectInfo readProjectInfo = new ReadProjectInfo();
        Map<String, Object> projectInfo = readProjectInfo.getProjectInfo(mapFile);
        List<Map<String, Object>> points = (List<Map<String, Object>>) projectInfo.get("所有端点信息");
        List<Map<String, Object>> loopInfos = (List<Map<String, Object>>) projectInfo.get("回路用电器信息");
        List<Map<String, String>> edges = (List<Map<String, String>>) projectInfo.get("所有分支信息");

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
//        用电器对应的可变位置点 {BCM:[位置1、位置2、位置3],CPM:[位置四、位置5]}
        Map<String, List<String>> eleclectionAddress = new HashMap<>();
        for (Map<String, String> map : mapList) {
            if (map.get("value") != null && pointNameSet.contains(map.get("key").toString())) {
                elecNames.add(map.get("key"));
                String value = map.get("value").toString();
                for (String interfaceCode : interfaceCodegroup.keySet()) {
                    List<String> list = interfaceCodegroup.get(interfaceCode);
                    if (list.contains(value)) {
                        eleclectionAddress.put(map.get("key"), list);
                    }
                }

            }
        }

//        对回路进行一个分类
        List<Map<String, Object>> fixedLoopList = new ArrayList<>();
        List<Map<String, Object>> nonFixedLoopList = new ArrayList<>();
        for (Map<String, Object> loopInfo : loopInfos) {
            if (pointNameSet.contains(loopInfo.get("回路起点用电器").toString()) || pointNameSet.contains(loopInfo.get("回路终点用电器").toString())) {
                if ((Boolean) loopInfo.get("回路是否固定")) {
                    fixedLoopList.add(loopInfo);
                } else {
                    nonFixedLoopList.add(loopInfo);
                }
            } else {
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
        Map<String, List<String>> nonFixedElecInterfaceMap = new HashMap<>();
        for (String s : pointNameSet) {
            Map<String, Object> objectMap1 = appMap.get(s);
            Map<String, Object> objectMap2 = (Map<String, Object>) objectMap1.get("interfaceMap");
            Set<String> set = objectMap2.keySet();
            nonFixedElecInterfaceMap.put(s, new ArrayList<String>(set));
        }
//        所有可能出现的情况
        List<Map<String, Object>> allpossibility = new ArrayList<>();
        for (String elec : nonFixedElecInterfaceMap.keySet()) {
            List<Map<String, Object>> currentpossibility = new ArrayList<>();
//            用电器对应的接口
            List<String> list = nonFixedElecInterfaceMap.get(elec);
//            用电器对应的位置
            List<String> addressList = eleclectionAddress.get(elec);
            if (list.size() > 0) {
                for (String s : list) {
                    for (String address : addressList) {
                        for (Map<String, Object> map : allpossibility) {
                            if (map.containsKey(elec)) {
                                Map<String, Object> map1 = (Map<String, Object>) map.get(elec);
                                map1.put(s, address);
                            } else {
                                Map<String, String> interfaceMap = new HashMap<>();
                                interfaceMap.put(s, address);
                                map.put(elec, interfaceMap);
                            }
                        }
                    }
                }

            } else {
                for (String s : addressList) {
                    for (Map<String, Object> map : allpossibility) {
                        map.put(elec, s);
                        currentpossibility.add(map);
                    }
                }
            }
            allpossibility = currentpossibility;
        }


        List<Map<String, Object>> allPossibilityList = new ArrayList<>();
//        对每一个方案进行一个进行一个计算
        for (Map<String, Object> map : allpossibility) {



        }


        return null;
    }


    /**
     * @Description 判断所在点的干湿
     * @input name 路径点名称
     * @inputExample 前围板外中点
     * @input maps 所有端点信息
     * @Return 端点的干湿状态 W
     */
    public String getWaterParam(String name, List<Map<String, String>> maps) {
        for (Map<String, String> map : maps) {
            if (name.equals(map.get("端点名称"))) {
                return map.get("端点干湿");
            }
        }
        return null;
    }


    /**
     * @Description 获取最优的一条路径（首先找出这些回路中的 回路总成本、回路总量、回路长度的最大值和最小值 然后按照 （总成本-总成本最小值）/（总成本最大值-总成本最大值）+（回路长度-回路长度最小值）/（回路长度最大值-回路长度最大值）+（回路重量-回路重量最小值）/（回路重量最大值-回路重量最大值） 其值最小的一条回路 ）
     * @input maps:所有路径信息
     * @Return 最优的一条路径
     */
    public Map<String, Object> pathSelectBetweenPoint(List<Map<String, Object>> maps) {
        if (maps.size() > 1) {
            Map<String, Object> minMap = new HashMap<>();
            Double minCost = null;
            for (Map<String, Object> map : maps) {
                Double cost = (Double) map.get("回路总成本");
                if (minCost == null) {
                    minCost = cost;
                    minMap = map;
                } else if (minCost > cost) {
                    minCost = cost;
                    minMap = map;
                }
            }

            Map<String, Object> compareMap = new HashMap<>();
            Double compareScore = null;
//        接下来就是对这个这些回路进行一个打分
            for (Map<String, Object> map : maps) {
                if ((Double) map.get("回路总成本") != minCost) {
                    Double score = ((Double) map.get("回路重量") - (Double) minMap.get("回路重量")) / ((Double) map.get("回路总成本") - minCost + 0.001);
                    if (compareScore == null) {
                        compareScore = score;
                        compareMap = map;
                    } else if (compareScore > score) {
                        compareScore = score;
                        compareMap = map;
                    }
                }
            }
            if (compareScore > -4) {
                return minMap;
            } else {
                return compareMap;
            }
        } else {
            return maps.get(0);
        }

    }

    /**
     * @Description 将路径数字转为点
     * @input numberPath 数字路径
     * @inputExample [23, 17, 135]
     * @input adjacencyMatrixGraph中的allPoint
     * @Return 返回数字对应的点 [仪表线左中点, 前顶横梁左中点, 前舱右纵梁中点]
     */
    public List<String> convertPathToNumbers(List<Integer> numberPath, List<String> allPoint) {
        List<String> points = new ArrayList<>();
        for (Integer point : numberPath) {
            points.add(allPoint.get(point));
        }
        return points;
    }

    public String findNode(String appName, List<Map<String, String>> appPositions) {
        for (Map<String, String> appPosition : appPositions) {
            if (appPosition.get("用电器名称").equals(appName)) {
                if (appPosition.get("用户更改后用电器位置名称") != null) {
                    return appPosition.get("用户更改后用电器位置名称");
                } else if (appPosition.get("用户更改后用电器位置名称") == null && appPosition.get("用电器固化位置点名称") != null) {
                    return appPosition.get("用电器固化位置点名称");
                } else if (appPosition.get("用户更改后用电器位置名称") == null && appPosition.get("用电器固化位置点名称") == null) {
                    return null;
                }
            }
        }
        return null;
    }
}
