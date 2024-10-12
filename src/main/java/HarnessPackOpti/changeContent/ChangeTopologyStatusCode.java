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

public class ChangeTopologyStatusCode {
    /**
    * @Description  修改分支中打断的状况
    * @input map txt文件(json格式转为map格式)
    * @input topologyStatusCode  需要修改的分支map   分支id:打断情况
    * @Return  生成一个json字符串
    */

    public static String changeTopologyStatusCode(Map<String,Object> map , Map<String,String> topologyStatusCode) throws JsonProcessingException {
        List<Map<String, Object>> appPositions = (List<Map<String, Object>>) map.get("edges");
        Set<String> appSet=topologyStatusCode.keySet();
        for (Map<String, Object> appPosition : appPositions) {
            for (String string : appSet) {
                if (appPosition.get("id").toString().equals(string)){
                    appPosition.put("topologyStatusCode",topologyStatusCode.get(string));
                }
            }
        }
        map.put("edges",appPositions);

        ObjectMapper objectMapper = new ObjectMapper();// 创建ObjectMapper实例
        String json = objectMapper.writeValueAsString(map);// 将Map转换为JSON字符串
        System.out.println("信息汇总:\n" +json);
        return json;
    }
    public static void main(String[] args) throws Exception {
        File file = new File("data/DataCoopWithEB/927.txt");
        String jsonContent = new String(Files.readAllBytes(file.toPath()));//将文件中内容转为字符串
        JsonToMap jsonToMap = new JsonToMap();
        Map<String, Object> mapFile = jsonToMap.TransJsonToMap(jsonContent);
//       用电器位置信息替换
        Map<String,String> eleclocationMap = new HashMap<>();
//       用分支id   对应的打断情况
        eleclocationMap.put("6ab503e7-91ce-4b0f-9164-bb5f89f2f3be","S");
        String s = changeTopologyStatusCode(mapFile, eleclocationMap);
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            writer.write(s.toString());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

}
