package HarnessPackOpti.ProjectInfoOutPut;

import HarnessPackOpti.Algorithm.IntergateCircuitInfo;
import HarnessPackOpti.CircuitInfoCalculate.CalculateInlineWet;
import HarnessPackOpti.InfoRead.ReadProjectInfo;
import HarnessPackOpti.InfoRead.ReadWireInfoLibrary;
import HarnessPackOpti.JsonToMap;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.text.DecimalFormat;
import java.util.*;
import java.util.stream.Collectors;

public class ProjectCircuitInfoOutput {
    /**
     * @Description 整合回路信息汇总计算
     * @input fileStringFormat txt文件生成的Json格式字符串
     * @Return 整合后的整车信息  返回一个json
     */
    public String projectCircuitInfoOutput(String fileStringFormat) throws Exception {
        //读取到的Json格式字符串转换为Map
        JsonToMap jsonToMap = new JsonToMap();
        Map<String, Object> mapFile = jsonToMap.TransJsonToMap(fileStringFormat);
        ReadProjectInfo readProjectInfo = new ReadProjectInfo();
        Map<String, Object> projectInfo = readProjectInfo.getProjectInfo(mapFile);
        List<Map<String, Object>> loopInfos = (List<Map<String, Object>>) projectInfo.get("回路用电器信息");
        List<Map<String, Object>> edges = (List<Map<String, Object>>) projectInfo.get("所有分支信息");


        //      读取线径excel文件
        ReadWireInfoLibrary readWireInfoLibrary = new ReadWireInfoLibrary();
        Map<String, Map<String, String>> elecFixedLocationLibrary = readWireInfoLibrary.getElecFixedLocationLibrary();

//        系统
        Map<String, List<String>> systemMap = new HashMap<>();
//         用电器 接口
        Map<String, Map<String, Object>> appMap = new HashMap<>();

        for (Map<String, Object> loopInfo : loopInfos) {
            if (loopInfo.get("所属系统") != null && loopInfo.get("所属系统").toString().length() > 0) {
                if (systemMap.containsKey(loopInfo.get("所属系统"))) {
                    systemMap.get(loopInfo.get("所属系统")).add(loopInfo.get("回路id").toString());
                } else {
                    List<String> list = new ArrayList<>();
                    list.add(loopInfo.get("回路id").toString());
                    systemMap.put(loopInfo.get("所属系统").toString(), list);
                }
            }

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
        Map<String, Object> systemCircuitInfo = new HashMap<>();
        Map<String, Object> elecRelatedCircuitInfo = new HashMap<>();
        Map<String, Object> elecInterfaceRelatedCircuitInfo = new HashMap<>();
        Map<String, Object> bundeleRelatedCircuitInfo = new HashMap<>();

        Map<String, Object> loopInfoDteailList = new CircuitinfoOutPut().circuitinfoOutPut(projectInfo, elecFixedLocationLibrary);
        IntergateCircuitInfo circuitInfoIntergation = new IntergateCircuitInfo();
//        收集所有计算后的回路信息
        Map<String, Object> collectcircuitInfo = new HashMap<>();
        Map<String, Object> twoPoint = (Map<String, Object>) loopInfoDteailList.get("twoPoint");
        Map<String, Object> multiLoopInfos = (Map<String, Object>) loopInfoDteailList.get("multiLoopInfos");
        collectcircuitInfo.putAll(twoPoint);

        Set multiLoopInfosSet = multiLoopInfos.keySet();
        for (Object o : multiLoopInfosSet) {
            Map<String, Object> objectMap1 = (Map<String, Object>) multiLoopInfos.get(o);
            int loopSize = objectMap1.keySet().size();
            for (int i = 1; i < loopSize; i++) {
                Map<String, Object> objectMap = (Map<String, Object>) objectMap1.get("到" + i + "用电器的信息");
                int size = objectMap.keySet().size();
                for (int j = 1; j < size; j++) {
                    Map<String, Object> bestPath = (Map<String, Object>) objectMap.get("最优路径");
                    collectcircuitInfo.put(bestPath.get("回路id").toString(), bestPath);
                }
            }

        }
//        对收集的回路进行有序的排序
//        Map<String,Object> circuitInfo=new HashMap<>();

        List<Map<String, Object>> circuitInfo = new LinkedList<>();
        for (Map<String, Object> loopInfo : loopInfos) {
            Map<String, Object> objectMap = (Map<String, Object>) collectcircuitInfo.get(loopInfo.get("回路id").toString());
            circuitInfo.add(objectMap);
        }
        Map<String, Object> projectCircuitInfo = circuitProjectInfo(collectcircuitInfo);
//            对分支进行计算
        Set<String> set = systemMap.keySet();
        for (String name : set) {
            ;
            List<String> list = systemMap.get(name);
            Map<String, Object> objectMap = circuitInfoIntergation.intergateCircuitInfo(list, collectcircuitInfo);
            Map<String, Object> cloneMap = (Map<String, Object>) objectMap.get("circuitInfoIntergation");
            cloneMap.remove("总理论直径");
            cloneMap.remove("分支直径RGB坐标");
            objectMap.put("circuitInfoIntergation", cloneMap);
            systemCircuitInfo.put(name, objectMap);
        }
//        进行用电器计算
        Set<String> appSet = appMap.keySet();
        for (String name : appSet) {
            Map<String, Object> objectMap = appMap.get(name);
            Set<String> listSet = (Set<String>) objectMap.get("electricalList");
            Map<String, Object> objectMap1 = circuitInfoIntergation.intergateCircuitInfo(listSet.stream().collect(Collectors.toList()), collectcircuitInfo);
            elecRelatedCircuitInfo.put(name, objectMap1);
////            用电器接口集合
            Map<String, Object> interfaceDetailList = (Map<String, Object>) objectMap.get("interfaceMap");
            int size = interfaceDetailList.size();
            if (size > 0) {
                Map<String, Object> objectMap2 = new HashMap<>();
                for (String key : interfaceDetailList.keySet()) {
                    Set<String> list1 = (Set<String>) interfaceDetailList.get(key);
                    Map<String, Object> interfaceCost = circuitInfoIntergation.intergateCircuitInfo(list1.stream().collect(Collectors.toList()), collectcircuitInfo);
                    objectMap2.put(key, interfaceCost);
                }
                elecInterfaceRelatedCircuitInfo.put(name, objectMap2);
            }
        }
//        分支
        for (Map<String, Object> edge : edges) {
            String id = (String) edge.get("分支id编号");
            Map<String, Object> objectMap = circuitInfoByEdge(id, collectcircuitInfo, (String) edge.get("分支名称"));
            bundeleRelatedCircuitInfo.put(id, objectMap);
        }


//        对每一个分支进行成本计算
        Set<String> bundleIdList = bundeleRelatedCircuitInfo.keySet();
        for (String s : bundleIdList) {
            Map<String, Object> objectMap = (Map<String, Object>) bundeleRelatedCircuitInfo.get(s);
            List<String> list = (List<String>) objectMap.get("circuitList");
            CalculateInlineWet calculateInlineWet = new CalculateInlineWet();
            String wet = "";
//           判断这条分支的干湿

            for (Map<String, Object> stringStringMap : edges) {
                if (s.equals(stringStringMap.get("分支id编号"))) {
                    String startPointName = stringStringMap.get("分支起点名称").toString();
                    String endPointName = stringStringMap.get("分支终点名称").toString();
                    String startPoint = getWaterParam(startPointName, (List<Map<String, String>>) projectInfo.get("所有端点信息"));
                    String endPoint = getWaterParam(endPointName, (List<Map<String, String>>) projectInfo.get("所有端点信息"));
                    if ("D".equals(startPoint)) {
                        wet = "D";
                    } else {
                        if ("D".equals(endPoint)) {
                            wet = "D";
                        } else {
                            wet = "W";
                        }
                    }
                }
            }
//            String color = getColorByEdges(list, circuitInfo, wet.equals("W"), elecFixedLocationLibrary);
            Map<String, String> colorMap = getColorByEdges(list, circuitInfo, wet.equals("W"), elecFixedLocationLibrary);
            Map<String, Object> objectMap1 = (Map<String, Object>) objectMap.get("circuitInfoIntergation");
            objectMap1.put("分支打断代价RGB坐标", colorMap.get("color"));
            objectMap1.put("分支打断代价", colorMap.get("cost"));
        }


        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("systemCircuitInfo", systemCircuitInfo);
        resultMap.put("elecRelatedCircuitInfo", elecRelatedCircuitInfo);
        resultMap.put("elecInterfaceRelatedCircuitInfo", elecInterfaceRelatedCircuitInfo);
        resultMap.put("bundeleRelatedCircuitInfo", bundeleRelatedCircuitInfo);
        resultMap.put("circuitInfo", circuitInfo);
        resultMap.put("projectCircuitInfo", projectCircuitInfo);


        ObjectMapper objectMapper = new ObjectMapper();// 创建ObjectMapper实例
        String json = objectMapper.writeValueAsString(resultMap);// 将Map转换为JSON字符串
//        System.out.println("信息汇总:\n" +json);
        return json;
    }

    /**
     * @Description 根据传入的传入的回路集合  计算该条分支下面的成本
     * @input listId  对应的回路id
     * @input circuitList   整个回路整合后的信息
     * @input condition  干湿状况
     * @input elecFixedLocationLibrary 导线选型读取的excel文件
     * @inputExample
     * @Return
     */

    public static Map<String, String> getColorByEdges(List<String> listId, List<Map<String, Object>> circuitInfo, Boolean condition, Map<String, Map<String, String>> elecFixedLocationLibrary) {
        Map<String, String> resultMap = new HashMap<>();

        Double cost = 0.0;
        for (String id : listId) {
            for (Map<String, Object> objectMap : circuitInfo) {
                if (id.equals(objectMap.get("回路id").toString())) {
                    String wireType = objectMap.get("导线选型").toString();
                    Map<String, String> wireTypeMap = (Map<String, String>) elecFixedLocationLibrary.get(wireType);
                    double v = Double.parseDouble(wireTypeMap.get("导线打断成本（元/次）"));
                    cost = cost + v;
                    if (condition) {
                        double v1 = Double.parseDouble(wireTypeMap.get("湿区成本补偿——防水赛（元/个）"));
                        double v2 = Double.parseDouble(wireTypeMap.get("湿区成本补偿——连接器塑壳（元/端）"));
                        cost = cost + v1 * 2 + v2 * 2;
                    }
                }
            }
        }
//        对计算的成本进行取色
        String color = getCostColor(cost);
        resultMap.put("cost", cost.toString());
        resultMap.put("color", color);
        return resultMap;
    }


    /**
     * @Description 根据分支id获取回路信息
     * @input edgeId 分支id
     * @inputExample [199eecf0-3320-4b2a-86e6-036442fdc317,199eecf0-3320-4b2a-86e6-036442fdc317]
     * @input pointList  整车回路整合后的信息
     * @Return 当前分支下面的回路信息
     */
    public static Map<String, Object> circuitInfoByEdge(String edgeId, Map<String, Object> pointList, String edgeName) {

        Map<String, Object> map = new HashMap<>();
//        返回的回路
        List<String> mapList = new ArrayList<>();
//        返回的极值
        Map<String, Object> totalCost = new HashMap<>();
        totalCost.put("总成本", 0.0);
        totalCost.put("回路湿区成本总加成", 0.0);
        totalCost.put("回路打断总成本", 0.0);
        totalCost.put("回路两端端子总成本", 0.0);
        totalCost.put("回路导线总成本", 0.0);
        totalCost.put("回路总重量", 0.0);
        totalCost.put("回路总长度", 0.0);
        totalCost.put("回路分支名称", edgeName);
        double lenght = 0.0;
        DecimalFormat df = new DecimalFormat("0.00");
//        遍历查找分支所经过的回路
        Set<String> stringSet = pointList.keySet();
        for (String s : stringSet) {
            Map<String, Object> objectMap = (Map<String, Object>) pointList.get(s);
            List<String> list = (List<String>) objectMap.get("回路所有分支id");
            if (list.contains(edgeId)) {
                totalCost.put("总成本", Double.parseDouble(df.format(Double.parseDouble(totalCost.get("总成本").toString()) + Double.parseDouble(objectMap.get("回路总成本").toString()))));
                totalCost.put("回路湿区成本总加成", Double.parseDouble(df.format(Double.parseDouble(totalCost.get("回路湿区成本总加成").toString()) + Double.parseDouble(objectMap.get("回路湿区成本加成").toString()))));
                totalCost.put("回路打断总成本", Double.parseDouble(df.format(Double.parseDouble(totalCost.get("回路打断总成本").toString()) + Double.parseDouble(objectMap.get("回路打断成本").toString()))));
                totalCost.put("回路导线总成本", Double.parseDouble(df.format(Double.parseDouble(totalCost.get("回路导线总成本").toString()) + Double.parseDouble(objectMap.get("回路导线成本").toString()))));
                totalCost.put("回路两端端子总成本", Double.parseDouble(df.format(Double.parseDouble(totalCost.get("回路两端端子总成本").toString()) + Double.parseDouble(objectMap.get("回路两端端子成本").toString()))));
                totalCost.put("回路总重量", Double.parseDouble(df.format(Double.parseDouble(totalCost.get("回路总重量").toString()) + Double.parseDouble(objectMap.get("回路重量").toString()))));
                totalCost.put("回路总长度", Double.parseDouble(df.format(Double.parseDouble(totalCost.get("回路总长度").toString()) + Double.parseDouble(objectMap.get("回路长度").toString()))));
                lenght += Double.parseDouble(objectMap.get("回路理论直径").toString()) * Double.parseDouble(objectMap.get("回路理论直径").toString());
                mapList.add(objectMap.get("回路id").toString());
            }
        }

        totalCost.put("总理论直径", Double.parseDouble(df.format(Math.sqrt(lenght) * 1.3)));
        totalCost.put("分支直径RGB坐标", getlengthColor((Double) totalCost.get("总理论直径")));
        map.put("circuitInfoIntergation", totalCost);
        map.put("circuitList", mapList);
        return map;
    }


    /**
     * @Description 根据分支id获取回路信息
     * @input pointList 需要计算的处理后分支信息
     * @Return 当前分支下面的回路信息 包括：总成本、回路湿区成本总加成、回路打断总成本、回路两端端子总成本、回路导线总成本、回路总重量、总理论直径、回路总长度
     */
    public Map<String, Object> circuitProjectInfo(Map<String, Object> pointList) {
//        总成本
        Map<String, Object> totalCost = new HashMap<>();
        totalCost.put("总成本", 0.0);
        totalCost.put("回路湿区成本总加成", 0.0);
        totalCost.put("回路打断总成本", 0.0);
        totalCost.put("回路两端端子总成本", 0.0);
        totalCost.put("回路导线总成本", 0.0);
        totalCost.put("回路总重量", 0.0);
        totalCost.put("回路总长度", 0.0);
        double lenght = 0.0;
        DecimalFormat df = new DecimalFormat("0.00");
        Set multiLoopInfosSet = pointList.keySet();
        for (Object o : multiLoopInfosSet) {
            Map<String, Object> objectMap = (Map<String, Object>) pointList.get(o);
            totalCost.put("总成本", Double.parseDouble(df.format(Double.parseDouble(totalCost.get("总成本").toString()) + Double.parseDouble(objectMap.get("回路总成本").toString()))));
            totalCost.put("回路湿区成本总加成", Double.parseDouble(df.format(Double.parseDouble(totalCost.get("回路湿区成本总加成").toString()) + Double.parseDouble(objectMap.get("回路湿区成本加成").toString()))));
            totalCost.put("回路打断总成本", Double.parseDouble(df.format(Double.parseDouble(totalCost.get("回路打断总成本").toString()) + Double.parseDouble(objectMap.get("回路打断成本").toString()))));
            totalCost.put("回路导线总成本", Double.parseDouble(df.format(Double.parseDouble(totalCost.get("回路导线总成本").toString()) + Double.parseDouble(objectMap.get("回路导线成本").toString()))));
            totalCost.put("回路两端端子总成本", Double.parseDouble(df.format(Double.parseDouble(totalCost.get("回路两端端子总成本").toString()) + Double.parseDouble(objectMap.get("回路两端端子成本").toString()))));
            totalCost.put("回路总重量", Double.parseDouble(df.format(Double.parseDouble(totalCost.get("回路总重量").toString()) + Double.parseDouble(objectMap.get("回路重量").toString()))));
            totalCost.put("回路总长度", Double.parseDouble(df.format(Double.parseDouble(totalCost.get("回路总长度").toString()) + Double.parseDouble(objectMap.get("回路长度").toString()))));
            lenght += Double.parseDouble(objectMap.get("回路理论直径").toString()) * Double.parseDouble(objectMap.get("回路理论直径").toString());
        }

        totalCost.put("总理论直径", Double.parseDouble(df.format(Math.sqrt(lenght) * 1.3)));
        totalCost.put("分支直径RGB坐标", getlengthColor((Double) totalCost.get("总理论直径")));

        return totalCost;
    }


    public static String getWaterParam(String name, List<Map<String, String>> maps) {
        for (Map<String, String> map : maps) {
            if (name.equals(map.get("端点名称"))) {
                return map.get("端点干湿");
            }
        }
        return null;
    }

    public static String getCostColor(double number) {
        if (number == 0) {
            return "rgb(248,246,231)";//米白色
        } else if (number >= 0 && number <= 5) {
            return "rgb(75,0,130)";//蓝紫色
        } else if (number >= 5 && number <= 10) {
            return "rgb(131,100,246)";//蓝紫色
        } else if (number >= 10 && number <= 15) {
            return "rgb(0,0,204)";//纯蓝色
        } else if (number >= 15 && number <= 20) {
            return "rgb(0,102,255)";//浅蓝色
        } else if (number >= 20 && number <= 25) {
            return "rgb(0,153,255)";//浅蓝色
        } else if (number >= 25 && number <= 30) {
            return "rgb(0,255,255)";//青色
        } else if (number >= 30 && number <= 35) {
            return "rgb(0,255,102)";//黄绿色
        } else if (number >= 35 && number <= 40) {
            return "rgb(153,255,0)";//黄绿色
        } else if (number >= 40 && number <= 45) {
            return "rgb(204,255,0)";//黄绿色
        } else if (number >= 45 && number <= 50) {
            return "rgb(255,255,0)";//黄色
        } else if (number >= 50 && number <= 55) {
            return "rgb(255,204,0)";//橙黄色
        } else if (number >= 55 && number <= 60) {
            return "rgb(255,153,0)";//橙色
        } else if (number >= 60 && number <= 65) {
            return "rgb(255,102,0)";//橘红色
        } else if (number >= 65 && number <= 70) {
            return "rgb(255,105,180)";//艳粉色
        } else if (number >= 70 && number <= 75) {
            return "rgb(244,38,241)";//紫红色
        } else if (number >= 75 && number <= 80) {
            return "rgb(255,0,0)";//红色
        } else if (number >= 80 && number <= 85) {
            return "rgb(153,0,0)";//暗红色
        } else if (number >= 85 && number <= 90) {
            return "rgb(192,192,203)";//银灰色
        } else if (number >= 90 && number <= 95) {
            return "rgb(82,82,82)";//深灰色
        } else {
            return "rgb(0,0,0)";//黑色
        }
    }

    //    根据传入的值找到对应的颜色
    public static String getlengthColor(double number) {
        if (number == 0) {
            return "rgb(248,246,231)";//米白色
        } else if (number >= 0 && number <= 5) {
            return "rgb(0,0,255)";//纯蓝色
        } else if (number >= 5 && number <= 10) {
            return "rgb(0,255,255)";//青色
        } else if (number >= 10 && number <= 15) {
            return "rgb(0,255,0)";//纯绿色
        } else if (number >= 15 && number <= 20) {
            return "rgb(127,255,0)";//黄绿色
        } else if (number >= 20 && number <= 25) {
            return "rgb(255,255,0)";//黄色
        } else if (number >= 25 && number <= 30) {
            return "rgb(255,165,0)";//橙色
        } else if (number >= 30 && number <= 35) {
            return "rgb(255,69,0)";//橙红色
        } else if (number >= 35 && number <= 40) {
            return "rgb(255,0,0)";//红色
        } else if (number >= 40 && number <= 45) {
            return "rgb(139,0,0)";//暗红色
        } else {
            return "rgb(0,0,0)";//黑色
        }
    }


}
