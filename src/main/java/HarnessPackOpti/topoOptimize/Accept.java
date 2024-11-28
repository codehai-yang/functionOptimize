package HarnessPackOpti.topoOptimize;

import HarnessPackOpti.InfoRead.ReadWireInfoLibrary;
import HarnessPackOpti.JsonToMap;
import HarnessPackOpti.directlyInterfaces.OptimizeInterfaces;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.poi.util.StringUtil;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.*;
import java.util.stream.Collectors;

public class Accept {
    public static void main(String[] args) throws Exception {
        File file = new File("data/DataCoopWithEB/1114.txt");
        String jsonContent = new String(Files.readAllBytes(file.toPath()));//将文件中内容转为字符串
        Accept accept = new Accept();
        accept.demo(jsonContent);
    }


    //    获取分支中前百分中前百分之25 和回路
    public Map<String, List<String>> demo(String jsonContent) throws Exception {
        OptimizeInterfaces optimizeInterfaces = new OptimizeInterfaces();
        JsonToMap jsonToMap = new JsonToMap();
        ObjectMapper objectMapper = new ObjectMapper();
        Map<String, Object> jsonMap = jsonToMap.TransJsonToMap(jsonContent);
        List<Map<String, Object>> edges = (List<Map<String, Object>>) jsonMap.get("edges");
//        首先对所有的分支进行一个分类    固定的，非固定的
        Map<String, List<String>> completefixedMap = new HashMap<>();
        List<String> normList = new ArrayList<>();
//        分支可供选择的是BS的这种集合
        List<String> edgeChooseBS = new ArrayList<>();
        long l = System.currentTimeMillis();
        System.out.println("开始对txt进行一个分类");
        for (Map<String, Object> edge : edges) {
            normList.add(edge.get("id").toString());
//            勾选的情况为 sc的时候 当作c扔到 fixedList中去
            Map<String, Object> map = (Map<String, Object>) edge.get("optimize");
            if ((Boolean) map.get("B") == true && (Boolean) map.get("S") == true && (Boolean) map.get("C") == false) {
                edgeChooseBS.add(edge.get("id").toString());
            }
//            当只有一个勾选的的情况 将该分支加入对应的框里面
            int trueCount = 0;
            if ((Boolean) map.get("B")) {
                trueCount++;
            }
            if ((Boolean) map.get("S")) {
                trueCount++;
            }
            if ((Boolean) map.get("C")) {
                trueCount++;
            }
            if (trueCount == 1) {
                if ((Boolean) map.get("B")) {
                    if (completefixedMap.containsKey("B")) {
                        completefixedMap.get("B").add(edge.get("id").toString());
                    } else {
                        List<String> list = new ArrayList<>();
                        list.add(edge.get("id").toString());
                        completefixedMap.put("B", list);
                    }
                }

                if ((Boolean) map.get("C")) {
                    if (completefixedMap.containsKey("C")) {
                        completefixedMap.get("C").add(edge.get("id").toString());
                    } else {
                        List<String> list = new ArrayList<>();
                        list.add(edge.get("id").toString());
                        completefixedMap.put("C", list);
                    }
                }
                if ((Boolean) map.get("S")) {
                    if (completefixedMap.containsKey("S")) {
                        completefixedMap.get("S").add(edge.get("id").toString());
                    } else {
                        List<String> list = new ArrayList<>();
                        list.add(edge.get("id").toString());
                        completefixedMap.put("S", list);
                    }
                }
                continue;
            }

        }

//        只要不是指定为B的   全部设置为C   检查是否符合条件
        List<String> onlyNameB = new ArrayList<>();
        if (completefixedMap.containsKey("B")) {
            onlyNameB.addAll(completefixedMap.get("B"));
        }
        List<String> onlyNameS = new ArrayList<>();
        if (completefixedMap.containsKey("S")) {
            List<String> list = completefixedMap.get("S");
            onlyNameS.addAll(list);
        }
        List<Map<String, Object>> coppyedges = edges.stream().collect(Collectors.toList());
        for (Map<String, Object> coppyedge : coppyedges) {
            String id = (String) coppyedge.get("id");
            if (!onlyNameB.contains(id)) {
                coppyedge.put("topologyStatusCode", "C");
            }
        }
        jsonMap.put("edges", coppyedges);
        Map<String, Double> breakCostMap = new HashMap<>();
        String detail = optimizeInterfaces.getOptimizeInterfaces(objectMapper.writeValueAsString(jsonMap));
        Map<String, Object> objectMap = jsonToMap.TransJsonToMap(detail);
        Map<String, Object> bundeleRelatedCircuitInfo = (Map<String, Object>) objectMap.get("bundeleRelatedCircuitInfo");
        List<Map<String, Object>> circuitInfoList = (List<Map<String, Object>>) objectMap.get("circuitInfo");
        for (String s : bundeleRelatedCircuitInfo.keySet()) {
            Map<String, Object> edgeMap = (Map<String, Object>) bundeleRelatedCircuitInfo.get(s);
            Map<String, Object> edgeDetail = (Map<String, Object>) edgeMap.get("circuitInfoIntergation");
            breakCostMap.put(s, Double.parseDouble(edgeDetail.get("分支打断代价") != null ? edgeDetail.get("分支打断代价").toString() : "0"));
        }

        ReadWireInfoLibrary readWireInfoLibrary = new ReadWireInfoLibrary();
        Map<String, Map<String, String>> elecFixedLocationLibrary = readWireInfoLibrary.getElecFixedLocationLibrary();

        Map<String, Map<String, String>> sortedMapExcel = sortMapByInnerCostValue(elecFixedLocationLibrary);
        Map<String, Double> sortedMap = sortMapByDoubleValue(breakCostMap);
//        获取前百分之25的key
        List<String> top25Keys = getTop25Keys(sortedMap);
        List<String> top25KeysExcel = getTop25KeysExcel(sortedMapExcel);
//        获取后百分之25的key
        List<String> getLast25Keys = getLast25Keys(sortedMap);
        List<String> getLast25KeysExcel = getLast25KeysExcel(sortedMapExcel);
//        只要回路导线选型正在这个里面    就将该该回路的途径分支给记录下来
        Set<String> getTopedgeId = new HashSet<>();
        Set<String> getLastedgeId = new HashSet<>();
        for (Map<String, Object> map : circuitInfoList) {
            if (top25KeysExcel.contains(map.get("导线选型").toString())) {
                List<String> list = (List<String>) map.get("回路所有分支id");
                for (String s : list) {
                    if (s.length()>0){
                        getTopedgeId.add(s);
                    }
                }
            }
            if (getLast25KeysExcel.contains(map.get("导线选型").toString())) {
                List<String> list = (List<String>) map.get("回路所有分支id");
                for (String s : list) {
                    if (s.length()>0){
                        getLastedgeId.add(s);
                    }
                }
            }
        }
//        前百分之25的交集
        Set<String> getTopintersection = new HashSet<>(top25Keys);
        getTopintersection.retainAll(getTopedgeId);
//        前百分之25的并集
        Set<String> getTopunion = new HashSet<>(top25Keys);
        getTopunion.addAll(getTopedgeId);

        //        后百分之25的交集
        Set<String> getLastintersection = new HashSet<>(getLast25Keys);
        getLastintersection.retainAll(getLastedgeId);
//        前百分之25的并集
        Set<String> getLastunion = new HashSet<>(getLast25Keys);
        getLastunion.addAll(getLastedgeId);
        Map<String, List<String>> result = new HashMap<>();
        result.put("getTopIntersection", new ArrayList<>(getTopintersection));
        result.put("getTopunion", new ArrayList<>(getTopunion));
        result.put("getLastIntersection", new ArrayList<>(getLastintersection));
        result.put("getLastunion", new ArrayList<>(getLastunion));

        return result;


    }

