package HarnessPackOpti.integration;

import HarnessPackOpti.InfoRead.ReadProjectInfo;
import HarnessPackOpti.JsonToMap;

import java.beans.IntrospectionException;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.List;
import java.util.Map;
import java.util.Vector;
import java.util.concurrent.*;

/**
 * @ClassName Integration
 * @Description
 * @Author guochong.ye
 * @Date 2024/10/12/14:13
 */
public class Integration {
    public static void main(String[] args) throws Exception {

        ExecutorService executor = Executors.newFixedThreadPool(2);
        long l = System.currentTimeMillis();
        File file = new File("data/DataCoopWithEB/20241009.txt");
        String jsonContent = new String(Files.readAllBytes(file.toPath()));//将文件中内容转为字符串
        JsonToMap jsonToMap = new JsonToMap();
        Map<String, Object> mapFile = jsonToMap.TransJsonToMap(jsonContent);
        ReadProjectInfo readProjectInfo = new ReadProjectInfo();
        Map<String, Object> parsingMap = readProjectInfo.getProjectInfo(mapFile);
        System.out.println("优化开始："+(System.currentTimeMillis()-l));


        Callable<List<Map<String, Object>>> task1 = () -> {
            FuntionOptimize funtionOptimize=new FuntionOptimize();
            List<Map<String, Object>> mapList = funtionOptimize.functionOptimize(mapFile);
            System.out.println("优化结束："+(System.currentTimeMillis()-l));
            return mapList;
        };

        Callable<Map<String, Object>> task2 = () -> {
            Filtration filtration=new Filtration();
            Map<String, Object> result = filtration.filtration(parsingMap);
            System.out.println("过滤结束："+(System.currentTimeMillis()-l));
            return result;
        };


        Future<List<Map<String, Object>>> future1 = executor.submit(task1);
        Future<Map<String, Object>> future2 = executor.submit(task2);


        List<Map<String, Object>> mapList = future1.get();
        Map<String, Object> result = future2.get();

//        ConcurrentHashMap<String, Object>
//        Vector<Map<String, Object>> mapList3 = new Vector<>();

//        变种
        IntersectVariant intersectVariant=new IntersectVariant();
        List<Map<String, Object>> variant = intersectVariant.variant(mapList, result, mapFile);
        System.out.println("变种结束："+(System.currentTimeMillis()-l));
//        System.out.println(variant);

        executor.shutdown();
    }


}
