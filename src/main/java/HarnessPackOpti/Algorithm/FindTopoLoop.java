package HarnessPackOpti.Algorithm;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class FindTopoLoop {
    public List<List<String>> recognizeLoop(List<List<Integer>> adj, List<String> allPoint,
                                            List<String> strPointName, List<String> endPointName,
                                            List<String> topologyStatusCode) {
        List<List<String>> recognizeLoop = new ArrayList<>();
        //循环遍历选出各个起点与终点
        for (String strPoint : allPoint) {
            for (String endPoint : allPoint) {
                if (!strPoint.equals(endPoint)) {//若起点与终点不同
                    //获取起点到终点的所有路径的端点数字编号
                    FindAllPath allPathSearch = new FindAllPath();
                    List<List<Integer>> allPath = allPathSearch.findAllPathBetweenTwoPoint(adj, allPoint.indexOf(strPoint), allPoint.indexOf(endPoint));
                    //获取路径闭环处的端点名称
                    List<List<String>> allLoop = findPathLoop(allPath, allPoint, strPointName, endPointName, topologyStatusCode);

                    //如果recognizeLoop没有该闭环路径，则加入
                    for (List<String> loop : allLoop) {
                        Boolean addIntorecognizeLoop = true;
                        if (recognizeLoop.size() == 0) {
                            recognizeLoop.add(loop);
//                            System.out.println("首个loop：" + loop);
                        } else if (recognizeLoop.size() > 0) {
                            for (List<String> recong : recognizeLoop) {
                                Boolean result = loop.stream().anyMatch(recong::contains) && recong.stream().anyMatch(loop::contains);
                                if (result == true) {
//                                    System.out.println("loop：" + loop);
//                                    System.out.println("recong：" + recong);
                                    addIntorecognizeLoop = false;
                                }
                            }
                            if (addIntorecognizeLoop == true) {
                                recognizeLoop.add(loop);
//                            System.out.println("loop：" + loop);
                            }
                        }

                    }
                }
            }
        }
//        System.out.println("recognizeLoop：" + recognizeLoop);
        return recognizeLoop;
    }





    //allPath：所有路径的数字编号,与adj对应的
    //allPointName：所有端点的名称,与adj对应的
    public List<List<String>> findPathLoop(List<List<Integer>> allPath, List<String> allPointName,
                                           List<String> strPointName, List<String> endPointName,
                                           List<String> topologyStatusCode) {
        //allLoops用来存放闭环端点的数字编号
        List<List<Integer>> allLoops = new ArrayList<>();
//        System.out.println("allPath:" + allPath);
        if (allPath.size() > 1) {
            for (int i = 0; i < allPath.size(); i++) {
                for (int j = i + 1; j < allPath.size(); j++) {
                    List<Integer> deDuplicatePoint = new ArrayList<>();//存放两个路径中所有闭环端点

                    //分析allPath.get(i)与allPath.get(j)中，从前往后数，哪些元素相同，存入frontSame list中。
                    List<Integer> frontSame = new ArrayList<>();
                    for (int k = 0; k < Math.min(allPath.get(i).size(), allPath.get(j).size()); k++) {
                        if (allPath.get(i).get(k).equals(allPath.get(j).get(k))) {
                            frontSame.add(allPath.get(i).get(k));
                        } else {
                            break; // 一旦找到不同的元素，跳出循环
                        }
                    }

                    //分析allPath.get(i)与allPath.get(j)中，从后往前数，哪些元素相同，存入endSame list中。
                    List<Integer> endSame = new ArrayList<>();
                    for (int k = Math.max(allPath.get(i).size(), allPath.get(j).size()) - 1; k >= 0; k--) {
                        int index1 = k >= allPath.get(i).size() ? -1 : k;
                        int index2 = k >= allPath.get(j).size() ? -1 : k;
                        if (index1 != -1 && index2 != -1 && allPath.get(i).get(index1).equals(allPath.get(j).get(index2))) {
                            endSame.add(allPath.get(i).get(index1));
                        } else {
                            break; // 一旦找到不同的元素，跳出循环
                        }
                    }

                    //分析allPath.get(i)与allPath.get(j)中，哪些元素是不相同的，存入deDuplicatePoint
                    for (int k = 0; k < allPath.get(i).size(); k++) {
                        if (!allPath.get(j).contains(allPath.get(i).get(k))) {
                            deDuplicatePoint.add(allPath.get(i).get(k));
                        }
                    }
                    for (int k = 0; k < allPath.get(j).size(); k++) {
                        if (!allPath.get(i).contains(allPath.get(j).get(k))) {
                            deDuplicatePoint.add(allPath.get(j).get(k));
                        }
                    }

                    //将frontSame中的最后一个元素加入deDuplicatePoint
                    if (frontSame.size() > 0) {
                        deDuplicatePoint.add(frontSame.get(frontSame.size() - 1));
                    }

                    //将endSame中的第一个元素加入deDuplicatePoint
                    if (endSame.size() > 0) {
                        deDuplicatePoint.add(endSame.get(0));
                    }

                    //将deDuplicatePoint加入allLoops
                    if (!allLoops.contains(deDuplicatePoint)) {
                        allLoops.add(deDuplicatePoint);
                    }
                }
            }
        }
//        System.out.println("allLoops:" + allLoops);

        //将allLoops中的数字编号转换为端点名称
        List<List<String>> allLoopName = new ArrayList<>();
        if (allLoops.size() > 0) {
            for (List<Integer> loop : allLoops) {
                List<String> loopName = new ArrayList<>();
                for (Integer point : loop) {
                    loopName.add(allPointName.get(point));
                }
                allLoopName.add(loopName);
            }
        }
//        System.out.println("allLoopName结合inline打断分析前:" + allLoopName);

        //allLoopName中各个闭环list形成的一条条分支上，只要出现一次inline连接topologyStatusCode=“S"，
        // 则认定为假闭环，将这个闭环list内的元素清空，留下[]空壳。
        if (allLoopName.size() > 0) {
            for (List<String> loopName : allLoopName) {
                Boolean loopNameClear = false;//是否清空元素
                if (loopName.size() > 1) {
                    for (String strPoint : loopName) {
                        for (String endPoint : loopName) {
                            if (!strPoint.equals(endPoint)) {
                                for (int i = 0; i < strPointName.size(); i++) {
                                    if (strPoint.equals(strPointName.get(i)) && endPoint.equals(endPointName.get(i))) {
                                        String statusCode = topologyStatusCode.get(i);
                                        if (statusCode.equals("S")) {
                                            loopNameClear = true;
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                if (loopNameClear == true) {
                    loopName.clear();
                }
            }
        }
//        System.out.println("allLoopName结合inline打断分析后:" + allLoopName);


        // 使用stream()过滤掉空列表[]，并collect()它们回到一个新的列表中
        List<List<String>> newLoopName = allLoopName.stream()
                .filter(subList -> !subList.isEmpty()) // 排除空列表
                .collect(Collectors.toList()); // 收集结果到新的列表
//        System.out.println("newLoopName:" + newLoopName);


        return newLoopName;//格式[[闭环A内端点1名称、闭环A内端点2名称、闭环A内端点3名称、...][闭环B内端点1名称、闭环B内端点2名称、闭环B内端点3名称、...]]
    }

}
