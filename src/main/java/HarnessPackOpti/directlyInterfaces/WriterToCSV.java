package HarnessPackOpti.directlyInterfaces;

import HarnessPackOpti.JsonToMap;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @ClassName WriterToCSV
 * @Description
 * @Author guochong.ye
 * @Date 2024/11/06/14:37
 */
public class WriterToCSV {


//    根据txt文件  设置excel第一行的标题
    public static   void writeToExcelTitle() throws Exception {

        File file = new File("data/DataCoopWithEB/statistics.txt");
        String jsonContent = new String(Files.readAllBytes(file.toPath()));//将文件中内容转为字符串
        JsonToMap jsonToMap = new JsonToMap();
        Map<String, Object> objectMap = jsonToMap.TransJsonToMap(jsonContent);
        List<Map<String, Object>> mapList = (List<Map<String, Object>>) objectMap.get("edges");
        List<String> titleList = new ArrayList<>();
        titleList.add("迭代状况");
        titleList.add("排名");
        titleList.add("总成本");
        titleList.add("总重量");
        titleList.add("总长度");
        for (Map<String, Object> map : mapList) {
            String edgeName = map.get("edgeName").toString();
            titleList.add(edgeName);
        }

        String filePath = "data/DataCoopWithEB/topo/topo.xlsx";
        FileInputStream inputStream = new FileInputStream(filePath);
        Workbook workbook = WorkbookFactory.create(inputStream);
        FileOutputStream outputStream = new FileOutputStream(filePath);
        Sheet sheet = workbook.getSheetAt(0); // 获取第一个Sheet
        Row row = sheet.createRow(0);
        for (int j = 0; j < titleList.size(); j++) {
            row.createCell(j).setCellValue(titleList.get(j));
        }
        for (int i = 0; i < sheet.getRow(0).getPhysicalNumberOfCells(); i++) {
            sheet.autoSizeColumn(i);
        }
        workbook.write(outputStream);

    }
//   将每次迭代 最优的方案记录到excel表格中
    public  void writeToExcel(List<Map<String, Object>> bestList, String number) throws Exception {
        List<List<String>> contentList=new ArrayList<>();
        int topnumber=1;
        for (Map<String, Object> objectMap : bestList) {
            List<String> content=new ArrayList<>();
            content.add(number);
            content.add(String.valueOf(topnumber));
            Map<String, Object> cost = (Map<String, Object>) objectMap.get("成本");
            content.add(String.valueOf(cost.get("总成本")));
            content.add(String.valueOf(cost.get("总重量")));
            content.add(String.valueOf(cost.get("总长度")));
            List<String> list = (List<String>) objectMap.get("serviceableStatue");
            content.addAll(list);
            topnumber++;
            contentList.add(content);
        }


        String filePath = "./data/DataCoopWithEB/topo/topo.xlsx";
        FileInputStream inputStream = new FileInputStream(filePath);
        Workbook workbook = WorkbookFactory.create(inputStream);
        FileOutputStream outputStream = new FileOutputStream(filePath);
        Sheet sheet = workbook.getSheetAt(0); // 获取第一个Sheet

        int lastRowNum = sheet.getLastRowNum() + 1;
        for (int i = 0; i < contentList.size(); i++) {
            Row row = sheet.createRow(lastRowNum + i);
            List<String> rowData = contentList.get(i);
            for (int j = 0; j < rowData.size(); j++) {
                row.createCell(j).setCellValue(rowData.get(j));
            }
        }
        workbook.write(outputStream);
        outputStream.close();
        workbook.close();
        inputStream.close();
    }






}
