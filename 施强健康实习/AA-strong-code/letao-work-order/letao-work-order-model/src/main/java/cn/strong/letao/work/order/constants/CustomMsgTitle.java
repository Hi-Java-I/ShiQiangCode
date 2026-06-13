package cn.strong.letao.work.order.constants;

/**
 * 自定义工单异常待办消息文案
 *
 * @author Mars
 * @date 2022/12/6 11:15
 */
public class CustomMsgTitle {

    private CustomMsgTitle() {}

    public static final String TIMEOUT_MSG_TITLE = "指派给${username}（${jobName}）的工单已超时";

    public static final String DENY_MSG_TITLE = "指派给${username}（${jobName}）的工单已拒绝";

}
