package cn.strong.letao.work.order.config;

import lombok.Data;

/**
 * 工单流程标题
 * @author wangjie
 */
@Data
public class ProcessTitleConstant {
    private ProcessTitleConstant() {}
    /*---------------------------------创建--------------------------*/
    /**
     * 私聊-销售工单-创建
     */
    public static final String PRIVATE_BD_CREATE = "“%s”发送了一条消息，“%s”（BD）超过15分钟未回复";
    public static final String BD_PRIVATE_CREATE = "患者发起私聊后，超过15分钟没有回复，则生成BD工单";
    /**
     * 建档-销售工单-创建
     */
    public static final String BUILD_BD_CREATE = "“%s”医生新增“%s”患者，3小时仍未建档，推送工单";
    /**
     * 医助-bd工单过期-创建医助工单
     */
    public static final String ASSISTANT_COMMON_CREATE = "创建“医生助手”工单";
    /**
     * 待付款工单-销售工单-创建
     */
    public static final String TO_BE_PAY_BD_CREATE = "“%s”医生给“%s”患者开具了一个处方，1小时仍未购买，推送工单";
    public static final String BD_TO_BE_PAY_CREATE = "医生开具处方，已立即生成工单，请提醒患者购买";
    public static final String ASSISTANT_TO_BE_PAY_CREATE = "医生开具处方，医助已服务且患者发起人工服务，已立即生成工单，请提醒患者购买";
    /**
     * 续方工单
     */
    public static final String RENEWAL_APPLICATION_CREATE = "“%s”患者，发起续方申请，推送工单";
    public static final String BD_RENEWAL_APPLICATION_CREATE = "患者发起续方申请，生成BD工单";

    /*---------------------------------点对点工单--------------------------*/
    /**
     * 点对点工单创建
     */
    public static final String P2P_CREATE = "“%s”（%s）指派工单给“%s”（%s）";
    /**
     * 点对点工单认领
     */
    public static final String P2P_CONFIRM = "“%s”（%s）认领了工单";
    /**
     * 点对点工单拒绝
     */
    public static final String P2P_DENY = "“%s”（%s）拒绝了工单";
    /**
     * 点对点工单撤回
     */
    public static final String P2P_REVOKE = "“%s”（%s）撤回了工单";
    /**
     * 点对点工单完成
     */
    public static final String P2P_COMPLETE = "“%s”（%s）完成了工单";
    /**
     * 点对点工单删除
     */
    public static final String P2P_DELETE = "“%s”（%s）删除了工单";

    /**
     * 点对点工单超时
     */
    public static final String P2P_OVERDUE = "超过处理结束时间仍未完成，工单超时";

    /*---------------------------------处理中--------------------------*/
    /**
     * 销售工单-处理中
     */
    public static final String BD_COMMON_DEAL = "“%s”（BD）回复了患者，工单处理中";
    public static final String BD_DEAL = "BD开始处理，变更为处理中状态";
    /**
     * 医助-处理中
     */
    public static final String ASSISTANT_DEAL = "“医生助手”正在处理工单";

    /*---------------------------------过期--------------------------*/
    /**
     * 销售工单-过期
     */
    public static final String OVERDUE = "“%s”（BD）当天未处理，工单超时";
    public static final String BD_OVERDUE = "BD当天仍未完成，工单过期，生成健管工单";
    /**
     * 待支付工单-过期
     */
    public static final String TO_BE_PAY_BD_OVERDUE = "“%s”（BD）超过2小时，工单超时";
    public static final String BD_TO_BE_PAY_BD_OVERDUE = "医生开具处方5小时，患者仍未购买，且BD未处理工单，工单变更为过期状态，生成健管工单";
    /**
     * 续方工单-过期
     */
    public static final String RENEWAL_BD_OVERDUE = "“%s”（BD）超过3小时未处理，工单超时";
    public static final String BD_RENEWAL_OVERDUE = "BD3小时内仍未处理，工单过期，生成健管工单";
    /**
     * 签收工单-过期
     */
    public static final String BD_SIGN_FOR_OVERDUE = "BD当天仍未处理，工单过期，生成健管工单";
    /**
     * 复诊提醒-过期
     */
    public static final String BD_FOLLOWUP_REMINDER_OVERDUE = "BD当日12:00未处理，工单过期，生成健管工单";

    /*---------------------------------分配--------------------------*/
    /**
     * 分配
     */
    public static final String DISTRIBUTE = "“%s”（BD）未处理，工单已由“医生助手”跟进";

    /*---------------------------------失效--------------------------*/
    /**
     * 医助工单-条件失效
     */
    public static final String ASSISTANT_COMMON_CONDITION_INVALID = "工单失效";
    /**
     * 医助工单-条件失效
     */
    public static final String ASSISTANT_CONDITION_INVALID = "“%s”（BD）已处理，工单失效";
    /**
     * 医助工单--过期失效
     */
    public static final String ASSISTANT_OVERDUE_INVALID = "“医生助手”超期未处理，工单失效";
    /**
     * 医助工单--处方状态变更-失效
     */
    public static final String ASSISTANT_PRESCRIPTION_UPDATE_INVALID = "处方状态已变更，工单失效";
    /**
     * 销售工单--条件失效
     */
    public static final String BD_CONDITION_INVALID = "工单已由“医生助手”处理，工单失效";
    public static final String FOLLOWUP_REMINDER_BD_CONDITION_INVALID = "健管开始处理，BD工单失效";

