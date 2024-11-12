package HarnessPackOpti.topoOptimize;

import HarnessPackOpti.Algorithm.FindShortestPath;
import HarnessPackOpti.Algorithm.FindTopoBreak;
import HarnessPackOpti.Algorithm.GenerateTopoMatrix;
import HarnessPackOpti.JsonToMap;
import HarnessPackOpti.ProjectInfoOutPut.ProjectCircuitInfoOutput;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.*;
import java.util.stream.Collectors;

public class ToPoOptimize {
    //    随机变换样本数量
    public static Integer LessRandomSamleNumber = 30;
    //    top几的数量规定
    public static final Integer TopNumber = 10;
    //    每次迭代最优的成本
    public static Map<String, Double> BestCost = new HashMap<>();
    //    最优样本重复次数
    public static Integer BestRepetitionNumber = 0;
    //    迭代重复的次数限值
    public static Integer IterationRestrictNumber = 10;
    //    自动补全上限次数
    public static Integer AutoComplete = 50;
    //    定义一个仓库
    public static List<List<String>> WareHouse = new ArrayList<>();
    //   每次生成的样本数量
    public static Integer SimpleNumber = 1000;

    //   每次随机取B的次数
    public static Integer RandomFrequency = 50;

    public void topoOptimize(String jsonContent) throws Exception {
        WriterToCSV writerToCSV = new WriterToCSV();
        JsonToMap jsonToMap = new JsonToMap();
        Map<String, Object> jsonMap = jsonToMap.TransJsonToMap(jsonContent);
        List<Map<String, Object>> edges = (List<Map<String, Object>>) jsonMap.get("edges");
        List<Map<String, String>> appPositions = (List<Map<String, String>>) jsonMap.get("appPositions");
        Map<String, String> eleclection = getEleclection(appPositions);
//        首先对所有的分支进行一个分类    固定的，非固定的
        Map<String, List<String>> completefixedMap = new HashMap<>();
        Map<String, List<String>> togetherBCMap = new HashMap<>();
        List<String> singleBCList = new ArrayList<>();
        List<String> singleSCList = new ArrayList<>();
        List<String> singleBSList = new ArrayList<>();
        List<String> singleBSCList = new ArrayList<>();
        List<String> normList = new ArrayList<>();
//       穿腔的id
        List<String> wearId = new ArrayList<>();
//        互斥的情况
        Map<String, Map<String, List<String>>> mutexMap = new HashMap<>();
        for (Map<String, Object> edge : edges) {
            normList.add(edge.get("id").toString());
//            勾选的情况为 sc的时候 当作c扔到 fixedList中去
            Map<String, Object> map = (Map<String, Object>) edge.get("optimize");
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
                }
                continue;
            }

//            当前为bs的的
            if ((Boolean) map.get("B") == false && (Boolean) map.get("S") == true && (Boolean) map.get("C") == true) {
                if (map.get("group") == null) {
                    singleBSList.add(edge.get("id").toString());
                }
                continue;
            }
//            当前为bsc的的
            if ((Boolean) map.get("B") == true && (Boolean) map.get("S") == true && (Boolean) map.get("C") == true) {
                if (map.get("group") == null) {
                    singleBSCList.add(edge.get("id").toString());
                }
                continue;
            }
//            当前为bs的的
            if ((Boolean) map.get("B") == true && (Boolean) map.get("S") == true && (Boolean) map.get("C") == false) {
                if (map.get("group") == null) {
                    singleSCList.add(edge.get("id").toString());
                }
                continue;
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

        //        将统一的map格式改为list
        List<List<String>> togetherBCList = new ArrayList<>();
        for (String key : togetherBCMap.keySet()) {
            togetherBCList.add(togetherBCMap.get(key));
        }

        //       找出那些符合变B的情况
        List<String> conformList = new ArrayList<>();
        conformList.addAll(singleBCList);
        conformList.addAll(singleBSList);
        conformList.addAll(singleBSCList);
        for (List<String> list : togetherBCList) {
            conformList.add(list.get(0));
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
//        可以变为S的id集合
        List<String> canChangeS = new ArrayList<>();
        canChangeS.addAll(singleSCList);
        canChangeS.addAll(singleBSList);
        canChangeS.addAll(singleBSCList);
//   initialScheme  当前方案下的分支打断情况
        List<String> initialScheme = new ArrayList<>();
        List<Map<String, Object>> coppyedges = edges.stream().collect(Collectors.toList());
        for (Map<String, Object> coppyedge : coppyedges) {
            String id = (String) coppyedge.get("id");
            if (!onlyNameB.contains(id)) {
                coppyedge.put("topologyStatusCode", "C");
                initialScheme.add("C");
            } else {
                initialScheme.add("B");
            }
        }

//        Boolean firstState = checkFirstOption(normList, initialScheme, coppyedges, appPositions, eleclection, mutexMap);
//        if (!firstState) {
//            return;
//        }
//        从第一个B开始循环    selectNumberB 选取的B的数量
        int selectNumberB = 1;
//        每个B对应的的平均闭环数量
        Map<Integer, Double> averageNumberB = new HashMap<>();
        while (true) {

            System.out.println(selectNumberB + "----------------------------------------------------");
//            是否结束当前循环
            Boolean breakLoop = false;
//            闭环总数
            Double loopTotal = 0.0;
//            累计样本成功数量
            Double simpleSuccess = 0.0;
//            累计样本失败数量
            int simpleFail = 0;
            while (true) {

//                 在符合要求的范围内选定量的数量
                List<String> list = selectId(conformList, selectNumberB);
//                needCahngeId  选取的点当中可能存在组团的情况，
                List<String> needCahngeId = new ArrayList<>();
                for (String s : list) {
                    List<String> changeId = new ArrayList<>();
                    changeId.add(s);
                    for (List<String> strings : togetherBCList) {
                        if (strings.contains(s)) {
                            changeId = strings;
                        }
                    }
                    needCahngeId.addAll(changeId);
                }
//                检查是否符合用电器周围是否存在分支  以及所有回路是否导通的要求
                List<String> changeList = initialScheme.stream().collect(Collectors.toList());
                List<Map<String, Object>> coppysonedges = edges.stream().collect(Collectors.toList());
                for (String s : needCahngeId) {
                    int i = normList.indexOf(s);
                    changeList.set(i, "B");
                }
                for (String s : onlyNameS) {
                    int i = normList.indexOf(s);
                    changeList.set(i, "S");
                }
                for (Map<String, Object> coppyedge : coppysonedges) {
                    String id = (String) coppyedge.get("id");
                    int number = normList.indexOf(id);
                    String s = changeList.get(number);
                    coppyedge.put("topologyStatusCode", s);
                }
                Boolean sonSate = checkFirstOption(coppysonedges, appPositions, eleclection, mutexMap);
//                计算当前方案的分支闭合数量  对应的数量进行一个添加
                if (sonSate) {
                    List<List<String>> lists = recognizeLoopNew(coppysonedges);
                    simpleSuccess++;
//                    System.out.println(simpleSuccess + "--------" + lists.size() + "---------" + simpleFail);
                    loopTotal = loopTotal + lists.size();
                } else {
                    simpleFail++;
                }
                if (simpleSuccess > (conformList.size() / 2 + 1) || simpleFail > 10000) {
                    if (simpleSuccess != 0.0) {
                        double v = loopTotal / simpleSuccess;
                        if (v < 1) {
                            breakLoop = true;
                            break;
                        } else {
                            averageNumberB.put(selectNumberB, v);
                            break;
                        }
                    } else {
                        breakLoop = true;
                        break;
                    }
                }
            }
            if (breakLoop) {
                break;
            }
            selectNumberB++;
        }

        //        对当前的平均数做一个排序找到第一个闭合平均值小于6的B的数量
        List<Map.Entry<Integer, Double>> list = new ArrayList<>(averageNumberB.entrySet());
        Collections.sort(list, new Comparator<Map.Entry<Integer, Double>>() {
            @Override
            public int compare(Map.Entry<Integer, Double> o1, Map.Entry<Integer, Double> o2) {
                return o2.getValue().compareTo(o1.getValue());
            }
        });
        Integer minLoopNumber = null;
        Integer maxLoopNumber = null;
        for (Map.Entry<Integer, Double> entry : list) {
            if (entry.getValue() < 10 && minLoopNumber == null) {
                minLoopNumber = entry.getKey();
            }
        }
        if (list.size() > 0) {
            maxLoopNumber = list.get(list.size() - 1).getKey();
        }
//        接下来就是根据上面找到的key进行一个样本的创建
        List<List<String>> simpleList = initialOptimize(minLoopNumber, maxLoopNumber, initialScheme, togetherBCList, conformList, normList, onlyNameS, edges, appPositions, eleclection, mutexMap);

//      对初始的方案进行整车信息计算   然后整理出每一个分支所需要的打断代价
//        breakCostMap  每个分支的打断代价

        List<Map<String, Object>> findBest = changeAndFindBest(simpleList, edges, normList, wearId, canChangeS, jsonMap);
//        将结果记录到excel中去
        writerToCSV.writeToExcel(findBest, "初始样本");
        int hybridizationNumber = 1;
//       对初始方案进行进行一个记录  并且开启迭代
        while (true) {
//            只有当迭代的结果top1都是同一个值的时候    才结束迭代
            List<Map<String, Object>> hybridization = hybridization(findBest, onlyNameS, normList, conformList, togetherBCList, canChangeS, edges, appPositions, eleclection, mutexMap, minLoopNumber, maxLoopNumber, initialScheme, wearId, jsonMap);
            writerToCSV.writeToExcel(hybridization, Integer.toString(hybridizationNumber));
            if (hybridizationNumber == 1) {
                double costTotal = Double.parseDouble(((Map<String, Object>) hybridization.get(0).get("成本")).get("总成本").toString());
                double costLenth = Double.parseDouble(((Map<String, Object>) hybridization.get(0).get("成本")).get("总长度").toString());
                double costWeight = Double.parseDouble(((Map<String, Object>) hybridization.get(0).get("成本")).get("总重量").toString());
                BestCost.put("总成本", costTotal);
                BestCost.put("总长度", costLenth);
                BestCost.put("总重量", costWeight);
            } else {
                double costTotal = Double.parseDouble(((Map<String, Object>) hybridization.get(0).get("成本")).get("总成本").toString());
                double costLenth = Double.parseDouble(((Map<String, Object>) hybridization.get(0).get("成本")).get("总长度").toString());
                double costWeight = Double.parseDouble(((Map<String, Object>) hybridization.get(0).get("成本")).get("总重量").toString());
//            当前最优解中的长度判断当前的成本、长度、重量是都一样
                if (Math.abs(BestCost.get("总成本") - costTotal) < 0.000001
                        && Math.abs(BestCost.get("总长度") - costLenth) < 0.000001
                        && Math.abs(BestCost.get("总重量") - costWeight) < 0.000001) {
                    BestRepetitionNumber = BestRepetitionNumber + 1;
                } else {
                    BestRepetitionNumber = 0;
                    BestCost.put("总成本", costTotal);
                    BestCost.put("总长度", costLenth);
                    BestCost.put("总重量", costWeight);
                }
            }
            if (BestRepetitionNumber == IterationRestrictNumber) {
                break;
            }
            hybridizationNumber++;
        }
    }


    /**
     * @Description 根据给定的top10进行一个不断的迭代
     * @input findBest   给定的top10
     * @input onlyNameS  只能为S的分支
     * @input normList   分支的排放顺序
     * @input conformList  可以变为B的分支id集合
     * @input togetherBCList  组团的分支id集合
     * @input canChangeS 可以改为s分支
     * @input edges txt当中对应的分支信息
     * @input appPositions  txt中对应的用电器西悉尼
     * @input eleclection   用电器对应的位置点
     * @input mutexMap  互斥情况存储
     * @input minLoopNumber 最小选取B的数量
     * @input maxLoopNumber 最大选取B的数量
     * @input initialScheme 初始化的分支打断情况（除了固定B的别的全为C）
     * @input wearId 存在穿腔的分支id
     * @input jsonMap 将txt转为Map
     * @input breakCostMap  每个分支打断的成本集合
     * @Return
     */
    public List<Map<String, Object>> hybridization(List<Map<String, Object>> findBest,
                                                   List<String> onlyNameS,
                                                   List<String> normList,
                                                   List<String> conformList,
                                                   List<List<String>> togetherBCList,
                                                   List<String> canChangeS,
                                                   List<Map<String, Object>> edges,
                                                   List<Map<String, String>> appPositions,
                                                   Map<String, String> eleclection,
                                                   Map<String, Map<String, List<String>>> mutexMap,
                                                   int minLoopNumber, int maxLoopNumber,
                                                   List<String> initialScheme,
                                                   List<String> wearId,
                                                   Map<String, Object> jsonMap) throws Exception {
        List<List<String>> simple = new ArrayList<>();
//        首先将给定的top10的方案进行一个还原   将里面符合要求的S改为C
        List<List<String>> topTenList = new ArrayList<>();
        for (Map<String, Object> objectMap : findBest) {
            List<String> serviceableStatue = (List<String>) objectMap.get("serviceableStatue");
            List<String> copyList = serviceableStatue.stream().collect(Collectors.toList());
            for (int i = 0; i < serviceableStatue.size(); i++) {
                if (serviceableStatue.get(i).equals("S")) {
                    String id = normList.get(i);
                    if (canChangeS.contains(id)) {
                        copyList.set(i, "C");
                    }
                }
            }
            topTenList.add(copyList);
        }

//        将之前的top10的方案也添加到新的容器里面
        simple.addAll(topTenList);
//        对top10进行一个变异
        List<List<String>> changeBtoC = new ArrayList<>(topTenList);
        List<List<String>> changeCtoB = new ArrayList<>(topTenList);
        for (int i = 0; i < 3; i++) {
            List<List<String>> bToc = new ArrayList<>();
            List<List<String>> cTob = new ArrayList<>();

            for (List<String> list : topTenList) {
                for (int j = 0; j < list.size(); j++) {
                    List<String> copyList = list.stream().collect(Collectors.toList());
                    List<Map<String, Object>> copyEdges = edges.stream().collect(Collectors.toList());
                    if (conformList.contains(normList.get(j))) {
                        List<String> needChange=new ArrayList<>();
                        needChange.add(normList.get(j));
//                        判断这个id是否在组团里面
                        for (List<String> strings : togetherBCList) {
                            if (strings.contains(normList.get(j))){
                                needChange=strings;
                            }
                        }
                        if (list.get(j).equals("B")) {
                            for (String s : needChange) {
                                int index = normList.indexOf(s);
                                copyList.set(index, "C");
                            }
//                           修改完成检擦是否符合要求
                            for (Map<String, Object> coppyedge : copyEdges) {
                                String id = (String) coppyedge.get("id");
                                int number = normList.indexOf(id);
                                coppyedge.put("topologyStatusCode", copyList.get(number));
                            }
                            Boolean flag = checkFirstOption(copyEdges, appPositions, eleclection, mutexMap);
                            if (flag) {
                                bToc.add(copyList);
                            }
                        } else if (list.get(j).equals("C")) {
                            for (String s : needChange) {
                                int index = normList.indexOf(s);
                                copyList.set(index, "B");
                            }
                            for (Map<String, Object> coppyedge : copyEdges) {
                                String id = (String) coppyedge.get("id");
                                int number = normList.indexOf(id);
                                coppyedge.put("topologyStatusCode", copyList.get(number));
                            }
                            Boolean flag = checkFirstOption(copyEdges, appPositions, eleclection, mutexMap);
                            if (flag) {
                                cTob.add(copyList);
                            }
                        }
                    }


                }


            }
            changeBtoC.addAll(bToc);
            changeCtoB.addAll(cTob);
        }


//       根据 topTenList 进行一个变异  直达最终的变异结果不符合前面的要求
//        for (List<String> list : topTenList) {
//            int changeBNumber = 1;
//            while (true) {
//                int successNumber = 0;
//                int FailNumber = 0;
//                for (int i = 0; i < RandomFrequency; i++) {
//                    List<String> selectIdList = selectId(list, changeBNumber);
//                    //                needCahngeId  选取的点当中可能存在组团的情况，
//                    List<String> needCahngeId = new ArrayList<>();
//                    for (String s : selectIdList) {
//                        List<String> changeId = new ArrayList<>();
//                        changeId.add(s);
//                        for (List<String> strings : togetherBCList) {
//                            if (strings.contains(s)) {
//                                changeId = strings;
//                            }
//                        }
//                        needCahngeId.addAll(changeId);
//                    }
//
//                    //                检查是否符合用电器周围是否存在分支  以及所有回路是否导通的要求
//                    List<String> changeList = list.stream().collect(Collectors.toList());
//                    List<Map<String, Object>> coppysonedges = edges.stream().collect(Collectors.toList());
//                    for (String s : needCahngeId) {
//                        int addressNumber = normList.indexOf(s);
//                        changeList.set(addressNumber, "B");
//                    }
//                    for (Map<String, Object> coppyedge : coppysonedges) {
//                        String id = (String) coppyedge.get("id");
//                        int number = normList.indexOf(id);
//                        String s = changeList.get(number);
//                        coppyedge.put("topologyStatusCode", s);
//                    }
//                    Boolean sonSate = checkFirstOption(normList, changeList, coppysonedges, appPositions, eleclection, mutexMap);
//                    //               判断生成的list  是否在仓库里界面    再判断是否在resultList集合里面
//                    if (sonSate) {
//                        successNumber++;
//                        if (!containsList(changeList, WareHouse)) {
//                            if (!containsList(changeList, simple)) {
//                                simple.add(changeList);
//                            }
//                        }
//                    } else {
//                        FailNumber++;
//                    }
//                }
//                if (successNumber == 0) {
//                    break;
//                }
//
//            }
//        }
        int filledNumber = 0;
//      然后随机生成一定数量的样本  直到 simple的数量大于等SimpleNumber时结束补充
        while (simple.size() > SimpleNumber) {
            List<List<String>> lists = initialOptimize(minLoopNumber, maxLoopNumber, initialScheme, togetherBCList, conformList, normList, onlyNameS, edges, appPositions, eleclection, mutexMap);
            for (List<String> list : lists) {
                if (!containsList(list, simple)) {
                    simple.add(list);
                }
            }

            if (filledNumber > AutoComplete) {
                break;
            }
            filledNumber++;

        }
//        接下来就是对simple 进行一个分支闭环的检查
        List<Map<String, Object>> mapList = changeAndFindBest(simple, edges, normList, wearId, canChangeS, jsonMap);
        return mapList;
    }


    /**
     * @Description: 根据给定的分支打断状况集合（符合要求的） 对他们进行一个分支的闭环检查   修改S  将最终的分支打断情况进行一个计算   返回最优的是个方案
     * @input: simpleList  分支打断情况的集合
     * @input: edges txt中没解析的分支部分
     * @input: normList 分支id的集合
     * @input: wearId  穿孔id
     * @input: canChangeS   可以变s的分支id
     * @input: jsonMap txt内容单纯的转为map
     * @Return:
     */
    public List<Map<String, Object>> changeAndFindBest(List<List<String>> simpleList,
                                                       List<Map<String, Object>> edges,
                                                       List<String> normList,
                                                       List<String> wearId,
                                                       List<String> canChangeS,
                                                       Map<String, Object> jsonMap) throws Exception {
        JsonToMap jsonToMap = new JsonToMap();
        ProjectCircuitInfoOutput projectCircuitInfoOutput = new ProjectCircuitInfoOutput();
        ObjectMapper mapper = new ObjectMapper();
        //       serviceableMap  有用的分支打断情况
        List<Map<String, Object>> serviceableList = new ArrayList<>();
//       检查生成的方案是否存在穿腔如果存在 将对应的闭环中   将打断成本最小的分支情况进行一个替换
        for (List<String> strings : simpleList) {
            List<String> serviceableStatue = strings.stream().collect(Collectors.toList());
            List<Map<String, Object>> serviceableEdge = edges.stream().collect(Collectors.toList());

            for (Map<String, Object> coppyedge : serviceableEdge) {
                String id = (String) coppyedge.get("id");
                coppyedge.put("topologyStatusCode", serviceableStatue.get(normList.indexOf(id)));
            }

            jsonMap.put("edges", serviceableEdge);

            Map<String, Double> breakCostMap = new HashMap<>();
            String projectCircuitInfoOutputRsult = projectCircuitInfoOutput.projectCircuitInfoOutput(mapper.writeValueAsString(jsonMap));
            Map<String, Object> objectMap = jsonToMap.TransJsonToMap(projectCircuitInfoOutputRsult);
            Map<String, Object> bundeleRelatedCircuitInfo = (Map<String, Object>) objectMap.get("bundeleRelatedCircuitInfo");
            for (String s : bundeleRelatedCircuitInfo.keySet()) {
                Map<String, Object> edgeMap = (Map<String, Object>) bundeleRelatedCircuitInfo.get(s);
                Map<String, Object> edgeDetail = (Map<String, Object>) edgeMap.get("circuitInfoIntergation");
                breakCostMap.put(s, Double.parseDouble(edgeDetail.get("分支打断代价") != null ? edgeDetail.get("分支打断代价").toString() : "0"));
            }


//            对当前的情况进行一个检查   当存在闭环的状况 将当中最打断成本最小的进行打S   直到没有闭环的时候跳出循环
            while (true) {
//                根据提供的分支打断情况   对分支进行一个修改
                for (Map<String, Object> coppyedge : serviceableEdge) {
                    String id = (String) coppyedge.get("id");
                    coppyedge.put("topologyStatusCode", serviceableStatue.get(normList.indexOf(id)));
                }
                List<List<String>> recognizeLoopList = recognizeLoopNew(serviceableEdge);

//             每一个闭环中存在一个穿腔的分支的    整组成整个闭环的分支进行记录
                List<String> recognizeLoopIdList = new ArrayList<>();
                for (List<String> loop : recognizeLoopList) {
                    for (String s : loop) {
                        if (wearId.contains(s)) {
                            recognizeLoopIdList.addAll(loop);
                            break;
                        }
                    }
                }


                if (recognizeLoopIdList.size() != 0) {
//                 将recognizeLoopIdList 里面分支打断成本最小的打断状况修改为S
                    String minCostKey = null;
                    List<String> keyList = findMinCostKey(recognizeLoopIdList, breakCostMap);
                    for (String s : keyList) {
                        if (canChangeS.contains(s)) {
                            minCostKey = s;
                            break;
                        }
                    }
                    serviceableStatue.set(normList.indexOf(minCostKey), "S");
                } else {
                    Map<String, Object> serviceableMap = new HashMap<>();
                    serviceableMap.put("serviceableStatue", serviceableStatue);
                    serviceableMap.put("serviceableEdge", serviceableEdge);
                    serviceableList.add(serviceableMap);
                    break;
                }
            }
        }

        //    serviceableList  存储的是 符合要求的分支打断状况的集合  对每一个方案进行计算   斌变更且找出当中的top10
        for (Map<String, Object> map : serviceableList) {
            jsonMap.put("edges", map.get("serviceableEdge"));
            ObjectMapper objectMapper = new ObjectMapper();
            String json = objectMapper.writeValueAsString(jsonMap);
            String result = projectCircuitInfoOutput.projectCircuitInfoOutput(json);
            Map<String, Object> resultMap = jsonToMap.TransJsonToMap(result);
            Map<String, Object> projectCircuitInfo = (Map<String, Object>) resultMap.get("projectCircuitInfo");
            Map<String, Object> costResultData = new HashMap<>();
            costResultData.put("总成本", projectCircuitInfo.get("总成本"));
            costResultData.put("总长度", projectCircuitInfo.get("回路总长度"));
            costResultData.put("总重量", projectCircuitInfo.get("回路总重量"));
            map.put("成本", costResultData);
        }
        List<Map<String, Object>> topBeat = findBest(serviceableList, "成本");
        return topBeat;
    }


    /**
     * @Description: 生成随机方案
     * @input: minLoopNumber B的最小个数
     * @input: maxLoopNumber B的最大个数
     * @input: initialScheme 初始方案
     * @input: togetherBCList 组合的B集合
     * @input: conformList  可变的B集合
     * @input: normList  可变的B集合
     * @input: onlyNameS  可变的B集合
     * @input: edges txt中egges部分
     * @input: appPositions  txt中appPositions部分
     * @input: eleclection  用电器对应的位置
     * @inputExample:
     * @Return:
     */
    public List<List<String>> initialOptimize(int minLoopNumber, int maxLoopNumber, List<String> initialScheme,
                                              List<List<String>> togetherBCList,
                                              List<String> conformList,
                                              List<String> normList,
                                              List<String> onlyNameS,
                                              List<Map<String, Object>> edges,
                                              List<Map<String, String>> appPositions,
                                              Map<String, String> eleclection,
                                              Map<String, Map<String, List<String>>> mutexMap) {
        List<List<String>> resultList = new ArrayList<>();
        while (resultList.size() < LessRandomSamleNumber) {
            for (int i = minLoopNumber; i <= maxLoopNumber; i++) {
//                 在符合要求的范围内选定量的数量
                List<String> list = selectId(conformList, i);
//                needCahngeId  选取的点当中可能存在组团的情况，
                List<String> needCahngeId = new ArrayList<>();
                for (String s : list) {
                    List<String> changeId = new ArrayList<>();
                    changeId.add(s);
                    for (List<String> strings : togetherBCList) {
                        if (strings.contains(s)) {
                            changeId = strings;
                        }
                    }
                    needCahngeId.addAll(changeId);
                }
//                检查当前生成的方案是否符合要求
                List<String> changeList = initialScheme.stream().collect(Collectors.toList());
                List<Map<String, Object>> coppysonedges = edges.stream().collect(Collectors.toList());
                for (String s : needCahngeId) {
                    int number = normList.indexOf(s);
                    changeList.set(number, "B");
                }
                for (String s : onlyNameS) {
                    int number = normList.indexOf(s);
                    changeList.set(number, "S");
                }
                for (Map<String, Object> coppyedge : coppysonedges) {
                    String id = (String) coppyedge.get("id");
                    int number = normList.indexOf(id);
                    String s = changeList.get(number);
                    coppyedge.put("topologyStatusCode", s);
                }
                Boolean sonSate = checkFirstOption(normList, changeList, coppysonedges, appPositions, eleclection, mutexMap);
//               判断生成的list  是否在仓库里界面    再判断是否在resultList集合里面
                if (sonSate) {
                    if (!containsList(changeList, WareHouse)) {
                        if (!containsList(changeList, resultList)) {
                            resultList.add(changeList);
                        }
                    }
                }

            }
        }
        return resultList;
    }

    /**
     * @Description: List<Stringid 在Map < String, Double> breakCostMap中每一个id作为一个ke对应的 double最小的一个key
     * @input: ids  id集合
     * @input: breakCostMap   所有分支的打断成本状况
     * @inputExample:
     * @Return:
     */
    public List<String> findMinCostKey(List<String> ids, Map<String, Double> breakCostMap) {
        List<String> validIds = new ArrayList<>();
        for (String id : ids) {
            if (breakCostMap.containsKey(id)) {
                validIds.add(id);
            }
        }
        Collections.sort(validIds, Comparator.comparing(breakCostMap::get));
        return validIds;
    }


    /**
     * @Description: 分支闭环数量检查
     * @input:
     * @inputExample:
     * @Return:
     */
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

    //    将对应的点数字编号转为名称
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


    //    根据提供的list从中随机选取是个id进行返回
    public List<String> selectId(List<String> edgeId, int selectnumber) {
        Set<String> returnSet = new HashSet<>();
        Random random = new Random();
        while (returnSet.size() < selectnumber) {
            int number = random.nextInt(edgeId.size());
            returnSet.add(edgeId.get(number));
        }

        return returnSet.stream().collect(Collectors.toList());
    }


    /**
     * @Description: 对生成的方案进行一个检查： 1、是否存在互斥的情况 2、回路是否导通 3、用电器周围是否至少存在一个分支
     * @input: normList   当前分支id的排序情况
     * @input: changeList  分支的打断状况
     * @input: edges  生成需要检查的分支
     * @input: appPositions 没有解析txt中的用电器像信息
     * @input: eleclection  用电器对应的位置
     * @input: mutexMap   互斥的情况集合
     * @Return:
     */
    public Boolean checkFirstOption(List<String> normList, List<String> changeList, List<Map<String, Object>> edges, List<Map<String, String>> appPositions, Map<String, String> eleclection,
                                    Map<String, Map<String, List<String>>> mutexMap) {


        //       对互斥的情况进行一个检查
//        Set<String> mutexName = mutexMap.keySet();
//        for (String s : mutexName) {
//            Map<String, List<String>> listMap = mutexMap.get(s);
//            Set<String> sonset = listMap.keySet();
//            for (String edgeId : sonset) {
//                List<String> list = listMap.get(edgeId);
//                if (changeList.get(normList.indexOf(list.get(0))).equals("B")) {
//                    for (String topologyStatusCode : list) {
//                        if (!topologyStatusCode.equals("B")) {
//                            return false;
//                        }
//                    }
//                } else {
//                    for (String topologyStatusCode : list) {
//                        if (!(topologyStatusCode.equals("C") || topologyStatusCode.equals("S"))) {
//                            return false;
//                        }
//                    }
//                }
//            }
//        }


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
            String pointName = eleclection.get(appPosition.get("appName"));
            if (!checkElecEdge(pointName, edges)) {
                return false;
            }
        }

        if (breakRec.size() == 1 && edgesFlag) {
            return true;
        }
        return false;
    }


