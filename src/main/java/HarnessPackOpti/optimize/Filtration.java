package HarnessPackOpti.optimize;

import HarnessPackOpti.Algorithm.FindAllPath;
import HarnessPackOpti.Algorithm.GenerateTopoMatrix;
import HarnessPackOpti.InfoRead.ReadProjectInfo;
import HarnessPackOpti.JsonToMap;
import HarnessPackOpti.test.CalculateCircuitInfo;
import HarnessPackOpti.test.CircuitinfoOutPut;
import HarnessPackOpti.zc.ReadWireInfoLibrary;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.commons.collections4.map.LinkedMap;

import javax.crypto.MacSpi;
import java.io.File;
import java.nio.file.Files;
import java.util.*;
import java.util.stream.Collectors;

public class Filtration {
    public static void main(String[] args) throws Exception {
//        File file = new File("data/DataCoopWithEB/20241009.txt");
//        String jsonContent = new String(Files.readAllBytes(file.toPath()));//将文件中内容转为字符串
//        JsonToMap jsonToMap = new JsonToMap();
//        Map<String, Object> mapFile = jsonToMap.TransJsonToMap(jsonContent);
//        ReadProjectInfo readProjectInfo = new ReadProjectInfo();
//        Map<String, Object> projectInfo = readProjectInfo.getProjectInfo(mapFile);
        long l = System.currentTimeMillis();
        Filtration filtration = new Filtration();
        filtration.filtration();
        System.out.println("耗时："+(System.currentTimeMillis()-l));
    }

