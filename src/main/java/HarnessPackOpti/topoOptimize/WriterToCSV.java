package HarnessPackOpti.topoOptimize;

import HarnessPackOpti.JsonToMap;

import java.io.*;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static java.nio.charset.StandardCharsets.*;

/**
 * @ClassName WriterToCSV
 * @Description
 * @Author guochong.ye
 * @Date 2024/11/06/14:37
 */
public class WriterToCSV {

    public static void main(String[] args) throws Exception {
        writeToCSV1();
    }


    public static   void writeToCSV1() throws Exception {

            File file = new File("data/DataCoopWithEB/1022.txt");
            String jsonContent = new String(Files.readAllBytes(file.toPath()));//将文件中内容转为字符串
            JsonToMap jsonToMap = new JsonToMap();
            Map<String, Object> objectMap = jsonToMap.TransJsonToMap(jsonContent);
            List<Map<String, Object>> mapList = (List<Map<String, Object>>) objectMap.get("edges");
            List<String> titleList = new ArrayList<>();
            for (Map<String, Object> map : mapList) {
                String edgeName = map.get("edgeName").toString();
                titleList.add(edgeName);
            }

        File fileCsv = new File("data/DataCoopWithEB/title.csv");
        try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(fileCsv)))) {
//            for (List<String> list : contentList) {
                String[] array = titleList.stream().toArray(String[]::new);
                String titleLine = String.join(",", array);
                writer.write(titleLine);
                writer.newLine();
//            }
        }catch (IOException e) {
            e.printStackTrace();
        }
    }


    public  void writeToCSV(List<List<String>> contentList) throws Exception {
        File fileCsv = new File("data/DataCoopWithEB/data.csv");
        try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(fileCsv,true), UTF_8))) {
            for (List<String> list : contentList) {
                String[] array = list.stream().toArray(String[]::new);
                String titleLine = String.join(",", array);
                writer.write(titleLine);
                writer.newLine();
            }
        }catch (IOException e) {
            e.printStackTrace();
        }
    }



}