    /**
     * @Description: 对生成的方案进行一个检查：  1、回路是否导通 2、用电器周围是否至少存在一个分支
     * @input: edges  生成需要检查的分支
     * @input: appPositions 没有解析txt中的用电器像信息
     * @input: eleclection  用电器对应的位置
     * @input: mutexMap   互斥的情况集合
     * @Return:
     */
    public Boolean checkFirstOption(List<Map<String, Object>> edges, List<Map<String, String>> appPositions, Map<String, String> eleclection,
                                    Map<String, Map<String, List<String>>> mutexMap) {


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
            String pointName = eleclection.get(appPosition.get("appName"));
            if (!checkElecEdge(pointName, edges)) {
                return false;
            }
        }

        if (breakRec.size() == 1 && edgesFlag) {
            return true;
        }
        return false;
    }


    //   找到所有同电器对应的位置点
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

    /**
     * @Description 判断用电器对应位置点两端是否存在分支为C
     * @input 用电器对应的位置点
     * @input 所有的分支信息
     */
    public boolean checkElecEdge(String pointName, List<Map<String, Object>> edges) {
        for (Map<String, Object> edge : edges) {
            if ((edge.get("startPointName").toString().equals(pointName) || edge.get("endPointName").toString().equals(pointName)) && !edge.get("topologyStatusCode").toString().equalsIgnoreCase("B")) {
                return true;
            }
        }
        return false;
    }


    /**
     * @Description: 判断targetList 是否在 listOfLists中
     * @input: targetList
     * @input: listOfLists
     * @Return:
     */
    public boolean containsList(List<String> targetList, List<List<String>> listOfLists) {
        for (List<String> list : listOfLists) {
            if (list.equals(targetList)) {
                return true;
            }
        }
        return false;
    }


    //    对交叉变化后每个样本进行计算找出当中最优的是个值
    public List<Map<String, Object>> findBest(List<Map<String, Object>> radomList, String name) {
//       找出当中的最大值最小值
        double minCost = Double.parseDouble(((Map<String, Object>) radomList.get(0).get(name)).get("总成本").toString());
        double maxCost = Double.parseDouble(((Map<String, Object>) radomList.get(0).get(name)).get("总成本").toString());
        double minWeight = Double.parseDouble(((Map<String, Object>) radomList.get(0).get(name)).get("总重量").toString());
        double maxWeight = Double.parseDouble(((Map<String, Object>) radomList.get(0).get(name)).get("总重量").toString());
        double minLength = Double.parseDouble(((Map<String, Object>) radomList.get(0).get(name)).get("总长度").toString());
        double maxLength = Double.parseDouble(((Map<String, Object>) radomList.get(0).get(name)).get("总长度").toString());
//        首先最大最小值
        for (Map<String, Object> map : radomList) {
            if (minCost > Double.parseDouble(((Map<String, Object>) map.get(name)).get("总成本").toString())) {
                minCost = Double.parseDouble(((Map<String, Object>) map.get(name)).get("总成本").toString());
            }
            if (maxCost < Double.parseDouble(((Map<String, Object>) map.get(name)).get("总成本").toString())) {
                maxCost = Double.parseDouble(((Map<String, Object>) map.get(name)).get("总成本").toString());
            }
            if (minWeight > Double.parseDouble(((Map<String, Object>) map.get(name)).get("总重量").toString())) {
                minWeight = Double.parseDouble(((Map<String, Object>) map.get(name)).get("总重量").toString());
            }
            if (maxWeight < Double.parseDouble(((Map<String, Object>) map.get(name)).get("总重量").toString())) {
                maxWeight = Double.parseDouble(((Map<String, Object>) map.get(name)).get("总重量").toString());
            }

            if (minLength > Double.parseDouble(((Map<String, Object>) map.get(name)).get("总长度").toString())) {
                minLength = Double.parseDouble(((Map<String, Object>) map.get(name)).get("总长度").toString());
            }
            if (maxLength < Double.parseDouble(((Map<String, Object>) map.get(name)).get("总长度").toString())) {
                maxLength = Double.parseDouble(((Map<String, Object>) map.get(name)).get("总长度").toString());
            }
        }
//        对每一个list 添加一个评分
        for (Map<String, Object> map : radomList) {
            double allCost = Double.parseDouble(((Map<String, Object>) map.get(name)).get("总成本").toString());
            double weight = Double.parseDouble(((Map<String, Object>) map.get(name)).get("总重量").toString());
            double length = Double.parseDouble(((Map<String, Object>) map.get(name)).get("总长度").toString());
            double score = (allCost - minCost) / ((maxCost - minCost) + 0.0001) * 0.8 + (weight - minWeight) / ((maxWeight - minWeight) + 0.0001) * 0.5 + (length - minLength) / ((maxLength - minLength) + 0.0001) * 0.15;
            map.put("score", score);
        }
        List<Map<String, Object>> score = findTopTenMinDoubleMaps(radomList, "score");
        for (Map<String, Object> objectMap : score) {
            objectMap.remove("score");
        }
        return score;
    }


    public List<Map<String, Object>> findTopTenMinDoubleMaps(List<Map<String, Object>> maps, String key) {
        return maps.stream()
                .sorted((m1, m2) -> {
                    Double value1 = getDoubleValue(m1, key);
                    Double value2 = getDoubleValue(m2, key);
                    return value1.compareTo(value2);
                })
                .limit(TopNumber)
                .collect(Collectors.toList());
    }

    private Double getDoubleValue(Map<String, Object> map, String key) {
        Object value = map.get(key);
        if (value instanceof Double) {
            return (Double) value;
        } else {
            return Double.MAX_VALUE;
        }
    }


}

