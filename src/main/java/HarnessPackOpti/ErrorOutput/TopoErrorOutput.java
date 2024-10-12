package HarnessPackOpti.ErrorOutput;

import HarnessPackOpti.Algorithm.FindTopoBreak;
import HarnessPackOpti.Algorithm.FindTopoLoop;
import HarnessPackOpti.Algorithm.GenerateTopoMatrix;
import HarnessPackOpti.InfoRead.ReadTopologyInfo;
import HarnessPackOpti.JsonToMap;
import HarnessPackOpti.DiagnoseLibrary.TopoDiagnoseLibrary;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.*;
import java.util.stream.Collectors;
import java.util.Map;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map.Entry;

public class TopoErrorOutput {
    public String topoErrorOutput(String fileStringFormat) throws Exception {
        //读取到的Json格式字符串转换为Map
        JsonToMap jsonToMap = new JsonToMap();
        Map<String, Object> mapFile = jsonToMap.TransJsonToMap(fileStringFormat);
        ReadTopologyInfo readTopologyInfo = new ReadTopologyInfo();
        Map<String, Object> topologyInfo = readTopologyInfo.getTopologyInfo(mapFile);



        //------------------------------------------------------------------------------------------------------------------------
        //新建一个map，key是String格式来自harnessTopoMap中所有端点信息中的端点名称，value是String格式来自harnessTopoMap中所有端点信息中的端点id编号
        Map<String, String> pointIdMap = new HashMap<>();
        for (Map<String, Object> pointInfo : (List<Map<String, Object>>) topologyInfo.get("所有端点信息")) {
            pointIdMap.put((String) pointInfo.get("端点名称"), (String) pointInfo.get("端点id编号"));
        }
//        System.out.println("pointIdMap:"+pointIdMap);


        //新建一个map，key是String格式来自harnessTopoMap中所有分支信息中的分支名称，value是String格式来自harnessTopoMap中所有分支信息中的分支id编号
        Map<String, String> edgeIdMap = new HashMap<>();
        for (Map<String, Object> edgeInfo : (List<Map<String, Object>>) topologyInfo.get("所有分支信息")) {
            edgeIdMap.put((String) edgeInfo.get("分支名称"), (String) edgeInfo.get("分支id编号"));
        }
//        System.out.println("edgeIdMap:" + edgeIdMap);


        //新建一个map，key是String格式来自harnessTopoMap中所有端点信息中的端点id编号，value是String格式来自harnessTopoMap中所有端点信息中的端点接口直连编号
        Map<String, String> pointInterfaceMap = new HashMap<>();
        for (Map<String, Object> pointInfo : (List<Map<String, Object>>) topologyInfo.get("所有端点信息")) {
            pointInterfaceMap.put((String) pointInfo.get("端点id编号"), (String) pointInfo.get("端点接口直连编号"));
        }
//        System.out.println("pointInterfaceMap:" + pointInterfaceMap);

        //------------------------------------------------------------------------------------------------------------------------





        TopoDiagnoseLibrary topoDiagnose = new TopoDiagnoseLibrary();





        //识别重复的端点名称，存入List
        List<String> repeatPoint = topoDiagnose.repeatPoint(topologyInfo);
        //RepeatPoint中的一个个端点名称转为端点id编号： 新建一个list，以RepeatPoint中每一个元素为key，获取pointIdMap中key对应的value，并添加到list中
        List<String> repeatPointId = new ArrayList<>();
        for (String pointName : repeatPoint) {
            repeatPointId.add(pointIdMap.get(pointName));
        }




        //识别重复的分支名称，存入List
        List<String> repeatEdge = topoDiagnose.repeatEdge(topologyInfo);
        //RepeatEdge中的一个个分支名称转为分支id编号：  新建一个list，以RepeatEdge中每一个元素为key，获取edgeIdMap中key对应的value，并添加到list中
        List<String> repeatEdgeId = new ArrayList<>();
        for (String edgeName : repeatEdge) {
            repeatEdgeId.add(edgeIdMap.get(edgeName));
        }




        //识别分支起点名称与分支终点名称是否有缺失
        List<List<String>> strEndPointLack = topoDiagnose.strEndPointLack(topologyInfo);
        //把strEndPointLackId中的一个个端点名称转为端点id编号:    新建一个list，以strEndPointLack.get(0)中每一个元素为key，获取pointIdMap中key对应的value，并添加到list中
        List<String> strPointLackId = new ArrayList<>();
        for (String pointName : strEndPointLack.get(0)) {
            strPointLackId.add(pointIdMap.get(pointName));
        }
        //把strEndPointLackId中的一个个端点名称转为端点id编号:    新建一个list，以strEndPointLack.get(1)中每一个元素为key，获取pointIdMap中key对应的value，并添加到list中
        List<String> endPointLackId = new ArrayList<>();
        for (String pointName : strEndPointLack.get(1)) {
            endPointLackId.add(pointIdMap.get(pointName));
        }





        //InterfaceError0————检查检查所有接口直连编号，编号不重复。
        //InterfaceError1————检查所有接口直连编号，要求格式正确，”String前缀-String后缀“的组合，例如：A-1，A-2，A-3
        //InterfaceError2————检查所有接口直连编号，同一个String前缀的编号数量必须≥2。
        List<List<String>> InterfaceError = topoDiagnose.interfaceError(topologyInfo);

        //把InterfaceError.get(0) list中一个个接口名，转换为一组组对应的端点id编号     例如：A-1转换为 [XXX-XXX-XXX,XXX-XXX-XXX]
        List<List<String>> InterfaceError0 = new ArrayList<>();
        for (String id : InterfaceError.get(0)) {//id是一个个接口编号
            // 使用Stream API查找所有对应的键
            List<String> keysWithTargetValue = pointInterfaceMap.entrySet().stream()
                    .filter(entry -> entry.getValue().equals(id))
                    .map(Map.Entry::getKey)
                    .collect(Collectors.toList()); // 收集结果到列表
            InterfaceError0.add(keysWithTargetValue);
        }
//        System.out.println("InterfaceError1:"+InterfaceError1);

        //把InterfaceError.get(1) list中一个个接口名，转换为一组组对应的端点id编号       例如：A-1转换为 [XXX-XXX-XXX,XXX-XXX-XXX]
        List<String> InterfaceError1 = new ArrayList<>();
        for (String id : InterfaceError.get(1)) {//id是一个个接口编号
            // 使用Stream API查找所有对应的键
            List<String> keysWithTargetValue = pointInterfaceMap.entrySet().stream()
                    .filter(entry -> entry.getValue().equals(id))
                    .map(Map.Entry::getKey)
                    .collect(Collectors.toList()); // 收集结果到列表
            InterfaceError1.add(keysWithTargetValue.get(0));//之所以只取get(0)是由于keysWithTargetValue中只有1个值
        }

        //把InterfaceError.get(2) list中一个个接口名，转换为一组组对应的端点id编号      例如：A-1转换为 [XXX-XXX-XXX,XXX-XXX-XXX]
        List<String> InterfaceError2 = new ArrayList<>();
        for (String id : InterfaceError.get(2)) {//id是一个个接口编号
            // 使用Stream API查找所有对应的键
            List<String> keysWithTargetValue = pointInterfaceMap.entrySet().stream()
                    .filter(entry -> entry.getValue().equals(id))
                    .map(Map.Entry::getKey)
                    .collect(Collectors.toList()); // 收集结果到列表
            InterfaceError2.add(keysWithTargetValue.get(0));//之所以只取get(0)是由于keysWithTargetValue中只有1个值
        }






        //识别分支之间是否有断点
        List<Map<String, Object>> edges = (List<Map<String, Object>>) topologyInfo.get("所有分支信息");
        List<String> strPointName = new ArrayList<>();
        List<String> endPointName = new ArrayList<>();
        List<String> topologyStatusCode = new ArrayList<>();
        for (Map<String, Object> k : edges) {
            strPointName.add((String) k.get("分支起点名称"));
            endPointName.add((String) k.get("分支终点名称"));
            topologyStatusCode.add((String) k.get("分支打断"));
        }
//        System.out.println("edges:"+edges);
//        System.out.println("topologyStatusCode:"+topologyStatusCode);
        GenerateTopoMatrix adjacencyMatrixGraph = new GenerateTopoMatrix(strPointName, endPointName);//获取邻接矩阵基本信息
        adjacencyMatrixGraph.adjacencyMatrix();//构建邻接矩阵列表及数组
        adjacencyMatrixGraph.addEdge();//为邻接矩阵添加”边“元素
        adjacencyMatrixGraph.getAdj();

        FindTopoBreak breakRecognize = new FindTopoBreak();
        List<List<String>> breakRec = breakRecognize.recognizeBreak(adjacencyMatrixGraph.getAdj(),
                adjacencyMatrixGraph.getAllPoint());

        //将二维list BreakRecognize中[[族群A内端点1名称、族群A内端点2名称、族群A内端点3名称、...][族群B内端点1名称、族群B内端点2名称、族群B内端点3名称、...]]
        //转换为list<map> [{族群A的某个端点的起点=端点的终点，族群A的某个端点的终点=端点的起点，...}，{族群B的某个端点的起点=端点的终点，族群B的某个端点的终点=端点的起点，...}，...]
        //再转换为list<map> [{族群A的边1，族群A的边2，族群A的边3，.....},{族群B的边1，族群B的边2，族群B的边3，.....}]

        //找出BreakRecognize中每一个元素对应的起点端点名称与终点端点名称
        List<List<String>> strToEndFamily = new ArrayList<>();
        for (List<String> family : breakRec) {
            Map<String, Object> strToEndInFamily = new HashMap<>();//存放某个族群中的：起点=终点，终点=起点
            for (String point : family) {//point是family中的一个个端点名称
                for (String strPoint : strPointName) {//从起点清单中找出所有与point一致的起点
                    if (point.equals(strPoint)) {//若能找到
                        String endPoint = endPointName.get(strPointName.indexOf(point));//找出point对应的所有终点
                        if (family.contains(endPoint)) {//若family中包含point的终点
                            strToEndInFamily.put(point, endPoint);//把起点point作为key，把终点endPoint作为value
                        }
                    }
                }
                for (String endPoint : endPointName) {//从终点清单中找出所有与point一致的终点
                    if (point.equals(endPoint)) {//若能找到
                        String strPoint = strPointName.get(endPointName.indexOf(point));//从起点清单中找出point对应的所有起点
                        if (family.contains(strPoint)) {//若family中包含point的起点
                            strToEndInFamily.put(point, strPoint);//把终点point作为key，把起点strPoint作为value
                        }
                    }
                }
            }
            //将strToEnd中的起点&终点，转换为边,并存入新的Map
            List<String> edgeInFamily = new ArrayList<>();//存放同一族群中的边
            Iterator<Entry<String, Object>> iterator = strToEndInFamily.entrySet().iterator();// 使用entrySet()和迭代器遍历Map，
            while (iterator.hasNext()) {
                Entry<String, Object> entry = iterator.next(); //获取键值对中key和value。key可能是起点或终点，value亦然
                String firstPoint = entry.getKey();
                String lastPoint = (String) entry.getValue();
                //若起点和终点能在edges中的某根分支中找到，将对应的分支编号提取出来，存入map
                for (Map<String, Object> edge : edges) {//从edges中获得每一组map形式的边信息
                    String edgeStr = (String) edge.get("分支起点名称");
                    String edgeEnd = (String) edge.get("分支终点名称");
                    String edgeID = (String) edge.get("分支id编号");
                    if ((firstPoint.equals(edgeStr) && lastPoint.equals(edgeEnd)) || (firstPoint.equals(edgeEnd) && lastPoint.equals(edgeStr))) {
                        edgeInFamily.add(edgeID);
                    }
                }
            }
            strToEndFamily.add(edgeInFamily);
        }
//        System.out.println("strToEndFamily个数" + strToEndFamily.get(0).size() + ":" + strToEndFamily);
//        System.out.println("__________________________________________________________________");






        //只有当RepeatPointId、RepeatEdgeId检查出来没问题，且strToEndFamily没有打断仅有一个family时，才能继续做闭环检查
        //将二维list LoopRecognize中[[闭环A内端点1名称、闭环A内端点2名称、闭环A内端点3名称、...][闭环B内端点1名称、闭环B内端点2名称、闭环B内端点3名称、...]]
        //转换为list<map> [{闭环A的某个端点的起点=端点的终点，闭环A的某个端点的终点=端点的起点，...}，{闭环B的某个端点的起点=端点的终点，闭环B的某个端点的终点=端点的起点，...}，...]
        //再转换为list<map> [{闭环A的边1，闭环A的边2，闭环A的边3，.....},{闭环B的边1，闭环B的边2，闭环B的边3，.....}]
        List<List<String>> strToEndLoop = new ArrayList<>();

        if (repeatPointId.isEmpty() && repeatEdgeId.isEmpty() && strToEndFamily.size() == 1) {

            FindTopoLoop loopRecognize = new FindTopoLoop();
            List<List<String>> loopRec = loopRecognize.recognizeLoop(adjacencyMatrixGraph.getAdj(),
                    adjacencyMatrixGraph.getAllPoint(), strPointName, endPointName, topologyStatusCode);

            //找出LoopRecognize中每一个元素对应的起点端点名称与终点端点名称
            for (List<String> loop : loopRec) {
                Map<String, Object> strToEndInFamily = new HashMap<>();//存放某个族群中的：起点=终点，终点=起点
                for (String point : loop) {//point是loop中的一个个端点名称
                    for (String strPoint : strPointName) {//从起点清单中找出所有与point一致的起点
                        if (point.equals(strPoint)) {//若能找到
                            String endPoint = endPointName.get(strPointName.indexOf(point));//找出point对应的所有终点
                            if (loop.contains(endPoint)) {//若family中包含point的终点
                                strToEndInFamily.put(point, endPoint);//把起点point作为key，把终点endPoint作为value
                            }
                        }
                    }
                    for (String endPoint : endPointName) {//从终点清单中找出所有与point一致的终点
                        if (point.equals(endPoint)) {//若能找到
                            String strPoint = strPointName.get(endPointName.indexOf(point));//从起点清单中找出point对应的所有起点
                            if (loop.contains(strPoint)) {//若loop中包含point的起点
                                strToEndInFamily.put(point, strPoint);//把终点point作为key，把起点strPoint作为value
                            }
                        }
                    }
                }
                //将strToEnd中的起点&终点，转换为边,并存入新的Map
                List<String> edgeInLoop = new ArrayList<>();//存放同一闭环中的边
                Iterator<Entry<String, Object>> iterator = strToEndInFamily.entrySet().iterator();// 使用entrySet()和迭代器遍历Map，
                while (iterator.hasNext()) {
                    Entry<String, Object> entry = iterator.next(); //获取键值对中key和value。key可能是起点或终点，value亦然
                    String firstPoint = entry.getKey();
                    String lastPoint = (String) entry.getValue();
                    //若起点和终点能在edges中的某根分支中找到，将对应的分支编号提取出来，存入map
                    for (Map<String, Object> edge : edges) {//从edges中获得每一组map形式的边信息
                        String edgeStr = (String) edge.get("分支起点名称");
                        String edgeEnd = (String) edge.get("分支终点名称");
                        String edgeID = (String) edge.get("分支id编号");
                        if ((firstPoint.equals(edgeStr) && lastPoint.equals(edgeEnd)) || (firstPoint.equals(edgeEnd) && lastPoint.equals(edgeStr))) {
                            edgeInLoop.add(edgeID);
                        }
                    }
                }
                strToEndLoop.add(edgeInLoop);
            }
        }






        //将RepeatPoint、repeatEdge、strEndPointLack、InterfaceError、BreakRecognize存放到map中
        LinkedHashMap<String, Object> TopoErrorMap = new LinkedHashMap<>();
        TopoErrorMap.put("端点名称重复-error", repeatPointId);
        TopoErrorMap.put("分支名称重复-error", repeatEdgeId);
        TopoErrorMap.put("起点对应的终点缺失-error", strPointLackId);
        TopoErrorMap.put("终点对应的起点缺失-error", endPointLackId);
        //将InterfaceError0、InterfaceError1、InterfaceError2存放到map中
        TopoErrorMap.put("端点接口直连编号重复-error", InterfaceError0);
        TopoErrorMap.put("端点接口直连编号不符合‘字符-字符’格式-error", InterfaceError1);
        TopoErrorMap.put("端点接口直连编号的字符前缀出现次数少于2项-error", InterfaceError2);
        //将strToEndFamily存放到map中
        TopoErrorMap.put("分支不连通-error", strToEndFamily);
        //将strToEndLoop存放到map中
        TopoErrorMap.put("分支闭环-error", strToEndLoop);





        //将TopoErrorMap转为json文件
        ObjectMapper objectMapper = new ObjectMapper();// 创建ObjectMapper实例
        String json = objectMapper.writeValueAsString(TopoErrorMap);// 将Map转换为JSON字符串
        System.out.println("第一页拓扑设置中的错误有:\n" + json);

        return json;
    }
}
