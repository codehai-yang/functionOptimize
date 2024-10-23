package HarnessPackOpti.optimize;

import java.io.File;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @ClassName test
 * @Description
 * @Author guochong.ye
 * @Date 2024/10/14/12:40
 */
public class test {
    public static void main(String[] args) throws Exception {
        long l = System.currentTimeMillis();
        File file = new File("data/DataCoopWithEB/1022.txt");
        String jsonContent = new String(Files.readAllBytes(file.toPath()));//将文件中内容转为字符串
        FunctionOptimize functionOptimize = new FunctionOptimize();
        List<Map<String, Object>> mapList = functionOptimize.functionOptimize(jsonContent);
        System.out.println(System.currentTimeMillis()-l);

    }
}
