package HarnessPackOpti.ProjectInfoOutPut;

import HarnessPackOpti.Algorithm.ClassifyCircuit;
import HarnessPackOpti.Algorithm.FindAllPath;
import HarnessPackOpti.Algorithm.FindShortestPath;
import HarnessPackOpti.Algorithm.GenerateTopoMatrix;
import HarnessPackOpti.CircuitInfoCalculate.CalculateCircuitInfo;
import HarnessPackOpti.InfoRead.ReadWireInfoLibrary;
import org.apache.commons.collections4.map.LinkedMap;

import java.text.DecimalFormat;
import java.util.*;
import java.util.stream.Collectors;


public class CircuitinfoOutPut {
    /**
     * @Description: 根据整车的电器信息，根据回路信息，找到回路的所有路径，并计算路径的电耗等
     * @input: projectInfo 解析完成的整车信息
     * @Return: Map<String, Object>   twoPoint两点之间   multiLoopInfos族群之间
     */
    public Map<String, Object> circuitinfoOutPut(Map<String, Object> projectInfo,Map<String, Map<String, String>> elecFixedLocationLibrary ) {
        Map<String, Object> map = new LinkedMap<>();
//        构建图
        List<Map<String, String>> edges = (List<Map<String, String>>) projectInfo.get("所有分支信息");
        List<String> strPointName = new ArrayList<>();
        List<String> endPointName = new ArrayList<>();
        for (Map<String, String> k : edges) {
            strPointName.add(k.get("分支起点名称"));
            endPointName.add(k.get("分支终点名称"));
        }
        List<List<String>> branchBreakList = new ArrayList<>();
        for (Map<String, String> edge : edges) {
            if (edge.get("分支打断").equals("B")) {
                List<String> interruptedEdgelist = new ArrayList<>();
                interruptedEdgelist.add(edge.get("分支起点名称").toString());
                interruptedEdgelist.add(edge.get("分支终点名称").toString());
                branchBreakList.add(interruptedEdgelist);
            }
        }


        GenerateTopoMatrix adjacencyMatrixGraph = new GenerateTopoMatrix(strPointName, endPointName, branchBreakList);//获取邻接矩阵基本信息
        adjacencyMatrixGraph.adjacencyMatrix();//构建邻接矩阵列表及数组
        adjacencyMatrixGraph.addEdge();//为邻接矩阵添加”边“元素
        adjacencyMatrixGraph.getAdj();
        List<String> allPoint = adjacencyMatrixGraph.getAllPoint();

//        对loop进行分类
        ClassifyCircuit classifyCircuit = new ClassifyCircuit();
        Map<String, Object> projectMap = classifyCircuit.classifyCircuit(projectInfo);

        List<Map<String, String>> twoPoint = (List<Map<String, String>>) projectMap.get("twoPoint");
        Map<String, List<Map<String, String>>> multiLoopInfos = (Map<String, List<Map<String, String>>>) projectMap.get("multiLoopInfos");
//        单个
        Map<String, Object> singleLoopInfo = new LinkedMap<>();
//        族群
        Map<String, Object> moreLoopInfo = new LinkedMap<>();


        for (Map<String, String> stringMap : twoPoint) {
            if (stringMap.get("回路id").toString().equals("080536b5-76e8-4971-8286-adccea77b6ca")){
                int a= 1;
            }

            Map<String, Object> twoPointInfo = findTwoPointInfo(stringMap, projectInfo, adjacencyMatrixGraph, elecFixedLocationLibrary);
            singleLoopInfo.put(stringMap.get("回路id"), twoPointInfo);
        }

        Set<String> set = multiLoopInfos.keySet();
        for (String name : set) {
            Map<String, Object> groupInfo = findGroupInfo(name, multiLoopInfos.get(name), adjacencyMatrixGraph, elecFixedLocationLibrary, projectInfo);
            moreLoopInfo.put(name, groupInfo);
        }
        map.put("twoPoint", singleLoopInfo);
        map.put("multiLoopInfos", moreLoopInfo);
        return map;
    }

