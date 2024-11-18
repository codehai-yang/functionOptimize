package HarnessPackOpti.topoOptimize;

import HarnessPackOpti.JsonToMap;
import HarnessPackOpti.ProjectInfoOutPut.ProjectCircuitInfoOutput;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.commons.collections4.map.LinkedMap;
import org.apache.poi.ss.usermodel.*;

import java.io.*;
import java.nio.file.Files;
import java.util.*;

//根据输入的excel文件，生成对应的txt文件
public class ChangeTXTByCSV {
    public static   void main(String[] args) throws Exception {
        Map<String, Map<String, Object>> map = new HashMap<>();
        String filePath = "./data/DataCoopWithEB/topo/topo.xlsx";
        FileInputStream inputStream = new FileInputStream(filePath);
        Workbook workbook = WorkbookFactory.create(inputStream);
        Sheet sheet = workbook.getSheetAt(0);

        List<String> titleList = new ArrayList<>();
        Row row = sheet.getRow(0);
        for (int i = 5; i < row.getLastCellNum(); i++) {
            titleList.add(getCellFormatValue(row.getCell(i)).toString());
        }


        List<String> contentList = new ArrayList<>();
        Row contentRow = sheet.getRow(321);
        for (int i = 5; i < contentRow.getLastCellNum(); i++) {
            contentList.add(getCellFormatValue(contentRow.getCell(i)).toString());
        }


        inputStream.close();
        workbook.close();
        writeExcel(titleList,contentList);

    }
    public  static   void writeExcel(   List<String> titleList, List<String> contentList) throws Exception {
        File file = new File("data/DataCoopWithEB/topoOptimize.txt");
        String jsonContent = new String(Files.readAllBytes(file.toPath()));//将文件中内容转为字符串
        JsonToMap jsonToMap = new JsonToMap();
        Map<String, Object> mapFile = jsonToMap.TransJsonToMap(jsonContent);
        List<Map<String, Object>> edges = (List<Map<String, Object>>) mapFile.get("edges");
        for (Map<String, Object> edge : edges) {
            String edgeName = edge.get("edgeName").toString();
            int number=titleList.indexOf(edgeName);
            String statue=contentList.get(number);
            edge.put("topologyStatusCode", contentList.get(titleList.indexOf(edgeName)));
        }
        ObjectMapper objectMapper = new ObjectMapper();// 创建ObjectMapper实例
        String json = objectMapper.writeValueAsString(mapFile);// 将Map转换为JSON字符串
        BufferedWriter writer = new BufferedWriter(new FileWriter(file));
        writer.write(json.toString());
        writer.close();
    }
    private  static Object getCellFormatValue(Cell cell) {
        Object cellvalue = "";
        if (cell != null) {
            switch (cell.getCellTypeEnum()) {
                case NUMERIC:
                    cellvalue = String.valueOf(cell.getNumericCellValue());
                    break;
                case FORMULA: {
                    cellvalue = cell.getDateCellValue();
                    break;
                }
                case STRING:
                    cellvalue = cell.getRichStringCellValue().getString();
                    break;
                default:
                    cellvalue = "";
            }
        } else {
            cellvalue = "";
        }
        return cellvalue;
    }


}
