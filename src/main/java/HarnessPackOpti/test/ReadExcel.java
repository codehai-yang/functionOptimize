package HarnessPackOpti.test;

import HarnessPackOpti.InfoRead.ReadProjectInfo;
import HarnessPackOpti.JsonToMap;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.apache.poi.util.StringUtil;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.tomcat.util.buf.StringUtils;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

public class ReadExcel {


    public static void main(String[] args) throws Exception {
//        读取excel文件
        String filePath = "./data/DataCoopWithEB/demo.xlsx";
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
            bestList = contentList.get(i);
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

        Map<String, List<String>> listMap = new HashMap<>();
        for (String s : list) {
            if (s.startsWith("<")) {
                String s1 = bestList.get(list.indexOf(s));
                if (listMap.containsKey(s1)) {
                    listMap.get(s1).add(s);
                } else {
                    List<String> sonlist = new ArrayList<>();
                    sonlist.add(s);
                    list1.add(s);
                    listMap.put(s1, sonlist);
                }
            }
        }


        Map<String, Object> resultMap = new HashMap<>();
        Set<String> set = listMap.keySet();
        for (String s : set) {
            Map<String, Object> objectMap = new HashMap<>();
            List<String> list2 = listMap.get(s);
            for (String s1 : list2) {
                if (s1.equals("<PDC控制>")) {
                    int asd = 1;
                }
                String s2 = readExcel(s1);
                objectMap.put(s1, s2);
            }
            resultMap.put(s, objectMap);
        }

        List<List<String>> resultList = new ArrayList<>();

        Set<String> resultKey = resultMap.keySet();
        for (String s : resultKey) {
            Map<String, String> map = (Map<String, String>) resultMap.get(s);
            Set<String> set1 = map.keySet();
            for (String s1 : set1) {
                List<String> contents = new ArrayList<>();
                contents.add(s);
                contents.add(s1);
                contents.add(map.get(s1));
                resultList.add(contents);
            }
        }
        writeContentToExcel(resultList, workbook, filePath);
    }


    public static void writeContentToExcel(List<List<String>> list, Workbook workbook, String filePath) throws IOException {
        // 使用 try-with-resources 语句确保资源会被关闭
        try (FileOutputStream outputStream = new FileOutputStream(filePath)) {
            Sheet sheet = workbook.getSheetAt(0); // 获取第一个Sheet
            // 创建新的行，并且获取最后一行的索引
            int lastRowNum = sheet.getLastRowNum() + 1;
            for (int i = 0; i < list.size(); i++) {
                Row row = sheet.createRow(lastRowNum + i);
                List<String> rowData = list.get(i);
                for (int j = 0; j < rowData.size(); j++) {
                    row.createCell(j).setCellValue(rowData.get(j));
                }
            }
            for (int i = 0; i < sheet.getRow(0).getPhysicalNumberOfCells(); i++) {
                sheet.autoSizeColumn(i);
            }
            // 写入文件
            workbook.write(outputStream);
        } // outputStream会在此处自动
    }

    public static String readExcel(String name) throws Exception {
        File file = new File("data/DataCoopWithEB/1022.txt");
        String jsonContent = new String(Files.readAllBytes(file.toPath()));//将文件中内容转为字符串
        JsonToMap jsonToMap = new JsonToMap();
        Map<String, Object> mapFile = jsonToMap.TransJsonToMap(jsonContent);
        ReadProjectInfo readProjectInfo = new ReadProjectInfo();
        Map<String, Object> projectInfo = readProjectInfo.getProjectInfo(mapFile);
        List<Map<String, Object>> loopInfos = (List<Map<String, Object>>) projectInfo.get("回路用电器信息");
        List<Map<String, Object>> edges = (List<Map<String, Object>>) projectInfo.get("所有分支信息");
        Set<String> result = new HashSet<>();
        for (Map<String, Object> loopInfo : loopInfos) {
            if (loopInfo.get("回路起点用电器").toString().equals(name) || loopInfo.get("回路终点用电器").toString().equals(name)) {
                if (loopInfo.get("回路起点用电器").toString().equals(name)) {
                    result.add(loopInfo.get("回路终点用电器").toString());
                }
                if (loopInfo.get("回路终点用电器").toString().equals(name)) {
                    result.add(loopInfo.get("回路起点用电器").toString());
                }
            }
        }


        List<String> collect1 = result.stream().collect(Collectors.toList());
        String joiningString3 = collect1.stream().collect(Collectors.joining(",", "", ""));

        return joiningString3;
    }


}
