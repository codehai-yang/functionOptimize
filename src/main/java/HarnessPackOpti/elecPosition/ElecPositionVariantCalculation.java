package HarnessPackOpti.elecPosition;

import HarnessPackOpti.Algorithm.ClassifyCircuit;
import HarnessPackOpti.Algorithm.SplitCircuitByInterDirectConn;
import HarnessPackOpti.InfoRead.ReadProjectInfo;
import HarnessPackOpti.JsonToMap;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.File;
import java.nio.file.Files;
import java.util.*;
import java.util.stream.Collectors;

public class ElecPositionVariantCalculation {
    public static void main(String[] args) throws  Exception {
        File file = new File("data/DataCoopWithEB/elec/1206.txt");
        String jsonContent = new String(Files.readAllBytes(file.toPath()));//将文件中内容转为字符串
        ElecPositionVariantCalculation  elecPositionVariantCalculation = new ElecPositionVariantCalculation();
        elecPositionVariantCalculation.ElecPositionVariantCalculation(jsonContent);
    }
    public void ElecPositionVariantCalculation(String jsonContent) throws Exception{
        JsonToMap jsonToMap = new JsonToMap();
        Map<String, Object> mapFile = jsonToMap.TransJsonToMap(jsonContent);
        ReadProjectInfo readProjectInfo=new ReadProjectInfo();
        Map<String, Object> projectInfo = readProjectInfo.getProjectInfo(mapFile);
        List<Map<String, Object>> appPositions = (List<Map<String, Object>>) mapFile.get("appPositions");
        List<Map<String, Object>> loopInfos = (List<Map<String, Object>>) projectInfo.get("回路用电器信息");
//        首先找出当中位置不固定的用电器
        Map<String,List<String>> elecChangeablePosition=new HashMap<>();
        Set<String> functionPointSet=new HashSet<>();
        for (Map<String, Object> appPosition : appPositions){
            String appName = appPosition.get("appName").toString();
            List<String> changePosition= (List<String>) appPosition.get("changeAddress");
            if (appName.startsWith("[")){
                functionPointSet.add(appName);
            }
            if (changePosition.size()>1){
                elecChangeablePosition.put(appName,changePosition);
            }
        }
        Set<String> elecChangeablePositionSet = new HashSet<>(elecChangeablePosition.keySet());
        elecChangeablePositionSet.addAll(functionPointSet);
//        筛选出可变用电器的回路
        List<Map<String, Object>> changeableLoop =new ArrayList<>();
        for (Map<String, Object> loopInfo : loopInfos){
            String startApp = loopInfo.get("回路起点用电器").toString();
            String 回路终点用电器 = loopInfo.get("回路终点用电器").toString();
            if (elecChangeablePositionSet.contains(startApp)||elecChangeablePositionSet.contains(回路终点用电器)){
                changeableLoop.add(loopInfo);
            }
        }

        List<List<Map<String, Object>>> grouplists = groupLoops(changeableLoop, elecChangeablePositionSet.stream().collect(Collectors.toList()));
        int asd=1;
    }



    public List<List<Map<String, Object>>> groupLoops(List<Map<String, Object>> loopInfos, List<String> pointList) throws JsonProcessingException {
        List<Map<String, Object>> remainingcircuitList = new ArrayList<>();
        remainingcircuitList.addAll(loopInfos);
        List<List<Map<String, Object>>> familyList = new ArrayList<>();
        while (remainingcircuitList.size() > 0) {
            Map<String, Object> loopInfo = remainingcircuitList.get(0);
            List<Map<String, Object>> group = new ArrayList<>();
            group.add(loopInfo);
            String startApp = loopInfo.get("回路起点用电器").toString();
            String endApp = loopInfo.get("回路终点用电器").toString();
            Set<String> searchList = new HashSet<>();
            if (pointList.contains(startApp)) {
                searchList.add(startApp);
            }
            if (pointList.contains(endApp)) {
                searchList.add(endApp);
            }
            remainingcircuitList.remove(loopInfo);
            while (searchList.size() > 0) {
                Iterator<Map<String, Object>> iterator = remainingcircuitList.iterator();
                Set<String> temp = new HashSet<>();
                while (iterator.hasNext()) {
                    Map<String, Object> objectMap = iterator.next();
                    String remainingstartApp = objectMap.get("回路起点用电器").toString();
                    String remainingendApp = objectMap.get("回路终点用电器").toString();
                    if (searchList.contains(remainingstartApp) || searchList.contains(remainingendApp)) {
                        group.add(objectMap);
                        if (pointList.contains(remainingstartApp) && !searchList.contains(remainingstartApp)) {
                            temp.add(remainingstartApp);
                        }
                        if (pointList.contains(remainingendApp) && !searchList.contains(remainingendApp)) {
                            temp.add(remainingendApp);
                        }
                        iterator.remove(); // 使用迭代器安全地移除元素
                    }
                }
                searchList = temp;
            }
            familyList.add(group);
        }
        return familyList;
    }
}
