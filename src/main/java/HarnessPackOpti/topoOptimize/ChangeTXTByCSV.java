package HarnessPackOpti.topoOptimize;

import HarnessPackOpti.JsonToMap;
import HarnessPackOpti.ProjectInfoOutPut.ProjectCircuitInfoOutput;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.*;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

//根据输入的csv文件，生成对应的txt文件
public class ChangeTXTByCSV {
    public static void main(String[] args) throws Exception {
        File fileCsv = new File("data/DataCoopWithEB/data.csv");
        List<String> titleList = new ArrayList<>();
        List<String> simpleList = new ArrayList<>();
        try {
            FileInputStream fis = new FileInputStream(fileCsv);
            InputStreamReader isr = new InputStreamReader(fis); // 指定GBK编码
            BufferedReader br = new BufferedReader(isr);
            String line;
            int currentLine = 0;
            int titleLine = 1; // 假设你想读取第3行
            int targetLine = 3; // 假设你想读取第3行

            while ((line = br.readLine()) != null) {
                currentLine++;

                if (currentLine == titleLine) {
                    titleList = Arrays.asList(line.split(","));
                }
                if (currentLine == targetLine) {
                    simpleList = Arrays.asList(line.split(","));
                    break; // 如果已经读取到指定行，就跳出循环
                }
            }
            br.close();
            isr.close();
            fis.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
        if (simpleList.size()> titleList.size()){
            simpleList = simpleList.subList(0, simpleList.size() - 1);
        }

//        修改txt文件内容


        File file = new File("data/DataCoopWithEB/edgeChangeByCsv.txt");
        String jsonContent = new String(Files.readAllBytes(file.toPath()));//将文件中内容转为字符串
        JsonToMap jsonToMap = new JsonToMap();
        Map<String, Object> objectMap = jsonToMap.TransJsonToMap(jsonContent);
        List<Map<String, Object>> mapList = (List<Map<String, Object>>) objectMap.get("edges");
        for (Map<String, Object> map : mapList) {
            String edgeName = map.get("edgeName").toString();
            int number = titleList.indexOf(edgeName);
            String s = simpleList.get(number);
            map.put("topologyStatusCode", s);

        }

        ObjectMapper objectMapper = new ObjectMapper();// 创建ObjectMapper实例
        String json = objectMapper.writeValueAsString(objectMap);// 将Map转换为JSON字符串

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            writer.write(json.toString());
        } catch (IOException e) {
            e.printStackTrace();
        }

    }

}
