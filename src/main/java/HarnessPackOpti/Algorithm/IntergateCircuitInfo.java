package HarnessPackOpti.Algorithm;

import java.util.*;

public class IntergateCircuitInfo {

    /**
     * @Description 整合回路信息汇总计算
     * @input pathId 回路id
     * @inputExample [199eecf0-3320-4b2a-86e6-036442fdc317,199eecf0-3320-4b2a-86e6-036442fdc317]
     * @input pointList 整车回路整合后信息
     * @Return 整合后的回路信息
     */
    public Map<String, Object> intergateCircuitInfo(List<String> pathId, Map<String, Object> pointList) {
        Map<String, Object> resultMap = new HashMap<>();
//        总成本
        Map<String, Object> totalCost = new HashMap<>();
        totalCost.put("总成本", 0.0);
        totalCost.put("回路湿区成本总加成", 0.0);
        totalCost.put("回路打断总成本", 0.0);
        totalCost.put("回路两端端子总成本", 0.0);
        totalCost.put("回路导线总成本", 0.0);
        totalCost.put("回路总重量", 0.0);
        totalCost.put("回路总长度", 0.0);
        double lenght = 0.0;
        for (String s : pathId) {
            Map<String, Object> objectMap = (Map<String, Object>) pointList.get(s);
            totalCost.put("总成本", (Double) totalCost.get("总成本") + Double.parseDouble(objectMap.get("回路总成本").toString()));
            totalCost.put("回路湿区成本总加成", (Double) totalCost.get("回路湿区成本总加成") + Double.parseDouble(objectMap.get("回路湿区成本加成").toString()));
            totalCost.put("回路打断总成本", (Double) totalCost.get("回路打断总成本") + Double.parseDouble(objectMap.get("回路打断成本").toString()));
            totalCost.put("回路两端端子总成本", (Double) totalCost.get("回路两端端子总成本") + Double.parseDouble(objectMap.get("回路两端端子成本").toString()));
            totalCost.put("回路导线总成本", (Double) totalCost.get("回路导线总成本") + Double.parseDouble(objectMap.get("回路导线成本").toString()));
            totalCost.put("回路总重量", (Double) totalCost.get("回路总重量") + Double.parseDouble(objectMap.get("回路重量").toString()));
            totalCost.put("回路总长度", (Double) totalCost.get("回路总长度") + Double.parseDouble(objectMap.get("回路长度").toString()));
            lenght += (Double) objectMap.get("回路理论直径") * (Double) objectMap.get("回路理论直径");
        }
        totalCost.put("总理论直径", Math.sqrt(lenght)*1.4);
        resultMap.put("circuitInfoIntergation", totalCost);
        resultMap.put("circuitList", pathId);
        return resultMap;
    }
}
