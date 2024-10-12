package HarnessPackOpti.optimize;

import HarnessPackOpti.InfoRead.ReadProjectInfo;
import HarnessPackOpti.JsonToMap;
import HarnessPackOpti.test.ProjectCircuitInfoOutput;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.commons.collections4.map.LinkedMap;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.*;
import java.util.stream.Collectors;

public class FuntionOptimize {
    public static void main(String[] args) throws Exception {

        File file = new File("data/DataCoopWithEB/20241009.txt");
        String jsonContent = new String(Files.readAllBytes(file.toPath()));//将文件中内容转为字符串
        JsonToMap jsonToMap = new JsonToMap();
        Map<String, Object> mapFile = jsonToMap.TransJsonToMap(jsonContent);;
        List<Map<String, Object>> mapList = functionOptimize(mapFile);


    }

    //    篮子数量
    public static final Integer ControllerNumber = 3;
    //    随机样本数量
    public static final Integer RandomSamleNumber = 100;

    public static List<Map<String, Object>> functionOptimize(Map<String, Object> map) throws Exception {
//      获取素有的用电器位置信息
        List<Map<String, Object>> appPositions = (List<Map<String, Object>>) map.get("appPositions");
//       查找出当中所有的功能点
        List<String> functionPointList = funtionBlock((List<Map<String, Object>>) map.get("loopInfos"));
//       查找出所有的位置点信息
        List<String> pointNameList = findAllPoints((List<Map<String, Object>>) map.get("points"));

        List<Map<String, Object>> radomList = new LinkedList<>();

//       循环一定的次数
        for (int i = 0; i < RandomSamleNumber; i++) {
            Map<String, Object> basket = findBasket(functionPointList, pointNameList);
//       txt中用电器位置信息添加宫殿点位置信息
            Set<String> set = basket.keySet();
            for (String name : set) {
                Map<String, Object> objectMap = (Map<String, Object>) basket.get(name);
//           为支点名称
                String address = objectMap.get("adress").toString();
                List<String> list = (List<String>) objectMap.get("functionPoint");
//                查找到对应的功能点位置信息并修改位置信息
                for (Map<String, Object> appPosition : appPositions) {
                    for (String s : list) {
                        if (s.equals(appPosition.get("appName"))){
                            appPosition.put("unregularPointName",address);
                        }
                    }
                }
            }
//            将新生成的txtMap转为json格式
            ObjectMapper objectMapper = new ObjectMapper();// 创建ObjectMapper实例
            String newTxt = objectMapper.writeValueAsString(map);// 将Map转换为JSON字符串
//            计算新生成的txt的运行结果
            ProjectCircuitInfoOutput projectCircuitInfoOutput=new ProjectCircuitInfoOutput();
            String result = projectCircuitInfoOutput.projectCircuitInfoOutput(newTxt);
//            将运行结果的string格式转为map格式
            JsonToMap jsonToMap = new JsonToMap();
            Map<String, Object> resultMap= jsonToMap.TransJsonToMap(result);

            Map<String, Object> projectInfo = new HashMap<>();
            projectInfo.put("basket", basket);
            projectInfo.put("projectInfo", resultMap.get("projectCircuitInfo"));
            projectInfo.put("radomNumber", "第" + (i + 1) + "样本数量");
            radomList.add(projectInfo);
        }
//       找出当中最优的十条样本信息
        List<Map<String, Object>> best = findBest(radomList);
        return best;
    }

