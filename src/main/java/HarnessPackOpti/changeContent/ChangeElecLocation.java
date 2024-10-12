package HarnessPackOpti.changeContent;

import HarnessPackOpti.JsonToMap;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class ChangeElecLocation {
    public static String changeElecLocation(Map<String,Object> map ,Map<String,String> eleclocationMap) throws JsonProcessingException {

        List<Map<String, Object>> appPositions = (List<Map<String, Object>>) map.get("appPositions");
        Set<String> appSet=eleclocationMap.keySet();
        for (Map<String, Object> appPosition : appPositions) {
            for (String string : appSet) {
                if (appPosition.get("appName").toString().equals(string)){
                    appPosition.put("unregularPointName",eleclocationMap.get(string));
                }
            }
        }
        map.put("appPositions",appPositions);

        ObjectMapper objectMapper = new ObjectMapper();// 创建ObjectMapper实例
        String json = objectMapper.writeValueAsString(map);// 将Map转换为JSON字符串
        System.out.println("信息汇总:\n" +json);


        return json;
    }



//     {
//            "id": "44d46889-727a-478d-b571-72ac3dd683fb",
//            "caseId": "85342e86-dd12-498d-b6a4-a45a3bd96fce",
//            "topoId": "32eaf21f-8326-4427-8d9d-c78062090cc1",
//            "appName": "BrkSw",
//            "positionRegular": "Y",
//            "regularPointId": "3b91ccd8-313d-4072-8aaf-92323c23cc98",
//            "regularPointName": "前围板内左点",
//            "unregularPointId": null,
//            "unregularPointName": null,
//            "optimizeNo": null,
//            "optimizeId": null,
//            "type": null,
//            "createTime": 1727587615000,
//            "updateTime": 1727587615000,
//            "createUser": null,
//            "updateUser": null
//        },
    public static void main(String[] args) throws Exception {
        File file = new File("data/DataCoopWithEB/929b.txt");
        String jsonContent = new String(Files.readAllBytes(file.toPath()));//将文件中内容转为字符串
        JsonToMap jsonToMap = new JsonToMap();
        Map<String, Object> mapFile = jsonToMap.TransJsonToMap(jsonContent);
//       用电器位置信息替换
        Map<String,String> eleclocationMap = new HashMap<>();

//       用电器名称   对应的位置名称
        eleclocationMap.put("BrkSw","前围板内右点");
        String s = changeElecLocation(mapFile, eleclocationMap);


        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            writer.write(s.toString());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
