package HarnessPackOpti.Algorithm;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.*;

//SplitCircuitByInterFaceDirectConnect
public class SplitCircuitByInterDirectConn {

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
            String startAppPort = loopInfo.get("回路起点用电器接口编号") != null ? (String) loopInfo.get("回路起点用电器接口编号") : null;
            String endAppPort = loopInfo.get("回路终点用电器接口编号") != null ? (String) loopInfo.get("回路终点用电器接口编号") : null;
            Set<String> searchList = new HashSet<>();
            if (pointList.contains(startApp)) {
                searchList.add(getKey(startApp, startAppPort));
            }
            if (pointList.contains(endApp)) {
                searchList.add(getKey(endApp, endAppPort));
            }
            remainingcircuitList.remove(loopInfo);
            while (searchList.size() > 0) {
                Iterator<Map<String, Object>> iterator = remainingcircuitList.iterator();
                Set<String> temp = new HashSet<>();
                while (iterator.hasNext()) {
                    Map<String, Object> objectMap = iterator.next();
                    String remainingstartApp = objectMap.get("回路起点用电器").toString();
                    String remainingendApp = objectMap.get("回路终点用电器").toString();
                    String remainingstartAppPort = objectMap.get("回路起点用电器接口编号") != null ? (String) objectMap.get("回路起点用电器接口编号") : null;
                    String remainingendAppPort = objectMap.get("回路终点用电器接口编号") != null ? (String) objectMap.get("回路终点用电器接口编号") : null;
                    if (searchList.contains(getKey(remainingstartApp, remainingstartAppPort)) || searchList.contains(getKey(remainingendApp, remainingendAppPort))) {
                        group.add(objectMap);
                        if (pointList.contains(remainingstartApp) && !searchList.contains(getKey(remainingstartApp, remainingstartAppPort))) {
                            temp.add(getKey(remainingstartApp, remainingstartAppPort));
                        }
                        if (pointList.contains(remainingendApp) && !searchList.contains(getKey(remainingendApp, remainingendAppPort))) {
                            temp.add(getKey(remainingendApp, remainingendAppPort));
                        }
                        iterator.remove(); // 使用迭代器安全地移除元素
                    }
                }
                searchList = temp;
            }

            familyList.add(group);
        }
        List<List<Map<String, Object>>> demo = new ArrayList<>();
        for (List<Map<String, Object>> mapList : familyList) {
            List<Map<String, Object>> asd = new ArrayList<>();
            for (Map<String, Object> objectMap : mapList) {
                Map<String, Object> map = new HashMap<>();
                map.put("回路起点用电器", objectMap.get("回路起点用电器"));
                map.put("回路终点用电器", objectMap.get("回路终点用电器"));
                map.put("回路起点用电器接口编号", objectMap.get("回路起点用电器接口编号"));
                map.put("回路终点用电器接口编号", objectMap.get("回路终点用电器接口编号"));
                asd.add(map);
            }
            demo.add(asd);
        }
        ObjectMapper objectMapper = new ObjectMapper();// 创建ObjectMapper实例
        String json = objectMapper.writeValueAsString(demo);// 将Map转换

        return familyList;
    }

    private static String getKey(String app, String appPort) {
        if (appPort == null || appPort.isEmpty()) {
            return app;
        }
        return app + "_" + appPort;
    }


}
