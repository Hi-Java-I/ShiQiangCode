package cn.strong.letao.work.order.constants.task;

/**
 * 任务错误信息
 * 
 * @author Mars
 * @date 2023/4/6 14:21
 */
public class TaskErrorMsg {

    private TaskErrorMsg() {}

    public static final String TASK_NOT_EXIST = "任务不存在，请刷新页面";

    public static final String TASK_NOT_DEAL = "任务无法处理，请刷新页面";

    public static final String TASK_NEED_VOUCHER = "该任务需要上传凭证和填写备注";

    public static final String USER_INFO_FAILED = "获取用户信息失败";

    public static final String ORG_ROOT_ID_NOT_MATCH = "机构ID不匹配";
    public static final String SYSTEM_ID_NOT_MATCH = "系统ID不匹配";
}