    /**
     * @Description: 单条路径的方法
     * @input: twoMap 分类完成的单个回路信息
     * @input: projectInfo 解析完成的txt的文件信息
     * @input: adjacencyMatrixGraph 构建的邻接矩阵
     * @input: elecFixedLocationLibrary excel表中的线径信息
     * @Return: 回路信息 当前回路中最优的一条信息
     * {起点用电器名称=BMS, 起点用电id=ee8600dc-1ab6-4fa2-a043-1e0a0cb1c6d7, 起点位置名称=前围板外中点, 起点位置id=f753b6fe-39bd-4602-8cb3-b663c79af003, 终点用电器名称=LVManuSrvcDscnctr, 终点用电id=2955c804-a8bd-463f-baff-ce063f0f5695, 终点位置名称=车身线左后inline点, 终点位置id=b9e1aee2-7e19-4bf0-9618-5b16de00aa84, 回路属性=null, 导线选型=FLRY-B 0.5, 回路编号=5349, 方案号=85342e86-dd12-498d-b6a4-a45a3bd96fce, 所属系统=系统Others, 回路起点用电器接口编号=, 回路终点用电器接口编号=, 回路信号名=BMS-KL30.2, 湿区两端连接器成本补偿=0.0, 湿区两端防水塞成本补偿=0.0, 焊点名称=null, 回路id=017874d0-de96-4a88-b253-0d4f42b2849f, 焊点位置名称=null, 焊点位置id=null, 回路途径分支点=[前围板外中点, 前围板外左点, 前舱左纵梁后点, 前舱线左后inline点, 车身线左前inline点, 左门槛中点, 左门槛后点, 左后轮包顶点, 后围板内左点, 车身线左后inline点], 回路总成本=43.365026, 回路湿区成本加成=0.0, inline湿区连接器成本补偿=0.0, inline湿区防水塞成本补偿=0.0, 回路打断成本=0.2, 回路导线成本=42.765026, 回路总重量=3.7390186666666665, 回路总长度=7.01066, 回路打断分支=[d89d0217-8ef0-41f2-835c-49ca8f7e069c], 回路打断次数=1, 回路所有分支=[199eecf0-3320-4b2a-86e6-036442fdc317, a6300929-2419-4a1f-b257-7c68d9a3e3c1, 8a464b8f-d481-465a-a7ce-f320d548d83e, d89d0217-8ef0-41f2-835c-49ca8f7e069c, 1710d6e7-d788-4bdb-adb8-10cfc0160f26, 263afced-fd0d-4ddc-9bfe-355643f80812, 674c6947-31a3-4879-9f73-5db9f7b7b43e, 027dc9a1-bb19-425f-aa16-55a6c26bdb62, 0577f318-7a61-4e13-82fb-4ddd7bbf8167], 回路所有分支数量=9, 回路直径=2.1}
     */
    public static Map<String, Object> findTwoPointInfo(Map<String, String> twoMap, Map<String, Object> projectInfo,
                                                       GenerateTopoMatrix adjacencyMatrixGraph, Map<String, Map<String, String>> elecFixedLocationLibrary) {
        List<Map<String, String>> appPositions = (List<Map<String, String>>) projectInfo.get("用电器信息");
        List<Map<String, String>> pointList = (List<Map<String, String>>) projectInfo.get("所有端点信息");


        String start = twoMap.get("回路起点用电器");
        String end = twoMap.get("回路终点用电器");
        String materials = twoMap.get("回路导线选型");
        String circuitId = twoMap.get("回路id");

//        根据导线选型选择对应的信息
        Map<String, String> materialsMsg = elecFixedLocationLibrary.get(materials);
        FindAllPath findAllPath = new FindAllPath();

        Map<String, String> startMsg = findNode(start, appPositions);
        Map<String, String> endMsg = findNode(end, appPositions);
        String startName = startMsg.get("电器位置名称");
        String endName = endMsg.get("电器位置名称");
        List<Map<String, Object>> pathList = new ArrayList<>();



//            获取回路的所有路径
        List<List<Integer>> allPathBetweenTwoPoint = findAllPath.findAllPathBetweenTwoPoint(adjacencyMatrixGraph.getAdj(), adjacencyMatrixGraph.getAllPoint().indexOf(startName), adjacencyMatrixGraph.getAllPoint().indexOf(endName));
//       成本计算
        DecimalFormat df = new DecimalFormat("0.00");
        for (List<Integer> list : allPathBetweenTwoPoint) {
            Map<String, Object> sinaglePath = new LinkedMap<>();
            CalculateCircuitInfo acceptLoopInfo = new CalculateCircuitInfo();
//           将路径中的数字转化为对应的名称
            List<String> listname = convertPathToNumbers(list, adjacencyMatrixGraph.getAllPoint());
//            计算该条路径成本
            Map<String, Object> twoPointMsg = acceptLoopInfo.calculateCircuitInfo(materials, listname, projectInfo,elecFixedLocationLibrary);
//               计算两端连接器干湿
            String startParam = getWaterParam(listname.get(0), pointList);
            String endParam = getWaterParam(listname.get(listname.size()-1), pointList);
            twoPointMsg.put("端子成本", Double.parseDouble(materialsMsg.get("端子成本（元/端）")) * 2);
//            回路两端湿区数量
            Integer wetNumber = 0;
            if ("w".toUpperCase().equals(startParam)) {
                wetNumber++;
            }
            if ("w".toUpperCase().equals(endParam)) {
                wetNumber++;
            }

            sinaglePath.put("起点用电器名称", start);
            sinaglePath.put("起点用电id", startMsg.get("用电器id"));
            sinaglePath.put("起点位置名称", startName);
            sinaglePath.put("起点位置id", findIdByName(startName, pointList));
            sinaglePath.put("终点用电器名称", end);
            sinaglePath.put("终点用电id", endMsg.get("用电器id"));
            sinaglePath.put("终点位置名称", endName);
            sinaglePath.put("终点位置id", findIdByName(endName, pointList));
            sinaglePath.put("回路属性", twoMap.get("回路属性"));
            sinaglePath.put("导线选型", twoMap.get("回路导线选型"));
            sinaglePath.put("回路编号", twoMap.get("回路编号"));
            sinaglePath.put("方案号", twoMap.get("方案号"));
            sinaglePath.put("所属系统", twoMap.get("所属系统"));
            sinaglePath.put("回路起点用电器接口编号", twoMap.get("回路起点用电器接口编号"));
            sinaglePath.put("回路终点用电器接口编号", twoMap.get("回路终点用电器接口编号"));
            sinaglePath.put("回路信号名", twoMap.get("回路信号名"));
            sinaglePath.put("湿区两端连接器成本补偿",Double.parseDouble( df.format(Double.parseDouble(materialsMsg.get("湿区成本补偿——连接器塑壳（元/端）")) * wetNumber)));
            sinaglePath.put("湿区两端防水塞成本补偿",Double.parseDouble( df.format(Double.parseDouble(materialsMsg.get("湿区成本补偿——防水赛（元/个）")) * wetNumber)));
            sinaglePath.put("焊点名称", null);
            sinaglePath.put("回路id", circuitId);
            sinaglePath.put("焊点位置名称", null);
            sinaglePath.put("焊点位置id", null);
            sinaglePath.put("回路途径分支点", listname);
            sinaglePath.put("回路总成本",  Double.parseDouble(df.format(Double.parseDouble(sinaglePath.get("湿区两端连接器成本补偿").toString()) + Double.parseDouble(sinaglePath.get("湿区两端防水塞成本补偿").toString())
                    + Double.parseDouble(twoPointMsg.get("inline湿区防水塞成本补偿").toString()) + Double.parseDouble(twoPointMsg.get("inline湿区连接器成本补偿").toString()) + Double.parseDouble(twoPointMsg.get("回路打断成本").toString())
                    + Double.parseDouble(twoPointMsg.get("端子成本").toString()) +Double.parseDouble(twoPointMsg.get("回路导线成本").toString()))));

            sinaglePath.put("回路湿区成本加成",Double.parseDouble( df.format(Double.parseDouble(sinaglePath.get("湿区两端连接器成本补偿").toString()) + Double.parseDouble(sinaglePath.get("湿区两端防水塞成本补偿").toString())
                    +Double.parseDouble(twoPointMsg.get("inline湿区防水塞成本补偿").toString()) + Double.parseDouble( twoPointMsg.get("inline湿区连接器成本补偿").toString()))));
            sinaglePath.put("inline湿区连接器成本补偿",Double.parseDouble( df.format(Double.parseDouble(twoPointMsg.get("inline湿区连接器成本补偿").toString()))));
            sinaglePath.put("inline湿区防水塞成本补偿",Double.parseDouble( df.format(Double.parseDouble(twoPointMsg.get("inline湿区防水塞成本补偿").toString()))));
            sinaglePath.put("回路打断成本",Double.parseDouble( df.format(Double.parseDouble(twoPointMsg.get("回路打断成本").toString()))));
            sinaglePath.put("回路两端端子成本",Double.parseDouble( df.format(Double.parseDouble(twoPointMsg.get("端子成本").toString()))));
            sinaglePath.put("回路导线成本",Double.parseDouble( df.format(Double.parseDouble(twoPointMsg.get("回路导线成本").toString()))));
            sinaglePath.put("回路重量",Double.parseDouble( df.format(Double.parseDouble(twoPointMsg.get("回路重量").toString()))));
            sinaglePath.put("回路长度",Double.parseDouble( df.format(Double.parseDouble(twoPointMsg.get("回路长度").toString()))));
            sinaglePath.put("回路打断分支id", twoPointMsg.get("回路分支打断清单"));
            sinaglePath.put("回路打断分支名称", twoPointMsg.get("回路分支打断清单名称"));
            sinaglePath.put("回路打断次数", ((List<String>) twoPointMsg.get("回路分支打断清单")).size());
            sinaglePath.put("回路所有分支id", twoPointMsg.get("所有分支"));
            sinaglePath.put("回路所有分支名称", twoPointMsg.get("所有分支名称"));
            sinaglePath.put("回路所有分支数量", ((List<String>) twoPointMsg.get("所有分支")).size());
            sinaglePath.put("回路理论直径",Double.parseDouble( df.format(Double.parseDouble(twoPointMsg.get("外径").toString()))));
            pathList.add(sinaglePath);
        }
//        对当前的路径取最优的一种情况
        Map<String, Object> bestMap = pathSelectBetweenPoint(pathList);
        return bestMap;
    }

