//package HarnessPackOpti.optimize;
//
//import java.io.BufferedReader;
//import java.io.File;
//import java.io.FileReader;
//import java.io.IOException;
//import java.nio.file.Files;
//import java.util.Arrays;
//import java.util.List;
//import java.util.Map;
//import java.util.stream.Collectors;
//
///**
// * @ClassName test
// * @Description
// * @Author guochong.ye
// * @Date 2024/10/14/12:40
// */
//public class test {
//    public static void main(String[] args) throws Exception {
//
//
//
//
//        long l = System.currentTimeMillis();
//        File file = new File("data/DataCoopWithEB/1022.txt");
//        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
//            StringBuilder jsonContent = new StringBuilder();
//            String line;
//            while ((line = reader.readLine()) != null) {
//                jsonContent.append(line);
//            }
//            FunctionOptimize functionOptimize = new FunctionOptimize();
//            List<Map<String, Object>> mapList = functionOptimize.functionOptimize(jsonContent.toString());
//        } catch (IOException e) {
//            e.printStackTrace();
//        }
//
//
//
//    }
//
//}
