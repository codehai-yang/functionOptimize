package HarnessPackOpti.topoOptimize;

import HarnessPackOpti.JsonToMap;
import HarnessPackOpti.ProjectInfoOutPut.ProjectCircuitInfoOutput;

import java.io.*;
import java.nio.charset.StandardCharsets;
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
