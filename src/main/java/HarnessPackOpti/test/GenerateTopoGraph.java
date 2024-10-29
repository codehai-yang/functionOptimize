//package HarnessPackOpti.test;
//
//import HarnessPackOpti.InfoRead.ReadBunLenInfo;
//import HarnessPackOpti.InfoRead.ReadProjectInfo;
//import HarnessPackOpti.JsonToMap;
//import org.apache.commons.collections4.map.LinkedMap;
//import org.apache.poi.ss.usermodel.Row;
//import org.apache.poi.ss.usermodel.Sheet;
//import org.apache.poi.ss.usermodel.Workbook;
//import org.apache.poi.ss.usermodel.WorkbookFactory;
//
//import javax.imageio.ImageIO;
//import javax.swing.*;
//import java.awt.*;
//import java.awt.image.BufferedImage;
//import java.io.File;
//import java.io.FileInputStream;
//import java.io.IOException;
//import java.nio.file.Files;
//import java.util.*;
//import java.util.List;
//
//public class GenerateTopoGraph extends JFrame {
//
//
//    private List<String> strNode;
//    private List<String> endNode;
//    private List<Double> strNodeCoordinateX;
//    private List<Double> strNodeCoordinateY;
//    private List<Double> endNodeCoordinateX;
//    private List<Double> endNodeCoordinateY;
//    private List<String> inlineInfo;//存放分支打断[C,S,C,C,S....]
//    private Integer topo_X_offset;//分支X坐标点的偏移量
//    private Integer topo_Y_offset;//分支Y坐标点的偏移量
//    private Integer topo_X_scale;//分支X坐标点的缩放倍率
//    private Integer topo_Y_scale;//分支Y坐标点的缩放倍率
//    private List<List<List<Double>>> showEdgeInfo;
//
//    private List<Double> functionX;
//    private List<Double> functionY;
//    private List<String> functionName;
//
//
//    public List<Double> getFunctionX() {
//        return functionX;
//    }
//
//    public void setFunctionX(List<Double> functionX) {
//        this.functionX = functionX;
//    }
//
//    public List<Double> getFunctionY() {
//        return functionY;
//    }
//
//    public void setFunctionY(List<Double> functionY) {
//        this.functionY = functionY;
//    }
//
//    public List<String> getFunctionName() {
//        return functionName;
//    }
//
//    public void setFunctionName(List<String> functionName) {
//        this.functionName = functionName;
//    }
//
//    public List<List<List<Double>>> getShowEdgeInfo() {
//        return showEdgeInfo;
//    }
//
//    public void setShowEdgeInfo(List<List<List<Double>>> showEdgeInfo) {
//        this.showEdgeInfo = showEdgeInfo;
//    }
//
//    public void setStrNode(List<String> strNode) {
//        this.strNode = strNode;
//    }
//
//    public void setEndNode(List<String> endNode) {
//        this.endNode = endNode;
//    }
//
//    public void setStrNodeCoordinateX(List<Double> strNodeCoordinateX) {
//        this.strNodeCoordinateX = strNodeCoordinateX;
//    }
//
//    public void setStrNodeCoordinateY(List<Double> strNodeCoordinateY) {
//        this.strNodeCoordinateY = strNodeCoordinateY;
//    }
//
//    public void setEndNodeCoordinateX(List<Double> endNodeCoordinateX) {
//        this.endNodeCoordinateX = endNodeCoordinateX;
//    }
//
//    public void setEndNodeCoordinateY(List<Double> endNodeCoordinateY) {
//        this.endNodeCoordinateY = endNodeCoordinateY;
//    }
//
//    public void setInlineInfo(List<String> inlineInfo) {
//        this.inlineInfo = inlineInfo;
//    }
//
//    public void setTopo_X_offset(Integer topo_X_offset) {
//        this.topo_X_offset = topo_X_offset;
//    }
//
//    public void setTopo_Y_offset(Integer topo_Y_offset) {
//        this.topo_Y_offset = topo_Y_offset;
//    }
//
//    public void setTopo_X_scale(Integer topo_X_scale) {
//        this.topo_X_scale = topo_X_scale;
//    }
//
//    public void setTopo_Y_scale(Integer topo_Y_scale) {
//        this.topo_Y_scale = topo_Y_scale;
//    }
//
//
//    public GenerateTopoGraph() {
//        super();//调用父类
//        initialize();
//    }
//
//    public void initialize() {//初始化方法
//        this.setSize(1700, 1000);//设置窗体大小
//        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);//设置窗体关闭模式
//        MyCanvas c = new MyCanvas();
//        add(c);//把画布MyCanvas添加到窗体中。
//        this.setTitle("线束拓扑图");
//    }
//    public class MyCanvas extends Canvas {
//
//        private BufferedImage backgroundImage;
//
//        public void paint(Graphics g) {
//
//
//
//            Graphics2D g4 = (Graphics2D) g;//获取Graphics2D对象
//            //设置抗锯齿
//            g4.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
//            //设置背景颜色
//            g4.setBackground(Color.WHITE);
//            //画一个背景同尺寸的矩形
//            g4.setColor(Color.WHITE);
//            g4.fillRect(0, 0, 1700, 1000);
//
//
//
//
//                        //设置小车背景
//            try {
//                backgroundImage = ImageIO.read(new File("data/小车图.png"));
//            } catch (IOException e) {
//                throw new RuntimeException(e);
//            }
//            g4.drawImage(backgroundImage, 100, 100, this);
//
//
//            //—————————————————————————————————————画拓扑图—————————————————————————————————————
//            //将起点与终点名称融合,起点与终点X坐标融合,起点与终点Y坐标融合。
//            List<String> strEndNode = new ArrayList<>();
//            strEndNode.addAll(strNode);
//            strEndNode.addAll(endNode);
//            List<Double> strEndNodeCoordinateX = new ArrayList<>();
//            strEndNodeCoordinateX.addAll(strNodeCoordinateX);
//            strEndNodeCoordinateX.addAll(endNodeCoordinateX);
//            List<Double> strEndNodeCoordinateY = new ArrayList<>();
//            strEndNodeCoordinateY.addAll(strNodeCoordinateY);
//            strEndNodeCoordinateY.addAll(endNodeCoordinateY);
//
//
//            //每一个端点都用灰色显示作为背景
//            for (int i = 0; i < strNodeCoordinateX.size(); i++) {
//                g4.setColor(Color.LIGHT_GRAY);
//                //坐标值String转int,坐标转换
//                int X = strEndNodeCoordinateX.get(i).intValue() * topo_X_scale + topo_X_offset;
//                int Y = -strEndNodeCoordinateY.get(i).intValue() * topo_Y_scale + topo_Y_offset;
//
//                //画端点
//                int diameter = 3;//设置端点圆的直径
//                g4.fillArc(X - diameter / 2, Y - diameter / 2, diameter, diameter, 0, 360);
//            }
//
//            //设置线宽
//            g4.setStroke(new BasicStroke(3));
//
//            //画所有分支与端点
//            for (int i = 0; i < strNodeCoordinateX.size(); i++) {
//                //设置分支颜色
//                g4.setColor(Color.LIGHT_GRAY);
//                //坐标值String转int,坐标转换
//                int strX = strNodeCoordinateX.get(i).intValue() * topo_X_scale + topo_X_offset;
//                int strY = -strNodeCoordinateY.get(i).intValue() * topo_Y_scale + topo_Y_offset;
//                int endX = endNodeCoordinateX.get(i).intValue() * topo_X_scale + topo_X_offset;
//                int endY = -endNodeCoordinateY.get(i).intValue() * topo_Y_scale + topo_Y_offset;
//                //画线
//                g4.drawLine(strX, strY, endX, endY);
//                //画端点
////                int diameter = 10;//设置端点圆的直径
////                g4.setColor(Color.RED);
////                g4.fillArc(strX - diameter / 2, strY - diameter / 2, diameter, diameter, 0, 360);
////                g4.fillArc(endX - diameter / 2, endY - diameter / 2, diameter, diameter, 0, 360);
//            }
//
//            for (List<List<Double>> lists : showEdgeInfo) {
//                g4.setColor(new Color(ColorEnum.getColorByNumber(showEdgeInfo.indexOf(lists)).get(0), ColorEnum.getColorByNumber(showEdgeInfo.indexOf(lists)).get(1), ColorEnum.getColorByNumber(showEdgeInfo.indexOf(lists)).get(2)));
//                int size = lists.get(0).size();
//                for (int j = 0; j < size - 1; j++) {
//                    int strX = lists.get(0).get(j).intValue() * topo_X_scale + topo_X_offset;
//                    int strY = -lists.get(1).get(j).intValue() * topo_Y_scale + topo_Y_offset;
//                    int endX = lists.get(2).get(j).intValue() * topo_X_scale + topo_X_offset;
//                    int endY = -lists.get(3).get(j).intValue() * topo_Y_scale + topo_Y_offset;
//                    //画线
//                    g4.drawLine(strX, strY, endX, endY);
//                    //画端点
//                    int diameter = 20;//设置端点圆的直径
////
//                g4.fillArc(strX - diameter / 2, strY - diameter / 2, diameter, diameter, 0, 360);
//                }
//            }
//
//
//
////            for (int i = 0; i < functionName.size(); i++) {
////                //坐标值String转int,坐标转换
////                int X = functionX.get(i).intValue() * topo_X_scale + topo_X_offset;
////                int Y = -functionY.get(i).intValue() * topo_Y_scale + topo_Y_offset;
////                //创建字体
////                Font font = new Font("宋体", Font.BOLD, 20 );
////                g4.setFont(font);
////                //字体颜色
////                g4.setColor(new Color(ColorEnum.getColorByNumber(i).get(0), ColorEnum.getColorByNumber(i).get(1), ColorEnum.getColorByNumber(i).get(2)));
////                //绘制文本
////                Random r = new Random();
////                int PosNegOne = r.nextInt(2) == 0 ? -1 : 1;//正负1
////
////                //随机数
////                g4.drawString(functionName.get(i), X+10*PosNegOne, Y+10*PosNegOne);
//////                g4.drawString(functionName.get(i), X, Y);
////            }
//
//
//        }
//
//    }
//
//
//
//    public static void main(String[] args) throws Exception {
//        //读取整个文件内容，并转为到字符串
//        File file = new File("data/DataCoopWithEB/1022.txt");
//        String jsonContent = new String(Files.readAllBytes(file.toPath()));//将文件中内容转为字符串
//        //读取到的Json格式字符串转换为Map
//        JsonToMap jsonToMap = new JsonToMap();
//        Map<String, Object> mapFile = jsonToMap.TransJsonToMap(jsonContent);
//        //读取Map中的拓扑信息
//        ReadProjectInfo readProjectInfo = new ReadProjectInfo();
//        Map<String, Object> projectInfo = readProjectInfo.getProjectInfo(mapFile);
////        这是目前所有的分支并且作为背景进行展示
//
//        List<String> strNode = new ArrayList<>();
//        List<String> endNode = new ArrayList<>();
//        List<Double> strNodeCoordinateX = new ArrayList<>();
//        List<Double> strNodeCoordinateY = new ArrayList<>();
//        List<Double> endNodeCoordinateX = new ArrayList<>();
//        List<Double> endNodeCoordinateY = new ArrayList<>();
//        List<String> inlineInfo = new ArrayList<>();
//        for (Map<String, Object> k : (List<Map<String, Object>>) projectInfo.get("所有分支信息")) {
//            strNode.add((String) k.get("分支起点名称"));
//            endNode.add((String) k.get("分支终点名称"));
//            strNodeCoordinateX.add(Double.parseDouble(k.get("分支起点x坐标").toString()));
//            strNodeCoordinateY.add(Double.parseDouble(k.get("分支起点y坐标").toString()));
//            endNodeCoordinateX.add(Double.parseDouble(k.get("分支终点x坐标").toString()));
//            endNodeCoordinateY.add(Double.parseDouble(k.get("分支终点y坐标").toString()));
//            inlineInfo.add((String) k.get("分支打断"));
//        }
////        读取excel文件
//        String filePath = "./data/DataCoopWithEB/1.xlsx";
//        FileInputStream inputStream = new FileInputStream(filePath);
//        Workbook workbook = WorkbookFactory.create(inputStream);
//        Sheet sheet = workbook.getSheetAt(0);
//        List<String> list = new ArrayList<>();
//        Row row = sheet.getRow(1);
//        for (int i = 0; i < row.getLastCellNum() - 1; i++) {
//            list.add(row.getCell(i).getStringCellValue());
//        }
////          获取到最后一行的位置
//        List<List<String>> contentList = new ArrayList<>();
//        int lastRowNum = sheet.getLastRowNum();
//        for (int i = 2; i <= lastRowNum; i++) {
//            row = sheet.getRow(i);
////                获取到最后一列的信息
//            int lastCellNum = row.getLastCellNum();
//            List<String> content = new ArrayList<>();
//            for (int j = 0; j < lastCellNum; j++) {
//                System.out.println(row.getCell(j).getStringCellValue());
//                content.add(row.getCell(j).getStringCellValue());
//            }
//            contentList.add(content);
//        }
////      找出最优方案的一条数据
//        List<String> list1 = contentList.get(contentList.size() - 1);
//        String iteration = list1.get(0);
//        List<String> bestList = new ArrayList<>();
//
//        for (int i = 0; i < contentList.size(); i++) {
//            List<String> list2 = contentList.get(i);
//            if (list2.get(0).equals(iteration) && list2.get(1).equals("1")) {
//                bestList = contentList.get(i);
//            }
//        }
//        //        找出当前是几个篮子的
//        Set<String> nameSet = new HashSet<>();
//        for (String s : list) {
//            if (s.startsWith("<")) {
//                String s1 = bestList.get(list.indexOf(s));
//                if (!s1.isEmpty()) {
//                    nameSet.add(s1);
//                }
//
//            }
//        }
//        List<String> nameList = new ArrayList<>(nameSet);
//        List<List<List<Double>>> showList = new ArrayList<>();
//        for (String s : nameList) {
//            List<List<Double>> lists = new ArrayList<>();
//            List<Double> strFuctionX = new ArrayList<>();
//            List<Double> strFuctionY = new ArrayList<>();
//            List<Double> endFuctionX = new ArrayList<>();
//            List<Double> endFuctionY = new ArrayList<>();
//            lists.add(strFuctionX);
//            lists.add(strFuctionY);
//            lists.add(endFuctionX);
//            lists.add(endFuctionY);
//            showList.add(lists);
//        }
//        List<Map<String, Object>> mapList = (List<Map<String, Object>>) mapFile.get("pointBeans");
//        for (Map<String, Object> k : (List<Map<String, Object>>) projectInfo.get("回路用电器信息")) {
//            String startApp = k.get("回路起点用电器").toString();
//            String endApp = k.get("回路终点用电器").toString();
//            if (startApp.startsWith("<") || endApp.startsWith("<")) {
//                if (startApp.startsWith("<")) {
//                    String startAddress = bestList.get(list.indexOf(startApp));
//                    if (nameList.contains(startAddress)) {
//                        Map<String, Object> startInfo = getPointInfo(startAddress, mapList);
//                        Map<String, Object> endInfo = getPointInfo(bestList.get(list.indexOf(endApp)), mapList);
//                        showList.get(nameList.indexOf(startAddress)).get(0).add(Double.parseDouble(startInfo.get("x").toString()));
//                        showList.get(nameList.indexOf(startAddress)).get(1).add(Double.parseDouble(startInfo.get("y").toString()));
//                        showList.get(nameList.indexOf(startAddress)).get(2).add(Double.parseDouble(endInfo.get("x").toString()));
//                        showList.get(nameList.indexOf(startAddress)).get(3).add(Double.parseDouble(endInfo.get("y").toString()));
//                    }
//                } else {
//                    String endAddress = bestList.get(list.indexOf(endApp));
//                    if (nameList.contains(endAddress)) {
//                        Map<String, Object> startInfo = getPointInfo(endAddress, mapList);
//                        Map<String, Object> endInfo = getPointInfo(bestList.get(list.indexOf(endApp)), mapList);
//                        showList.get(nameList.indexOf(endAddress)).get(0).add(Double.parseDouble(startInfo.get("x").toString()));
//                        showList.get(nameList.indexOf(endAddress)).get(1).add(Double.parseDouble(startInfo.get("y").toString()));
//                        showList.get(nameList.indexOf(endAddress)).get(2).add(Double.parseDouble(endInfo.get("x").toString()));
//                        showList.get(nameList.indexOf(endAddress)).get(3).add(Double.parseDouble(endInfo.get("y").toString()));
//                    }
//                }
//            }
//        }
//
//
//
//
////        获取篮子对应的位置点
//        List<Double> functionX=new ArrayList<>();
//        List<Double> functionY=new ArrayList<>();
//        for (int i = 0; i < nameList.size(); i++) {
//            Map<String, Object> pointInfo = getPointInfo(nameList.get(i), mapList);
//            functionX.add(Double.parseDouble(pointInfo.get("x").toString()));
//            functionY.add(Double.parseDouble(pointInfo.get("y").toString()));
//        }
//
//
//
//
//        GenerateTopoGraph g = new GenerateTopoGraph();
//        g.setStrNode(strNode);
//        g.setEndNode(endNode);
//        g.setStrNodeCoordinateX(strNodeCoordinateX);
//        g.setStrNodeCoordinateY(strNodeCoordinateY);
//        g.setEndNodeCoordinateX(endNodeCoordinateX);
//        g.setEndNodeCoordinateY(endNodeCoordinateY);
//        g.setInlineInfo(inlineInfo);
//        g.setTopo_X_scale(10);//分支X坐标点的缩放倍率
//        g.setTopo_Y_scale(10);//分支Y坐标点的缩放倍率
//        g.setTopo_X_offset(400);//分支X坐标点的偏移量
//        g.setTopo_Y_offset(450);//分支Y坐标点的偏移量
//        g.setShowEdgeInfo(showList);
//
//        g.setFunctionName(nameList);
//        g.setFunctionX(functionX);
//        g.setFunctionY(functionY);
//
//
//        g.setVisible(true);
//    }
//
//
//    //    根据位置点名称  获取的对应的位置点信息
//    public static Map<String, Object> getPointInfo(String pointName, List<Map<String, Object>> pointList) {
//        for (Map<String, Object> objectMap : pointList) {
//            if (objectMap.get("pointName").toString().equals(pointName)) {
//                return objectMap;
//            }
//        }
//        return null;
//    }
//
//
//    enum ColorEnum {
//        COLOR_1(255, 0, 0),
//        COLOR_2(0, 255, 0),
//        COLOR_3(0, 0, 255),
//        COLOR_4(255, 153, 0),
//        COLOR_5(0, 255, 255),
//        COLOR_6(244, 38, 241),
//        COLOR_7(153, 0, 0),
//        COLOR_8(0, 0, 0),
//        COLOR_9(131,100, 246),
//        COLOR_10(111, 128, 3);
//
//        private final int red;
//        private final int green;
//        private final int blue;
//
//        ColorEnum(int red, int green, int blue) {
//            this.red = red;
//            this.green = green;
//            this.blue = blue;
//        }
//
//
//        public static List<Integer> getColorByNumber(int number) {
//            ColorEnum[] colors = ColorEnum.values();
//            List<Integer> list = new ArrayList<>();
//            list.add(colors[number].red);
//            list.add(colors[number].green);
//            list.add(colors[number].blue);
//            return list;
//        }
//    }
//
//}
//
//
//
