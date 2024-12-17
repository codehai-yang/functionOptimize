package HarnessPackOpti.elecPosition;

import HarnessPackOpti.JsonToMap;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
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
public class ElecWriterToCSV {


    //   将每次迭代 最优的方案记录到excel表格中
    public void writeToExcel(List<Map<String, Object>> bestList, String number, String name) throws Exception {
// 如果number是0就是初始样本 或者 不需要迭代的样本 此时是需要写入标题
        String filePath = "./data/DataCoopWithEB/elec/elec.xlsx";
        try (Workbook workbook = new XSSFWorkbook(new File(filePath));
             FileOutputStream fileOut = new FileOutputStream(filePath)) {
            Sheet sheet = workbook.getSheet(name);
            if (sheet == null) {
                sheet = workbook.createSheet(name);
            }
            int rowNum = 0;
            if (sheet.getLastRowNum() == -1) {
                // 如果sheet为空（没有数据行），写入表头（这里假设List的第一个元素为表头内容）
                Row headerRow = sheet.createRow(rowNum++);
                Cell Cell0 = headerRow.createCell(0);
                Cell0.setCellValue("迭代");
                Cell Cell1 = headerRow.createCell(1);
                Cell1.setCellValue("位置");
                Cell Cell2 = headerRow.createCell(2);
                Cell2.setCellValue("成本");
                Cell Cell3 = headerRow.createCell(3);
                Cell3.setCellValue("重量");
                Cell Cell4 = headerRow.createCell(4);
                Cell4.setCellValue("长度");
            } else {
                rowNum = sheet.getLastRowNum() + 1;
            }
            List<List<String>> contentList = new ArrayList<>();
            for (Map<String, Object> map : bestList) {
                List<String> content = new ArrayList<>();
                content.add(number);
                Map<String, String> addressDetail = (Map<String, String>) map.get("address");
                Map<String, Double> cost = (Map<String, Double>) map.get("成本");
                StringBuilder sb = new StringBuilder();
                List<String> list = new ArrayList<>(addressDetail.keySet());
                for (int i = 0; i < list.size(); i++) {
                    sb.append(list.get(i) + ":" + addressDetail.get(list.get(i)));
                    if (i < list.size() - 1) {
                        sb.append("\n");
                    }
                }
                String result = sb.toString();
                content.add(result);
                content.add(String.valueOf(cost.get("总成本")));
                content.add(String.valueOf(cost.get("总重量")));
                content.add(String.valueOf(cost.get("总长度")));
                contentList.add(content);
            }

            for (List<String> list : contentList) {
                Row row = sheet.createRow(rowNum++);
                for (int i = 0; i < list.size(); i++) {
                    Cell cell = row.createCell(i);
                    cell.setCellValue(list.get(i));
                }
            }
            workbook.write(fileOut);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}



