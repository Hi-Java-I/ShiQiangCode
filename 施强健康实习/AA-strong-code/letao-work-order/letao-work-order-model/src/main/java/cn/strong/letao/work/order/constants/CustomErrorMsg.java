package cn.strong.letao.work.order.constants;

/**
 * 自定义工单异常信息
 *
 * @author Mars
 * @date 2022/12/6 11:15
 */
public class CustomErrorMsg {

    private CustomErrorMsg() {}

    public static final String WORK_ORDER_NOT_EXIST = "工单不存在，请刷新页面";

    public static final String WORK_ORDER_NOT_DEAL = "工单无法处理，请刷新页面";

    public static final String WORK_ORDER_NEED_VOUCHER = "该工单需要上传凭证和填写备注";

    public static final String USER_INFO_FAILED = "获取用户信息失败";
}