    /**
     * @Description: 族群解析的方法
     * @input: name 族群名称
     * @inputExample: [FVCM-KL30]
     * @input: multiLoopinfoMap 族群信息
     * @input: adjacencyMatrixGraph 邻接矩阵
     * @input: elecFixedLocationLibrary excel表中的线径信息
     * @input: projectInfo 解析完成的txt的文件信息
     * @Return: 当前族群中最优的一条信息
     * {中心点名称=空调箱中点, 到1用电器的信息={最优路径={起点用电器名称=[FVCM-KL30], 起点用电id=e3d0e010-3fbc-4af0-bab6-9ad8c7044a95, 起点位置名称=null, 起点位置id=null, 终点用电器名称=ETCM-FVCM, 终点用电id=b83a49d7-13ea-4633-9664-7bd32de3536a, 终点位置名称=前挡右出点, 终点位置id=b2593b81-b586-4f32-91a8-b01df6ac3ae1, 回路属性=null, 导线选型=FLRY-B 0.35, 回路编号=5353, 方案号=85342e86-dd12-498d-b6a4-a45a3bd96fce, 所属系统=系统Others, 回路起点用电器接口编号=, 回路终点用电器接口编号=, 回路信号名=FVCM-KL30, 湿区两端连接器成本补偿=0.0, 湿区两端防水塞成本补偿=0.0, 焊点名称=[FVCM-KL30], 回路id=2e215948-968f-4680-8cd6-a59521e89736, 焊点位置名称=空调箱中点, 焊点位置id=e3d0e010-3fbc-4af0-bab6-9ad8c7044a95, 回路途径分支点=[空调箱中点, 空调箱左点, 仪表线左中点, 仪表线右中点, 仪表右侧点, 仪表线右侧顶棚inline点, 顶棚右前inline点, 顶棚右前点, 前挡右出点], 回路总成本=8.793069999999998, 回路湿区成本加成=0.0, inline湿区连接器成本补偿=0.0, inline湿区防水塞成本补偿=0.0, 回路打断成本=0.0, 回路导线成本=8.593069999999999, 回路总重量=0.7513066666666667, 回路总长度=1.4087, 回路打断分支=[], 回路打断次数=0, 回路所有分支=[0fc9f2f4-0422-4429-b74f-0becb211b5da, 8e0bcb1b-760b-40d3-ae03-2d305acc7313, 6f3ecce5-c586-4b6f-a5af-51fb9ef7f0f5, f4171731-680e-40f7-8a91-75ac88f86514, 23bd3efd-7651-44d5-a01d-1860ca3a8af2, 9bb0d48f-3b62-44ed-bf10-6c52e9501e48, 8d5fa636-f386-4194-b559-8cfa944d6350, e55233dd-3a8d-4815-adf7-620e39687589], 回路所有分支数量=8, 回路直径=2.1}, 起点=空调箱中点, 终点=前挡右出点}, 到2用电器的信息={最优路径={起点用电器名称=[FVCM-KL30], 起点用电id=e3d0e010-3fbc-4af0-bab6-9ad8c7044a95, 起点位置名称=null, 起点位置id=null, 终点用电器名称=FVCM-A40D, 终点用电id=3b6ee76d-6a32-4714-9c87-0cbc5dde65b5, 终点位置名称=空调箱右点, 终点位置id=d6016448-b2a9-45a1-873b-22c7d6999972, 回路属性=null, 导线选型=FLRY-B 0.35, 回路编号=5354, 方案号=85342e86-dd12-498d-b6a4-a45a3bd96fce, 所属系统=系统Others, 回路起点用电器接口编号=, 回路终点用电器接口编号=, 回路信号名=FVCM-KL30, 湿区两端连接器成本补偿=0.0, 湿区两端防水塞成本补偿=0.0, 焊点名称=[FVCM-KL30], 回路id=661ebebb-4ce2-46a5-bfd6-1564a6f48534, 焊点位置名称=空调箱中点, 焊点位置id=e3d0e010-3fbc-4af0-bab6-9ad8c7044a95, 回路途径分支点=[空调箱中点, 空调箱右点], 回路总成本=0.2, 回路湿区成本加成=0.0, inline湿区连接器成本补偿=0.0, inline湿区防水塞成本补偿=0.0, 回路打断成本=0.0, 回路导线成本=0.0, 回路总重量=0.0, 回路总长度=0.0, 回路打断分支=[], 回路打断次数=0, 回路所有分支=[], 回路所有分支数量=1, 回路直径=2.1}, 起点=空调箱中点, 终点=空调箱右点}, 到3用电器的信息={最优路径={起点用电器名称=[FVCM-KL30], 起点用电id=e3d0e010-3fbc-4af0-bab6-9ad8c7044a95, 起点位置名称=null, 起点位置id=null, 终点用电器名称=UEC, 终点用电id=f82321cc-3ae6-4c0f-9ac9-04bad98e120b, 终点位置名称=前舱左纵梁中点, 终点位置id=a8e70607-a4a6-44cd-8708-7eca48590228, 回路属性=二级配电-KL.30, 导线选型=FLRY-B 0.35, 回路编号=5355, 方案号=85342e86-dd12-498d-b6a4-a45a3bd96fce, 所属系统=系统Others, 回路起点用电器接口编号=, 回路终点用电器接口编号=J2, 回路信号名=FVCM-KL30, 湿区两端连接器成本补偿=0.0, 湿区两端防水塞成本补偿=0.0, 焊点名称=[FVCM-KL30], 回路id=ead061cf-254f-4cc9-9bef-953e5c5b6049, 焊点位置名称=空调箱中点, 焊点位置id=e3d0e010-3fbc-4af0-bab6-9ad8c7044a95, 回路途径分支点=[空调箱中点, 空调箱左点, 仪表线左中点, 仪表左侧点, 仪表线左侧顶棚inline点, 顶棚左前inline点, 车身线左前inline点, 前舱线左后inline点, 前舱左纵梁后点, 前舱左纵梁后中点, 前舱左纵梁中点], 回路总成本=10.71388, 回路湿区成本加成=0.0, inline湿区连接器成本补偿=0.0, inline湿区防水塞成本补偿=0.0, 回路打断成本=0.2, 回路导线成本=10.31388, 回路总重量=0.9017599999999999, 回路总长度=1.6907999999999999, 回路打断分支=[d89d0217-8ef0-41f2-835c-49ca8f7e069c], 回路打断次数=1, 回路所有分支=[0fc9f2f4-0422-4429-b74f-0becb211b5da, 8e0bcb1b-760b-40d3-ae03-2d305acc7313, a57758e1-fd04-416c-b577-7aba48c11e0f, 4c57dd24-da2b-44f4-b63f-e9ad7ac90163, 893aea5f-74a4-4f28-a2c8-e54d688d5b41, 322031f6-af42-4829-9227-4eb50eadc1a5, d89d0217-8ef0-41f2-835c-49ca8f7e069c, 8a464b8f-d481-465a-a7ce-f320d548d83e, 4a1dc59b-e378-4bd9-a535-db19647faae7, 6ef1cf41-e4f4-404b-a93a-c3f015b42608], 回路所有分支数量=10, 回路直径=2.1}, 起点=空调箱中点, 终点=前舱左纵梁中点}}
     */
    public static Map<String, Object> findGroupInfo(String name, List<Map<String, String>> multiLoopinfoMap, GenerateTopoMatrix adjacencyMatrixGraph,
                                                    Map<String, Map<String, String>> elecFixedLocationLibrary, Map<String, Object> projectInfo) {
        Map<String, Object> map = new HashMap<>();
        List<Map<String, String>> appPositions = (List<Map<String, String>>) projectInfo.get("用电器信息");
        List<Map<String, String>> pointList = (List<Map<String, String>>) projectInfo.get("所有端点信息");

        String materials = multiLoopinfoMap.get(0).get("回路导线选型");
        Map<String, String> materialsMsg = elecFixedLocationLibrary.get(materials);
        FindAllPath findAllPath = new FindAllPath();

//        是族群
//       首先找出中心点
//       找出当中用电电器名称
        List<String> appName = new ArrayList<>();
        for (Map<String, String> stringMap : multiLoopinfoMap) {
            if (!stringMap.get("回路起点用电器").startsWith("[")) {
                appName.add(stringMap.get("回路起点用电器"));
            } else {
                appName.add(stringMap.get("回路终点用电器"));
            }
        }

//        根据用电器名称  查找用电器所在位置
        Set<String> appNode = new HashSet<>();
        for (String s : appName) {
            Map<String, String> node = findNode(s, appPositions);
            appNode.add(node.get("电器位置名称"));
        }
        DecimalFormat df = new DecimalFormat("0.00");
//        获取中心点
        List<String> centerPoint = findCenterPoint(adjacencyMatrixGraph.getAdj(), adjacencyMatrixGraph.getAllPoint(), appNode.stream().collect(Collectors.toList()));
//            单个中心点到到各个点信息
        Integer centerPointNum = 1;
        Map<String, Object> groupMap = new LinkedMap<>();
//        分情况讨论   1 存在中心点的情况  2存在中心点的情况
        if (centerPoint.size() > 0) {
            for (String integer : centerPoint) {
//          每一个中心点的map
                Map<String, Object> sonMap = new LinkedMap<>();
                sonMap.put("中心点名称", integer);
                Integer pathNumber = 1;
                for (Map<String, String> stringMap : multiLoopinfoMap) {
//                 起点   也是中心点
                    String start = integer;
//                  该条路径用电器所在位置
                    String end = "";
                    if (!stringMap.get("回路起点用电器").startsWith("[")) {
                        end = stringMap.get("回路起点用电器");
                        start = stringMap.get("回路终点用电器");
                    } else {
                        end = stringMap.get("回路终点用电器");
                        start = stringMap.get("回路起点用电器");
                    }

                    Map<String, String> endMsg = findNode(end, appPositions);
                    String endName = endMsg.get("电器位置名称");


                    Map<String, Object> detailMap = new HashMap<>();
                    detailMap.put("起点", integer);
                    detailMap.put("终点", endName);
//                  起点到终点的所有路径
                    List<Map<String, Object>> sonPathList = new ArrayList<>();

                    List<List<Integer>> allPathBetweenTwoPoint = findAllPath.findAllPathBetweenTwoPoint(adjacencyMatrixGraph.getAdj(), adjacencyMatrixGraph.getAllPoint().indexOf(integer), adjacencyMatrixGraph.getAllPoint().indexOf(endName));
                    String startElectricalId = findIdByName(integer, pointList);
                    for (List<Integer> list : allPathBetweenTwoPoint) {
                        Map<String, Object> sinaglePath = new LinkedMap<>();
                        CalculateCircuitInfo acceptLoopInfo = new CalculateCircuitInfo();
                        List<String> listname = convertPathToNumbers(list, adjacencyMatrixGraph.getAllPoint());
                        Map<String, Object> twoPointMsg = acceptLoopInfo.calculateCircuitInfo(materials, listname, projectInfo,elecFixedLocationLibrary);
                        twoPointMsg.put("端子成本", Double.parseDouble(materialsMsg.get("端子成本（元/端）")));
                        String startParam = getWaterParam(endName, pointList);
                        Integer wetNumber = 0;
                        if ("w".toUpperCase().equals(startParam)) {
                            wetNumber++;
                        }
                        sinaglePath.put("起点用电器名称", stringMap.get("回路起点用电器"));
                        sinaglePath.put("起点用电器id",  findNode(stringMap.get("回路起点用电器"),appPositions).get("用电器id"));
                        sinaglePath.put("起点位置名称", stringMap.get("回路起点用电器").startsWith("[")?null:findNode(stringMap.get("回路起点用电器"),appPositions).get("电器位置名称"));
                        sinaglePath.put("起点位置id", stringMap.get("回路起点用电器").startsWith("[")?null:findIdByName(sinaglePath.get("起点位置名称").toString(), pointList));
                        sinaglePath.put("终点用电器名称", stringMap.get("回路终点用电器"));
                        sinaglePath.put("终点用电器id", findNode(stringMap.get("回路终点用电器"),appPositions).get("用电器id"));
                        sinaglePath.put("终点位置名称",stringMap.get("回路终点用电器").startsWith("[")?null:findNode(stringMap.get("回路终点用电器"),appPositions).get("电器位置名称"));
                        sinaglePath.put("终点位置id",stringMap.get("回路终点用电器").startsWith("[")?null:findIdByName(sinaglePath.get("终点位置名称").toString(), pointList));
                        sinaglePath.put("回路属性", stringMap.get("回路属性"));
                        sinaglePath.put("导线选型", stringMap.get("回路导线选型"));
                        sinaglePath.put("回路编号", stringMap.get("回路编号"));
                        sinaglePath.put("方案号", stringMap.get("方案号"));
                        sinaglePath.put("所属系统", stringMap.get("所属系统"));
                        sinaglePath.put("回路起点用电器接口编号", stringMap.get("回路起点用电器接口编号"));
                        sinaglePath.put("回路终点用电器接口编号", stringMap.get("回路终点用电器接口编号"));
                        sinaglePath.put("回路信号名", stringMap.get("回路信号名"));
                        sinaglePath.put("湿区两端连接器成本补偿",  Double.parseDouble(df.format(Double.parseDouble(materialsMsg.get("湿区成本补偿——连接器塑壳（元/端）")) * wetNumber)));
                        sinaglePath.put("湿区两端防水塞成本补偿",  Double.parseDouble(df.format(Double.parseDouble(materialsMsg.get("湿区成本补偿——防水赛（元/个）")) * wetNumber)));
                        sinaglePath.put("焊点名称", name);
                        sinaglePath.put("回路id", stringMap.get("回路id"));
                        sinaglePath.put("焊点位置名称", integer);
                        sinaglePath.put("焊点位置id", startElectricalId);
                        sinaglePath.put("回路途径分支点", listname);
                        sinaglePath.put("回路总成本",  Double.parseDouble(df.format(Double.parseDouble(sinaglePath.get("湿区两端连接器成本补偿").toString()) +Double.parseDouble( sinaglePath.get("湿区两端防水塞成本补偿").toString())
                                +Double.parseDouble( twoPointMsg.get("inline湿区防水塞成本补偿").toString()) + Double.parseDouble( twoPointMsg.get("inline湿区连接器成本补偿").toString()) +Double.parseDouble( twoPointMsg.get("回路打断成本").toString())
                                + Double.parseDouble( twoPointMsg.get("端子成本").toString()) + Double.parseDouble( twoPointMsg.get("回路导线成本").toString()))));
                        sinaglePath.put("回路湿区成本加成",  Double.parseDouble(df.format( Double.parseDouble( sinaglePath.get("湿区两端连接器成本补偿").toString()) + Double.parseDouble( sinaglePath.get("湿区两端防水塞成本补偿").toString())
                                + (Double) twoPointMsg.get("inline湿区防水塞成本补偿") + Double.parseDouble( twoPointMsg.get("inline湿区连接器成本补偿").toString()))));
                        sinaglePath.put("inline湿区连接器成本补偿",  Double.parseDouble(df.format(Double.parseDouble( twoPointMsg.get("inline湿区连接器成本补偿").toString()))));
                        sinaglePath.put("inline湿区防水塞成本补偿",  Double.parseDouble(df.format(Double.parseDouble( twoPointMsg.get("inline湿区防水塞成本补偿").toString()))));
                        sinaglePath.put("回路打断成本",  Double.parseDouble(df.format(Double.parseDouble( twoPointMsg.get("回路打断成本").toString()))));
                        sinaglePath.put("回路两端端子成本",  Double.parseDouble(df.format(Double.parseDouble( twoPointMsg.get("端子成本").toString()))));
                        sinaglePath.put("回路导线成本",  Double.parseDouble(df.format(Double.parseDouble( twoPointMsg.get("回路导线成本").toString()))));
                        sinaglePath.put("回路重量",  Double.parseDouble(df.format(Double.parseDouble( twoPointMsg.get("回路重量").toString()))));
                        sinaglePath.put("回路长度",  Double.parseDouble(df.format(Double.parseDouble( twoPointMsg.get("回路长度").toString()))));
                        sinaglePath.put("回路打断分支id", twoPointMsg.get("回路分支打断清单"));
                        sinaglePath.put("回路打断分支名称", twoPointMsg.get("回路分支打断清单名称"));
                        sinaglePath.put("回路打断次数", ((List<String>) twoPointMsg.get("回路分支打断清单")).size());
                        sinaglePath.put("回路所有分支id", twoPointMsg.get("所有分支"));
                        sinaglePath.put("回路所有分支名称", twoPointMsg.get("所有分支名称"));
                        sinaglePath.put("回路所有分支数量", ((List<String>) twoPointMsg.get("所有分支")).size());
                        sinaglePath.put("回路理论直径",  Double.parseDouble(df.format(Double.parseDouble( twoPointMsg.get("外径").toString()))));
                        sonPathList.add(sinaglePath);
                    }
//                 所有路径中最优的路径
                    Map<String, Object> bestPath = pathSelectBetweenPoint(sonPathList);
                    detailMap.put("最优路径", bestPath);
                    sonMap.put("到" + pathNumber + "用电器的信息", detailMap);
                    pathNumber++;
                }
                groupMap.put("第" + centerPointNum + "中心点信息", sonMap);
                centerPointNum++;
            }
        } else {
            String integer = findNode(appName.get(0), appPositions).get("电器位置名称");
            Map<String, Object> sonMap = new LinkedMap<>();
            sonMap.put("中心点名称", integer);
            Integer pathNumber = 1;
            for (Map<String, String> stringMap : multiLoopinfoMap) {
                String start = integer;
                String end = "";
                if (!stringMap.get("回路起点用电器").startsWith("[")) {
                    end = stringMap.get("回路起点用电器");
                    start = stringMap.get("回路终点用电器");
                } else {
                    end = stringMap.get("回路终点用电器");
                    start = stringMap.get("回路起点用电器");
                }

                Map<String, String> endMsg = findNode(end, appPositions);
                String endName = endMsg.get("电器位置名称");
                Map<String, Object> detailMap = new HashMap<>();
                detailMap.put("起点", integer);
                detailMap.put("终点", integer);
                List<Map<String, Object>> sonPathList = new ArrayList<>();
                Map<String, Object> sinaglePath = new LinkedMap<>();
                CalculateCircuitInfo acceptLoopInfo = new CalculateCircuitInfo();
                List<String> list = new ArrayList<>();
                list.add("");
                Map<String, Object> twoPointMsg = acceptLoopInfo.calculateCircuitInfo(materials, list, projectInfo,elecFixedLocationLibrary);
                twoPointMsg.put("端子成本", Double.parseDouble(materialsMsg.get("端子成本（元/端）")));
                String startParam = getWaterParam(endName, pointList);
                Integer wetNumber = 0;
                if ("w".toUpperCase().equals(startParam)) {
                    wetNumber++;
                }
                sinaglePath.put("起点用电器名称", stringMap.get("回路起点用电器"));
                sinaglePath.put("起点用电器id",  findNode(stringMap.get("回路起点用电器"),appPositions).get("用电器id"));
                sinaglePath.put("起点位置名称", stringMap.get("回路起点用电器").startsWith("[")?null:findNode(stringMap.get("回路起点用电器"),appPositions).get("电器位置名称"));
                sinaglePath.put("起点位置id", stringMap.get("回路起点用电器").startsWith("[")?null:findIdByName(sinaglePath.get("起点位置名称").toString(), pointList));
                sinaglePath.put("终点用电器名称", stringMap.get("回路终点用电器"));
                sinaglePath.put("终点用电器id", findNode(stringMap.get("回路终点用电器"),appPositions).get("用电器id"));
                sinaglePath.put("终点位置名称",stringMap.get("回路终点用电器").startsWith("[")?null:findNode(stringMap.get("回路终点用电器"),appPositions).get("电器位置名称"));
                sinaglePath.put("终点位置id",stringMap.get("回路终点用电器").startsWith("[")?null:findIdByName(sinaglePath.get("终点位置名称").toString(), pointList));
                sinaglePath.put("回路属性", stringMap.get("回路属性"));
                sinaglePath.put("导线选型", stringMap.get("回路导线选型"));
                sinaglePath.put("回路编号", stringMap.get("回路编号"));
                sinaglePath.put("方案号", stringMap.get("方案号"));
                sinaglePath.put("所属系统", stringMap.get("所属系统"));
                sinaglePath.put("回路起点用电器接口编号", stringMap.get("回路起点用电器接口编号"));
                sinaglePath.put("回路终点用电器接口编号", stringMap.get("回路终点用电器接口编号"));
                sinaglePath.put("回路信号名", stringMap.get("回路信号名"));
                sinaglePath.put("湿区两端连接器成本补偿",  df.format(Double.parseDouble(materialsMsg.get("湿区成本补偿——连接器塑壳（元/端）")) * wetNumber));
                sinaglePath.put("湿区两端防水塞成本补偿",  df.format(Double.parseDouble(materialsMsg.get("湿区成本补偿——防水赛（元/个）")) * wetNumber));
                sinaglePath.put("焊点名称", name);
                sinaglePath.put("回路id", stringMap.get("回路id"));
                sinaglePath.put("焊点位置名称", null);
                sinaglePath.put("焊点位置id", null);
                sinaglePath.put("回路途径分支点", null);
                sinaglePath.put("回路总成本",  df.format(Double.parseDouble( sinaglePath.get("湿区两端连接器成本补偿").toString()) + Double.parseDouble(sinaglePath.get("湿区两端防水塞成本补偿").toString())
                        + Double.parseDouble(twoPointMsg.get("inline湿区防水塞成本补偿").toString()) + Double.parseDouble(twoPointMsg.get("inline湿区连接器成本补偿").toString()) + Double.parseDouble(twoPointMsg.get("回路打断成本").toString())
                        + Double.parseDouble(twoPointMsg.get("端子成本").toString()) + Double.parseDouble(twoPointMsg.get("回路导线成本").toString())));
                sinaglePath.put("回路湿区成本加成",  df.format(Double.parseDouble(sinaglePath.get("湿区两端连接器成本补偿").toString()) + Double.parseDouble(sinaglePath.get("湿区两端防水塞成本补偿").toString())
                        + (Double) twoPointMsg.get("inline湿区防水塞成本补偿") +Double.parseDouble(twoPointMsg.get("inline湿区连接器成本补偿").toString())));
                sinaglePath.put("inline湿区连接器成本补偿",  df.format(Double.parseDouble(twoPointMsg.get("inline湿区连接器成本补偿").toString())));
                sinaglePath.put("inline湿区防水塞成本补偿",  df.format(Double.parseDouble(twoPointMsg.get("inline湿区防水塞成本补偿").toString())));
                sinaglePath.put("回路打断成本",  df.format(Double.parseDouble(twoPointMsg.get("回路打断成本").toString())));
                sinaglePath.put("回路两端端子成本",  df.format(Double.parseDouble(twoPointMsg.get("端子成本").toString())));
                sinaglePath.put("回路导线成本",  df.format(Double.parseDouble(twoPointMsg.get("回路导线成本").toString())));
                sinaglePath.put("回路重量",  df.format(Double.parseDouble(twoPointMsg.get("回路重量").toString())));
                sinaglePath.put("回路长度",  df.format(Double.parseDouble(twoPointMsg.get("回路长度").toString())));
                sinaglePath.put("回路打断分支id", twoPointMsg.get("回路分支打断清单"));
                sinaglePath.put("回路打断分支名称", twoPointMsg.get("回路分支打断清单名称"));
                sinaglePath.put("回路打断次数", ((List<String>) twoPointMsg.get("回路分支打断清单")).size());
                sinaglePath.put("回路所有分支id", twoPointMsg.get("所有分支"));
                sinaglePath.put("回路所有分支名称", twoPointMsg.get("所有分支名称"));
                sinaglePath.put("回路所有分支数量", ((List<String>) twoPointMsg.get("所有分支")).size());
                sinaglePath.put("回路理论直径",  df.format(Double.parseDouble(twoPointMsg.get("外径").toString())));
                sonPathList.add(sinaglePath);
                Map<String, Object> objectMap1 = pathSelectBetweenPoint(sonPathList);
                detailMap.put("最优路径", objectMap1);
                sonMap.put("到" + pathNumber + "用电器的信息", detailMap);
                pathNumber++;
            }
            groupMap.put("第" + centerPointNum + "中心点信息", sonMap);
            centerPointNum++;
        }
//      返回中心点最优的那一条信息
        return splicePositionSelect(groupMap);

    }