    public Map<String, Object> filtration() throws Exception {

        File file = new File("data/DataCoopWithEB/20241009.txt");
        String jsonContent = new String(Files.readAllBytes(file.toPath()));//将文件中内容转为字符串
        JsonToMap jsonToMap = new JsonToMap();
        Map<String, Object> mapFile = jsonToMap.TransJsonToMap(jsonContent);
        ReadProjectInfo readProjectInfo = new ReadProjectInfo();
        Map<String, Object> map = readProjectInfo.getProjectInfo(mapFile);


        List<Map<String, String>> appPositions = (List<Map<String, String>>) map.get("用电器信息");
        List<Map<String, String>> edges = (List<Map<String, String>>) map.get("所有分支信息");

        ReadWireInfoLibrary readWireInfoLibrary = new ReadWireInfoLibrary();
        Map<String, Map<String, String>> elecFixedLocationLibrary = readWireInfoLibrary.getElecFixedLocationLibrary();
//        首先对当前的数据进行一个计算
        CircuitinfoOutPut circuitinfoOutPut = new CircuitinfoOutPut();
        Map<String, Object> objectMap = circuitinfoOutPut.circuitinfoOutPut(map);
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

//        找出所有的功能点
        Map<String, Object> allFunctionalAssociation = funtionBlock((List<Map<String, Object>>) map.get("回路用电器信息"));
        Map<String, List> oneFunctionalAssociation=(Map<String, List>)allFunctionalAssociation.get("oneloopInfoList");
        List<Map<String, Object>> twoFunctionalAssociation=( List<Map<String, Object>>)allFunctionalAssociation.get("twoloopInfoList");
        List<String> pointNameList = findAllPoints((List<Map<String, Object>>) map.get("所有端点信息"));

        //        构建图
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
//        开始遍历每一个功能点
        Set<String> functionNameList = oneFunctionalAssociation.keySet();
//        最总呈现的结果
        Map<String, Object> oneRsult = new HashMap<>();
        GeneralMethod generalMethod = new GeneralMethod();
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
                    Map<String, Object> bestMap = generalMethod.findTwoPointInfo(map,s,nofunctionPoint,adjacencyMatrixGraph, nofunctionName.startsWith("["), elecFixedLocationLibrary, materials);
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
                    Map<String, Object> bestMap = generalMethod.findTwoPointInfo(map,startPoint,endPoint,adjacencyMatrixGraph, false, elecFixedLocationLibrary, materials);
                    funtionCirut.put(startPoint + "->" + endPoint, bestMap);
                }
            }
            twoRsult.put(start + "&" + end, funtionCirut);
        }

        Map<String,Object> result = new HashMap<>();
        result.put("oneRsult", oneRsult);
        result.put("twoRsult", twoRsult);

        return result;
    }


    /**
     * @Description 判断所在点的干湿
     * @input name 路径点名称
     * @inputExample 前围板外中点
     * @input maps 所有端点信息
     * @Return 端点的干湿状态 W
     */
    public static String getWaterParam(String name, List<Map<String, String>> maps) {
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
    public static Map<String, Object> pathSelectBetweenPoint(List<Map<String, Object>> maps) {

        Double minCost = (Double) maps.get(0).get("回路总成本");
        Double maxCost = (Double) maps.get(0).get("回路总成本");
        Double minWeight = (Double) maps.get(0).get("回路重量");
        Double maxWeight = (Double) maps.get(0).get("回路重量");
        Double minLength = (Double) maps.get(0).get("回路长度");
        Double maxLength = (Double) maps.get(0).get("回路长度");
//        首先最大最小值
        for (Map<String, Object> map : maps) {
            if (minCost > (Double) map.get("回路总成本")) {
                minCost = (Double) map.get("回路总成本");
            }
            if (maxCost < (Double) map.get("回路总成本")) {
                maxCost = (Double) map.get("回路总成本");
            }
            if (minWeight > (Double) map.get("回路重量")) {
                minWeight = (Double) map.get("回路重量");
            }
            if (maxWeight < (Double) map.get("回路重量")) {
                maxWeight = (Double) map.get("回路重量");
            }

            if (minLength > (Double) map.get("回路长度")) {
                minLength = (Double) map.get("回路长度");
            }
            if (maxLength < (Double) map.get("回路长度")) {
                maxLength = (Double) map.get("回路长度");
            }
        }
        Map<String, Object> map = new HashMap<>();
        for (Map<String, Object> objectMap : maps) {
            if (map.isEmpty()) {
                map = objectMap;
            } else {
                Double allCost1 = (Double) map.get("回路总成本");
                Double weight1 = (Double) map.get("回路重量");
                Double length1 = (Double) map.get("回路长度");


                Double allCost2 = (Double) objectMap.get("回路总成本");
                Double weight2 = (Double) objectMap.get("回路重量");
                Double length2 = (Double) objectMap.get("回路长度");


                if ((allCost2 - minCost) / (maxCost - minCost) * 0.6 +
                        (weight2 - minWeight) / (maxWeight - minWeight) * 0.3 +
                        (length2 - minLength) / (maxLength - minLength) * 0.1 <
                        (allCost1 - minCost) / (maxCost - minCost) * 0.6 +
                                (weight1 - minWeight) / (maxWeight - minWeight) * 0.3 +
                                (length1 - minLength) / (maxLength - minLength) * 0.1) {
                    map = objectMap;
                }
            }
        }
        return map;
    }

    /**
     * @Description 将路径数字转为点
     * @input numberPath 数字路径
     * @inputExample [23, 17, 135]
     * @input adjacencyMatrixGraph中的allPoint
     * @Return 返回数字对应的点 [仪表线左中点, 前顶横梁左中点, 前舱右纵梁中点]
     */
    public static List<String> convertPathToNumbers(List<Integer> numberPath, List<String> allPoint) {
        List<String> points = new ArrayList<>();
        for (Integer point : numberPath) {
            points.add(allPoint.get(point));
        }
        return points;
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




    public static Map<String,Object> funtionBlock(List<Map<String, Object>> mapList){
        Map<String,Object> resultMap = new HashMap<>();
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






//    public static Map<String, List> funtionBlock(List<Map<String, Object>> mapList) {
////     功能点名称集合
//        Set<String> nameList = new HashSet<>();
////        回路中存在一个功能点回路集合
//
////        回路中存在两个功能点回路集合
//
//        for (Map<String, Object> objectMap : mapList) {
//            Boolean flag = false;
//            if (objectMap.get("回路起点用电器").toString().startsWith("<")) {
//                nameList.add(objectMap.get("回路起点用电器").toString());
//                flag = true;
//            }
//            if (objectMap.get("回路终点用电器").toString().startsWith("<")) {
//                nameList.add(objectMap.get("回路终点用电器").toString());
//                flag = true;
//            }
//            if (flag) {
//                oneloopInfoList.add(objectMap);
//            }
//        }
//        ;
//
//        Map<String, List> map = new HashMap<>();
////        找出功能点相关的回路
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
//        return map;
//    }

    public static List<String> findAllPoints(List<Map<String, Object>> mapList) {
        Set<String> set = new HashSet<>();
        for (Map<String, Object> objectMap : mapList) {
            set.add(objectMap.get("端点名称").toString());
        }
        return set.stream().collect(Collectors.toList());
    }


}
