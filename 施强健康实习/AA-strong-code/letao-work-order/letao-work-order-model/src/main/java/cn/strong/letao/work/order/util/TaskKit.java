package cn.strong.letao.work.order.util;

import org.apache.commons.lang3.StringUtils;

/**
 * 对外任务工具类
 *
 * @author Mars
 * @date 2023/8/4 14:44
 */
public class TaskKit {

    private TaskKit() {}

    /**
     * 获取根任务ID
     * @param taskId 任务id
     * @param parentPath 任务路由
     * @return 根任务ID
     */
    public static Long getRootTaskId(Long taskId, String parentPath) {
        if (StringUtils.isEmpty(parentPath) || parentPath.length() <= 2) {
            return taskId;
        }

        String taskIdStr = parentPath.substring(2, parentPath.indexOf("-", 2));
        return Long.valueOf(taskIdStr);
    }

}
