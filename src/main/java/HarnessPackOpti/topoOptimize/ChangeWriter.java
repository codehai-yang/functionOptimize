package HarnessPackOpti.topoOptimize;

import HarnessPackOpti.JsonToMap;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.commons.collections4.map.LinkedMap;
import org.apache.poi.ss.usermodel.*;

import java.io.*;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

// 根据 拓扑图优化excel提供的组团、互斥、穿腔等信息   将txt文件信息进行一个修改
public class ChangeWriter {


    public static void main(String[] args) throws Exception {
        Map<String, Map<String, Object>> map = new HashMap<>();
        String filePath = "./data/DataCoopWithEB/拓扑图优化.xlsx";
        FileInputStream inputStream = new FileInputStream(filePath);
        Workbook workbook = WorkbookFactory.create(inputStream);
        Sheet sheet = workbook.getSheetAt(0);
        // 得到总行数
        int rowNum = sheet.getLastRowNum();
        Row row = sheet.getRow(0);
        int colNum = row.getPhysicalNumberOfCells();
        // 正文内容应该从第二行开始,第一行为表头的标题
        Map<String, Map<String, Object>> contentMap = new LinkedMap<>();
        for (int i = 1; i <= rowNum; i++) {
            row = sheet.getRow(i);
            Object startName = getCellFormatValue(row.getCell(0));
            Object endName = getCellFormatValue(row.getCell(1));
            Object nameC = getCellFormatValue(row.getCell(2));
            Object nameS = getCellFormatValue(row.getCell(3));
            Object nameB = getCellFormatValue(row.getCell(4));
            Object groupName = getCellFormatValue(row.getCell(5));
            Object mutexName = getCellFormatValue(row.getCell(6));
            Object wearName = getCellFormatValue(row.getCell(7));
            Object chooseName = getCellFormatValue(row.getCell(8));
            Map<String, Object> content = new HashMap<>();
            content.put("statusB", nameB.toString().length() > 0 ? "B" : "");
            content.put("statusS", nameS.toString().length() > 0 ? "S" : "");
            content.put("statusC", nameC.toString().length() > 0 ? "C" : "");
            content.put("changeTogether", groupName.toString().length() > 0 ? groupName : "");
            content.put("mutualExclusion", mutexName.toString().length() > 0 ? mutexName : "");
            content.put("closedLoop", wearName.toString().length() > 0 ? wearName : "");
            content.put("oneC", chooseName.toString().length() > 0 ? chooseName : null);
            contentMap.put(startName.toString()+"-"+ endName.toString(), content);
        }
        inputStream.close();
        workbook.close();
        writeExcel(contentMap);

    }
        public static  void writeExcel( Map<String, Map<String, Object>> contentMap) throws Exception {
            File file = new File("data/DataCoopWithEB/topoTxT/拓扑优化.txt");
            String jsonContent = new String(Files.readAllBytes(file.toPath()));//将文件中内容转为字符串
            JsonToMap jsonToMap = new JsonToMap();
            Map<String, Object> mapFile = jsonToMap.TransJsonToMap(jsonContent);
            List<Map<String, Object>> edges = (List<Map<String, Object>>) mapFile.get("edges");
            for (Map<String, Object> edge : edges) {
                String edgeName = edge.get("edgeName").toString();
                if (!contentMap.containsKey(edgeName)){
                    System.out.println(edgeName);
                }
                Map<String, Object> objectMap = contentMap.get(edgeName);
                Set<String> set = objectMap.keySet();
                for (String s : set) {
                    edge.put(s, objectMap.get(s));
                }
            }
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
