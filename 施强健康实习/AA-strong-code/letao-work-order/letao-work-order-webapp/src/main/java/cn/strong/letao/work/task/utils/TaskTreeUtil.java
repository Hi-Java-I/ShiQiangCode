package cn.strong.letao.work.task.utils;

import cn.strong.letao.work.task.pojo.TaskTree;

import java.util.ArrayList;
import java.util.List;

/**
 * @ClassName: TaskTree
 * @Description:
 * @Author: yaofeng
 * @create: 2023-04-04 09:25
 **/
public class TaskTreeUtil {
    private TaskTreeUtil() {}

    /**
     * 递归生成tree 不包含自己
     *
     * @param list list
     * @param parentId parentId
     * @return java.util.List<cn.strong.smart.campus.user.auth.model.response.TreeOrgBase>
     * @author wenyongsun
     */
    public static List<TaskTree> buildTree(List<TaskTree> list, Long parentId) {
        List<TaskTree> taskTrees = new ArrayList<>();
        for (TaskTree tree : list) {
            Long id = tree.getId();
            Long pid = tree.getParentId();
            if (pid.equals(parentId)) {
                List<TaskTree> menuLists = buildTree(list, id);
                tree.setChildren(menuLists);
                taskTrees.add(tree);
            }
        }
        return taskTrees;
    }
}
