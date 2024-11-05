package HarnessPackOpti.asd;

import org.apache.commons.collections4.map.LinkedMap;
import org.apache.poi.ss.usermodel.*;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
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
public class WriteExcelasd {

    public static Integer asd=1;
    //    编写一个公共的方法  将一行的数据写入到excel表格中
    public void writeContentToExcel(List<Map<String,Object>> list,String mark) throws IOException {
        // 使用 try-with-resources 语句确保资源会被关闭
        String filePath = "./data/DataCoopWithEB/成本选型结果.xlsx";
        FileInputStream inputStream = new FileInputStream(filePath);
        Workbook workbook = WorkbookFactory.create(inputStream);
        FileOutputStream outputStream = new FileOutputStream(filePath);
        Sheet sheet = workbook.getSheetAt(0); // 获取第一个Sheet
        // 创建新的行，并且获取最后一行的索引
        int lastRowNum = sheet.getLastRowNum() + 1;
        for (int i = 0; i < list.size(); i++) {
            Map<String, Object> objectMap = list.get(i);
            Row row = sheet.createRow(lastRowNum + i);
            CellStyle style = null;
            if (asd % 2 == 0) {


                style = workbook.createCellStyle();
                style.setFillForegroundColor(IndexedColors.LIGHT_YELLOW.getIndex());
                style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            } else {

                style = workbook.createCellStyle();
                style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
                style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            }

            Cell cell0= row.createCell(0);
            Cell cell1= row.createCell(1);
            Cell cell2= row.createCell(2);
            Cell cell3= row.createCell(3);
            Cell cell4= row.createCell(4);
            Cell cell5= row.createCell(5);
            cell0.setCellValue(objectMap.get("id").toString());
            cell1.setCellValue(objectMap.get("回路总成本").toString());
            cell2.setCellValue(objectMap.get("回路重量").toString());
            cell3.setCellValue(objectMap.get("回路长度").toString());
            cell4.setCellValue(objectMap.get("choose").toString());
            cell5.setCellValue(mark);
            cell0.setCellStyle(style);
            cell1.setCellStyle(style);
            cell2.setCellStyle(style);
            cell3.setCellStyle(style);
            cell4.setCellStyle(style);
            cell5.setCellStyle(style);


        }
        asd++;
        // 写入文件
        workbook.write(outputStream);

    }


}
