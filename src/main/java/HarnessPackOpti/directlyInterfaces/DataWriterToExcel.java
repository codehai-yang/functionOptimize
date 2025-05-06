package HarnessPackOpti.directlyInterfaces;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class DataWriterToExcel {
    //    sheet1
    public void circuitStatistics(Map<String, Object> circuitStatistics, Map<String, Map<String, Map<String, Object>>> specialStatistics) throws Exception {
        String filePath = "./data/DataCoopWithEB/statistics.xlsx";
        try (FileInputStream inputStream = new FileInputStream(filePath);
             Workbook workbook = WorkbookFactory.create(inputStream);
             FileOutputStream outputStream = new FileOutputStream(filePath)) {
            Sheet sheet = workbook.getSheetAt(0);
            int lastRowNum = sheet.getLastRowNum();

            List<String> circuitSet = circuitStatistics.keySet().stream().sorted().collect(Collectors.toList());
            List<String> isFcircuit = new ArrayList<>();
            List<String> isNotFcircuit = new ArrayList<>();

            for (String s : circuitSet) {
                if (!s.isEmpty() && s.charAt(0) == 'F') {
                    isFcircuit.add(s);
                } else {
                    isNotFcircuit.add(s);
                }
            }
            List<String> lastCircuit = new ArrayList<>();
            lastCircuit.addAll(isFcircuit);
            lastCircuit.addAll(isNotFcircuit);
            for (int i = 0; i < lastCircuit.size(); i++) {
                Map<String, Object> map = (Map<String, Object>) circuitStatistics.get(lastCircuit.get(i));
                Row row = sheet.createRow(lastRowNum + i + 1);
                row.createCell(2).setCellValue(circuitSet.get(i));
                row.createCell(3).setCellValue((Integer) map.get("回路数量"));
                row.createCell(4).setCellValue((Double) map.get("回路长度"));
                row.createCell(5).setCellValue((Double) map.get("回路重量"));
                row.createCell(6).setCellValue((Double) map.get("回路成本"));
                row.createCell(7).setCellValue((Double) map.get("回路导线成本"));
                row.createCell(8).setCellValue((Double) map.get("回路打断成本"));
                row.createCell(9).setCellValue((Double) map.get("回路两端端子成本"));
                row.createCell(10).setCellValue((Double) map.get("回路湿区成本加成"));
                row.createCell(11).setCellValue((Double) map.get("湿区两端连接器成本补偿"));
                row.createCell(12).setCellValue((Double) map.get("湿区两端防水塞成本补偿"));
                row.createCell(13).setCellValue((Double) map.get("inline湿区连接器成本补偿"));
                row.createCell(14).setCellValue((Double) map.get("inline湿区防水塞成本补偿"));


            }

            lastRowNum = lastRowNum + circuitSet.size();
            List<String> specialList = specialStatistics.keySet().stream().sorted().collect(Collectors.toList());
            for (String s : specialList) {
                Map<String, Map<String, Object>> map = specialStatistics.get(s);
                List<String> collect = map.keySet().stream().collect(Collectors.toList());
                for (String s1 : collect) {
                    Map<String, Object> map1 = map.get(s1);
                    lastRowNum = lastRowNum + 1;
                    Row row = sheet.createRow(lastRowNum + 1);
                    row.createCell(1).setCellValue(s);
                    row.createCell(2).setCellValue(s1);
                    row.createCell(3).setCellValue((Integer) map1.get("回路数量"));
                    row.createCell(4).setCellValue((Double) map1.get("回路长度"));
                    row.createCell(5).setCellValue((Double) map1.get("回路重量"));
                    row.createCell(6).setCellValue((Double) map1.get("回路成本"));


                    row.createCell(7).setCellValue((Double) map1.get("回路导线成本"));
                    row.createCell(8).setCellValue((Double) map1.get("回路打断成本"));
                    row.createCell(9).setCellValue((Double) map1.get("回路两端端子成本"));
                    row.createCell(10).setCellValue((Double) map1.get("回路湿区成本加成"));
                    row.createCell(11).setCellValue((Double) map1.get("湿区两端连接器成本补偿"));
                    row.createCell(12).setCellValue((Double) map1.get("湿区两端防水塞成本补偿"));
                    row.createCell(13).setCellValue((Double) map1.get("inline湿区连接器成本补偿"));
                    row.createCell(14).setCellValue((Double) map1.get("inline湿区防水塞成本补偿"));


                }

            }


            workbook.write(outputStream);
        } catch (Exception e) {
            throw e; // 重新抛出异常以便调用方处理
        }
    }


    public void edgeStatistics(List<Map<String, Object>> edgeStatistics) throws Exception {
        String filePath = "./data/DataCoopWithEB/statistics.xlsx";
        try (FileInputStream inputStream = new FileInputStream(filePath);
             Workbook workbook = WorkbookFactory.create(inputStream);
             FileOutputStream outputStream = new FileOutputStream(filePath)) {
            Sheet sheet = workbook.getSheetAt(1);
            int lastRowNum = sheet.getLastRowNum();
            for (int i = 0; i < edgeStatistics.size(); i++) {
                Map<String, Object> map = edgeStatistics.get(i);
                Row row = sheet.createRow(lastRowNum + i + 1);
                row.createCell(0).setCellValue((double) map.get("length"));
                List<String> list = (List<String>) map.get("appPosition");
                double total = (double) list.size() * 200 / 1000;
                row.createCell(1).setCellValue(total);
                row.createCell(2).setCellValue(String.join("\n", (List<String>) map.get("appPosition")));
            }
            workbook.write(outputStream);
        } catch (Exception e) {
            throw e; // 重新抛出异常以便调用方处理
        }
    }


    public void inlineStatistics(Map<String, Map<String, Integer>> inlineStatistics) throws Exception {
        String filePath = "./data/DataCoopWithEB/statistics.xlsx";
        try (FileInputStream inputStream = new FileInputStream(filePath);
             Workbook workbook = WorkbookFactory.create(inputStream);
             FileOutputStream outputStream = new FileOutputStream(filePath)) {
            Sheet sheet = workbook.getSheetAt(2);
            int lastRowNum = sheet.getLastRowNum();
            List<String> inlineSst = new ArrayList<>(inlineStatistics.keySet());
            for (int i = 0; i < inlineSst.size(); i++) {
                Map<String, Integer> map = inlineStatistics.get(inlineSst.get(i));
                Row row = sheet.createRow(lastRowNum + i + 1);
                row.createCell(0).setCellValue(inlineSst.get(i));
                StringBuilder sb = new StringBuilder();
                List<String> list = new ArrayList<>(map.keySet());
                int total = 0;
                for (int j = 0; j < list.size(); j++) {
                    total += map.get(list.get(j));
                    sb.append(list.get(j) + "：" + String.valueOf(map.get(list.get(j))) + "根");
                    if (j < list.size() - 1) {
                        sb.append("\n");
                    }
                }
                String result = sb.toString();

                row.createCell(1).setCellValue(total);
                row.createCell(2).setCellValue(result);
            }
            workbook.write(outputStream);
        } catch (Exception e) {
            throw e; // 重新抛出异常以便调用方处理
        }
    }


    public void elecStatistics(Map<String, Map<String, Map<String, Integer>>> elecStatistics) throws Exception {
        String filePath = "./data/DataCoopWithEB/statistics.xlsx";
        try (FileInputStream inputStream = new FileInputStream(filePath);
             Workbook workbook = WorkbookFactory.create(inputStream);
             FileOutputStream outputStream = new FileOutputStream(filePath)) {
            Sheet sheet = workbook.getSheetAt(3);
            int lastRowNum = sheet.getLastRowNum();
            List<String> elecSst = new ArrayList<>(elecStatistics.keySet());


            for (int i = 0; i < elecSst.size(); i++) {
                Map<String, Map<String, Integer>> stringMapMap = elecStatistics.get(elecSst.get(i));
                Set<String> set = stringMapMap.keySet();
                List<String> interFaceSet = new ArrayList<>(stringMapMap.keySet());

                for (int j = 0; j < interFaceSet.size(); j++) {
                    Row row = sheet.createRow(lastRowNum + j + 1);
                    Map<String, Integer> map = stringMapMap.get(interFaceSet.get(j));
                    StringBuilder sb = new StringBuilder();
                    List<String> list = new ArrayList<>(map.keySet());
                    int total = 0;
                    for (int number = 0; number < list.size(); number++) {
                        total += map.get(list.get(number));
                        sb.append(list.get(number) + "：" + String.valueOf(map.get(list.get(number))) + "根");
                        if (number < list.size() - 1) {
                            sb.append("\n");
                        }
                    }

                    String result = sb.toString();
                    row.createCell(0).setCellValue(elecSst.get(i));
                    row.createCell(1).setCellValue(interFaceSet.get(j));
                    row.createCell(2).setCellValue(total);
                    row.createCell(3).setCellValue(result);
                }
                lastRowNum = lastRowNum + interFaceSet.size();


            }
            workbook.write(outputStream);
        } catch (Exception e) {
            throw e; // 重新抛出异常以便调用方处理
        }
    }


}
