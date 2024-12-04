package HarnessPackOpti.topoOptimize;

import HarnessPackOpti.Algorithm.FindShortestPath;
import HarnessPackOpti.Algorithm.FindTopoBreak;
import HarnessPackOpti.Algorithm.GenerateTopoMatrix;
import HarnessPackOpti.JsonToMap;
import HarnessPackOpti.directlyInterfaces.OptimizeInterfaces;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.poi.ss.usermodel.*;

import java.io.File;
import java.io.FileInputStream;
import java.nio.file.Files;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @ClassName UpdateExcel
 * @Description
 * @Author guochong.ye
 * @Date 2024/12/03/8:46
 */
public class UpdateExcel {
    public static void main(String[] args) throws Exception {
        File file = new File("data/DataCoopWithEB/1114.txt");
        String jsonContent = new String(Files.readAllBytes(file.toPath()));//将文件中内容转为字符串
        UpdateExcel updateExcel = new UpdateExcel();
        updateExcel.updateExcel(jsonContent);
    }

    public void updateExcel(String jsonContent) throws Exception {
        List<Map<String, Object>> result = new ArrayList<>();
        String filePath = "./data/DataCoopWithEB/topo/topo.xlsx";
        FileInputStream inputStream = new FileInputStream(filePath);
        Workbook workbook = WorkbookFactory.create(inputStream);
        Sheet sheet = workbook.getSheetAt(0);
        int lastRowNum = sheet.getLastRowNum();
        for (int i = 340; i < 341; i++) {
            Map<String, Object> resultDetail = new HashMap<>();
            List<String> contentList = new ArrayList<>();
            Map<String, Object> cost = new HashMap<>();
            Row row = sheet.getRow(i);
            cost.put("总成本", Double.parseDouble(getCellFormatValue(row.getCell(2)).toString()));
            for (int j = 5; j < row.getLastCellNum(); j++) {
                contentList.add(getCellFormatValue(row.getCell(j)).toString());
            }
            resultDetail.put("serviceableStatue", contentList);
            resultDetail.put("成本", cost);
            result.add(resultDetail);
        }
        inputStream.close();
        workbook.close();


        JsonToMap jsonToMap = new JsonToMap();
        Map<String, Object> jsonMap = jsonToMap.TransJsonToMap(jsonContent);
        List<Map<String, Object>> edges = (List<Map<String, Object>>) jsonMap.get("edges");
        List<Map<String, String>> appPositions = (List<Map<String, String>>) jsonMap.get("appPositions");
        Map<String, String> projectInfo = (Map<String, String>) jsonMap.get("projectInfo");
        Map<String, Object> topoInfoMap = (Map<String, Object>) jsonMap.get("topoInfo");
        Map<String, Object> projectdetail = (Map<String, Object>) jsonMap.get("projectInfo");
        Map<String, String> eleclection = getEleclection(appPositions);

        Map<String, List<String>> completefixedMap = new HashMap<>();
        Map<String, List<String>> togetherBCMap = new HashMap<>();
        List<String> singleBCList = new ArrayList<>();
        List<String> singleSCList = new ArrayList<>();
        List<String> singleBSList = new ArrayList<>();
        List<String> singleBSCList = new ArrayList<>();
        List<String> normList = new ArrayList<>();
//        初始方案得分支打断状况
        List<String> primeList = new ArrayList<>();
//       穿腔的id
        List<String> wearId = new ArrayList<>();
//        互斥的情况
        Map<String, Map<String, List<String>>> mutexMap = new HashMap<>();
//        互斥团的情况
        Map<String, List<String>> mutexGroupMap = new HashMap<>();
//        多选一的情况
        Map<String, Map<String, List<String>>> chooseOneMap = new HashMap<>();
//        可以变为S的id集合
        List<String> canChangeS = new ArrayList<>();
//        分支可供选择的是BS的这种集合
        List<String> edgeChooseBS = new ArrayList<>();
//       找出那些符合变B的情况：用在随机取B  算闭环平均数
        List<String> conformList = new ArrayList<>();
        long l = System.currentTimeMillis();
        System.out.println("开始对txt进行一个分类");
        for (Map<String, Object> edge : edges) {
            normList.add(edge.get("id").toString());
            primeList.add(edge.get("topologyStatusCode").toString());

//            勾选的情况为 sc的时候 当作c扔到 fixedList中去
            Map<String, Object> map = (Map<String, Object>) edge.get("optimize");

            if (((Boolean) map.get("B") == true && (Boolean) map.get("S") == true) ||
                    ((Boolean) map.get("C") == true && (Boolean) map.get("B") == true) ||
                    ((Boolean) map.get("B") == true && (Boolean) map.get("S") == true && (Boolean) map.get("C") == true)) {
                conformList.add(edge.get("id").toString());
            }

            if ((Boolean) map.get("B") == true && (Boolean) map.get("S") == true && (Boolean) map.get("C") == false) {
                edgeChooseBS.add(edge.get("id").toString());
            }
//            找出那些可变S的情况
            if (map.get("chooseName") == null) {
                if (((Boolean) map.get("B") == true && (Boolean) map.get("S") == true) || ((Boolean) map.get("C") == true && (Boolean) map.get("S") == true)
                        || ((Boolean) map.get("B") == true && (Boolean) map.get("S") == true && (Boolean) map.get("C") == true)) {
                    canChangeS.add(edge.get("id").toString());
                }
            }


//            将穿腔的id添加到wearId中去
            if ((Boolean) map.get("wearName")) {
                wearId.add(edge.get("id").toString());
            }
//            存在互斥的情况 将id添加到mutexMap中去
            if (map.get("mutexName") != null) {
                String mutexName = map.get("mutexName").toString();
                String[] split = mutexName.split("-");
                if (mutexMap.containsKey(split[0])) {
                    Map<String, List<String>> map1 = mutexMap.get(split[0]);
                    if (map1.containsKey(mutexName)) {
                        map1.get(mutexName).add(edge.get("id").toString());
                    } else {
                        List<String> idList = new ArrayList<>();
                        idList.add(edge.get("id").toString());
                        map1.put(mutexName, idList);
                    }
                } else {
                    Map<String, List<String>> sonMap = new HashMap<>();
                    List<String> idList = new ArrayList<>();
                    idList.add(edge.get("id").toString());
                    sonMap.put(mutexName, idList);
                    mutexMap.put(split[0], sonMap);
                }
//                考虑互斥是否存在组团的情况如果存在   记录下来
                if (map.get("group") != null) {
                    if (mutexGroupMap.containsKey(map.get("group").toString())) {
                        mutexGroupMap.get(map.get("group").toString()).add(edge.get("id").toString());
                    } else {
                        List<String> list = new ArrayList<>();
                        list.add(edge.get("id").toString());
                        mutexGroupMap.put(map.get("group").toString(), list);
                    }
                }
                continue;
            }


//            对多选的一个情况进行一个记录
            if (map.get("chooseName") != null) {
                String chooseName = map.get("chooseName").toString();
                List<String> chooselist = new ArrayList<>();
                if ((Boolean) map.get("B")) {
                    chooselist.add("B");
                }
                if ((Boolean) map.get("S")) {
                    chooselist.add("S");
                }
                if ((Boolean) map.get("C")) {
                    chooselist.add("C");
                }

                if (chooseOneMap.containsKey(chooseName)) {
                    chooseOneMap.get(chooseName).put(edge.get("id").toString(), chooselist);
                } else {
                    Map<String, List<String>> listMap = new HashMap<>();
                    listMap.put(edge.get("id").toString(), chooselist);
                    chooseOneMap.put(chooseName, listMap);
                }
                continue;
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

//            是否为cs这种情况   分别放入到对应的集合中去
            if ((Boolean) map.get("B") == false && (Boolean) map.get("S") == true && (Boolean) map.get("C") == true) {
                if (map.get("group") == null) {
                    singleSCList.add(edge.get("id").toString());
                    continue;
                }
            }

//            当前为bs的的
            if ((Boolean) map.get("B") == true && (Boolean) map.get("S") == true && (Boolean) map.get("C") == false) {
                if (map.get("group") == null) {
                    singleBSList.add(edge.get("id").toString());
                    continue;
                }
            }
//            当前为bsc的的
            if ((Boolean) map.get("B") == true && (Boolean) map.get("S") == true && (Boolean) map.get("C") == true) {
                if (map.get("group") == null) {
                    singleBSCList.add(edge.get("id").toString());
                    continue;
                }
            }
//            当前为bc的的
            if ((Boolean) map.get("B") == true && (Boolean) map.get("S") == false && (Boolean) map.get("C") == true) {
                if (map.get("group") == null) {
                    singleBCList.add(edge.get("id").toString());
                    continue;
                }

            }
//            剩下的都是都是在BC中进行一个挑选
            if (map.get("group") == null) {
                singleBCList.add(edge.get("id").toString());
            } else {
                if (togetherBCMap.containsKey(map.get("group").toString())) {
                    togetherBCMap.get(map.get("group").toString()).add(edge.get("id").toString());
                } else {
                    List<String> list = new ArrayList<>();
                    list.add(edge.get("id").toString());
                    togetherBCMap.put(map.get("group").toString(), list);
                }
            }

        }
        List<List<String>> togetherBCList = new ArrayList<>();
        for (String key : togetherBCMap.keySet()) {
            togetherBCList.add(togetherBCMap.get(key));
        }
        List<List<String>> mutexGroupList = new ArrayList<>();
        for (String key : mutexGroupMap.keySet()) {
            mutexGroupList.add(mutexGroupMap.get(key));
        }
        List<Map<String, List<String>>> chooseOneList = new ArrayList<>();
        for (String key : chooseOneMap.keySet()) {
            chooseOneList.add(chooseOneMap.get(key));
        }
        List<Map<String, Object>> mapList = bestOptionVariation(result, singleBCList, singleSCList, singleBSList, singleBSCList, normList, jsonMap, eleclection, wearId,mutexMap,chooseOneList,togetherBCList);
        WriterToCSV writerToCSV = new WriterToCSV();
        writerToCSV.writeToExcel(mapList, "101");
    }

    public Map<String, String> getEleclection(List<Map<String, String>> mapList) {
        Map<String, String> resultMap = new HashMap<>();
        for (Map<String, String> stringMap : mapList) {
            String result = "";
            if (stringMap.get("unregularPointName") != null) {
                result = stringMap.get("unregularPointName");
            } else if (stringMap.get("unregularPointName") == null && stringMap.get("regularPointName") != null) {
                result = stringMap.get("regularPointName");
            } else if (stringMap.get("unregularPointName") == null && stringMap.get("regularPointName") == null) {
                result = null;
            }

            resultMap.put(stringMap.get("appName"), result);

        }
//        System.out.println("从txt中读取到的用电器，经过位置判断后共计"+resultList.size()+"个");
        return resultMap;
    }

    public List<Map<String, Object>> bestOptionVariation(List<Map<String, Object>> findBest,
                                                         List<String> singleBCList,
                                                         List<String> singleSCList,
                                                         List<String> singleBSLis,
                                                         List<String> singleBSCList,
                                                         List<String> normList,
                                                         Map<String, Object> jsonMap,
                                                         Map<String, String> eleclection,
                                                         List<String> wearId,
                                                         Map<String, Map<String, List<String>>> mutexMap,
                                                         List<Map<String, List<String>>> chooseOneList,
                                                         List<List<String>> togetherBCList) throws Exception {
        OptimizeInterfaces optimizeInterfaces = new OptimizeInterfaces();
        ObjectMapper objectMapper = new ObjectMapper();
        JsonToMap jsonToMap = new JsonToMap();
        List<Map<String, Object>> bestOption = new ArrayList<>();
        List<Map<String, Object>> edges = (List<Map<String, Object>>) jsonMap.get("edges");
        List<Map<String, String>> appPositions = (List<Map<String, String>>) jsonMap.get("appPositions");
//        可打B的分支
        List<String> canChangeToB = new ArrayList<>();
        canChangeToB.addAll(singleBCList);
        canChangeToB.addAll(singleBSLis);
        canChangeToB.addAll(singleBSCList);
//        S可还原为C的集合
        List<String> restore = new ArrayList<>();
        restore.addAll(singleSCList);
        restore.addAll(singleBSLis);
        restore.addAll(singleBSCList);
        int asd = 0;
        for (Map<String, Object> map : findBest) {
            System.out.println(asd);
            asd++;
            List<String> canRestoreid = new ArrayList<>();
            //       找出当中可还原S的集合
            Map<String, Double> costDetail = (Map<String, Double>) map.get("成本");
            double costTotal = costDetail.get("总成本");
            List<String> statueList = (List<String>) map.get("serviceableStatue");

//            首先进行一个分支打断代价计算，将当中S的打断代价为0并且在符合分支拓扑约束的条件下 将S改为B
            List<Map<String, Object>> firstEdgesDetail = createNewEdges(statueList, edges, normList);
            jsonMap.put("edges", firstEdgesDetail);
            String  firstoptimizeInterface = optimizeInterfaces.getOptimizeInterfaces(objectMapper.writeValueAsString(jsonMap));
            Map<String, Object> firstObjectMap = jsonToMap.TransJsonToMap(firstoptimizeInterface);
//           计算每一个分支的打断代价
            Map<String, Object> firstbundeleRelatedCircuitInfo = (Map<String, Object>) firstObjectMap.get("bundeleRelatedCircuitInfo");
            Map<String, Double> firstbreakCostMap = new HashMap<>();
            for (String s : firstbundeleRelatedCircuitInfo.keySet()) {
                Map<String, Object> edgeMap = (Map<String, Object>) firstbundeleRelatedCircuitInfo.get(s);
                Map<String, Object> edgeDetail = (Map<String, Object>) edgeMap.get("circuitInfoIntergation");
                firstbreakCostMap.put(s, Double.parseDouble(edgeDetail.get("分支打断代价") != null ? edgeDetail.get("分支打断代价").toString() : "0"));
            }
//            找出分支为S的id
            for (int i = 0; i < statueList.size(); i++) {
                if (statueList.get(i).equals("S")) {
                    String id= normList.get(i);
                    if (firstbreakCostMap.get(id) == 0){
                        List<String> newEdges = statueList.stream().collect(Collectors.toList());
                        newEdges.set(normList.indexOf(id), "B");
                        List<Map<String, Object>> edgesDetail = createNewEdges(newEdges, edges, normList);
                        Boolean flag = checkFirstOption(normList,newEdges,edgesDetail, appPositions, eleclection,mutexMap,chooseOneList,togetherBCList);
                        if (flag){
                            statueList.set(normList.indexOf(id),"B");
                        }
                    }
                }
            }

            for (int i = 0; i < statueList.size(); i++) {
                if (statueList.get(i).equals("S") && restore.contains(normList.get(i))) {
                    canRestoreid.add(normList.get(i));
                }
            }
//            对每一个S 还原成C     检查是否存在闭环  如果存在闭环  在闭环里面能够变为B的分支  检查当前的方案是否合理   合理的情况下计算成本   如果成本与原方案相比小于3  则用该方案
            System.out.println(canRestoreid.size() + "=======");
            int demo = 0;
            for (String s : canRestoreid) {
                System.out.println(demo);
                demo++;
                List<String> newEdges = statueList.stream().collect(Collectors.toList());
                newEdges.set(normList.indexOf(s), "C");
                List<Map<String, Object>> edgesDetail = createNewEdges(newEdges, edges, normList);
//                对当前的方案进行一个检查
                while (true) {
                    List<List<String>> lists = recognizeLoopNew(edgesDetail);
                    Set<String> loopList = new HashSet<>();
                    for (String s1 : wearId) {
                        for (List<String> list : lists) {
                            if (list.contains(s1)) {
                                loopList.addAll(list);
                            }
                        }
                    }
                    loopList.retainAll(canChangeToB);
                    Map<String, Double> costMap = new HashMap<>();
//                如果存在闭环
                    if (loopList.size() == 0) {
                        statueList.set(normList.indexOf(s), "C");
                        break;
                    }
                    if (loopList.size() > 0) {
                        for (String s1 : loopList) {
                            List<String> calculateLoop = newEdges.stream().collect(Collectors.toList());
                            calculateLoop.set(normList.indexOf(s1), "B");
                            List<Map<String, Object>> calculateEdgesDetail = createNewEdges(calculateLoop, edges, normList);
                            Boolean sonSate = checkFirstOption(calculateEdgesDetail, appPositions, eleclection);
                            if (!sonSate) {
                                continue;
                            }
                            jsonMap.put("edges", calculateEdgesDetail);
                            String optimizeInterfacesresult = optimizeInterfaces.getOptimizeInterfaces(objectMapper.writeValueAsString(jsonMap));
                            Map<String, Object> objectMap = jsonToMap.TransJsonToMap(optimizeInterfacesresult);
                            Map<String, Object> projectCircuitInfo = (Map<String, Object>) objectMap.get("projectCircuitInfo");
                            Double currentalCost = (Double) projectCircuitInfo.get("总成本");
                            costMap.put(s1, currentalCost);
                        }
                    }
                    if (costMap.size() > 0) {
                        String minKey = null;
                        double minValue = Double.MAX_VALUE;
                        for (Map.Entry<String, Double> entry : costMap.entrySet()) {
                            if (entry.getValue() < minValue) {
                                minValue = entry.getValue();
                                minKey = entry.getKey();
                            }
                        }
                        Double aDouble = costMap.get(minKey);
                        if (aDouble - costTotal < 3) {
                            newEdges.set(normList.indexOf(minKey), "B");
                            edgesDetail = createNewEdges(newEdges, edges, normList);
                            statueList.set(normList.indexOf(s), "C");
                            statueList.set(normList.indexOf(minKey), "B");
                            costTotal = aDouble;
                        }
                    }
                }
            }
            List<Map<String, Object>> EdgesDetail = createNewEdges(statueList, edges, normList);
            Boolean sonSate = checkFirstOption(EdgesDetail, appPositions, eleclection);
            if (!sonSate) {
                continue;
            }
            jsonMap.put("edges", EdgesDetail);
            String optimizeInterface = optimizeInterfaces.getOptimizeInterfaces(objectMapper.writeValueAsString(jsonMap));
            Map<String, Object> objectMap = jsonToMap.TransJsonToMap(optimizeInterface);
//           计算每一个分支的打断代价
            Map<String, Object> bundeleRelatedCircuitInfo = (Map<String, Object>) objectMap.get("bundeleRelatedCircuitInfo");
            Map<String, Double> breakCostMap = new HashMap<>();
            for (String s : bundeleRelatedCircuitInfo.keySet()) {
                Map<String, Object> edgeMap = (Map<String, Object>) bundeleRelatedCircuitInfo.get(s);
                Map<String, Object> edgeDetail = (Map<String, Object>) edgeMap.get("circuitInfoIntergation");
                breakCostMap.put(s, Double.parseDouble(edgeDetail.get("分支打断代价") != null ? edgeDetail.get("分支打断代价").toString() : "0"));
            }
            breakCostMap=sortMapByDoubleValue(breakCostMap);
//            满足条件的分支打断代价等于0的分支id
            List<String> list0 = new ArrayList<>();
//            找出当中分支打断代价等于0的分支
            breakCostMap.entrySet().stream().filter(entry -> entry.getValue() ==0).forEach(entry -> {
                String key = entry.getKey();
                list0.add(key);
            });
            for (String s : list0) {
                List<String> newEdges = statueList.stream().collect(Collectors.toList());
                newEdges.set(normList.indexOf(s), "B");
                List<Map<String, Object>> edgesDetail = createNewEdges(newEdges, edges, normList);
//                对当前的方案进行一个检查
                Boolean flag = checkFirstOption(normList,newEdges,edgesDetail, appPositions, eleclection,mutexMap,chooseOneList,togetherBCList);
                if (flag) {
                    statueList.set(normList.indexOf(s), "B");
                }else {
                    continue;
                }
            }



//           将分支打断代价小于三块的改为B 计算总成本，如果新的总成本不超过之前的三块  则就用这个方案
            List<Map<String, Object>> betweenEdgeresult = createNewEdges(statueList, edges, normList);
            jsonMap.put("edges", betweenEdgeresult);
            String betweenoptimizeInterfacesresult = optimizeInterfaces.getOptimizeInterfaces(objectMapper.writeValueAsString(jsonMap));
            Map<String, Object> betweenobjectMapresult = jsonToMap.TransJsonToMap(betweenoptimizeInterfacesresult);
            Map<String, Object> betweenprojectCircuitInfo = (Map<String, Object>) betweenobjectMapresult.get("projectCircuitInfo");
            Double betweencurrentalCost = (Double) betweenprojectCircuitInfo.get("总成本");
//            找出分支打断代价小于3的id
            List<String> list3 = new ArrayList<>();
            breakCostMap.entrySet().stream().filter(entry -> 0< entry.getValue() && entry.getValue()< 3).forEach(entry -> {
                String key = entry.getKey();
                list3.add(key);
            });
//            list3逐一进行检擦
            for (String s : list3) {
                List<String> newEdges = statueList.stream().collect(Collectors.toList());
                newEdges.set(normList.indexOf(s), "B");
                List<Map<String, Object>> edgesDetail = createNewEdges(newEdges, edges, normList);
                Boolean flag = checkFirstOption(normList,newEdges,edgesDetail, appPositions, eleclection,mutexMap,chooseOneList,togetherBCList);
                if (flag) {
                    jsonMap.put("edges", edgesDetail);
                    String betweenoptimizeInterfacesresultSon = optimizeInterfaces.getOptimizeInterfaces(objectMapper.writeValueAsString(jsonMap));
                    Map<String, Object> betweenobjectMapresultSon = jsonToMap.TransJsonToMap(betweenoptimizeInterfacesresultSon);
                    Map<String, Object> betweenprojectCircuitInfoSon = (Map<String, Object>) betweenobjectMapresultSon.get("projectCircuitInfo");
                    Double betweencurrentalCostSon = (Double) betweenprojectCircuitInfoSon.get("总成本");

                    if (betweencurrentalCostSon < betweencurrentalCost || betweencurrentalCostSon-betweencurrentalCost<2) {
                        statueList.set(normList.indexOf(s), "B");
                        betweencurrentalCost = betweencurrentalCostSon;
                    }
                }else {
                    continue;
                }
            }


//            对最终的方案进行一个计算  并且按照格式进行一个返回
            List<Map<String, Object>> finalEdgeresult = createNewEdges(statueList, edges, normList);
            jsonMap.put("edges", finalEdgeresult);
            String optimizeInterfacesresult = optimizeInterfaces.getOptimizeInterfaces(objectMapper.writeValueAsString(jsonMap));
            Map<String, Object> objectMapresult = jsonToMap.TransJsonToMap(optimizeInterfacesresult);
            Map<String, Object> projectCircuitInfo = (Map<String, Object>) objectMapresult.get("projectCircuitInfo");
            Map<String, Double> finalCostDetail = new HashMap<>();
            finalCostDetail.put("总成本", (Double) projectCircuitInfo.get("总成本"));
            finalCostDetail.put("总长度", (Double) projectCircuitInfo.get("回路总长度"));
            finalCostDetail.put("总重量", (Double) projectCircuitInfo.get("回路总重量"));
            Map<String, Object> finalResult = new HashMap<>();
            finalResult.put("成本", finalCostDetail);
            finalResult.put("serviceableStatue", statueList);
            System.out.println(statueList);
            finalResult.put("serviceableEdges", finalEdgeresult);
            bestOption.add(finalResult);
        }
        return bestOption;
    }


    public Boolean checkFirstOption(List<String> normList, List<String> changeList, List<Map<String, Object>> edges,
                                    List<Map<String, String>> appPositions, Map<String, String> eleclection,
                                    Map<String, Map<String, List<String>>> mutexMap,
                                    List<Map<String, List<String>>> chooseOneList,
                                    List<List<String>> togetherBCList) {
//        组团的检查
        for (List<String> list : togetherBCList) {
            String statue = changeList.get(normList.indexOf(list.get(0)));
            for (String s : list) {
                if (!statue.equals(changeList.get(normList.indexOf(s)))) {
                    return false;
                }
            }
        }

//        对多选一的情况进行一个检查   首先检查分支状态是否符合要求   其次再检查C的数量
        for (Map<String, List<String>> map : chooseOneList) {
            int numberC = 0;
            Set<String> set = map.keySet();
            for (String s : set) {
                int i = normList.indexOf(s);
                String s1 = changeList.get(i);
                List<String> list = map.get(s);
                if (!list.contains(s1)) {
                    return false;
                }
                if (s1.equals("C")) {
                    numberC++;
                }

            }
            if (numberC > 1) {
                return false;
            }
        }


        //       对互斥的情况进行一个检查
        Set<String> mutexName = mutexMap.keySet();
        for (String s : mutexName) {
            Map<String, List<String>> listMap = mutexMap.get(s);
            Set<String> sonset = listMap.keySet();
            int cycleNumber = 1;
            String statue = null;
            for (String edgeId : sonset) {
                List<String> list = listMap.get(edgeId);
                if (cycleNumber == 1) {
                    statue = changeList.get(normList.indexOf(list.get(0)));
                    if (statue.equals("B")) {
                        for (String topologyStatusCode : list) {
                            if (!changeList.get(normList.indexOf(topologyStatusCode)).equals("B")) {
                                return false;
                            }
                        }
                    } else {
                        for (String topologyStatusCode : list) {
                            if (!(changeList.get(normList.indexOf(topologyStatusCode)).equals("C") || changeList.get(normList.indexOf(topologyStatusCode)).equals("S"))) {
                                return false;
                            }
                        }
                    }
                } else {
                    if (statue.equals("B")) {
                        for (String topologyStatusCode : list) {
                            if (!(changeList.get(normList.indexOf(topologyStatusCode)).equals("C") || changeList.get(normList.indexOf(topologyStatusCode)).equals("S") || changeList.get(normList.indexOf(topologyStatusCode)).equals("B"))) {
                                return false;
                            }
                        }
                    } else {
                        for (String topologyStatusCode : list) {
                            if (!changeList.get(normList.indexOf(topologyStatusCode)).equals("B")) {
                                return false;
                            }
                        }
                    }
                }
                cycleNumber++;
            }
        }


        List<String> strPointNameList = new ArrayList<>();
        List<String> endPointNameList = new ArrayList<>();
        Integer number = 0;
        for (Map<String, Object> k : edges) {
            if (k.get("topologyStatusCode").toString().equals("B")) {
                number++;
            }
            strPointNameList.add(k.get("startPointName").toString());
            endPointNameList.add(k.get("endPointName").toString());
        }
        List<List<String>> branchBreakList = new ArrayList<>();
        for (Map<String, Object> edge : edges) {
            if (edge.get("topologyStatusCode").equals("B")) {
                List<String> interruptedEdgelist = new ArrayList<>();
                interruptedEdgelist.add(edge.get("startPointName").toString());
                interruptedEdgelist.add(edge.get("endPointName").toString());
                branchBreakList.add(interruptedEdgelist);
            }
        }
        GenerateTopoMatrix adjacencyMatrixGraph = new GenerateTopoMatrix(strPointNameList, endPointNameList, branchBreakList);//获取邻接矩阵基本信息
        adjacencyMatrixGraph.adjacencyMatrix();//构建邻接矩阵列表及数组
        adjacencyMatrixGraph.addEdge();//为邻接矩阵添加”边“元素
        adjacencyMatrixGraph.getAdj();

        FindTopoBreak breakRecognize = new FindTopoBreak();
        List<List<String>> breakRec = breakRecognize.recognizeBreak(adjacencyMatrixGraph.getAdj(),
                adjacencyMatrixGraph.getAllPoint());
//            2、 每个用电器周围至少存在一个分支  3、生成的方案必须使得每个回路导通
        if (breakRec.size() != 1) {
            return false;
        }

        Boolean edgesFlag = true;

        for (Map<String, String> appPosition : appPositions) {
            if (!appPosition.get("appName").startsWith("[")) {
                String pointName = eleclection.get(appPosition.get("appName"));
                if (!checkElecEdge(pointName, edges)) {
                    return false;
                }
            }
        }

        if (breakRec.size() == 1 && edgesFlag) {
            return true;
        }
        return false;
    }


    public List<Map<String, Object>> createNewEdges(List<String> edgeStatue, List<Map<String, Object>> edgeDetails, List<String> normList) {
        List<Map<String, Object>> newEdges = edgeDetails.stream().collect(Collectors.toList());
        for (Map<String, Object> newEdge : newEdges) {
            String id = (String) newEdge.get("id");
            int number = normList.indexOf(id);
            newEdge.put("topologyStatusCode", edgeStatue.get(number));
        }
        return newEdges;
    }

    public Boolean checkFirstOption(List<Map<String, Object>> edges, List<Map<String, String>> appPositions, Map<String, String> eleclection) {


        List<String> strPointNameList = new ArrayList<>();
        List<String> endPointNameList = new ArrayList<>();
        Integer number = 0;
        for (Map<String, Object> k : edges) {
            if (k.get("topologyStatusCode").toString().equals("B")) {
                number++;
            }
            strPointNameList.add(k.get("startPointName").toString());
            endPointNameList.add(k.get("endPointName").toString());
        }
        List<List<String>> branchBreakList = new ArrayList<>();
        for (Map<String, Object> edge : edges) {
            if (edge.get("topologyStatusCode").equals("B")) {
                List<String> interruptedEdgelist = new ArrayList<>();
                interruptedEdgelist.add(edge.get("startPointName").toString());
                interruptedEdgelist.add(edge.get("endPointName").toString());
                branchBreakList.add(interruptedEdgelist);
            }
        }
        GenerateTopoMatrix adjacencyMatrixGraph = new GenerateTopoMatrix(strPointNameList, endPointNameList, branchBreakList);//获取邻接矩阵基本信息
        adjacencyMatrixGraph.adjacencyMatrix();//构建邻接矩阵列表及数组
        adjacencyMatrixGraph.addEdge();//为邻接矩阵添加”边“元素
        adjacencyMatrixGraph.getAdj();

        FindTopoBreak breakRecognize = new FindTopoBreak();
        List<List<String>> breakRec = breakRecognize.recognizeBreak(adjacencyMatrixGraph.getAdj(),
                adjacencyMatrixGraph.getAllPoint());
//            2、 每个用电器周围至少存在一个分支  3、生成的方案必须使得每个回路导通
        if (breakRec.size() > 1) {
            return false;
        }

        Boolean edgesFlag = true;

        for (Map<String, String> appPosition : appPositions) {
            if (!appPosition.get("appName").startsWith("[")) {
                String pointName = eleclection.get(appPosition.get("appName"));
                if (!checkElecEdge(pointName, edges)) {
                    return false;
                }
            }
        }

        if (breakRec.size() == 1 && edgesFlag) {
            return true;
        }
        return false;
    }

    private static Object getCellFormatValue(Cell cell) {
        Object cellvalue = "";
        if (cell != null) {
            switch (cell.getCellTypeEnum()) {
                case NUMERIC:
                    cellvalue = String.valueOf(cell.getNumericCellValue());
                    break;
                case FORMULA: {
                    cellvalue = cell.getDateCellValue();
                    break;
                }
                case STRING:
                    cellvalue = cell.getRichStringCellValue().getString();
                    break;
                default:
                    cellvalue = "";
            }
        } else {
            cellvalue = "";
        }
        return cellvalue;
    }

    public List<List<String>> recognizeLoopNew(List<Map<String, Object>> edges) {


        List<String> strPointNameList = new ArrayList<>();
        List<String> endPointNameList = new ArrayList<>();
        List<List<String>> branchBreakList = new ArrayList<>();
        for (Map<String, Object> k : edges) {
            strPointNameList.add((String) k.get("startPointName"));
            endPointNameList.add((String) k.get("endPointName"));
        }
        for (Map<String, Object> edge : edges) {
            if (edge.get("topologyStatusCode").equals("B") || edge.get("topologyStatusCode").equals("S")) {
                List<String> interruptedEdgelist = new ArrayList<>();
                interruptedEdgelist.add(edge.get("startPointName").toString());
                interruptedEdgelist.add(edge.get("endPointName").toString());
                branchBreakList.add(interruptedEdgelist);
            }
        }
        GenerateTopoMatrix adjacencyMatrixGraph = new GenerateTopoMatrix(strPointNameList, endPointNameList, branchBreakList);//获取邻接矩阵基本信息
        adjacencyMatrixGraph.adjacencyMatrix();//构建邻接矩阵列表及数组
        adjacencyMatrixGraph.addEdge();//为邻接矩阵添加”边“元素
        adjacencyMatrixGraph.getAdj();

        List<String> allPoint = adjacencyMatrixGraph.getAllPoint();
        List<List<Integer>> adj = adjacencyMatrixGraph.getAdj();


        List<List<String>> recognizeLoop = new ArrayList<>();
//        对分支进行循环
        for (Map<String, Object> objectMap : edges) {
            if (objectMap.get("topologyStatusCode").toString().equalsIgnoreCase("B") || objectMap.get("topologyStatusCode").toString().equalsIgnoreCase("S")) {
                continue;
            }
//            获取到分支起点和分支终点
            String startPointName = (String) objectMap.get("startPointName");
            String endPointName = (String) objectMap.get("endPointName");
//            判断分支起点或者分支终点是否存在在allpoint里面  不存在直接跳出当前循环
            if (!allPoint.contains(startPointName) || !allPoint.contains(endPointName)) {
                continue;
            }
            Integer startPointNumber = allPoint.indexOf(startPointName);
            Integer endPointNumber = allPoint.indexOf(endPointName);
//            拷贝一份adj
            List<List<Integer>> copyAdj = new ArrayList<>(adj);
//            删除当前与他有关的分支有关的路劲关系
            copyAdj.get(startPointNumber).remove(endPointNumber);
            copyAdj.get(endPointNumber).remove(startPointNumber);
//            查看删除后的adj的是否存在最短路劲的状况
            FindShortestPath findShortestPath = new FindShortestPath();
            List<Integer> shortestPathBetweenTwoPoint = findShortestPath.findShortestPathBetweenTwoPoint(copyAdj, startPointNumber, endPointNumber);
            if (shortestPathBetweenTwoPoint != null) {
                recognizeLoop.add(findPathLoop(allPoint, shortestPathBetweenTwoPoint, edges));
            }
        }
        return recognizeLoop;

    }

    public List<String> findPathLoop(List<String> allPoints, List<Integer> path, List<Map<String, Object>> edges) {
        List<String> list = new ArrayList<>();
        for (Integer integer : path) {
            list.add(allPoints.get(integer));
        }

        Set<String> set = new HashSet<>();

        for (int i = 0; i < list.size(); i++) {
            if (i != list.size() - 1) {
                set.add(list.get(i) + "-" + list.get(i + 1));
                set.add(list.get(i + 1) + "-" + list.get(i));
            } else {
                set.add(list.get(i) + "-" + list.get(0));
                set.add(list.get(0) + "-" + list.get(i));
            }
        }
        List<String> edgeNameList = new ArrayList<>();
        for (Map<String, Object> edge : edges) {
            String startPointName = (String) edge.get("startPointName");
            String endPointName = (String) edge.get("endPointName");
            String name = (String) edge.get("edgeName");
            if (set.contains(name)) {
                String edgeName = edge.get("id").toString();
                edgeNameList.add(edgeName);
            }
        }
        return edgeNameList;
    }

    public boolean checkElecEdge(String pointName, List<Map<String, Object>> edges) {
        for (Map<String, Object> edge : edges) {
            if ((edge.get("startPointName").toString().equals(pointName) || edge.get("endPointName").toString().equals(pointName)) && !edge.get("topologyStatusCode").toString().equalsIgnoreCase("B")) {
                return true;
            }
        }
        return false;
    }

    public Map<String, Double> sortMapByDoubleValue(Map<String, Double> originalMap) {
        // 将Map的键值对转换为List
        List<Map.Entry<String, Double>> entryList = new ArrayList<>(originalMap.entrySet());

        // 对List进行排序，按照Double值从小到大排序
        entryList.sort((entry1, entry2) -> entry1.getValue().compareTo(entry2.getValue()));

        // 将排序后的List转换回Map，并保持插入顺序（使用LinkedHashMap）
        return entryList.stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (oldValue, newValue) -> oldValue,
                        LinkedHashMap::new
                ));
    }
}
