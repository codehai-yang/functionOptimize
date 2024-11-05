package HarnessPackOpti.asd;

import HarnessPackOpti.Algorithm.FindAllPath;
import HarnessPackOpti.Algorithm.GenerateTopoMatrix;
import HarnessPackOpti.CircuitInfoCalculate.CalculateCircuitInfo;
import org.apache.commons.collections4.map.LinkedMap;

import java.io.IOException;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

//  给定两个位置点名称、项目信息、导线选型、是否包含焊点、导线选型信息，返回两个点之间的所有路径及成本

public class CalculateCircuitCostWeightasd {

    /**
     * @Description
     * @input projectInfo  整个txt文件解析完成的信息
     * @input startPoint    起点的位置信息
     * @input endPoint     终点的位置信息
     * @input adjacencyMatrixGraph   生成的拓扑图
     * @input whetherJoint   是否存在焊点  true：存在 flase：不存在
     * @input elecFixedLocationLibrary  excel导线选型的信息
     * @input materials   导线选型
     * @inputExample
     * @Return
     */

    public void findTwoPointInfo(Map<String, Object> projectInfo, String startPoint, String endPoint,
                                 GenerateTopoMatrix adjacencyMatrixGraph, Boolean whetherJoint,
                                 Map<String, Map<String, String>> elecFixedLocationLibrary,
                                 String materials,
                                 String id) throws IOException {
        List<Map<String, String>> pointList = (List<Map<String, String>>) projectInfo.get("所有端点信息");
//        根据导线选型选择对应的信息
        Map<String, String> materialsMsg = elecFixedLocationLibrary.get(materials);
        FindAllPath findAllPath = new FindAllPath();
        List<Map<String, Object>> pathList = new ArrayList<>();
        System.out.println(id);
        if (id.equals("35a44b95-c884-4801-9c82-7996979db4af")) {
            int asd = 1;
        }
//            获取回路的所有路径
        List<List<Integer>> allPathBetweenTwoPoint = findAllPath.findAllPathBetweenTwoPoint(adjacencyMatrixGraph.getAdj(), adjacencyMatrixGraph.getAllPoint().indexOf(startPoint), adjacencyMatrixGraph.getAllPoint().indexOf(endPoint));
//       成本计算

        DecimalFormat df = new DecimalFormat("0.00");
        for (List<Integer> list : allPathBetweenTwoPoint) {
            Map<String, Object> sinaglePath = new LinkedMap<>();
            CalculateCircuitInfo acceptLoopInfo = new CalculateCircuitInfo();
//           将路径中的数字转化为对应的名称
            List<String> listname = convertPathToNumbers(list, adjacencyMatrixGraph.getAllPoint());
//            计算该条路径成本
            Map<String, Object> twoPointMsg = acceptLoopInfo.calculateCircuitInfo(materials, listname, projectInfo, elecFixedLocationLibrary);
//               计算两端连接器干湿
            String startParam = "";
            String endParam = "";

            if (whetherJoint) {
                twoPointMsg.put("端子成本", Double.parseDouble(materialsMsg.get("端子成本（元/端）")));
                startParam = getWaterParam(listname.get(0), pointList);
            } else {
                twoPointMsg.put("端子成本", Double.parseDouble(materialsMsg.get("端子成本（元/端）")) * 2);
                startParam = getWaterParam(listname.get(0), pointList);
                endParam = getWaterParam(listname.get(listname.size() - 1), pointList);
            }
//            回路两端湿区数量
            Integer wetNumber = 0;
            if ("w".toUpperCase().equals(startParam)) {
                wetNumber++;
            }
            if ("w".toUpperCase().equals(endParam)) {
                wetNumber++;
            }

            sinaglePath.put("湿区两端连接器成本补偿", df.format(Double.parseDouble(materialsMsg.get("湿区成本补偿——连接器塑壳（元/端）")) * wetNumber));
            sinaglePath.put("湿区两端防水塞成本补偿", df.format(Double.parseDouble(materialsMsg.get("湿区成本补偿——防水赛（元/个）")) * wetNumber));
            sinaglePath.put("回路总成本", df.format(Double.parseDouble(sinaglePath.get("湿区两端连接器成本补偿").toString()) + Double.parseDouble(sinaglePath.get("湿区两端防水塞成本补偿").toString())
                    + Double.parseDouble(twoPointMsg.get("inline湿区防水塞成本补偿").toString()) + Double.parseDouble(twoPointMsg.get("inline湿区连接器成本补偿").toString()) + Double.parseDouble(twoPointMsg.get("回路打断成本").toString())
                    + Double.parseDouble(twoPointMsg.get("端子成本").toString()) + Double.parseDouble(twoPointMsg.get("回路导线成本").toString())));
            sinaglePath.put("回路湿区成本加成", df.format(Double.parseDouble(sinaglePath.get("湿区两端连接器成本补偿").toString())) + df.format(Double.parseDouble(sinaglePath.get("湿区两端防水塞成本补偿").toString()))
                    + df.format(Double.parseDouble(twoPointMsg.get("inline湿区防水塞成本补偿").toString())) + df.format(Double.parseDouble(twoPointMsg.get("inline湿区连接器成本补偿").toString())));
            sinaglePath.put("回路重量", df.format(Double.parseDouble(twoPointMsg.get("回路重量").toString())));
            sinaglePath.put("回路长度", df.format(Double.parseDouble(twoPointMsg.get("回路长度").toString())));
            pathList.add(sinaglePath);
        }

//        对当前的路径取最优的一种情况
        Map<String, Object> bestMap = pathSelectBetweenPoint(pathList);


        List<Map<String, Object>> writerMap = new ArrayList<>();
        String mark="0";
        for (Map<String, Object> objectMap : pathList) {
            Map<String, Object> map = new LinkedMap<>();
            map.put("回路长度", objectMap.get("回路长度"));
            map.put("回路重量", objectMap.get("回路重量"));
            map.put("回路总成本", objectMap.get("回路总成本"));
            map.put("id", id);
            if (objectMap.get("回路长度").equals(bestMap.get("回路长度")) && objectMap.get("回路重量").equals(bestMap.get("回路重量")) && objectMap.get("回路总成本").equals(bestMap.get("回路总成本"))) {
                map.put("choose", "1");
            } else {
                map.put("choose", "0");
            }

            if (id.equals("b946ed62-2988-4455-837d-fc2bbeaa2d06")) {
                int a = 1;
            }
            if (  map.get("choose").toString().equals("1") &&  pathList.size() != 1 && (Double.parseDouble(objectMap.get("回路总成本").toString())==(Double) bestMap.get("minCost") || Double.parseDouble(objectMap.get("回路重量").toString())==(Double) bestMap.get("minWeight"))) {
              if ( Double.parseDouble(objectMap.get("回路总成本").toString())==(Double) bestMap.get("minCost") && Double.parseDouble(objectMap.get("回路重量").toString())==(Double) bestMap.get("minWeight") ) {
                  mark="0";
              }else {
                  mark="1";
              }
            }

            writerMap.add(map);
        }


        WriteExcelasd writeExcelasd = new WriteExcelasd();
        writeExcelasd.writeContentToExcel(writerMap,mark);
        int asdasdas = 1;


//        allPathBetweenTwoPoint=null ;
//        return bestMap;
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
     * @Description 根据位置点名称查找位置点id
     * @input appName 位置点名称
     * @inputExample 前围板外中点
     * @input pointList  txt解析完成后当中所有端点信息
     * @inputExample 前围板外中点
     * @Return 返回位置点名称的id f753b6fe-39bd-4602-8cb3-b663c79af003
     */

    public String findIdByName(String appName, List<Map<String, String>> pointList) {
        String node = "";
        for (Map<String, String> stringMap : pointList) {
            if (stringMap.get("端点名称").equals(appName)) {
                node = stringMap.get("端点id编号");
                return node;
            }
        }
        return node;
    }

    /**
     * @Description 获取最优的一条路径（首先找出这些回路中的 回路总成本、回路总量、回路长度的最大值和最小值 然后按照 （总成本-总成本最小值）/（总成本最大值-总成本最大值）+（回路长度-回路长度最小值）/（回路长度最大值-回路长度最大值）+（回路重量-回路重量最小值）/（回路重量最大值-回路重量最大值） 其值最小的一条回路 ）
     * @input maps:所有路径信息
     * @Return 最优的一条路径
     */
    public Map<String, Object> pathSelectBetweenPoint(List<Map<String, Object>> maps) {

        Double minCost = Double.parseDouble(maps.get(0).get("回路总成本").toString());
        Double maxCost = Double.parseDouble(maps.get(0).get("回路总成本").toString());
        Double minWeight = Double.parseDouble(maps.get(0).get("回路重量").toString());
        Double maxWeight = Double.parseDouble(maps.get(0).get("回路重量").toString());
        Double minLength = Double.parseDouble(maps.get(0).get("回路长度").toString());
        Double maxLength = Double.parseDouble(maps.get(0).get("回路长度").toString());
//        首先最大最小值
        for (Map<String, Object> map : maps) {
            if (minCost > Double.parseDouble(map.get("回路总成本").toString())) {
                minCost = Double.parseDouble(map.get("回路总成本").toString());
            }
            if (maxCost < Double.parseDouble(map.get("回路总成本").toString())) {
                maxCost = Double.parseDouble(map.get("回路总成本").toString());
            }
            if (minWeight > Double.parseDouble(map.get("回路重量").toString())) {
                minWeight = Double.parseDouble(map.get("回路重量").toString());
            }
            if (maxWeight < Double.parseDouble(map.get("回路重量").toString())) {
                maxWeight = Double.parseDouble(map.get("回路重量").toString());
            }

            if (minLength > Double.parseDouble(map.get("回路长度").toString())) {
                minLength = Double.parseDouble(map.get("回路长度").toString());
            }
            if (maxLength < Double.parseDouble(map.get("回路长度").toString())) {
                maxLength = Double.parseDouble(map.get("回路长度").toString());
            }
        }
        Map<String, Object> map = new HashMap<>();
        for (Map<String, Object> objectMap : maps) {
            if (map.isEmpty()) {
                map = objectMap;
            } else {
                Double allCost1 = Double.parseDouble(map.get("回路总成本").toString());
                Double weight1 = Double.parseDouble(map.get("回路重量").toString());
                Double length1 = Double.parseDouble(map.get("回路长度").toString());


                Double allCost2 = Double.parseDouble(objectMap.get("回路总成本").toString());
                Double weight2 = Double.parseDouble(objectMap.get("回路重量").toString());
                Double length2 = Double.parseDouble(objectMap.get("回路长度").toString());


                if ((allCost2 - minCost) / ((maxCost - minCost) + 0.0001) * 0.6 +
                        (weight2 - minWeight) / ((maxWeight - minWeight) + 0.0001) * 0.3 +
                        (length2 - minLength) / ((maxLength - minLength) + 0.0001) * 0.1 <
                        (allCost1 - minCost) / ((maxCost - minCost) + 0.0001) * 0.6 +
                                (weight1 - minWeight) / ((maxWeight - minWeight) + 0.0001) * 0.3 +
                                (length1 - minLength) / ((maxLength - minLength) + 0.0001) * 0.1) {
                    map = objectMap;
                }
            }
        }
        map.put("minCost", minCost);
        map.put("minWeight", minWeight);
        return map;
    }


}
