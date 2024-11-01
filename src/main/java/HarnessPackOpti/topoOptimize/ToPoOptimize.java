//package HarnessPackOpti.topoOptimize;
//
//import HarnessPackOpti.Algorithm.FindTopoBreak;
//import HarnessPackOpti.Algorithm.GenerateTopoMatrix;
//import HarnessPackOpti.JsonToMap;
//import HarnessPackOpti.ProjectInfoOutPut.ProjectCircuitInfoOutput;
//import com.fasterxml.jackson.databind.ObjectMapper;
//
//import java.util.*;
//import java.util.stream.Collectors;
//
//public class ToPoOptimize {
////    随机变换样本数量
//    public static Integer RandomSamleNumber = 100;
//    //    top几的数量规定
//    public static final Integer TopNumber = 4;
//    //    迭代次数
//    public static final Integer HybridizationNumber = 150;
//    //    定义一个仓库
//    public static  List<List<String>> WareHouse = new ArrayList<>();
//
//    public void topoOptimize(String jsonContent) throws Exception {
//        JsonToMap jsonToMap = new JsonToMap();
//        Map<String, Object> jsonMap = jsonToMap.TransJsonToMap(jsonContent);
//        List<Map<String, Object>> edges = (List<Map<String, Object>>) jsonMap.get("edges");
//        List<Map<String, Object>> topoInfo = (List<Map<String, Object>>) jsonMap.get("loopInfos");
//        List<Map<String, String>> appPositions = (List<Map<String, String>>) jsonMap.get("appPositions");
//        Map<String, String> eleclection = getEleclection(appPositions);
////        首先对所有的分支进行一个分类    固定的，非固定的
//        Map<String, List<String>> completefixedMap = new HashMap<>();
//        Map<String, List<String>> togetherBCMap = new HashMap<>();
//        List<String> singleBCList = new ArrayList<>();
//        List<String> singleSCList = new ArrayList<>();
//        List<String> singleBSList = new ArrayList<>();
//        List<String> singleBSCList = new ArrayList<>();
//        List<String> normList = new ArrayList<>();
//        for (Map<String, Object> edge : edges) {
//            normList.add(edge.get("id").toString());
////            勾选的情况为 sc的时候 当作c扔到 fixedList中去
//            Map<String, Object> map = (Map<String, Object>) edge.get("optimize");
//            //            当只有一个勾选的的情况 将该分支加入对应的框里面
//            int trueCount = 0;
//            if ((Boolean) map.get("B")) {
//                trueCount++;
//            }
//            if ((Boolean) map.get("S")) {
//                trueCount++;
//            }
//            if ((Boolean) map.get("C")) {
//                trueCount++;
//            }
//            if (trueCount == 1) {
//                if ((Boolean) map.get("B")) {
//                    if (completefixedMap.containsKey("B")) {
//                        completefixedMap.get("B").add(edge.get("id").toString());
//                    } else {
//                        List<String> list = new ArrayList<>();
//                        list.add(edge.get("id").toString());
//                        completefixedMap.put("B", list);
//                    }
//                }
//
//                if ((Boolean) map.get("C")) {
//                    if (completefixedMap.containsKey("C")) {
//                        completefixedMap.get("C").add(edge.get("id").toString());
//                    } else {
//                        List<String> list = new ArrayList<>();
//                        list.add(edge.get("id").toString());
//                        completefixedMap.put("C", list);
//                    }
//                }
//                if ((Boolean) map.get("S")) {
//                    if (completefixedMap.containsKey("S")) {
//                        completefixedMap.get("C").add(edge.get("id").toString());
//                    } else {
//                        List<String> list = new ArrayList<>();
//                        list.add(edge.get("id").toString());
//                        completefixedMap.put("S", list);
//                    }
//                }
//                continue;
//            }
//
////            是否为cs这种情况   分别放入到对应的集合中去
//            if ((Boolean) map.get("B") == false && (Boolean) map.get("S") == true && (Boolean) map.get("C") == true) {
//                if (map.get("group") == null) {
//                    singleSCList.add(edge.get("id").toString());
//                }
//                continue;
//            }
//
////            当前为bs的的
//            if ((Boolean) map.get("B") == false && (Boolean) map.get("S") == true && (Boolean) map.get("C") == true) {
//                if (map.get("group") == null) {
//                    singleBSList.add(edge.get("id").toString());
//                }
//                continue;
//            }
////            当前为bsc的的
//            if ((Boolean) map.get("B") == true && (Boolean) map.get("S") == true && (Boolean) map.get("C") == true) {
//                if (map.get("group") == null) {
//                    singleBSCList.add(edge.get("id").toString());
//                }
//                continue;
//            }
////            当前为bs的的
//            if ((Boolean) map.get("B") == true && (Boolean) map.get("S") == true && (Boolean) map.get("C") == false) {
//                if (map.get("group") == null) {
//                    singleSCList.add(edge.get("id").toString());
//                }
//                continue;
//            }
////            剩下的都是都是在BC中进行一个挑选
//            if (map.get("group") == null) {
//                singleBCList.add(edge.get("id").toString());
//            } else {
//                if (togetherBCMap.containsKey(map.get("group").toString())) {
//                    togetherBCMap.get(map.get("group").toString()).add(edge.get("id").toString());
//                } else {
//                    List<String> list = new ArrayList<>();
//                    list.add(edge.get("id").toString());
//                    togetherBCMap.put(map.get("group").toString(), list);
//                }
//            }
//
//        }
////        将统一的map格式改为list
//        List<List<String>> togetherBCList = new ArrayList<>();
//        for (String key : togetherBCMap.keySet()) {
//            togetherBCList.add(togetherBCMap.get(key));
//        }
////        对处理好的数据进行一个杂交
//        singleBCList.addAll(singleBSCList);
//        List<Map<String, List<String>>> changeTogetherList = changeTogether(togetherBCList);
//        List<Map<String, List<String>>> changesingleList = changeExtra(singleBCList);
//
//        List<List<String>> statueList = new ArrayList<>();
////        接下来进行一个交叉组合根据normList的顺序将对应的分支情况填写到一个全新的列表里面
//        for (Map<String, List<String>> listMap : changeTogetherList) {
//            for (Map<String, List<String>> stringListMap : changesingleList) {
//                Map<String, List<String>> map = new HashMap<>();
//                map.put("B", new ArrayList<>(listMap.get("B")));
//                map.put("S", new ArrayList<>(listMap.get("S")));
//                map.put("C", new ArrayList<>(listMap.get("C")));
//                map.get("B").addAll(stringListMap.get("B"));
//                map.get("S").addAll(stringListMap.get("S"));
//                map.get("C").addAll(stringListMap.get("C"));
//                map.get("B").addAll(completefixedMap.get("B"));
//                map.get("S").addAll(completefixedMap.get("S"));
//                map.get("C").addAll(completefixedMap.get("C"));
//                map.get("C").addAll(singleSCList);
//                List<String> list = new ArrayList<>();
//                for (String s : normList) {
//                    if (map.get("B").contains(s)) {
//                        list.add("B");
//                    } else if (map.get("S").contains(s)) {
//                        list.add("S");
//                    } else {
//                        list.add("C");
//                    }
//                }
//                statueList.add(list);
//            }
//        }
//
//        List<List<Map<String, Object>>> filterDetailList = new ArrayList<>();
//        List<List<String>> filterList = new ArrayList<>();
//        for (List<String> list : statueList) {
//            List<Map<String, Object>> coppyedges = edges;
//            for (Map<String, Object> coppyedge : coppyedges) {
//                String id = (String) coppyedge.get("id");
//                coppyedge.put("topologyStatusCode", list.get(normList.indexOf(id)));
//            }
////            当前方案构建拓扑图
//            List<String> strPointNameList = new ArrayList<>();
//            List<String> endPointNameList = new ArrayList<>();
//            for (Map<String, Object> k : edges) {
//                strPointNameList.add(k.get("startPointName").toString());
//                endPointNameList.add(k.get("endPointName").toString());
//            }
//            List<List<String>> branchBreakList = new ArrayList<>();
//            for (Map<String, Object> edge : edges) {
//                if (edge.get("topologyStatusCode").equals("B")) {
//                    List<String> interruptedEdgelist = new ArrayList<>();
//                    interruptedEdgelist.add(edge.get("startPointName").toString());
//                    interruptedEdgelist.add(edge.get("endPointName").toString());
//                    branchBreakList.add(interruptedEdgelist);
//                }
//            }
//            GenerateTopoMatrix adjacencyMatrixGraph = new GenerateTopoMatrix(strPointNameList, endPointNameList, branchBreakList);//获取邻接矩阵基本信息
//            adjacencyMatrixGraph.adjacencyMatrix();//构建邻接矩阵列表及数组
//            adjacencyMatrixGraph.addEdge();//为邻接矩阵添加”边“元素
//            adjacencyMatrixGraph.getAdj();
//
//
//            Boolean edgesFlag = true;
////            查看分支是否联通
//            FindTopoBreak breakRecognize = new FindTopoBreak();
//            List<List<String>> breakRec = breakRecognize.recognizeBreak(adjacencyMatrixGraph.getAdj(),
//                    adjacencyMatrixGraph.getAllPoint());
////            2、 每个用电器周围至少存在一个分支  3、生成的方案必须使得每个回路导通
//            for (Map<String, String> appPosition : appPositions) {
//                String pointName = eleclection.get(appPosition.get("appName"));
//                if (!checkElecEdge(pointName, edges)) {
//                    edgesFlag = false;
//                    break;
//                }
//            }
////            将符合这两种情况打断状况记录下来
//            if (breakRec.size() == 1 && edgesFlag) {
//                filterDetailList.add(coppyedges);
//                filterList.add(list);
//            }
//        }
////        生成的变种方案
//        List<List<String>> variety=new ArrayList<>();
//        WareHouse.addAll(variety);
////        查看当前的当前闭环的情况
//        for (List<Map<String, Object>> mapList : filterDetailList) {
//            //            当前方案构建拓扑图
//            List<String> strPointNameList = new ArrayList<>();
//            List<String> endPointNameList = new ArrayList<>();
//            for (Map<String, Object> k : edges) {
//                strPointNameList.add(k.get("startPointName").toString());
//                endPointNameList.add(k.get("endPointName").toString());
//            }
//            List<List<String>> branchBreakList = new ArrayList<>();
//            for (Map<String, Object> edge : edges) {
//                if (edge.get("topologyStatusCode").equals("B")) {
//                    List<String> interruptedEdgelist = new ArrayList<>();
//                    interruptedEdgelist.add(edge.get("startPointName").toString());
//                    interruptedEdgelist.add(edge.get("endPointName").toString());
//                    branchBreakList.add(interruptedEdgelist);
//                }
//            }
//            GenerateTopoMatrix adjacencyMatrixGraph = new GenerateTopoMatrix(strPointNameList, endPointNameList, branchBreakList);//获取邻接矩阵基本信息
//            adjacencyMatrixGraph.adjacencyMatrix();//构建邻接矩阵列表及数组
//            adjacencyMatrixGraph.addEdge();//为邻接矩阵添加”边“元素
//            adjacencyMatrixGraph.getAdj();
//
//
//            SearchTopoLoop searchTopoLoop = new SearchTopoLoop();
//            List<List<String>> loopList = searchTopoLoop.recognizeLoopNew(adjacencyMatrixGraph.getAdj(), adjacencyMatrixGraph.getAllPoint(), mapList);
//            List<List<String>> loopCorrespondingEdges = new ArrayList<>();
////           每一个闭环找到对应的分支
//            if (loopList.size() > 0) {
//                for (List<String> list : loopList) {
//                    List<String> idlist = new ArrayList<>();
//                    for (Map<String, Object> objectMap : mapList) {
//                        if (list.contains(objectMap.get("startPointName").toString()) || list.contains(objectMap.get("endPointName").toString())) {
//                            idlist.add(objectMap.get("id").toString());
//                        }
//                    }
//                    loopCorrespondingEdges.add(idlist);
//                }
//            }else{
//                variety.add(filterList.get(filterDetailList.indexOf(mapList)));
//            }
////           对闭环的情况进行
//            List<List<String>> lists = generateCombinations(loopCorrespondingEdges);
////            对这些情况进行一个检查
//            for (List<String> list : lists) {
////               假设该方案不在方案内
//                Boolean flag=false;
//                for (String s : list) {
//                    if (singleBSList.contains(s) || singleSCList.contains(s) || singleBSCList.contains(s)){
//                        flag=true;
//                    }
//                }
//                if (flag){
//                    variety.add(list);
//                }
//            }
//        }
////        将闭环的方案存放到excel表格中去
//
//
//        List<Map<String ,Object>> resultMap=new ArrayList<>();
//
////        将生成的每一个方案  对原方案进行修改并修改   并且计算出最终的成本
//        for (List<String> list : variety) {
//            List<Map<String, Object>> coppyedges = edges;
//            for (Map<String, Object> coppyedge : coppyedges) {
//                String id = (String) coppyedge.get("id");
//                coppyedge.put("topologyStatusCode", list.get(normList.indexOf(id)));
//            }
//            Map<String,Object> copyMap=jsonMap;
//            copyMap.put("edges",coppyedges);
//            ObjectMapper objectMapper = new ObjectMapper();// 创建ObjectMapper实例
//            String json = objectMapper.writeValueAsString(copyMap);// 将Map转换为JSON字符串
//            ProjectCircuitInfoOutput projectCircuitInfoOutput = new ProjectCircuitInfoOutput();
//            String resultJson = projectCircuitInfoOutput.projectCircuitInfoOutput(json);
//            Map<String, Object> computeMap = jsonToMap.TransJsonToMap(resultJson);
//            Map<String, Object> objectMap = (Map<String, Object>) computeMap.get("projectCircuitInfo");
//            Map<String,Object> costMap=new HashMap<>();
//            costMap.put("总成本",objectMap.get("总成本"));
//            costMap.put("总重量",objectMap.get("回路总重量"));
//            costMap.put("总长度",objectMap.get("回路总长度"));
//            Map<String,Object> result=new HashMap<>();
//            result.put("方案",coppyedges);
//            result.put("成本",costMap);
//            resultMap.add(result);
//        }
////        将所有的方案进行计算取出top5
//        List<Map<String, Object>> findBest = findBest(resultMap, "成本");
//        Map<String,Object> referMap=new HashMap<>();
//        referMap.put("normList",normList);
//        referMap.put("singleBSList",singleBSList);
//        referMap.put("singleBCList",singleBCList);
//        referMap.put("singleBSCList",singleBSCList);
//        referMap.put("singleSCList",singleSCList);
//        referMap.put("togetherBCList",togetherBCList);
//        //            将初始样本进行top5扔进迭代方法中  不断的进行迭代
//    }
//
//
//    /**
//     * @Description 递归进行杂交
//     * @input findBest   随机样本的top5数据
//     * @input referMap
//     * @input dictionary  生成的字典
//     * @Return
//     */
//    public  static  List<Map<String,Object>> hybridization( List<Map<String, Object>> findBest, Map<String,Object> referMap){
////        首先将top5的方案存放到一个集合中去
//        List<List<String>> sampleList=new ArrayList<>();
//        findBest.forEach(map->{sampleList.add((List<String>) map.get("方案"));});
////        对每一个方案进行一个不断的变异
//        for (List<String> list : sampleList) {
////            对当前的方案进行变异
//
//        }
//
//
//    }
//
//
//    /**
//     * @Description 变异
//     * @input normList    原方案中分支的排放顺序
//     * @input sample      初始样本   对这个样本进行一个变异
//     * @input singleBCList
//     * @input singleBSCList
//     * @input togetherBCList
//     * @Return
//     */
//    public static List<List<String>> variation(List<String> normList, List<String> sample, List<String> singleBCList, List<List<String>> togetherBCList){
//        Random random = new Random();
//        List<List<String>>  result = new ArrayList<>();
//        List <String> container=new ArrayList<>(singleBCList);
//        for (List<String> list : togetherBCList) {
//            container.add(list.get(0));
//        }
//        for (int i = 0; i < RandomSamleNumber; i++){
////            最多可以随机去点的个数
//
//            for (int j = 0; j <container.size(); j++){
//                List<String> stringsCopy = new ArrayList<>(sample);
//                for (int k = 0; k <= j; k++) {
////                    首先在容器随机取出一个   判断这个分支是单个的还是组里面的    对他进行一个改变   并且添加到result中去
//                    String id= container.get(random.nextInt(container.size()));
//                    if (singleBCList.contains(id)){
////                        对单个的进行改变
//                        stringsCopy.set(normList.indexOf(id),random.nextInt(1)==1?"S":"C");
//                    }else{
////                        对组里面的进行改变
//                        for (List<String> list1 : togetherBCList) {
//                            if (list1.get(0).equals(id)){
//                                stringsCopy.set(normList.indexOf(id),list1.get(random.nextInt(list1.size())));
//                            }
//                        }
//                    }
//                }
//
//
//
//            }
//
//
//
//
//
//
//
//
//        }
//
//
//    }
//
//    // 递归生成所有可能的组合
//    public static List<List<String>> generateCombinations(List<List<String>> lists) {
//        List<List<String>> result = new ArrayList<>();
//        // 如果传入的列表为空，则返回一个空的组合列表
//        if (lists.isEmpty()) {
//            result.add(new ArrayList<>());
//            return result;
//        }
//
//        // 获取第一个子列表
//        List<String> firstList = lists.get(0);
//        // 获取剩余子列表的组合
//        List<List<String>> restCombinations = generateCombinations(lists.subList(1, lists.size()));
//
//        // 遍历第一个子列表的每个元素
//        for (String element : firstList) {
//            // 遍历剩余子列表的每个组合
//            for (List<String> restCombination : restCombinations) {
//                // 创建新的组合列表
//                List<String> newCombination = new ArrayList<>();
//                // 将当前第一个子列表的元素加入新组合列表
//                newCombination.add(element);
//                // 将剩余子列表的组合加入新组合列表
//                newCombination.addAll(restCombination);
//                // 将新组合加入结果列表
//                result.add(newCombination);
//            }
//        }
//
//        return result;
//    }
//
//
//    //    根据提供的样本进行随机变化
//    public static List<Map<String, List<String>>> changeTogether(List<List<String>> togetherConsiderList) {
//        Random random = new Random();
//        List<Map<String, List<String>>> originalList = new ArrayList<>();
//        for (Integer i = 0; i < RandomSamleNumber; i++) {
//            Map<String, List<String>> map = new HashMap<>();
//            map.put("C", new ArrayList<>());
//            map.put("B", new ArrayList<>());
//            for (List<String> list : togetherConsiderList) {
//                int randomNumber = random.nextInt(1);
//                switch (randomNumber) {
//                    case 0:
//                        map.get("C").addAll(list);
//                        break;
//                    case 1:
//                        map.get("B").addAll(list);
//                        break;
//                }
//            }
//
//            originalList.add(map);
//        }
//        return originalList.stream().distinct().collect(Collectors.toList());
//
//    }
//
//    //  对单独的样本进行一个随机变化
//    public static List<Map<String, List<String>>> changeExtra(List<String> extraEdges) {
//        Random random = new Random();
//        List<Map<String, List<String>>> originalList = new ArrayList<>();
//        for (Integer i = 0; i < RandomSamleNumber; i++) {
//            Map<String, List<String>> map = new HashMap<>();
//            map.put("C", new ArrayList<>());
//            map.put("B", new ArrayList<>());
//            for (String list : extraEdges) {
//                int randomNumber = random.nextInt(1);
//                switch (randomNumber) {
//                    case 0:
//                        map.get("C").add(list);
//                        break;
//                    case 1:
//                        map.get("B").add(list);
//                        break;
//                }
//            }
//
//            originalList.add(map);
//        }
//        return originalList.stream().distinct().collect(Collectors.toList());
//    }
//
//    //   找到所有同电器对应的位置点
//    public static Map<String, String> getEleclection(List<Map<String, String>> mapList) {
//        Map<String, String> resultMap = new HashMap<>();
//        for (Map<String, String> stringMap : mapList) {
//            String result = "";
//            if (stringMap.get("unregularPointName") != null) {
//                result = stringMap.get("unregularPointName");
//            } else if (stringMap.get("unregularPointName") == null && stringMap.get("regularPointName") != null) {
//                result = stringMap.get("regularPointName");
//            } else if (stringMap.get("unregularPointName") == null && stringMap.get("regularPointName") == null) {
//                result = null;
//            }
//
//            resultMap.put(stringMap.get("appName"), result);
//
//        }
////        System.out.println("从txt中读取到的用电器，经过位置判断后共计"+resultList.size()+"个");
//        return resultMap;
//    }
//
//    /**
//     * @Description 判断用电器对应位置点两端是否存在分支为C
//     * @input 用电器对应的位置点
//     * @input 所有的分支信息
//     */
//    public static boolean checkElecEdge(String pointName, List<Map<String, Object>> edges) {
//        for (Map<String, Object> edge : edges) {
//            if ((edge.get("startPointName").toString().equals(pointName) || edge.get("endPointName").toString().equals(pointName)) && !edge.get("topologyStatusCode").toString().equalsIgnoreCase("B")) {
//                return true;
//            }
//        }
//        return false;
//    }
//
//
//
//    //    对交叉变化后每个样本进行计算找出当中最优的是个值
//    public List<Map<String, Object>> findBest(List<Map<String, Object>> radomList, String name) {
////       找出当中的最大值最小值
//        double minCost = Double.parseDouble(((Map<String, Object>) radomList.get(0).get(name)).get("总成本").toString());
//        double maxCost = Double.parseDouble(((Map<String, Object>) radomList.get(0).get(name)).get("总成本").toString());
//        double minWeight = Double.parseDouble(((Map<String, Object>) radomList.get(0).get(name)).get("总重量").toString());
//        double maxWeight = Double.parseDouble(((Map<String, Object>) radomList.get(0).get(name)).get("总重量").toString());
//        double minLength = Double.parseDouble(((Map<String, Object>) radomList.get(0).get(name)).get("总长度").toString());
//        double maxLength = Double.parseDouble(((Map<String, Object>) radomList.get(0).get(name)).get("总长度").toString());
////        首先最大最小值
//        for (Map<String, Object> map : radomList) {
//            if (minCost > Double.parseDouble(((Map<String, Object>) map.get(name)).get("总成本").toString())) {
//                minCost = Double.parseDouble(((Map<String, Object>) map.get(name)).get("总成本").toString());
//            }
//            if (maxCost < Double.parseDouble(((Map<String, Object>) map.get(name)).get("总成本").toString())) {
//                maxCost = Double.parseDouble(((Map<String, Object>) map.get(name)).get("总成本").toString());
//            }
//            if (minWeight > Double.parseDouble(((Map<String, Object>) map.get(name)).get("总重量").toString())) {
//                minWeight = Double.parseDouble(((Map<String, Object>) map.get(name)).get("总重量").toString());
//            }
//            if (maxWeight < Double.parseDouble(((Map<String, Object>) map.get(name)).get("总重量").toString())) {
//                maxWeight = Double.parseDouble(((Map<String, Object>) map.get(name)).get("总重量").toString());
//            }
//
//            if (minLength > Double.parseDouble(((Map<String, Object>) map.get(name)).get("总长度").toString())) {
//                minLength = Double.parseDouble(((Map<String, Object>) map.get(name)).get("总长度").toString());
//            }
//            if (maxLength < Double.parseDouble(((Map<String, Object>) map.get(name)).get("总长度").toString())) {
//                maxLength = Double.parseDouble(((Map<String, Object>) map.get(name)).get("总长度").toString());
//            }
//        }
////        对每一个list 添加一个评分
//        for (Map<String, Object> map : radomList) {
//            double allCost = Double.parseDouble(((Map<String, Object>) map.get(name)).get("总成本").toString());
//            double weight = Double.parseDouble(((Map<String, Object>) map.get(name)).get("总重量").toString());
//            double length = Double.parseDouble(((Map<String, Object>) map.get(name)).get("总长度").toString());
//            double score = (allCost - minCost) / ((maxCost - minCost) + 0.0001) * 0.8 + (weight - minWeight) / ((maxWeight - minWeight) + 0.0001) * 0.5 + (length - minLength) / ((maxLength - minLength) + 0.0001) * 0.15;
//            map.put("score", score);
//        }
//        List<Map<String, Object>> score = findTopTenMinDoubleMaps(radomList, "score");
//        for (Map<String, Object> objectMap : score) {
//            objectMap.remove("score");
//        }
//        return score;
//    }
//
//
//    public List<Map<String, Object>> findTopTenMinDoubleMaps(List<Map<String, Object>> maps, String key) {
//        return maps.stream()
//                .sorted((m1, m2) -> {
//                    Double value1 = getDoubleValue(m1, key);
//                    Double value2 = getDoubleValue(m2, key);
//                    return value1.compareTo(value2);
//                })
//                .limit(TopNumber)
//                .collect(Collectors.toList());
//    }
//
//    private Double getDoubleValue(Map<String, Object> map, String key) {
//        Object value = map.get(key);
//        if (value instanceof Double) {
//            return (Double) value;
//        } else {
//            return Double.MAX_VALUE;
//        }
//    }
//
//
//}
//