    public List<String> getTop25KeysExcel(Map<String, Map<String, String>> sortedMap) {
        int size = sortedMap.size();
        int top25Size = (int) Math.ceil(size * 0.3);

        List<String> keysList = new ArrayList<>(sortedMap.keySet());

        List<String> top25Keys = new ArrayList<>();
        for (int i = 0; i < top25Size; i++) {
            top25Keys.add(keysList.get(i));
        }

        return top25Keys;
    }

    public List<String> getTop25Keys(Map<String, Double> sortedMap) {
        int size = sortedMap.size();
        int top25Size = (int) Math.ceil(size * 0.3);

        List<Map.Entry<String, Double>> entryList = new ArrayList<>(sortedMap.entrySet());

        List<String> top25Keys = new ArrayList<>();
        for (int i = 0; i < top25Size; i++) {
            Map.Entry<String, Double> entry = entryList.get(i);
            top25Keys.add(entry.getKey());
        }

        return top25Keys;
    }

    public List<String> getLast25KeysExcel(Map<String, Map<String, String>> sortedMap) {
        int size = sortedMap.size();
        int top25Size = (int) Math.ceil(size * 0.7);

        List<String> keysList = new ArrayList<>(sortedMap.keySet());

        List<String> top25Keys = new ArrayList<>();
        for (int i = top25Size; i < size; i++) {
            top25Keys.add(keysList.get(i));
        }

        return top25Keys;
    }

    public List<String> getLast25Keys(Map<String, Double> sortedMap) {
        int size = sortedMap.size();
        int top25Size = (int) Math.ceil(size * 0.7);

        List<Map.Entry<String, Double>> entryList = new ArrayList<>(sortedMap.entrySet());

        List<String> top25Keys = new ArrayList<>();
        for (int i = top25Size; i < size; i++) {
            Map.Entry<String, Double> entry = entryList.get(i);
            top25Keys.add(entry.getKey());
        }

        return top25Keys;
    }


    public Map<String, Double> sortMapByDoubleValue(Map<String, Double> originalMap) {
        // 将Map的键值对转换为List
        List<Map.Entry<String, Double>> entryList = new ArrayList<>(originalMap.entrySet());

        // 对List进行排序，按照Double值从小到大排序
        entryList.sort((entry1, entry2) -> entry2.getValue().compareTo(entry1.getValue()));

        // 将排序后的List转换回Map，并保持插入顺序（使用LinkedHashMap）
        return entryList.stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (oldValue, newValue) -> oldValue,
                        LinkedHashMap::new
                ));
    }

    public Map<String, Map<String, String>> sortMapByInnerCostValue(Map<String, Map<String, String>> originalMap) {
        List<Map.Entry<String, Map<String, String>>> entryList = new ArrayList<>(originalMap.entrySet());

        entryList.sort((entry1, entry2) -> {
            String costValue1 = entry1.getValue().get("导线单位商务价（元/米）");
            String costValue2 = entry2.getValue().get("导线单位商务价（元/米）");
            return Double.compare(Double.parseDouble(costValue2), Double.parseDouble(costValue1));
        });

        return entryList.stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (oldValue, newValue) -> oldValue,
                        LinkedHashMap::new
                ));
    }

}
