package HarnessPackOpti.Algorithm;

import HarnessPackOpti.JsonToMap;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.*;

//SplitCircuitByInterFaceDirectConnect
public class SplitCircuitByInterDirectConn {

    public static void main(String[] args) throws Exception {
        File file = new File("data/DataCoopWithEB/直连接口.txt");
        String jsonContent = new String(Files.readAllBytes(file.toPath()));//将文件中内容转为字符串
        JsonToMap jsonToMap = new JsonToMap();
        Map<String, Object> objectMap = jsonToMap.TransJsonToMap(jsonContent);
        List<Map<String, String>> loopInfos = (List<Map<String, String>>) objectMap.get("loopInfos");
        List<List<Map<String, String>>> lists = groupLoops(loopInfos);
        int i = 0;
        for (List<Map<String, String>> list : lists) {
            i = i + list.size();
        }
        ObjectMapper objectMapper = new ObjectMapper();// 创建ObjectMapper实例
        String json = objectMapper.writeValueAsString(lists);// 将Map转换为JSON字符串

        int a = 123;

    }

    public static List<List<Map<String, String>>> groupLoops(List<Map<String, String>> loopInfos) {
        List<Map<String, Object>> groupListMap = new ArrayList<>();
        Set<String> containKey = new HashSet<>();
        for (Map<String, String> loopInfo : loopInfos) {
            String startKey = getKey(loopInfo.get("startApp"), loopInfo.get("startAppPort"));
            String endKey = getKey(loopInfo.get("endApp"), loopInfo.get("endAppPort"));
            // 检查起点或终点是否已存在于分组中
            boolean startExists = containKey.contains(startKey);
            boolean endExists = containKey.contains(endKey);

            if (startExists || endExists) {
                for (Map<String, Object> objectMap : groupListMap) {
                    Set<String> list = (Set<String>) objectMap.get("contain");
                    List<Object> deatil = (List<Object>) objectMap.get("detail");
                    if (list.contains(endKey) || list.contains(startKey)) {
                        list.add(startKey);
                        list.add(endKey);
                        deatil.add(loopInfo);
                        break;
                    }
                }
            } else {
                Map<String, Object> map = new HashMap<>();
                HashSet<Object> keySet = new HashSet<>();
                ArrayList<Object> detailList = new ArrayList<>();
                keySet.add(startKey);
                keySet.add(endKey);
                detailList.add(loopInfo);
                map.put("contain", keySet);
                map.put("detail", detailList);
                groupListMap.add(map);
            }
            containKey.add(startKey);
            containKey.add(endKey);
        }
        List<List<Map<String, String>>> result =new ArrayList<>();
        for (Map<String, Object> map : groupListMap){
            List list = (List) map.get("detail");
            result.add(list);
        }
        return result;
    }

    private static String getKey(String app, String appPort) {
        if (appPort == null || appPort.isEmpty()) {
            return app;
        }
        return app + "_" + appPort;
    }

    // 判断两个分组是否相等的方法
    private static boolean areEqualGroups
    (List<Map<String, String>> group1, List<Map<String, String>> group2) {
        // 如果两个分组的大小不同，则它们不相等
        if (group1.size() != group2.size()) {
            return false;
        }
        // 遍历第一个分组中的每个回路信息
        for (Map<String, String> info1 : group1) {
            boolean found = false;
            // 遍历第二个分组中的每个回路信息，与第一个分组中的回路信息进行比较
            for (Map<String, String> info2 : group2) {
                // 比较起点应用程序、终点应用程序、起点接口编号（考虑空值情况）和终点接口编号（考虑空值情况）是否都相等
                if (info1.get("startApp").equals(info2.get("startApp")) && info1.get("endApp").equals(info2.get("endApp"))
                        && (info1.get("startAppPort") == null && info2.get("startAppPort") == null
                        || info1.get("startAppPort") != null && info1.get("startAppPort").equals(info2.get("startAppPort")))
                        && (info1.get("endAppPort") == null && info2.get("endAppPort") == null
                        || info1.get("endAppPort") != null && info1.get("endAppPort").equals(info2.get("endAppPort")))) {
                    found = true;
                    break;
                }
            }
            // 如果在第二个分组中没有找到与第一个分组中当前回路信息相等的回路信息，则两个分组不相等
            if (!found) {
                return false;
            }
        }
        // 如果所有回路信息都能在两个分组中找到对应相等的回路信息，则两个分组相等
        return true;
    }


}
