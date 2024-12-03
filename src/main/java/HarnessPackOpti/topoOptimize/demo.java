package HarnessPackOpti.topoOptimize;


import HarnessPackOpti.JsonToMap;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.commons.collections4.map.LinkedMap;
import org.apache.poi.ss.usermodel.*;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileWriter;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class demo {
    public static   void main(String[] args) throws Exception {
        Map<String, Map<String, Object>> map = new HashMap<>();
        String filePath = "./data/DataCoopWithEB/分支.xlsx";
        FileInputStream inputStream = new FileInputStream(filePath);
        Workbook workbook = WorkbookFactory.create(inputStream);
        Sheet sheet = workbook.getSheetAt(0);
        // 得到总行数
        int rowNum = sheet.getLastRowNum();
        Row row = sheet.getRow(0);
        int colNum = row.getPhysicalNumberOfCells();
        // 正文内容应该从第二行开始,第一行为表头的标题
        Map<String,String> contentMap = new LinkedMap<>();
        for (int i = 1; i <= rowNum; i++) {
            row = sheet.getRow(i);
            Object startName = getCellFormatValue(row.getCell(0));
            Object endName = getCellFormatValue(row.getCell(1));
            String nameC = getCellFormatValue(row.getCell(2)).toString();
            contentMap.put(startName.toString()+"-"+ endName.toString(),nameC);
        }
        inputStream.close();
        workbook.close();
        writeExcel(contentMap);

    }
    public  static   void writeExcel( Map<String, String> contentMap) throws Exception {
        File file = new File("data/DataCoopWithEB/topoOptimize.txt");
        String jsonContent = new String(Files.readAllBytes(file.toPath()));//将文件中内容转为字符串
        JsonToMap jsonToMap = new JsonToMap();
        Map<String, Object> mapFile = jsonToMap.TransJsonToMap(jsonContent);
        List<Map<String, Object>> edges = (List<Map<String, Object>>) mapFile.get("edges");
        for (Map<String, Object> edge : edges) {
            String edgeName = edge.get("edgeName").toString();
            if (!contentMap.containsKey(edgeName)){
                System.out.println(edgeName);
            }
           String objectMap = contentMap.get(edgeName);
            edge.put("topologyStatusCode", objectMap);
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
