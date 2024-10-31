package HarnessPackOpti.topoOptimize;

import HarnessPackOpti.ProjectInfoOutPut.ProjectCircuitInfoOutput;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ToPoTest {
    public static void main(String[] args) throws Exception {

//        作为一个整体进行考虑 统一进行变化 togetherConsiderList
        List<List<String>> togetherConsiderList = new ArrayList<>();
        List<String> togetherSon1 = new ArrayList<>();
        togetherSon1.add("57a6045b-86d2-465f-8930-a03dd836d448");
        togetherSon1.add("5c1dcf35-b23b-4b55-86be-ec8a670cc4e5");
        togetherSon1.add("c69e9353-033c-4107-af55-55e32d2fe363");
        togetherConsiderList.add(togetherSon1);
        List<String> togetherSon2 = new ArrayList<>();
        togetherSon2.add("608cff8c-b8f2-4b8e-9d74-239fe18a884c");
        togetherSon2.add("3ffd4c07-93d6-457a-afa9-6de56bcec166");
        togetherConsiderList.add(togetherSon2);
        List<String> togetherSon3 = new ArrayList<>();
        togetherSon3.add("c195e707-18d5-4924-9f81-f6810dc3539d");
        togetherSon3.add("9fa18d5d-a0af-49c5-84a8-33f20826ee62");
        togetherConsiderList.add(togetherSon3);
//        哪些不能改变必须为B/S/C mustBSCList
        Map<String, List<String>> mustBSCList=new HashMap<>();
        List<String> mustBSCListSon1 = new ArrayList<>();
        mustBSCListSon1.add("0891c62c-7959-4443-8ea1-2a2a7c48bdd7");
        mustBSCListSon1.add("790d779d-d864-4d46-9ed1-01922df1735b");
        mustBSCListSon1.add("b7c8028b-c231-401b-beb9-b8e039d9b094");
        mustBSCList.put("S",mustBSCListSon1);
        List<String> mustBSCListSon2 = new ArrayList<>();
        mustBSCListSon2.add("7b4f3b50-4ed3-4acd-9629-520378c56009");
        mustBSCListSon2.add("f513dc97-1e98-4271-83c4-174d30db57ce");
        mustBSCList.put("B",mustBSCListSon2);
        List<String> mustBSCListSon3 = new ArrayList<>();
        mustBSCListSon3.add("26314a54-0d70-409e-887f-67d469f8417b");
        mustBSCList.put("C",mustBSCListSon3);
//        那些分支若存在 必须为S/C existSCList


        Map<String, List<String>> existSCList=new HashMap<>();
        List<String> existSCListSon1 = new ArrayList<>();
        existSCListSon1.add("dce1d99c-b784-4578-8ea0-e0e460f2b78e");
        existSCListSon1.add("33612b5a-cc45-4db3-b65e-53a2b7c592d9");
        existSCList.put("S",existSCListSon1);
        List<String> existSCListSon2 = new ArrayList<>();
        existSCListSon2.add("f5c06b04-933a-430f-a480-0fbe1e1fa75a");
        existSCListSon2.add("8e9f2cda-34c8-49e8-82fc-cdb2b60ea3ff");
        existSCList.put("C",existSCListSon2);

        File file = new File("data/DataCoopWithEB/1022.txt");
        String jsonContent = new String(Files.readAllBytes(file.toPath()));//将文件中内容转为字符串
        ToPoOptimize toPoOptimize = new ToPoOptimize();
        toPoOptimize.topoOptimize(togetherConsiderList,mustBSCList,existSCList,jsonContent);
    }
}
