//package HarnessPackOpti.topoCheck;
//
//import HarnessPackOpti.JsonToMap;
//
//import java.io.File;
//import java.io.IOException;
//import java.nio.file.Files;
//import java.util.ArrayList;
//import java.util.List;
//import java.util.Map;
//
////对组团进行检查    组团里面只能存在BC的选项
//public class GroupCheck {
//    public static void main(String[] args) throws Exception {
//        File file = new File("data/DataCoopWithEB/1113.txt");
//        String jsonContent = new String(Files.readAllBytes(file.toPath()));
//        GroupCheck groupCheck = new GroupCheck();
//        List<String> questionList = groupCheck.groupCheck(jsonContent);
//    }
//    public List<String> groupCheck(String jsonContent) throws Exception {
//        List<String> questionList = new ArrayList<>();
//        JsonToMap jsonToMap = new JsonToMap();
//        Map<String, Object> jsonMap = jsonToMap.TransJsonToMap(jsonContent);
//        List<Map<String, Object>> edges = (List<Map<String, Object>>) jsonMap.get("edges");
//        for (Map<String, Object> edge : edges) {
//               Map<String, Object> map = (Map<String, Object>) edge.get("optimize");
//               if (map.get("group") !=null  &&  (Boolean) map.get("S") && (Boolean) map.get("S")){
//                   questionList.add(edge.get("id").toString());
//               }
//        }
//        return questionList;
//    }
//
//}
