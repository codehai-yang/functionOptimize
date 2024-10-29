package HarnessPackOpti.test;

import HarnessPackOpti.InfoRead.ReadProjectInfo;
import HarnessPackOpti.JsonToMap;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.util.*;
import java.util.List;

public class ReadExcel {


    public static void main(String[] args) throws Exception {
//        读取excel文件
        String filePath = "./data/DataCoopWithEB/1.xlsx";
        FileInputStream inputStream = new FileInputStream(filePath);
        Workbook workbook = WorkbookFactory.create(inputStream);
        Sheet sheet = workbook.getSheetAt(0);
        List<String> list = new ArrayList<>();
        Row row = sheet.getRow(1);
        for (int i = 0; i < row.getLastCellNum() - 1; i++) {
            list.add(row.getCell(i).getStringCellValue());
        }
//          获取到最后一行的位置
        List<List<String>> contentList = new ArrayList<>();
        int lastRowNum = sheet.getLastRowNum();
        for (int i = 2; i <= lastRowNum; i++) {
            row = sheet.getRow(i);
//                获取到最后一列的信息
            int lastCellNum = row.getLastCellNum();
            List<String> content = new ArrayList<>();
            for (int j = 0; j < lastCellNum; j++) {
                System.out.println(row.getCell(j).getStringCellValue());
                content.add(row.getCell(j).getStringCellValue());
            }
            contentList.add(content);
        }
//      找出最优方案的一条数据
        List<String> list1 = contentList.get(contentList.size() - 1);
        String iteration = list1.get(0);
        List<String> bestList = new ArrayList<>();

        for (int i = 0; i < contentList.size(); i++) {
            List<String> list2 = contentList.get(i);
            if (list2.get(0).equals(iteration) && list2.get(1).equals("1")) {
                bestList = contentList.get(i);
            }
        }
        //        找出当前是几个篮子的
        Set<String> nameSet = new HashSet<>();
        for (String s : list) {
            if (s.startsWith("<")) {
                String s1 = bestList.get(list.indexOf(s));
                if (!s1.isEmpty()) {
                    nameSet.add(s1);
                }
            }
        }

        Map<String,List<String>> listMap=new HashMap<>();
        for (String s : list) {
            if (s.startsWith("<")){
                list.indexOf(s);
            }
        }
        int asd=0;


    }
}