    //    对每个样本进行计算找出当中最优的是个值
    public static List<Map<String, Object>> findBest(List<Map<String, Object>> radomList) {
//       找出当中的最大值最小值


        Double minCost = (Double) ((Map<String, Object>) radomList.get(0).get("projectInfo")).get("总成本");
        Double maxCost = (Double) ((Map<String, Object>) radomList.get(0).get("projectInfo")).get("总成本");
        Double minWeight = (Double) ((Map<String, Object>) radomList.get(0).get("projectInfo")).get("回路总重量");
        Double maxWeight = (Double) ((Map<String, Object>) radomList.get(0).get("projectInfo")).get("回路总重量");
        Double minLength = (Double) ((Map<String, Object>) radomList.get(0).get("projectInfo")).get("回路总长度");
        Double maxLength = (Double) ((Map<String, Object>) radomList.get(0).get("projectInfo")).get("回路总长度");
//        首先最大最小值
        for (Map<String, Object> map : radomList) {
            if (minCost > (Double) ((Map<String, Object>)map.get("projectInfo")).get("总成本")) {
                minCost = (Double) ((Map<String, Object>)map.get("projectInfo")).get("总成本");
            }
            if (maxCost < (Double) ((Map<String, Object>)map.get("projectInfo")).get("总成本")) {
                maxCost = (Double) ((Map<String, Object>)map.get("projectInfo")).get("总成本");
            }
            if (minWeight > (Double) ((Map<String, Object>)map.get("projectInfo")).get("回路总重量")) {
                minWeight = (Double) ((Map<String, Object>)map.get("projectInfo")).get("回路总重量");
            }
            if (maxWeight < (Double) ((Map<String, Object>)map.get("projectInfo")).get("回路总重量")) {
                maxWeight = (Double) ((Map<String, Object>)map.get("projectInfo")).get("回路总重量");
            }

            if (minLength > (Double) ((Map<String, Object>)map.get("projectInfo")).get("回路总长度")) {
                minLength = (Double) ((Map<String, Object>)map.get("projectInfo")).get("回路总长度");
            }
            if (maxLength < (Double) ((Map<String, Object>)map.get("projectInfo")).get("回路总长度")) {
                maxLength = (Double) ((Map<String, Object>)map.get("projectInfo")).get("回路总长度");
            }
        }
//        对每一个list 添加一个评分
        for (Map<String, Object> map : radomList) {
            Double allCost = (Double) ((Map<String, Object>)map.get("projectInfo")).get("总成本");
            Double weight= (Double) ((Map<String, Object>)map.get("projectInfo")).get("回路总重量");
            Double length = (Double) ((Map<String, Object>)map.get("projectInfo")).get("回路总长度");
            Double score = (allCost - minCost) / (maxCost - minCost) * 0.6 + (weight - minWeight) / (maxWeight - minWeight) * 0.3 + (length - minLength) / (maxLength - minLength) * 0.1 ;
            map.put("score", score);
        }
        List<Map<String, Object>> score = findTopTenMinDoubleMaps(radomList, "score");
        for (Map<String, Object> objectMap : score) {
            objectMap.remove("score");
        }
        return score;
    }



    public static List<Map<String, Object>> findTopTenMinDoubleMaps(List<Map<String, Object>> maps, String key) {
        return maps.stream()
                .sorted((m1, m2) -> {
                    Double value1 = getDoubleValue(m1, key);
                    Double value2 = getDoubleValue(m2, key);
                    return value1.compareTo(value2);
                })
                .limit(10)
                .collect(Collectors.toList());
    }

    private static Double getDoubleValue(Map<String, Object> map, String key) {
        Object value = map.get(key);
        if (value instanceof Double) {
            return (Double) value;
        } else {
            return Double.MAX_VALUE;
        }
    }




    //   寻找篮子和分配功能点所在的篮子
    public static Map<String, Object> findBasket(List<String> functionPointList, List<String> pointNameList) {
        Map<String, Object> map = new HashMap<>();
        Random random = new Random();
//       分配篮子的位置
        for (int i = 0; i < ControllerNumber; i++) {
            Map<String, Object> basketMap = new HashMap<>();
            basketMap.put("adress", pointNameList.get(random.nextInt(pointNameList.size())));
            basketMap.put("functionPoint", new ArrayList<String>());
            map.put("第" + (i + 1) + "位置点", basketMap);
        }
//        分配功能点在哪一个篮子里面
        for (int i = 0; i < functionPointList.size(); i++) {
            int controllerQuantity = random.nextInt(ControllerNumber);
            Map<String, Object> objectMap = (Map<String, Object>) map.get("第" + (controllerQuantity + 1) + "位置点");
            List<String> list = (List<String>) objectMap.get("functionPoint");
            list.add(functionPointList.get(i));
            objectMap.put("functionPoint", list);
        }
        return map;
    }

    //   获取所有的功能点
    public static List<String> funtionBlock(List<Map<String, Object>> mapList) {
        Set<String> nameList = new HashSet<>();
        for (Map<String, Object> objectMap : mapList) {
            if (objectMap.get("startApp").toString().startsWith("<")) {
                nameList.add(objectMap.get("startApp").toString());
            }
            if (objectMap.get("endApp").toString().startsWith("<")) {
                nameList.add(objectMap.get("endApp").toString());
            }

        }
        return nameList.stream().collect(Collectors.toList());
    }

    //   获取所有的位置点信息
    public static List<String> findAllPoints(List<Map<String, Object>> mapList) {
        Set<String> set = new HashSet<>();
        for (Map<String, Object> objectMap : mapList) {
            set.add(objectMap.get("pointName").toString());
        }
        return set.stream().collect(Collectors.toList());
    }

}