    public static final String TO_BE_PAY_BD_CONDITION_INVALID = "健管处理工单，BD工单失效";
    /**
     * 销售工单-过期失效
     */
//    public static final String BD_OVERDUE_INVALID = "“%s”（BD）超过48小时未处理，工单失效";
    public static final String BD_OVERDUE_INVALID = "48小时仍未完成，工单失效";
    public static final String TO_BE_PAY_BD_OVERDUE_INVALID = "48小时仍未完成，BD工单失效";
    public static final String BD_WEEK_OVERDUE_INVALID = "168小时仍未完成，工单失效";
    /**
     * 销售工单--条件失效--bd未处理
     */
    public static final String BD_NOT_DEAL_CONDITION_INVALID = "“%s”（BD）未处理，工单失效";
    /**
     * 销售换绑
     */
    public static final String BD_CHANGE_BINDING_INVALID = "销售换绑，工单失效";
    public static final String BD_CHANGE_BINDING_TO_BE_PAY_INVALID = "发生换绑，BD工单失效";

    /*---------------------------------完成--------------------------*/
    /**
     * 医助工单-完成
     */
    public static final String ASSISTANT_COMPLETE = "“医生助手”已处理工单，工单完成";
    /**
     * 待付款-医助-完成
     */
    public static final String TO_BE_PAY_ASSISTANT_COMPLETE = "患者购买处方，工单完成";

    public static final String PHONE_CONSULT_COMPLETE = "问诊订单流转到待确认后一个状态(待通话、通话中、已完成、已取消)";
    /**
     * 私聊-销售-完成
     */
    public static final String PRIVATE_BD_COMPLETE = "“%s”（BD）回复了患者消息，工单完成";
    public static final String BD_PRIVATE_COMPLETE = "BD完成回复，工单完成";
    /**
     * 建档-销售-完成
     */
    public static final String BUILD_BD_COMPLETE = "患者完成建档，工单完成";
    /**
     * 续方工单
     */
    public static final String RENEWAL_BD_COMPLETE = "续方申请已处理，工单完成";
    /**
     * 补充诊疗记录-销售-完成
     */
    public static final String BD_SUPPLEMENT_MEDICAL_RECORD_COMPLETE = "完成开方或补充诊疗记录，工单完成";
    /**
     * 开通预约-销售-完成
     */
    public static final String BD_OPEN_RESERVATION_COMPLETE = "完成设置，工单完成";

    /**
     * 其他-销售-完成
     */
    public static final String BD_OTHER_COMPLETE = "处理完成，工单完成";

    public static final String BIZ_UPDATE = "修改工单信息";

    public static final String BIZ_EXPIRE = "修改工单为过期状态";


    /*---------------------------------任务系统--------------------------*/
    /**
     * 任务创建
     */
    public static final String TASK_CREATE = "“%s”（%s）指派任务给“%s”（%s）";
    /**
     * 任务认领
     */
    public static final String TASK_CLAIM = "“%s”（%s）认领了任务";
    /**
     * 任务处理
     */
    public static final String TASK_DEAL = "“%s”（%s）处理了任务";
    /**
     * 任务拒绝
     */
    public static final String TASK_DENY = "“%s”（%s）拒绝了任务";
    /**
     * 任务失效
     */
    public static final String TASK_INVALID = "“%s”（%s）失效了任务";
    /**
     * 任务撤回
     */
    public static final String TASK_REVOKE = "“%s”（%s）撤回了任务";
    /**
     * 任务完成
     */
    public static final String TASK_COMPLETE = "“%s”（%s）完成了任务";
    /**
     * 任务删除
     */
    public static final String TASK_DELETE = "“%s”（%s）删除了任务";
    /**
     * 任务添加附件和备注
     */
    public static final String TASK_ADD_CONTENT = "“%s”（%s）提交了备注";

    /**
     * 任务创建
     */
    public static final String DEFAULT_TASK_CREATE = "创建任务";
    /**
     * 任务修改
     */
    public static final String DEFAULT_TASK_UPDATE = "修改任务";
    /**
     * 任务认领
     */
    public static final String DEFAULT_TASK_CLAIM = "认领任务";
    /**
     * 任务处理
     */
    public static final String DEFAULT_TASK_DEAL = "处理任务";
    /**
     * 任务拒绝
     */
    public static final String DEFAULT_TASK_DENY = "拒绝任务";
    /**
     * 任务转派
     */
    public static final String DEFAULT_TASK_TRANSFER = "转派任务";
    /**
     * 任务失效
     */
    public static final String DEFAULT_TASK_INVALID = "失效任务";
    /**
     * 任务撤回
     */
    public static final String DEFAULT_TASK_REVOKE = "撤回任务";
    /**
     * 任务完成
     */
    public static final String DEFAULT_TASK_COMPLETE = "完成任务";
    /**
     * 任务删除
     */
    public static final String DEFAULT_TASK_DELETE = "删除任务";
    /**
     * 任务添加附件和备注
     */
    public static final String DEFAULT_TASK_ADD_CONTENT = "提交备注";
    /**
     * 任务级联更新
     */
    public static final String DEFAULT_TASK_CASCADE_UPDATE = "级联更新";
    /**
     * 任务级联删除
     */
    public static final String DEFAULT_TASK_CASCADE_DELETE = "级联删除";

    /**
     * 任务超时
     */
    public static final String TASK_OVERDUE = "超过处理结束时间仍未完成，任务超时";

    /*---------------------------------医助状态切换-----------------------*/
    /**
     * 坐班中
     */
    public static final String ON_DUTY = "“医生助手”上线，工单分配成功";
    /**
     * 休息中
     */
    public static final String AT_REST = "“医生助手”休息，工单待分配";



}
