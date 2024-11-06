package HarnessPackOpti.changeContent;

import HarnessPackOpti.JsonToMap;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.poi.ss.usermodel.*;

import java.io.*;
import java.nio.file.Files;
import java.util.*;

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


    public static void main(String[] args) throws Exception {
        String filePath = "./data/DataCoopWithEB/前储数据汇总.xlsx";

        FileInputStream inputStream = new FileInputStream(filePath);
        Workbook workbook = WorkbookFactory.create(inputStream);

        Sheet sheet = workbook.getSheetAt(0);
        List<String> list1 = new ArrayList<>();
        Row row1 = sheet.getRow(3);
        for (int i = 6; i < row1.getLastCellNum(); i++) {
            list1.add(getCellFormatValue(row1.getCell(i)).toString());
        }

        List<String> list2 = new ArrayList<>();
        Row row2 = sheet.getRow(1);
        for (int i = 6; i < row2.getLastCellNum(); i++) {
            list2.add(getCellFormatValue(row2.getCell(i)).toString());
        }
        Map<String, String> map=new HashMap<>();

        for (String s : list2) {
            if (s.startsWith("<")){
                int i = list2.indexOf(s);
                map.put(s,list1.get(i));
            }
        }




        File file = new File("data/DataCoopWithEB/前储原方案.txt");
        String jsonContent = new String(Files.readAllBytes(file.toPath()));//将文件中内容转为字符串
        JsonToMap jsonToMap = new JsonToMap();
        Map<String, Object> mapFile = jsonToMap.TransJsonToMap(jsonContent);
//       用电器位置信息替换
//
////       用电器名称   对应的位置名称
//        eleclocationMap.put("BrkSw","前围板内右点");
        String s = changeElecLocation(mapFile, map);
        int a=1;
//
//
//        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
//            writer.write(s.toString());
//        } catch (IOException e) {
//            e.printStackTrace();
//        }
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
