package HarnessPackOpti.optimize;

import HarnessPackOpti.Algorithm.FindElecLocation;
import HarnessPackOpti.InfoRead.ReadElecFixedLocationLibrary;
import HarnessPackOpti.InfoRead.ReadProjectInfo;
import HarnessPackOpti.JsonToMap;
import HarnessPackOpti.ProjectInfoOutPut.ProjectCircuitInfoOutput;
import org.apache.commons.collections4.map.LinkedMap;
import org.apache.poi.hssf.usermodel.HSSFCell;
import org.apache.poi.hssf.usermodel.HSSFRow;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.*;
import java.net.URL;
import java.nio.file.Files;
import java.util.*;

/**
 * @ClassName WriteExcel
 * @Description
 * @Author guochong.ye
 * @Date 2024/10/23/9:32
 */
public class WriteExcel {
//    public static void main(String[] args) throws Exception {
//        List<Map<String, Object>> resultList=new ArrayList<>();
//
//        File file = new File("data/DataCoopWithEB/1022.txt");
//        String jsonContent = new String(Files.readAllBytes(file.toPath()));//将文件中内容转为字符串
//        JsonToMap jsonToMap = new JsonToMap();
//        Map<String, Object> mapFile = jsonToMap.TransJsonToMap(jsonContent);
//        ReadProjectInfo readProjectInfo = new ReadProjectInfo();
//        Map<String, Object> projectInfo = readProjectInfo.getProjectInfo(mapFile);
//
//
//        WriteExcel writeExcel = new WriteExcel();
//        writeExcel.writeExcel(resultList,projectInfo,10);
//    }

    public void writeExcel(List<Map<String, Object>> resultList, Map<String, Object> projectInfo ,Integer number) throws Exception {
        String filePath ="./data/DataCoopWithEB/用电器位置.xlsx";
        FileInputStream inputStream = new FileInputStream(filePath);
        Workbook workbook = WorkbookFactory.create(inputStream);//URL转换为InputStream
        Sheet sheet = workbook.getSheetAt(0);
//       获取到excel所有用电器 并且按照顺序排放
        List<String> list = new ArrayList<>();
        Row row = sheet.getRow(1);
        for (int i = 5; i < row.getLastCellNum() - 1; i++) {
            list.add(row.getCell(i).getStringCellValue());
        }
        Map<String, String> eleclection = getEleclection(projectInfo);
        Map<String, String> elecLocation = new LinkedMap<>();
        for (String s : list) {
            elecLocation.put(s, eleclection.get(s));
        }

//        需要输入的内容
        List<List<String>> contentList = new ArrayList<>();

//        对获取到的top几一次进行整合
        Integer frequency=1;
        for (Map<String, Object> objectMap : resultList) {
            List<String> content =new ArrayList<>();
            content.add(String.valueOf(number));
            content.add(String.valueOf(frequency));
            Map<String, Object> costMap = (Map<String, Object>) objectMap.get("成本");
            content.add(costMap.get("总成本").toString());
            content.add(costMap.get("总重量").toString());
            content.add(costMap.get("总长度").toString());


            Map<String, String> copyElecLocation = new LinkedMap<>(elecLocation);
            List<String> functionList = (List<String>) objectMap.get("功能点排放顺序");
            List<String> basketreflectionson = (List<String>) objectMap.get("功能点对应的篮子位置");
            List<String> basket = (List<String>) objectMap.get("篮子位置");
            for (String s : functionList) {
                int i = functionList.indexOf(s);
                String s1 = basketreflectionson.get(i);
                String s2 = basket.get( Integer.parseInt(s1)-1);
                copyElecLocation.put(s, s2);
            }
            copyElecLocation.keySet().forEach(s -> content.add(copyElecLocation.get(s)));
            contentList.add(content);
            frequency++;
        }
        writeContentToExcel(contentList);

    }

//    编写一个公共的方法  将一行的数据写入到excel表格中
    public static  void writeContentToExcel(List<List<String>> list) throws IOException {
        String filePath ="./data/DataCoopWithEB/用电器位置.xlsx";

        FileInputStream inputStream = new FileInputStream(filePath);
        Workbook workbook = new XSSFWorkbook(inputStream);
        Sheet sheet = workbook.getSheetAt(0); // 获取第一个Sheet
        // 创建新的行，并且获取最后一行的索引
        int lastRowNum = sheet.getLastRowNum()+1;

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
        // 关闭输入流，并且写入文件
        inputStream.close();
        // 写入文件
        FileOutputStream outputStream = new FileOutputStream(filePath);
        workbook.write(outputStream);
        workbook.close();
        outputStream.close();

    }



    public static Map<String,String> getEleclection(Map<String,Object> elecLocationInfo)  {
        List<Map<String,String >> mapList = (List<Map<String,String >>)elecLocationInfo.get("用电器信息");
        Map<String,String> resultList = new HashMap<>();
        for (Map<String, String> stringMap : mapList) {
            String result = "";
            if (stringMap.get("用户更改后用电器位置名称") !=null){
                result= stringMap.get("用户更改后用电器位置名称");
            } else if (stringMap.get("用户更改后用电器位置名称") ==null && stringMap.get("用电器固化位置点名称") !=null ) {
                result= stringMap.get("用电器固化位置点名称");
            }else if (stringMap.get("用户更改后用电器位置名称") ==null && stringMap.get("用电器固化位置点名称") ==null ) {
                result= null;
            }
            resultList.put(stringMap.get("用电器名称"),result);
        }
        return resultList;
    }

}
