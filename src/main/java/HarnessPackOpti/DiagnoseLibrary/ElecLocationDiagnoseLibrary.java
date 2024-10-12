package HarnessPackOpti.DiagnoseLibrary;


import HarnessPackOpti.Algorithm.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ElecLocationDiagnoseLibrary {

    //用电器位置点缺失
    public List<String> elecLocationLack(Map<String, Object> map) {
        FindElecLocation findElecLocation = new FindElecLocation();
        List<Map<String, String>> mapList = findElecLocation.getEleclection(map);
        List<String> list = new ArrayList<>();
        for (Map<String, String> stringMap : mapList) {
            if (stringMap.get("value") == null && !stringMap.get("key").startsWith("[")) {
                list.add(stringMap.get("key"));
            }
        }
        return list;
    }


    //用电器不在分支的端点上
    public List<String> elecNotAtBranchNode(Map<String, Object> map) {
        List<String> mapList = new ArrayList<>();
        FindAllBranchNode findAllBranchNode = new FindAllBranchNode();
        FindElecLocation findElecLocation = new FindElecLocation();
//        查询所有端点信息
        List<String> strings = findAllBranchNode.getAllBranchNode(map);
//        用电位置描述
        List<Map<String, String>> list = findElecLocation.getEleclection(map);

        for (Map<String, String> stringMap : list) {

            if (stringMap.get("value")!= null) {
                if (!strings.contains(stringMap.get("value"))) {
                    mapList.add(stringMap.get("key"));
                }
            }
        }
        return mapList;
    }


//    回路中的用电器未体现于该界面

//    public List<String> elecLack(Map<String, Object> map){
//
//    }


}
