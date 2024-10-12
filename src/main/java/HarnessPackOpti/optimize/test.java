package HarnessPackOpti.optimize;

import HarnessPackOpti.Algorithm.FindAllPath;
import HarnessPackOpti.Algorithm.GenerateTopoMatrix;
import HarnessPackOpti.InfoRead.ReadProjectInfo;
import HarnessPackOpti.JsonToMap;
import HarnessPackOpti.test.CalculateCircuitInfo;
import HarnessPackOpti.test.CircuitinfoOutPut;
import HarnessPackOpti.zc.ReadWireInfoLibrary;
import org.apache.commons.collections4.map.LinkedMap;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class test {
    //    随机样本数量
    public static final Integer RandomSamleNumber = 10;

    public static void main(String[] args) throws Exception {
        File file = new File("data/DataCoopWithEB/topTen.txt");
        String jsonContent = new String(Files.readAllBytes(file.toPath()));//将文件中内容转为字符串
        variant(jsonContent);
    }

    //    top10的内容进行进一步优化
    public static void variant(String json) throws Exception {
        Filtration filtration = new Filtration();
        Map<String, Object> filtrationResult = filtration.filtration();

        Map<String, Object> twoRsult = (Map<String, Object>) filtrationResult.get("twoRsult");
        Map<String, Object> oneRsult = (Map<String, Object>) filtrationResult.get("oneRsult");

        JsonToMap jsonToMap = new JsonToMap();
        List<Map<String, Object>> mapList = jsonToMap.TransJsonToList(json);


        File file = new File("data/DataCoopWithEB/20241009.txt");
        String jsonContent = new String(Files.readAllBytes(file.toPath()));//将文件中内容转为字符串
        Map<String, Object> mapFile = jsonToMap.TransJsonToMap(jsonContent);
        List<String> pointNameList = findAllPoints((List<Map<String, Object>>) mapFile.get("points"));


//        找出所有的功能点
        List<String> allFunctionPoint = new ArrayList<>();
        Map<String, Object> firstMap = mapList.get(0);
        Map<String, Object> object = (Map<String, Object>) firstMap.get("basket");
        Set<String> stringSet = object.keySet();
        for (String s : stringSet) {
            Map<String, Object> objectMap = (Map<String, Object>) object.get(s);
            List<String> list = (List<String>) objectMap.get("functionPoint");
            allFunctionPoint.addAll(list);
        }
//       按照这个顺序找出前十个最优解中每个功能点对应的篮子
        List<List<String>> reflection = new ArrayList<>();
//        按照这个顺序找出前十个最优解中每个篮子对应的位置点
        List<List<String>> localPoint = new ArrayList<>();
        for (Map<String, Object> objectMap : mapList) {

            List<String> localReflection = new ArrayList<>();

            Map<String, Object> basket = (Map<String, Object>) objectMap.get("basket");

            Set<String> basketname = basket.keySet();
            for (String s : allFunctionPoint) {
                for (String string : basketname) {
                    Map<String, Object> basketContent = (Map<String, Object>) basket.get(string);
                    List<String> list = (List<String>) basketContent.get("functionPoint");
                    if (list.contains(s)) {
                        localReflection.add(String.valueOf(string.replaceAll("[^0-9]", "")));
                    }
                }
            }
            reflection.add(localReflection);
        }

        for (Map<String, Object> objectMap : mapList) {

            List<String> localReflection = new ArrayList<>();

            Map<String, Object> basket = (Map<String, Object>) objectMap.get("basket");

            Set<String> basketname = basket.keySet();
            for (String string : basketname) {
                Map<String, Object> basketContent = (Map<String, Object>) basket.get(string);
                localReflection.add(basketContent.get("adress").toString());
            }

            localPoint.add(localReflection);
        }

//        进行交叉变化
        List<List<String>> reflectionIntersect = intersect(reflection);
        List<List<String>> localPointIntersect = intersect(localPoint);
//       变种的数据
        List<List<String>> variant = variant(localPoint, pointNameList);
        localPointIntersect.addAll(variant);
//        对两个list进行去重
        reflectionIntersect = reflectionIntersect.stream().distinct().collect(Collectors.toList());
        localPointIntersect = localPointIntersect.stream().distinct().collect(Collectors.toList());
//       对篮子和功能点所在的篮子进行重新排列组合
        List<Map<String, Object>> maps = new ArrayList<>();
        for (List<String> list : localPointIntersect) {
            for (List<String> basketreflection : reflectionIntersect) {
                Map<String, Object> map = new LinkedMap<>();
                Map<String, Double> costFunctionData = new HashMap<>();
                costFunctionData.put("总成本", 0.0);
                costFunctionData.put("总长度", 0.0);
                costFunctionData.put("总重量", 0.0);
                map.put("篮子位置", list);
                map.put("功能点排放顺序", allFunctionPoint);
                map.put("功能点对应的篮子位置", basketreflection);
                map.put("篮子功能点", list);
//                计算一个功能点回路在当前篮子里面的成本
                Set<String> oneFuntionPoint = oneRsult.keySet();
                for (String s : oneFuntionPoint) {
//                    功能点在功能点排放顺序中第几个
                    int i = allFunctionPoint.indexOf(s);
//                    找到的功能点对应的篮子
                    String addess = basketreflection.get(i);
//                    对应篮子的位置点名称
                    String basketPointName = list.get(Integer.parseInt(addess)-1);
//                    获取该功能点的所有数据
                    Map<String, Object> objectMap = (Map<String, Object>) oneRsult.get(s);
//                    该功能点在basketPointName 位置时的数据
                    Map<String, Double> pointData = (Map<String, Double>) objectMap.get(basketPointName);
                    costFunctionData.put("总成本", costFunctionData.get("总成本") + pointData.get("总成本"));
                    costFunctionData.put("总长度", costFunctionData.get("总长度") + pointData.get("总长度"));
                    costFunctionData.put("总重量", costFunctionData.get("总重量") + pointData.get("总重量"));
                }

                Set<String> twoFuntionPoint = twoRsult.keySet();
                for (String s : twoFuntionPoint) {
                    String[] split = s.split("&");
//                    功能点在功能点排放顺序中第几个
                    int firstFunctionPoint = allFunctionPoint.indexOf(split[0]);
//                    找到的功能点对应的篮子
                    String addess1 = basketreflection.get(firstFunctionPoint);
//                    对应篮子的位置点名称
                    String basketPointName1 = list.get(Integer.parseInt(addess1)-1);
//                    功能点在功能点排放顺序中第几个
                    int secondFunctionPoint = allFunctionPoint.indexOf(split[0]);
//                    找到的功能点对应的篮子
                    String addess2 = basketreflection.get(secondFunctionPoint);
//                    对应篮子的位置点名称
                    String basketPointName2 = list.get(Integer.parseInt(addess2)-1);
                    Map<String, Object> objectMap = (Map<String, Object>) twoRsult.get(s);
                    Map<String, Object> data = (Map<String, Object>) objectMap.get(basketPointName1 + "->" + basketPointName2);
                    costFunctionData.put("总成本", costFunctionData.get("总成本") + (Double) data.get("回路总成本"));
                    costFunctionData.put("总长度", costFunctionData.get("总长度") + (Double) data.get("回路长度"));
                    costFunctionData.put("总重量", costFunctionData.get("总重量") + (Double) data.get("回路重量"));
                }
                map.put("成本", costFunctionData);
                maps.add(map);
            }
        }


        System.out.println(maps);
    }

    //    交叉方法
    public static List<List<String>> intersect(List<List<String>> list) {
        List<List<String>> result = new ArrayList<>();
        List<String> firstList = list.get(0);
        for (int i = 1; i < list.size(); i++) {

            List<String> comparisonList = list.get(i);
//           将第一个与第二个进行比较
            for (int j = 0; j < firstList.size(); j++) {
                List<String> firstListCopy = new ArrayList<>(firstList);
                if (!firstList.get(j).equals(comparisonList.get(j))) {
                    firstListCopy.set(j, comparisonList.get(j));
                    result.add(firstListCopy);
                }
            }
        }
        return result;
    }

    //    变种
    public static List<List<String>> variant(List<List<String>> list, List<String> points) {
        Random random = new Random();
        List<List<String>> result = new ArrayList<>();
        for (int i = 0; i < RandomSamleNumber; i++) {
            for (List<String> strings : list) {
                for (int j = 0; j < strings.size(); j++) {
                    List<String> stringsCopy = new ArrayList<>(strings);
                    stringsCopy.set(j, points.get(random.nextInt(points.size())));
                    result.add(stringsCopy);
                }
            }
        }
        return result;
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