    /**
     * @Description 根据位置点名称查找位置点id
     * @input appName 位置点名称
     * @inputExample 前围板外中点
     * @input pointList  txt解析完成后当中所有端点信息
     * @inputExample 前围板外中点
     * @Return 返回位置点名称的id f753b6fe-39bd-4602-8cb3-b663c79af003
     */

    public static String findIdByName(String appName, List<Map<String, String>> pointList) {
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
    public static Map<String, Object> pathSelectBetweenPoint(List<Map<String, Object>> maps) {

        Double minCost = Double.parseDouble(maps.get(0).get("回路总成本").toString());
        Double maxCost = Double.parseDouble(maps.get(0).get("回路总成本").toString());
        Double minWeight =Double.parseDouble( maps.get(0).get("回路重量").toString());
        Double maxWeight =Double.parseDouble(maps.get(0).get("回路重量").toString());
        Double minLength = Double.parseDouble(maps.get(0).get("回路长度").toString());
        Double maxLength = Double.parseDouble(maps.get(0).get("回路长度").toString());
//        首先最大最小值
        for (Map<String, Object> map : maps) {
            if (minCost > Double.parseDouble( map.get("回路总成本").toString())) {
                minCost = Double.parseDouble(map.get("回路总成本").toString());
            }
            if (maxCost < Double.parseDouble(map.get("回路总成本").toString())) {
                maxCost = Double.parseDouble(map.get("回路总成本").toString());
            }
            if (minWeight >Double.parseDouble(map.get("回路重量").toString())) {
                minWeight =Double.parseDouble( map.get("回路重量").toString());
            }
            if (maxWeight < Double.parseDouble( map.get("回路重量").toString())) {
                maxWeight = Double.parseDouble( map.get("回路重量").toString());
            }

            if (minLength >Double.parseDouble(map.get("回路长度").toString())) {
                minLength = Double.parseDouble( map.get("回路长度").toString());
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
                Double allCost1 =Double.parseDouble(map.get("回路总成本").toString());
                Double weight1 = Double.parseDouble(map.get("回路重量").toString());
                Double length1 = Double.parseDouble( map.get("回路长度").toString());


                Double allCost2 =Double.parseDouble(objectMap.get("回路总成本").toString());
                Double weight2 = Double.parseDouble( objectMap.get("回路重量").toString());
                Double length2 = Double.parseDouble(objectMap.get("回路长度").toString());


               Double a = (allCost2 - minCost) /((maxCost - minCost)+0.0001) * 0.8 + (weight2 - minWeight) / ((maxWeight - minWeight)+0.0001) * 0.05 + (length2 - minLength) / ((maxLength - minLength)+0.0001) * 0.15;

                Double b = (allCost1 - minCost) / ((maxCost - minCost)+0.0001) * 0.8 + (weight1 - minWeight) / ((maxWeight - minWeight)+0.0001) * 0.05 + (length1 - minLength) / ((maxLength - minLength)+0.0001) * 0.15;
                if ((allCost2 - minCost) /((maxCost - minCost)+0.0001) * 0.8 +
                        (weight2 - minWeight) / ((maxWeight - minWeight)+0.0001) * 0.05 +
                        (length2 - minLength) / ((maxLength - minLength)+0.0001) * 0.15 <
                        (allCost1 - minCost) / ((maxCost - minCost)+0.0001) * 0.8 +
                                (weight1 - minWeight) / ((maxWeight - minWeight)+0.0001) * 0.05 +
                                (length1 - minLength) / ((maxLength - minLength)+0.0001) * 0.15) {
                    map = objectMap;
                }
            }
        }
        return map;
    }

    /**
     * @Description 找出最优的一条中心点（首先找出每个中心点中的 回路总成本、回路总量、回路长度的最大值和最小值 然后按照 （总成本-总成本最小值）/（总成本最大值-总成本最大值）+（回路长度-回路长度最小值）/（回路长度最大值-回路长度最大值）+（回路重量-回路重量最小值）/（回路重量最大值-回路重量最大值） 其值最小的一个中心点 ）
     * @input maps:所有中心点中的信息
     * @Return 最优的一条中心点
     */
    public static Map<String, Object> splicePositionSelect(Map<String, Object> maps) {
        Map<String, Object> map = new LinkedMap<>();
        Double minCost = 0.0;
        Double maxCost = 0.0;
        Double minWeight = 0.0;
        Double maxWeight = 0.0;
        Double minLength = 0.0;
        Double maxLength = 0.0;
        int size = maps.size();
        Map<String, Object> objectMap = (Map<String, Object>) maps.get("第1中心点信息");
        int electricalSize = objectMap.size();
        for (int i = 1; i < electricalSize; i++) {
            Map<String, Object> electricalMap1 = (Map<String, Object>) objectMap.get("到" + i + "用电器的信息");
            Map<String, Object> pathMap = (Map<String, Object>) electricalMap1.get("最优路径");
            minCost = minCost +Double.parseDouble( pathMap.get("回路总成本").toString());
            maxCost = maxCost +Double.parseDouble( pathMap.get("回路总成本").toString());
            minWeight = minWeight + Double.parseDouble( pathMap.get("回路重量").toString());
            maxWeight = maxWeight + Double.parseDouble( pathMap.get("回路重量").toString());
            minLength = minLength +Double.parseDouble( pathMap.get("回路长度").toString());
            maxLength = maxLength + Double.parseDouble( pathMap.get("回路长度").toString());
        }
//        找出最大值和最小值
        for (int i = 2; i <= size; i++) {
            objectMap = (Map<String, Object>) maps.get("第" + i + "中心点信息");
            electricalSize = objectMap.size();
            double cost = 0.0;
            double weight = 0.0;
            double length = 0.0;
            for (int j = 1; j < electricalSize; j++) {
                Map<String, Object> electricalMap2 = (Map<String, Object>) objectMap.get("到" + j + "用电器的信息");
                Map<String, Object> pathMap = (Map<String, Object>) electricalMap2.get("最优路径");
                cost = cost + Double.parseDouble( pathMap.get("回路总成本").toString());
                weight = weight + Double.parseDouble(pathMap.get("回路重量").toString());
                length = length + Double.parseDouble( pathMap.get("回路长度").toString());
            }
            if (minCost > cost) {
                minCost = cost;
            }
            if (maxCost < cost) {
                maxCost = cost;
            }
            if (minWeight > weight) {
                minWeight = weight;
            }
            if (maxWeight < weight) {
                maxWeight = weight;
            }

            if (minLength > length) {
                minLength = length;
            }
            if (maxLength < length) {
                maxLength = length;
            }
        }


//       循环找出最优的中心点
        for (int i = 1; i <= size; i++) {
            if (map.isEmpty()) {
                map = (Map<String, Object>) maps.get("第" + i + "中心点信息");
            } else {
                int mapsize = map.size();
                double cost1 = 0.0;
                double weight1 = 0.0;
                double length1 = 0.0;

                for (int j = 1; j < mapsize; j++) {
                    Map<String, Object> electricalMap1 = (Map<String, Object>) map.get("到" + j + "用电器的信息");
                    Map<String, Object> pathMap = (Map<String, Object>) electricalMap1.get("最优路径");
                    cost1 = cost1 + Double.parseDouble( pathMap.get("回路总成本").toString());
                    weight1 = weight1 + Double.parseDouble( pathMap.get("回路重量").toString());
                    length1 = length1 + Double.parseDouble( pathMap.get("回路长度").toString());
                }

                Map<String, Object> contrastMap = (Map<String, Object>) maps.get("第" + i + "中心点信息");
                int mapsize2 = map.size();
                double cost2 = 0.0;
                double weight2 = 0.0;
                double length2 = 0.0;
                for (int j = 1; j < mapsize2; j++) {
                    Map<String, Object> electricalMap2 = (Map<String, Object>) contrastMap.get("到" + j + "用电器的信息");
                    Map<String, Object> pathMap = (Map<String, Object>) electricalMap2.get("最优路径");
                    cost2 = cost2 + Double.parseDouble( pathMap.get("回路总成本").toString());
                    weight2 = weight2 + Double.parseDouble( pathMap.get("回路重量").toString());
                    length2 = length2 + Double.parseDouble( pathMap.get("回路长度").toString());
                }
//              map的积分
                Double score1 = (cost1 - minCost) / ((maxCost - minCost)+0.0001) * 0.8 + (weight1 - minWeight) / ((maxWeight - minWeight)+0.0001) * 0.05 + (length1 - minLength) / ((maxLength - minLength)+0.0001) * 0.15;
//               对比的积分
                Double score2 = (cost2 - minCost) /((maxCost - minCost)+0.0001) * 0.8 + (weight2 - minWeight) / ((maxWeight - minWeight)+0.0001) * 0.05 + (length2 - minLength) / ((maxLength - minLength)+0.0001) * 0.15;
                if (score2 < score1) {
                    map = contrastMap;
                }

            }

        }


        return map;
    }

    /**
     * @Description 寻找中心点的位置
     * @input adj 邻接矩阵
     * @input allPoint  GenerateTopoMatrix构成的allpoint所有的节点
     * @input terminal 用电器节点
     * @inputExample {空调箱右点，前挡右出点}
     * @Return 返回中心点的名称   [仪表线左中点, 前顶横梁左中点, 前舱右纵梁中点, 前舱中部右点, 空调箱中点, 仪表线左侧inline点, 仪表线左侧顶棚inline点, 仪表线右侧inline点, 前舱线左后inline点, 前挡右出点, 前舱中后部左点, 前舱左纵梁后点, 车身线右前inline点, 仪表右侧点, 前舱中后部中点, 前舱中后部右点, 空调箱左点, 前舱左纵梁后中点, 前围板内右点, 前顶横梁右中点, 顶棚右前点, 前围板内中点, 仪表线右中点, 顶棚右前inline点, 仪表线右侧顶棚inline点, 前顶横梁左点, 空调箱右点, 前舱右纵梁后点, 车身线左前inline点, 顶棚左前点, 前舱线右后inline点]
     */
    public static List<String> findCenterPoint(List<List<Integer>> adj, List<String> allPoint, List<String> terminal) {
        Set<Integer> set = new HashSet<>();
        FindAllPath findAllPath = new FindAllPath();
        FindShortestPath findShortestPath=new FindShortestPath();
        for (int i = 0; i < terminal.size(); i++) {
            for (int j = i + 1; j < terminal.size(); j++) {
                int start = allPoint.indexOf(terminal.get(i));
                int endpoint = allPoint.indexOf(terminal.get(j));
                List<Integer> shortestPathBetweenTwoPoint = findShortestPath.findShortestPathBetweenTwoPoint(adj, start, endpoint);
                for (Integer integers : shortestPathBetweenTwoPoint) {
                    set.add(integers);
                }
            }
    }
        return convertPathToNumbers(set.stream().collect(Collectors.toList()),allPoint);
}

/**
 * @Description 根据app名称找到对应的节点
 * @input 用电器名称
 * @inputExample BMS
 * @input appPositions 用电器位置信息
 * @Return 电器id->用电器id   用电器位置名称->用电器位置名称   {电器位置名称=前围板外中点, 用电器id=ee8600dc-1ab6-4fa2-a043-1e0a0cb1c6d7}
 */
public static Map<String, String> findNode(String appName, List<Map<String, String>> appPositions) {
    Map<String, String> map = new HashMap<>();
    for (Map<String, String> appPosition : appPositions) {
        if (appPosition.get("用电器名称").equalsIgnoreCase(appName)) {
            map.put("用电器id", appPosition.get("用电器id"));
            if (appPosition.get("用户更改后用电器位置名称") != null) {
                map.put("电器位置名称", appPosition.get("用户更改后用电器位置名称"));
                continue;
            } else if (appPosition.get("用户更改后用电器位置名称") == null && appPosition.get("用电器固化位置点名称") != null) {
                map.put("电器位置名称", appPosition.get("用电器固化位置点名称"));
                continue;
            } else if (appPosition.get("用户更改后用电器位置名称") == null && appPosition.get("用电器固化位置点名称") == null) {
                map.put("电器位置名称", null);
                continue;
            }
        }
    }
    return map;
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

}
