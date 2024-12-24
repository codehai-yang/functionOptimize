package HarnessPackOpti.elecPosition;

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

public class ReadExcelTotxt {
    public static void main(String[] args) throws Exception {
        Map<String, Map<String, Object>> map = new HashMap<>();
        String filePath = "./data/DataCoopWithEB/用电器可变位置点.xlsx";
        FileInputStream inputStream = new FileInputStream(filePath);
        Workbook workbook = WorkbookFactory.create(inputStream);
        Sheet sheet = workbook.getSheetAt(0);
        // 得到总行数
        int rowNum = sheet.getLastRowNum();
        Row row = sheet.getRow(0);
        // 正文内容应该从第二行开始,第一行为表头的标题
        Map<String, List<String>> contentMap = new LinkedMap<>();
        for (int i = 1; i <= rowNum; i++) {
            row = sheet.getRow(i);
            int lastCellNum = row.getLastCellNum();
            String elecName = getCellFormatValue(row.getCell(0)).toString();
            String position = getCellFormatValue(row.getCell(2)).toString();
            List<String> list = new ArrayList<>();
            if (position.equals("在指定点上变更")) {
                for (int j = 3; j < lastCellNum; j++) {
                    String cellValue = getCellFormatValue(row.getCell(j)).toString();
                    if (!cellValue.isEmpty()) {
                        list.add(cellValue);
                    }
                }
                contentMap.put(elecName, list);
            } else if (position.equals("在所有点上变更")) {
                list.add("all");
                contentMap.put(elecName, list);
            }
        }
        inputStream.close();
        workbook.close();
        writeExcel(contentMap);

    }

    public static void writeExcel(Map<String, List<String>> contentMap) throws Exception {
        File file = new File("data/DataCoopWithEB/elec/1206.txt");
        String jsonContent = new String(Files.readAllBytes(file.toPath()));//将文件中内容转为字符串
        JsonToMap jsonToMap = new JsonToMap();
        Map<String, Object> mapFile = jsonToMap.TransJsonToMap(jsonContent);
        ;
        List<Map<String, Object>> points = (List<Map<String, Object>>) mapFile.get("points");
        List<Map<String, Object>> appPositions = (List<Map<String, Object>>) mapFile.get("appPositions");

        List<String> allPoints = new ArrayList<>();
        for (Map<String, Object> point : points) {
            allPoints.add(point.get("pointName").toString());
        }

        for (Map<String, Object> appPosition : appPositions) {
            String appName = appPosition.get("appName").toString();
            List<String> changePosition = new ArrayList<>();
            if (contentMap.containsKey(appName)) {
                List<String> list = contentMap.get(appName);
                if (list.size() == 1 && list.get(0).equals("all")) {
                    appPosition.put("changeType", "2");
                } else {
                    appPosition.put("changeType", "1");
                    for (String s : list) {
                        changePosition.add(findNameById(s, points));
                    }
//                    changePosition = list;
                }
            }else {
                appPosition.put("changeType", "0");
            }
            appPosition.put("specifyPoints",String.join(",", changePosition));
        }
        mapFile.put("appPositions", appPositions);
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




    public static String findNameById(String name, List<Map<String, Object>> points) {
        for (Map<String, Object> point : points) {
            if (point.get("pointName").toString().equals(name)) {
                return point.get("id").toString() ;
            }
        }
        return "";
    }

}
