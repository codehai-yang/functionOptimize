package HarnessPackOpti.topoOptimize;

import org.apache.commons.collections4.map.LinkedMap;
import org.apache.poi.ss.usermodel.*;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ChanggeWriter {
    public static void main(String[] args) throws IOException {
        Map<String,Map<String,Object>> map=new HashMap<>();
        String filePath = "./data/DataCoopWithEB/分支打断情况.xlsx";
        FileInputStream inputStream = new FileInputStream(filePath);
        Workbook workbook = WorkbookFactory.create(inputStream);
        Sheet sheet = workbook.getSheetAt(0);

        // 得到总行数
        int rowNum = sheet.getLastRowNum();
        Row row = sheet.getRow(0);
        int colNum = row.getPhysicalNumberOfCells();
        // 正文内容应该从第二行开始,第一行为表头的标题
        List<String> strings=new ArrayList<String>();
        for (int i = 2; i <= rowNum; i++) {

            row = sheet.getRow(i);
            int j = 1;
//            Map<Integer, Object> cellValue = new HashMap<Integer, Object>();

            while (j < 2) {
                Object obj = getCellFormatValue(row.getCell(j));
                strings.add(obj.toString());
                j++;
            }
        }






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
