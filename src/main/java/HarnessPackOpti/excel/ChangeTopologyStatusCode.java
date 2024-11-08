//package HarnessPackOpti.excel;
//
//import HarnessPackOpti.JsonToMap;
//import com.fasterxml.jackson.databind.ObjectMapper;
//import org.apache.poi.ss.usermodel.*;
//
//import java.io.BufferedWriter;
//import java.io.File;
//import java.io.FileInputStream;
//import java.io.FileWriter;
//import java.nio.file.Files;
//import java.util.ArrayList;
//import java.util.List;
//import java.util.Map;
//
//public class ChangeTopologyStatusCode {
//    /**
//     * 根据excel修改txt文件中分支的打断状态
//     */
//
//
//    public void changeTopologyStatus(String txtPath, String excelPath) throws Exception{
//        File file = new File("data/DataCoopWithEB/1022.txt");
//        String jsonContent = new String(Files.readAllBytes(file.toPath()));//将文件中内容转为字符串
//        JsonToMap jsonToMap = new JsonToMap();
//        Map<String, Object> mapFile = jsonToMap.TransJsonToMap(jsonContent);
//        List<Map<String, Object>> edges = (List<Map<String, Object>>) mapFile.get("edges");
//        for (Map<String, Object> edge : edges) {
//            String edgeName = edge.get("edgeName").toString();
//            if (!contentMap.containsKey(edgeName)){
//                System.out.println(edgeName);
//            }
//            Map<String, Object> objectMap = contentMap.get(edgeName);
//            edge.put("optimize", objectMap);
//        }
//        ObjectMapper objectMapper = new ObjectMapper();// 创建ObjectMapper实例
//        String json = objectMapper.writeValueAsString(mapFile);// 将Map转换为JSON字符串
//        BufferedWriter writer = new BufferedWriter(new FileWriter(file));
//        writer.write(json.toString());
//        writer.close();
//    }
//    private static Object getCellFormatValue(Cell cell) {
//        Object cellvalue = "";
//        if (cell != null) {
//            switch (cell.getCellTypeEnum()) {
//                case NUMERIC:
//                    cellvalue = String.valueOf(cell.getNumericCellValue());
//                    break;
//                case FORMULA: {
//                    cellvalue = cell.getDateCellValue();
//                    break;
//                }
//                case STRING:
//                    cellvalue = cell.getRichStringCellValue().getString();
//                    break;
//                default:
//                    cellvalue = "";
//            }
//        } else {
//            cellvalue = "";
//        }
//        return cellvalue;
//    }
//}
