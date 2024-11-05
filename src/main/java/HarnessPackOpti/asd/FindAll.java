package HarnessPackOpti.asd;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class FindAll {
    private int V; // 节点的数量
    private List<List<Integer>> adj; // 邻接列表
    private List<String> allPoint; // 所有端点的名称

    // 构造函数和其他方法...

    // 寻找所有路径的方法
    public List<List<Integer>> findAllPaths(int startIdx, int endIdx, List<List<Integer>> adj,List<String> allPoint) {
        List<List<Integer>> allPaths = new ArrayList<>(); // 存储所有路径
        List<Integer> currentPath = new ArrayList<>(); // 当前路径
        Set<Integer> visited = new HashSet<>();
        this.adj=adj;
        this.allPoint=allPoint;
        this.V=allPoint.size();
        dfs(startIdx, endIdx, allPaths, currentPath, visited); // 深度优先搜索
        return allPaths;
    }

    private void dfs(int currentIdx, int endIdx, List<List<Integer>> allPaths, List<Integer> currentPath, Set<Integer> visited) {
        visited.add(currentIdx); // 将当前节点标记为已访问
        currentPath.add(currentIdx); // 将当前节点加入当前路径

        if (currentIdx == endIdx) { // 如果到达终点
            allPaths.add(new ArrayList<>(currentPath)); // 复制当前路径并添加到所有路径中
        } else {
            List<Integer> neighbors = adj.get(currentIdx); // 获取当前节点的所有邻接节点
            for (int neighborIdx : neighbors) { // 遍历所有邻接节点
                if (!visited.contains(neighborIdx)) { // 如果邻接节点未访问
                    dfs(neighborIdx, endIdx, allPaths, currentPath, visited); // 递归搜索
                }
            }
        }

        currentPath.remove(currentPath.size() - 1); // 回溯，从当前路径移除节点
        visited.remove(currentIdx); // 回溯，从已访问集合中移除节点
    }





}
