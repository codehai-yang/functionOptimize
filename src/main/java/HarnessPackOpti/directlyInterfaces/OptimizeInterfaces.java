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
        List<Map<String, String>> appPositions = (List<Map<String, String>>) projectInfo.get("用电器信息");
        List<Map<String, String>> edges = (List<Map<String, String>>) projectInfo.get("所有分支信息");
        //        构建图

        List<String> strPointName = new ArrayList<>();
        List<String> endPointName = new ArrayList<>();
        for (Map<String, String> k : edges) {
            strPointName.add(k.get("分支起点名称"));
            endPointName.add(k.get("分支终点名称"));
        }
        List<List<String>> branchBreakList = new ArrayList<>();
        for (Map<String, String> edge : edges) {
            if (edge.get("分支打断").equals("B")) {
                List<String> interruptedEdgelist = new ArrayList<>();
                interruptedEdgelist.add(edge.get("分支起点名称").toString());
                interruptedEdgelist.add(edge.get("分支终点名称").toString());
                branchBreakList.add(interruptedEdgelist);
            }
        }


        GenerateTopoMatrix adjacencyMatrixGraph = new GenerateTopoMatrix(strPointName, endPointName, branchBreakList);//获取邻接矩阵基本信息
        adjacencyMatrixGraph.adjacencyMatrix();//构建邻接矩阵列表及数组
        adjacencyMatrixGraph.addEdge();//为邻接矩阵添加”边“元素
        adjacencyMatrixGraph.getAdj();
        List<String> allPoint = adjacencyMatrixGraph.getAllPoint();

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
            Map<String, Object> resultMap = new HashMap<>();
            List<Map<String, Object>> allLoopDetail = new ArrayList<>();
            for (Map<String, Object> stringObjectMap : nonFixedLoopList) {
                String startApp = stringObjectMap.get("回路起点用电器").toString();
                String endApp = stringObjectMap.get("回路终点用电器").toString();
                String startAppPort = stringObjectMap.get("回路起点用电器接口编号").toString();
                String endAppPort = stringObjectMap.get("回路终点用电器接口编号").toString();
                String startPoint = "";
                String endPoint = "";
                String materials = stringObjectMap.get("回路导线选型").toString();

                if (elecNames.contains(startPoint)) {
                    if (!startAppPort.isEmpty()) {
                        Map<String, String> map1 = (Map<String, String>) map.get(startApp);
                        startPoint = map1.get(startAppPort);
                    } else {
                        startPoint = map.get(startApp).toString();
                    }
                } else {
                    startPoint = findNode(startApp, appPositions);
                }

                if (elecNames.contains(endApp)) {
                    if (!startAppPort.isEmpty()) {
                        Map<String, String> map1 = (Map<String, String>) map.get(endApp);
                        endPoint = map1.get(endAppPort);
                    } else {
                        endPoint = map.get(endApp).toString();
                    }
                } else {
                    endPoint = findNode(endApp, appPositions);
                }

//       成本计算
                DecimalFormat df = new DecimalFormat("0.00");
                FindAllPath findAllPath = new FindAllPath();
                List<List<Integer>> allPathBetweenTwoPoint = findAllPath.findAllPathBetweenTwoPoint(adjacencyMatrixGraph.getAdj(), adjacencyMatrixGraph.getAllPoint().indexOf(startPoint), adjacencyMatrixGraph.getAllPoint().indexOf(endPoint));
                List<Map<String, Object>> pathList = new ArrayList<>();
                for (List<Integer> list : allPathBetweenTwoPoint) {
                    Map<String, Object> sinaglePath = new LinkedMap<>();
                    CalculateCircuitInfo acceptLoopInfo = new CalculateCircuitInfo();
//           将路径中的数字转化为对应的名称
                    List<String> listname = convertPathToNumbers(list, adjacencyMatrixGraph.getAllPoint());
//            计算该条路径成本
                    Map<String, Object> twoPointMsg = acceptLoopInfo.calculateCircuitInfo(materials, listname, projectInfo, elecFixedLocationLibrary);
//               计算两端连接器干湿
                    String startParam = getWaterParam(listname.get(0), pointList);
                    String endParam = getWaterParam(listname.get(listname.size() - 1), pointList);
                    twoPointMsg.put("端子成本", Double.parseDouble(materialsMsg.get("端子成本（元/端）")) * 2);
//            回路两端湿区数量
                    Integer wetNumber = 0;
                    if ("w".toUpperCase().equals(startParam)) {
                        wetNumber++;
                    }
                    if ("w".toUpperCase().equals(endParam)) {
                        wetNumber++;
                    }

                    sinaglePath.put("起点用电器名称", startApp);
                    sinaglePath.put("起点用电id", startMsg.get("用电器id"));
                    sinaglePath.put("起点位置名称", startPoint);
                    sinaglePath.put("起点位置id", findIdByName(startName, pointList));
                    sinaglePath.put("终点用电器名称", endApp);
                    sinaglePath.put("终点用电id", endMsg.get("用电器id"));
                    sinaglePath.put("终点位置名称", endPoint);
                    sinaglePath.put("终点位置id", findIdByName(endName, pointList));
                    sinaglePath.put("回路属性", stringObjectMap.get("回路属性"));
                    sinaglePath.put("导线选型", stringObjectMap.get("回路导线选型"));
                    sinaglePath.put("回路编号", stringObjectMap.get("回路编号"));
                    sinaglePath.put("方案号", stringObjectMap.get("方案号"));
                    sinaglePath.put("所属系统", stringObjectMap.get("所属系统"));
                    sinaglePath.put("回路起点用电器接口编号", stringObjectMap.get("回路起点用电器接口编号"));
                    sinaglePath.put("回路终点用电器接口编号", stringObjectMap.get("回路终点用电器接口编号"));
                    sinaglePath.put("回路信号名", stringObjectMap.get("回路信号名"));
                    sinaglePath.put("湿区两端连接器成本补偿", Double.parseDouble(df.format(Double.parseDouble(materialsMsg.get("湿区成本补偿——连接器塑壳（元/端）")) * wetNumber)));
                    sinaglePath.put("湿区两端防水塞成本补偿", Double.parseDouble(df.format(Double.parseDouble(materialsMsg.get("湿区成本补偿——防水赛（元/个）")) * wetNumber)));
                    sinaglePath.put("焊点名称", null);
                    sinaglePath.put("回路id", circuitId);
                    sinaglePath.put("焊点位置名称", null);
                    sinaglePath.put("焊点位置id", null);
                    sinaglePath.put("回路途径分支点", listname);
                    sinaglePath.put("回路总成本", Double.parseDouble(df.format(Double.parseDouble(sinaglePath.get("湿区两端连接器成本补偿").toString()) + Double.parseDouble(sinaglePath.get("湿区两端防水塞成本补偿").toString())
                            + Double.parseDouble(twoPointMsg.get("inline湿区防水塞成本补偿").toString()) + Double.parseDouble(twoPointMsg.get("inline湿区连接器成本补偿").toString()) + Double.parseDouble(twoPointMsg.get("回路打断成本").toString())
                            + Double.parseDouble(twoPointMsg.get("端子成本").toString()) + Double.parseDouble(twoPointMsg.get("回路导线成本").toString()))));

                    sinaglePath.put("回路湿区成本加成", Double.parseDouble(df.format(Double.parseDouble(sinaglePath.get("湿区两端连接器成本补偿").toString()) + Double.parseDouble(sinaglePath.get("湿区两端防水塞成本补偿").toString())
                            + Double.parseDouble(twoPointMsg.get("inline湿区防水塞成本补偿").toString()) + Double.parseDouble(twoPointMsg.get("inline湿区连接器成本补偿").toString()))));
                    sinaglePath.put("inline湿区连接器成本补偿", Double.parseDouble(df.format(Double.parseDouble(twoPointMsg.get("inline湿区连接器成本补偿").toString()))));
                    sinaglePath.put("inline湿区防水塞成本补偿", Double.parseDouble(df.format(Double.parseDouble(twoPointMsg.get("inline湿区防水塞成本补偿").toString()))));
                    sinaglePath.put("回路打断成本", Double.parseDouble(df.format(Double.parseDouble(twoPointMsg.get("回路打断成本").toString()))));
                    sinaglePath.put("回路两端端子成本", Double.parseDouble(df.format(Double.parseDouble(twoPointMsg.get("端子成本").toString()))));
                    sinaglePath.put("回路导线成本", Double.parseDouble(df.format(Double.parseDouble(twoPointMsg.get("回路导线成本").toString()))));
                    sinaglePath.put("回路重量", Double.parseDouble(df.format(Double.parseDouble(twoPointMsg.get("回路重量").toString()))));
                    sinaglePath.put("回路长度", Double.parseDouble(df.format(Double.parseDouble(twoPointMsg.get("回路长度").toString()))));
                    sinaglePath.put("回路打断分支id", twoPointMsg.get("回路分支打断清单"));
                    sinaglePath.put("回路打断分支名称", twoPointMsg.get("回路分支打断清单名称"));
                    sinaglePath.put("回路打断次数", ((List<String>) twoPointMsg.get("回路分支打断清单")).size());
                    sinaglePath.put("回路所有分支id", twoPointMsg.get("所有分支"));
                    sinaglePath.put("回路所有分支名称", twoPointMsg.get("所有分支名称"));
                    sinaglePath.put("回路所有分支数量", ((List<String>) twoPointMsg.get("所有分支")).size());
                    sinaglePath.put("回路理论直径", Double.parseDouble(df.format(Double.parseDouble(twoPointMsg.get("外径").toString()))));
                    pathList.add(sinaglePath);
                }
//        对当前的路径取最优的一种情况
                Map<String, Object> bestMap = pathSelectBetweenPoint(pathList);

            }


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
