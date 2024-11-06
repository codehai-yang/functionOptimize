package HarnessPackOpti.test;

import HarnessPackOpti.InfoRead.ReadProjectInfo;
import HarnessPackOpti.JsonToMap;
import org.apache.poi.ss.usermodel.*;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @ClassName WriteExcel
 * @Description
 * @Author guochong.ye
 * @Date 2024/10/23/9:32
 */
public class WriteExcel {


    public static void main(String[] args) throws Exception {
        writeExcel();
    }

    public static void writeExcel() throws Exception {
        String filePath = "./data/DataCoopWithEB/1105.xlsx";

        FileInputStream inputStream = new FileInputStream(filePath);
        Workbook workbook = WorkbookFactory.create(inputStream);

        Sheet sheet = workbook.getSheetAt(0);
        List<String> list = new ArrayList<>();
        Row row = sheet.getRow(0);
        for (int i = 0; i < row.getLastCellNum() - 1; i++) {
            list.add(row.getCell(i).getStringCellValue());
        }

        File file = new File("data/DataCoopWithEB/前储原方案.txt");
        String jsonContent = new String(Files.readAllBytes(file.toPath()));//将文件中内容转为字符串
        JsonToMap jsonToMap = new JsonToMap();
        Map<String, Object> projectInfo = jsonToMap.TransJsonToMap(jsonContent);
        ReadProjectInfo readProjectInfo = new ReadProjectInfo();
        Map<String, Object> projectInfo1 = readProjectInfo.getProjectInfo(projectInfo);
        Map<String,String> map=new HashMap<>();
        Map<String, String> eleclection = getEleclection(projectInfo1);
        List<String> pointNameList = new ArrayList<>();
        for (String s : list) {
            pointNameList.add(eleclection.get(s));
        }
        System.out.println(pointNameList);

//        inputStream.close();
//        workbook.close();
        writeContentToExcel(pointNameList,workbook,filePath);
        int a=1;
    }


    public static void writeContentToExcel(List<String> list, Workbook workbook, String filePath) throws IOException {
        // 使用 try-with-resources 语句确保资源会被关闭
        try (FileOutputStream outputStream = new FileOutputStream(filePath)) {
            Sheet sheet = workbook.getSheetAt(0); // 获取第一个Sheet
            // 创建新的行，并且获取最后一行的索引
            int lastRowNum = sheet.getLastRowNum() + 1;
            Row row = sheet.createRow(lastRowNum);
            for (int j = 0; j < list.size(); j++) {
                row.createCell(j).setCellValue(list.get(j));
            }

            // 写入文件
            workbook.write(outputStream);
        } // outputStream会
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

    public static Map<String, String> getEleclection(Map<String, Object> elecLocationInfo) {
        List<Map<String, String>> mapList = (List<Map<String, String>>) elecLocationInfo.get("用电器信息");
        Map<String, String> resultList = new HashMap<>();
        for (Map<String, String> stringMap : mapList) {
            String result = "";
            if (stringMap.get("用户更改后用电器位置名称") != null) {
                result = stringMap.get("用户更改后用电器位置名称");
            } else if (stringMap.get("用户更改后用电器位置名称") == null && stringMap.get("用电器固化位置点名称") != null) {
                result = stringMap.get("用电器固化位置点名称");
            } else if (stringMap.get("用户更改后用电器位置名称") == null && stringMap.get("用电器固化位置点名称") == null) {
                result = null;
            }
            resultList.put(stringMap.get("用电器名称"), result);
        }
        return resultList;
    }

}
