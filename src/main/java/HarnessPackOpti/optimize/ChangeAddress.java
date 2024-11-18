package HarnessPackOpti.optimize;


import HarnessPackOpti.JsonToMap;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.commons.collections4.map.LinkedMap;
import org.apache.poi.ss.usermodel.*;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileWriter;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ChangeAddress {
    public static void main(String[] args) throws Exception {
        Map<String, Map<String, Object>> map = new HashMap<>();
        String filePath = "./data/DataCoopWithEB/前储数据汇总.xlsx";
        FileInputStream inputStream = new FileInputStream(filePath);
        Workbook workbook = WorkbookFactory.create(inputStream);
        Sheet sheet = workbook.getSheetAt(0);
        // 得到总行数
        int rowNum = sheet.getLastRowNum();
        Row row = sheet.getRow(1);
        row.getLastCellNum();
        List<String> title=new ArrayList<>();
      for (int i = 6; i < row.getLastCellNum(); i++){
          title.add(getCellFormatValue(row.getCell(i)).toString());
      }
        Row content = sheet.getRow(5);
        List<String> contentList=new ArrayList<>();
        for (int i = 6; i < content.getLastCellNum(); i++){
            contentList.add(getCellFormatValue(content.getCell(i)).toString());
        }
        Map<String, String> contentMap = new LinkedMap<>();
        for (int i = 0; i < title.size(); i++) {
            contentMap.put(title.get(i), contentList.get(i));
        }
        inputStream.close();
        workbook.close();
        writeTxt(contentMap);
    }



    public static  void writeTxt(Map<String, String> contentMap) throws Exception {
        File file = new File("data/DataCoopWithEB/1113.txt");
        String jsonContent = new String(Files.readAllBytes(file.toPath()));//将文件中内容转为字符串
        JsonToMap jsonToMap = new JsonToMap();
        Map<String, Object> mapFile = jsonToMap.TransJsonToMap(jsonContent);
        List<Map<String, Object>> appPositions = (List<Map<String, Object>>) mapFile.get("appPositions");

        for (Map<String, Object> appPosition : appPositions) {
            String appName = appPosition.get("appName").toString();
            if (contentMap.containsKey(appName)){
               appPosition.put("unregularPointName",contentMap.get(appName));
            }
        }
        mapFile.put("appPositions",appPositions);


        ObjectMapper objectMapper = new ObjectMapper();// 创建ObjectMapper实例
        String json = objectMapper.writeValueAsString(mapFile);// 将Map转换为JSON字符串
        BufferedWriter writer = new BufferedWriter(new FileWriter(file));
        writer.write(json.toString());
        writer.close();
    }


    private static Object getCellFormatValue(Cell cell) {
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
