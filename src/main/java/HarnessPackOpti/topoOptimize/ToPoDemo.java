package HarnessPackOpti.topoOptimize;

import HarnessPackOpti.JsonToMap;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ToPoDemo {
    public void topoOptimize(String jsonContent) throws Exception {
        JsonToMap jsonToMap = new JsonToMap();
        Map<String, Object> jsonMap = jsonToMap.TransJsonToMap(jsonContent);
        List<Map<String, Object>> topoInfos = (List<Map<String, Object>>) jsonMap.get("loopInfos");
//        首先对所有的分支进行一个分类    固定的，非固定的
        Map<String, List<String>> fixedList = new HashMap<>();
        Map<String, List<String>> togetherList = new HashMap<>();
        List<String> singleList = new ArrayList<>();
        for (Map<String, Object> topoInfo : topoInfos) {
//            勾选的情况为 sc的时候 当作c扔到 fixedList中去
            Map<String, Object> map = (Map<String, Object>) topoInfo.get("optimize");
            if (map.get("B").toString().equals("false") && map.get("S").toString().equals("true") && map.get("C").toString().equals("true")) {
                if (fixedList.containsKey("C")) {
                    fixedList.get("C").add(topoInfo.get("id").toString());
                } else {
                    List<String> list = new ArrayList<>();
                    list.add(topoInfo.get("id").toString());
                    fixedList.put("C", list);
                }
                continue;
            }
//            当只有一个勾选的的情况 将该分支加入对应的框里面
            int trueCount = 0;
            for (Object value : map.values()) {
                if (value.toString().equals("true")) {
                    trueCount++;
                }
            }
            if (trueCount == 1) {
               if (map.get("B").toString().equals("true")){
                   if (fixedList.containsKey("B")) {
                       fixedList.get("B").add(topoInfo.get("id").toString());
                   } else {
                       List<String> list = new ArrayList<>();
                       list.add(topoInfo.get("id").toString());
                       fixedList.put("B", list);
                   }
               }

                if (map.get("C").toString().equals("true")){
                    if (fixedList.containsKey("C")) {
                        fixedList.get("C").add(topoInfo.get("id").toString());
                    } else {
                        List<String> list = new ArrayList<>();
                        list.add(topoInfo.get("id").toString());
                        fixedList.put("C", list);
                    }
                }
                if (map.get("S").toString().equals("true")){
                    if (fixedList.containsKey("S")) {
                        fixedList.get("C").add(topoInfo.get("id").toString());
                    } else {
                        List<String> list = new ArrayList<>();
                        list.add(topoInfo.get("id").toString());
                        fixedList.put("S", list);
                    }
                }
                continue;
            }
//            剩下的都是都是在BC中进行一个挑选
            if (map.get("group")==null){
                singleList.add(topoInfo.get("id").toString());
            }else{
                if (togetherList.containsKey(map.get("group").toString())) {
                    togetherList.get(map.get("group").toString()).add(topoInfo.get("id").toString());
                } else {
                    List<String> list = new ArrayList<>();
                    list.add(topoInfo.get("id").toString());
                    togetherList.put(map.get("group").toString(), list);
                }
            }

        }
    }


}

