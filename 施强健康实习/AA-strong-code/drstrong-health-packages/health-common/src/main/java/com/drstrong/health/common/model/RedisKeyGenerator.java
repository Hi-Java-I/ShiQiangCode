package com.drstrong.health.common.model;

import cn.hutool.core.util.StrUtil;
import com.drstrong.health.common.utils.DateUtil;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

/**
 * @author xushaohua
 * @desc 生成redis中key
 * @date 2021-8-11
 */
public class RedisKeyGenerator {

    /**
     * 问诊存在key，key的命名规则 项目名:业务类型|其他
     */
    public static final String CONSULT_EXIST_PREFIX = "CURE:CONSULT:%d:%d";

    /**
     * 问诊存在key，key的命名规则 项目名:业务类型|其他
     */
    public static final String NEW_CONSULT_EXIST_PREFIX = "CURE:CONSULT:%d:%d:%d";

    /**
     * 问诊开始防重复生成锁 key，key的命名规则 项目名:业务类型|其他
     */
    public static final String PATIENT_CONSULT_START = "CURE:CONSULT:PATIENT:START:%d:%d";
    /**
     * 医生发起问诊
     */
    public static final String DOCTOR_CONSULT_START = "CURE:CONSULT:DOCTOR:START:%d:%d";

    /**
     * 发起问诊 项目名:业务类型|其他
     */
    public static final String CONSULT_START = "CURE:CONSULT:START:%d:%d";

    /**
     * 扣减付费问诊IM次数
     */
    public static final String REDUCE_CONSULT_TIMES = "REDUCE:CONSULT:TIMES:%d";

    public static final String CACHE_CONSULT_TIMES = "CACHE:CONSULT:TIMES:%d";

    /**
     * 发起问诊 项目名:业务类型|其他
     */
    public static final String CONSULT_START_DUPLICATE = "CURE:CONSULT:START:DUPLICATE:%d:%d";

    /**
     * 开启关闭医助key，key的命名规则 项目名:业务类型|其他
     */
    public static final String IM_ASSISTANT_SWITCH_PREFIX = "IM:ASSISTANT:%s:%d:%d";

    /**
     * 开启关闭医助key，key的命名规则 项目名:业务类型|其他
     */
    public static final String IM_ASSISTANT_SWITCH_PRIVATE_GROUP_PREFIX = "IM:PRIVATE:GROUP:SWITCH:ASSISTANT:%s:%d:%d";


    /**
     * 医助私聊患者
     */
    public static final String WORK_ORDER_PATIENT_DA = "IM:WORK:ORDER:PATIENTID:%d";

    /**
     * 立即处理
     */
    public static final String WORK_ORDER_DOCTOR_PATIENT = "IM:WORK:ORDER:GROUPID:%s";

    /**
     * cms 标签定时任务 防重复执行key: CMS:JOB:LABEL:表明
     */
    public static final String CMS_JOB_LABEL_TABLE_NAME = "CMS:JOB:LABEL:%s";

    /**
     * 处方服务：医生上传线下处方
     */
    public static final String RECOM_OFFLINE_SUBMIT_UCDOCTORID_PATIENTID = "RECOMMEND:OFFLINE:SUBMIT:%d:%d";

    /**
     * 创建私聊群
     */
    public static final String IM_CREATE_PRIVATE_GROUP = "IM:CREATE:PRIVATE:GROUP:%d:%d";

    /**
     * 预约状态变更
     */
    public static final String CURE_RESERVE_CHANGE = "CURE:RESERVE:CHANGE:RESERVEID:%d";

    /**
     * BD批量群发防止重复请求
     */
    public static final String NOT_REPEAT_BATCH_SEND_MSG = "IM:NOTREPEAT:BATCHSENDMSG:BUSINESSID:%d";

    /**
     * BD批量群发信息
     */
    // public static final String BATCH_SEND_MSG = "IM:BATCHSENDMSG:BUSINESSID:%d-%d";

    /**
     * 群发信息防止重复消费
     */
    public static final String CONSUMER_BATCH_SEND_MSG = "IM:BATCHSENDMSG:CONSUMER:%s";

    /**
     * 校验BD是否有正在群发的信息
     */
    // public static final String CHECK_BATCH_SEND_MSG = "IM:BATCHSENDMSG:BUSINESSID:%d-*";

    /**
     * 添加群成员redis锁
     */
    public static final String ADD_GROUP_MEMBER = "IM:ADD:MEMBER:%s%d%d";

    /**
     * 删除群成员redis锁
     */
    public static final String REMOVE_GROUP_MEMBER = "IM:REMOVE:MEMBER:%s%d%d";

    /**
     * BD批量群发信息
     */
    public static final String BATCH_SEND_MSG_BD = "IM:BATCH:SEND:EMUSERID:%s";

    /**
     * BD批量群发信息
     */
    public static final String SAVE_EXCELLENT_CASE = "DOCTOR_ASSISTANT:SAVE:EXCELLENT:CASE:%d";

    /**
     * 定时任务补偿处理
     */
    public static final String BATCH_SEND_MSG_JOB = "IM:BATCH:SEND:MSG:JOB";

    /**
     * 患者发送私聊信息标识缓存
     */
    public static final String PRIVATE_CHAT_PATIENT_SEND_MSG = "IM:PRIVATE:CHAT:PATIENT:MSG:%s";

    /**
     * 患者私聊工单分布式锁
     */
    public static final String PRIVATE_CHAT_PATIENT_SEND_MSG_LOCK = "IM:PRIVATE:CHAT:PATIENT:SEND_MSG_LOCK:%d%d";

    /**
     * 患者私聊工单bd工单生成分布式锁
     */
    public static final String PRIVATE_CHAT_PATIENT_DELAY_REDIS_LOCK = "IM:PRIVATE:CHAT:PATIENT:DELAY_REDIS_LOCK:%d%d";

    /**
     * 患者私聊工单直接生成健管工单生成分布式锁
     */
    public static final String PRIVATE_CHAT_PATIENT_RIGHT_NOW_REDIS_LOCK = "IM:PRIVATE:CHAT:PATIENT:RIGHT_NOW_REDIS_LOCK:%d%d";

    /**
     * 患者私聊工单今日是否创建
     */
    public static final String PRIVATE_CHAT_PATIENT_HAS_CREATE_MSG = "IM:PRIVATE:CHAT:PATIENT:HAS:CREATE:%d%d";

    /**
     * 患者私聊工单该患者是否有待分配、待处理、处理中的工单
     */
    public static final String PRIVATE_CHAT_PATIENT_HAS_WORK_ORDER_MSG = "IM:PRIVATE:CHAT:PATIENT:HAS:WORK:ORDER:%d%d";

    /**
     * 医生发送私聊信息标识缓存
     */
    public static final String PRIVATE_CHAT_DOCTOR_SEND_MSG = "IM:PRIVATE:CHAT:DOCTOR:MSG:%s";

    /**
     * BD日程未读数量
     */
    public static final String AD_SCHEDULE_UN_READ_COUNT = "ad:schedule:un_read_count:%d";

    /**
     * BD收藏医生
     */
    public static final String BOOK_DOCTOR_BY = "AD:BOOK:DOCTOR:BY:%s";

    /**
     * 待接诊工单
     */
    public static final String WORK_ORDER_TOBE_RECEIVED = "WORK:ORDER:TOBE_RECEIVED:%d:%d";

    /**
     * 登录接口绑定支付宝id
     */
    public static final String BIND_ALIPAY_ID = "USER:BIND:UCUSERID:ALIPAYID:%d%s";

    /**
     * 待接诊工单
     */
    public static final String WORK_ORDER_REMINDER = "WORK:ORDER:REMINDER:%d:%d";
    /**
     * 满意度评价
     */
    public static final String SATISFACTION_EVALUATION_GROUP = "SATISFACTION_EVALUATION:GROUP:%s";

    /**
     * 满意度评价幂等redis锁
     */
    public static final String SATISFACTION_EVALUATION_REDIS_LOCK = "SATISFACTION_EVALUATION:REDIS_LOCK:%d";

    /**
     * 完成工单redis锁
     */
    public static final String FINISH_WORK_ORDER = "WORK:ORDER:FINISH:%d:%d";


    /**
     * 计算工单积分redis锁
     */
    public static final String PERFORMANCE_WORK_ORDER = "WORK:ORDER:PERFORMANCE:%d";

    /**
     * 医生助手登出页面锁
     */
    public static final String DOCTORASSISTANT_LOG_OUT = "DOCTORASSISTANT:LOG:OUT:%d";

    /**
     * 医生助手登出页面锁
     */
    public static final String DOCTORASSISTANT_EFFECTIVE_TOKEN = "DOCTORASSISTANT:EFFECTIVE:TOKEN:%d";

    /**
     * 医生助手坐班状态sorted set
     */
    public static final String DOCTOR_ASSISTANT_ON_DUTY_ZSET = "DOCTOR:ASSISTANT:ON:DUTY:ZSET";

    /**
     * 医生助手连续未处理工单次数key
     */
    public static final String DOCTOR_ASSISTANT_UNTREATED_TIMES = "DOCTOR:ASSISTANT:UNTREATED:TIMES:%s";

    /**
     * 医生助手预警提醒key
     */
    public static final String DOCTOR_ASSISTANT_WARNING_TIP = "DOCTOR:ASSISTANT:WARNING:TIP:%d:%d";

    /**
     * 医生助手待分配工单公共列表key
     */
    public static final String DOCTOR_ASSISTANT_WAITING_FOR_ALLOT_POOL = "DOCTOR:ASSISTANT:WAITING:FOR:ALLOT:POOL";

    /**
     * 医生助手待分配工单列表key
     */
    public static final String DOCTOR_ASSISTANT_WAITING_FOR_ALLOT = "DOCTOR:ASSISTANT:WAITING:FOR:ALLOT:%s";

    /**
     * 医生助手待分配缓存池中的一条工单key
     */
    public static final String DOCTOR_ASSISTANT_ALLOT_ONE_WORK_ORDER = "DOCTOR:ASSISTANT:ALLOT:ONE:WORKORDER:%s";

    /**
     * 预警提醒防重复插入
     */
    public static final String DOCTOR_ASSISTANT_WARNING_MSG = "DOCTOR:ASSISTANT:WARNING:MSG:%s";

    /**
     * 工单状态修改key
     */
    public static final String DOCTOR_ASSISTANT_WORK_ORDER_STATUS_CHANGE = "DOCTOR:ASSISTANT:WORK:ORDER:STATUS:CHANGE:%d";

    /**
     * 私聊工单群聊消息标记
     */
    public static final String DOCTOR_ASSISTANT_WORK_ORDER_PRIVATECHAT_FLAG = "DOCTOR:ASSISTANT:WORK:ORDER:PRIVATECHAT:FLAG:%s";

    /**
     * 私聊工单群聊消息标记
     */
    public static final String RESERVE_DATE_48H = "PRESCRIPTION:RESERVE:DOCTOR:PATIENT:%d:%d";

    /**
     * 定时任务处理失效未回复
     */
    public static final String WORK_ORDER_INVALID_TASK_NO_RESPONSE = "WORK:ORDER:INVALID:TASK:NORESPONSE";

    /**
     * 定时任务处理失效复诊日期
     */
    public static final String WORK_ORDER_INVALID_TASK_RESERVE_OVERTIME = "WORK:ORDER:INVALID:TASK:RESERVE_OVERTIME";

    /**
     * 定时任务处理失效处方
     */
    public static final String WORK_ORDER_INVALID_TASK_RECOM_INVALID = "WORK:ORDER:INVALID:TASK:RECOM_INVALID";

    /**
     * 防重复埋点
     */
    public static final String TRACE_REPEAT = "TRACE:REPEAT:%s";

    /**
     * 复诊提醒工单处理前失效
     */
    public static final String WORK_ORDER_REMIND_INVALID_TASK_DEAL_BEFORE = "WORK:ORDER:INVALID:TASK:REMINDDEALBEROREINVALID";

    /**
     * 生成健管工单redis key
     */
    public static final String WORK_ORDER_REMIND_CREATE_DA_ORDER = "WORK:ORDER:CREAT:TASK:REMINDCREATEDAORDER";

    /**
     * 患者咨询推荐医生
     */
    public static final String PATIENT_CONSULT_RECOMMEND_DOCTOR = "PATIENT:CONSULT:RECOMMEND:DOCTOR:%d";

    /**
     * 生成问诊待回复待办
     */
    public static final String CREATE_UNDERCONSULTATIONWAITFORREPLY_BACKLOG_REDIS_LOCK = "ASSISTANT:CONSULT:CREATE:UNDERCONSULTATIONWAITFORREPLYBACKLOG:REDIS_LOCK:%d%d";

    public static final String LOOP_COMPLETE_UNDERCONSULTATIONWAITFORREPLY_BACKLOG_COUNT_LIMIT_REDIS_LOCK = "ASSISTANT:LOOP:COMPLETE:UNDERCONSULTATIONWAITFORREPLYBACKLOG:COUNT:LIMITREDIS_LOCK:%d";

    public static final String PUSH_BACKLOG_GETUI_NOTICE_REDIS_LOCK = "ASSISTANT:PUSH:BACKLOG:GETUI:NOTICE:REDIS_LOCK:%d";

    public static final String CREATE_UNDERCONSULTATIONWAITFORREPLY_BACKLOG_REDIS_CACHE_KEY = "ASSISTANT:CONSULT:UNDERCONSULTATIONWAITFORREPLY:BACKLOG:CACHE:%S@%S";

    /**
     * 医患id场景业务拿消息id
     */
    public static final String MEDICAL_INFORMATION_SCENARIO_BUSINESS_KEY = "AI:AGENT:MSG:DOCTOR:PATIENT:SCENE:BIZ:%s:%s:%s:%s";


    /**
     * 根据消息id获取ai场景
     */
    public static final String MSG_ID_TO_AI_SCENE = "MSG:AI:AGENT:SCENE:%s:%s:%s";



    /**
     * 用药周期保存
     */
    public static final String MEDICATION_CYCLE_PLAN_ONLINE = "MEDICATION:CYCLE:PLAN:ONLINE:%d";

    /**
     * 发放更年期量表结果
     */
    public static final String SEND_GNQ_SCALE_RESULT_MSG = "SEND:GNQ:SCALE:RESULT:MSG:%d:%d:%d";

    /**
     * 初始化量表索引
     */
    public static final String INIT_SCALE_RECORD_ENTITY = "INIT:SCALE:RECORD:ENTITY:%d:%d";

    /**
     * 加入项目初始化量表数据索引新增
     */
    public static final String JOIN_PROJECT_INIT_SCALE_RECORD_ENTITY = "JOIN:PROJECT:INIT:SCALE:RECORD:ENTITY:%d:%d";

    /**
     * 初始化发放更年期量表结果
     */
    public static final String INIT_SEND_GNQ_MSG_IM_CARD_ENTITY = "INIT:SEND:GNQ:MSG:IM:CARD:ENTITY:%d:%d:%d";

    /**
     * 发放主动服务+场景注册新增幂等锁
     */
    public static final String AI_AGENT_COMMON_CREATE_ENTITY = "AI:AGENT:COMMON:CREATE:ENTITY:%d:%d:%s";

    /**
     * 发放主动服务+场景注册，购买场景下处方代购
     */
    public static final String AI_AGENT_COMMON_BUY_UN_CONFIRM_ENTITY = "AI:AGENT:COMMON:BUY:UN:CONFIRM:ENTITY:%d:%d";

    /**
     * 预约单备注，开方场景
     */
    public static final String CURE_RECOMMEND_MODIFY_RESERVE_ENTITY = "CURE:RECOMMEND:MODIFY:RESERVE:ENTITY:%d";

    /**
     * 防重复埋点
     *
     * @return
     */
    public static String genTraceRepeat(String request) {
        return String.format(TRACE_REPEAT, request);
    }

    /**
     * 定时任务补偿处理
     *
     * @return
     */
    public static String genBindAliPayId(Long ucUserId, String aliPayId) {
        return String.format(BIND_ALIPAY_ID, ucUserId, aliPayId);
    }

    /**
     * IM发送消息时间分片
     */
    public static final String IM_TIME_SLICE_SEND_MSG = "IM:TIME:SLICE:SEND:MSG:%s";

    /**
     * 患者加入临观组，防止多人同时操作
     */
    public static final String DOCTOR_ACTIVITY_JOIN_GROUP = "DOCTOR:ACTIVITY:JOIN:GROUP:%d";

    /**
     * 患者退出临观组，防止多人同时操作
     */
    public static final String DOCTOR_ACTIVITY_EXIT_GROUP = "DOCTOR:ACTIVITY:EXIT:GROUP:%d";


    /**
     * BD点击复诊提醒日程关联的处方
     */
    public static final String AD_ASSISTANT_REMINDER_CREATE = "AD:ASSISTANT:REMIND:CREAT:%s";

    /**
     * 处方价格变更提醒
     */
    public static final String AD_ASSISTANT_PRESCRIPTION_PRICE_CHANGE_REMINDER_DETAIL = "AD:ASSISTANT:PRESCRIPTION:PRICE_REMIND:%s:%s:%s";

    /**
     * 处方价格变更提醒
     */
    public static final String AD_ASSISTANT_PRESCRIPTION_PRICE_CHANGE_REMINDER = "AD:ASSISTANT:PRESCRIPTION:PRICE_REMIND:%s:%s";

    /**
     * 团队医生问诊key
     */
    public static final String TEAM_DOCTOR_CONSULT_COUNT = "TEAM:DOCTOR:CONSULT:COUNT:%s:%d:%d";

    /**
     * 上传预线下病历key
     */
    public static final String EMR_UPLOAD_PREOFFLINE = "EMR:UPLOAD:PREOFFLINE:%d:%d";

    /**
     * 用药计划处理key（处方维度）
     */
    public static final String RECOM_MEDICATION_SCHEDULE = "RECOM:MEDICATION:SCHEDULE:%d:%d";

    /**
     * 用药计划处理key（医患维度）
     */
    public static final String RECOM_MEDICATION_SCHEDULE_RELATION = "RECOM:MEDICATION:SCHEDULE:RELATION:%d:%d";

    /**
     * PolicyManagerAction 并发修改政策防重复
     */
    public static final String FINANCE_POLICY_MANAGER_ACTION_REPEAT = "FINANCE:POLICY:MANAGER:ACTION:REPEAT";

    /**
     * PolicyManagerAction 定时任务处理预约生效并发防重复
     */
    public static final String FINANCE_POLICY_TASK_EFFECTIVE_REPEAT = "FINANCE:POLICY:TASK:EFFECTIVE:REPEAT";

    /**
     * im消息已读缓存
     */
    public static final String IM_MSG_READ = "IM:MSG:READ:%s";

    /**
     * 复诊提醒 医生已知晓 待办子工单 同步处理key
     */
    public static final String SUB_TASK_DOCTOR_CONFIRM_SYN = "SUBTASK:DOCTOR:CONFIRM:SYN:%s:%s";

    /**
     * PolicyManagerAction 并发修改政策防重复
     *
     * @return
     */
    public static String genFinancePolicyManagerActionRepeat() {
        return FINANCE_POLICY_MANAGER_ACTION_REPEAT;
    }

    /**
     * PolicyManagerAction 定时任务处理预约生效并发防重复
     *
     * @return
     */
    public static String genFinancePolicyTaskEffectiveRepeat() {
        return FINANCE_POLICY_TASK_EFFECTIVE_REPEAT;
    }

    /**
     * 用药计划处理key
     *
     * @param recomType
     * @param recomId
     * @return
     */
    public static String genRecomMedicationSchedule(Integer recomType, Long recomId) {
        return String.format(RECOM_MEDICATION_SCHEDULE, recomType, recomId);
    }

    /**
     * 工单生成后相关数据缓存，用于各种工大失效判断 (IM消息)
     */
    public static final String IM_COMMON_WORK_ORDER_POOL = "IM_COMMON:WORK:ORDER:POOL:%d:%d";


    /**
     * 工单生成后相关数据缓存，用于IM消息撤回
     */
    public static final String IM_COMMON_REVOCATION_WORK_ORDER_POOL = "IM_COMMON_REVOCATION:WORK:ORDER:POOL:%s";

    /**
     * 工单生成后相关数据缓存，用于各种工大失效判断 (虚拟电话)
     */
    public static final String TCCC_COMMON_WORK_ORDER_POOL = "TCC_COMMON:WORK:ORDER:POOL:%d";

    /**
     * 医生发送医嘱提醒，同一预约单防止多次发送
     */
    public static final String DOCTOR_SEND_CURE_REVERSE_ADVICE = "DOCTOR:SEND:CURE:REVERSE:ADVICE:%d";

    /**
     * 预约单待开方/已完成状态，同一预约单防止多次发送生成工单事件
     */
    public static final String CURE_RESERVE_GENERATE_MEDICALRECORD_WORKORDER = "CURE:RESERVE:GENERATE:MEDICALRECORD:WORKORDER:%d";

    /**
     * 预约单核销或生成有效工单，同一预约单核销防止多次生成工单
     */
    public static final String CURE_RESERVE_CANCEL_LOCK = "CURE:RESERVE:CANCEL:LOCK:%d:%d:%s";

    /**
     * 问诊服务费设置缓存
     */
    public static final String RECOMMEND_CURE_FREE_ADD = "RECOMMEND:CURE_FREE_ADD:%d";

    /**
     * 患者需方48小时内新增处方
     */
    public static final String NEW_RECOMMEND_REQUIRE_RECOMMEND_WORK_ORDER = "NEW:RECOMMEND:REQUIRE:RECOMMEND:WORK:ORDER:%d:%d";


    /**
     * 工单绩效计算防重复分布式锁
     */
    public static final String WORK_ORDER_PERFORMANCE_LOCK = "WORK:ORDER:PERFORMANCE:LOCK:WORK:ORDER:%d:";

    /**
     * 联合处方缓存参数
     * 推荐处方sn:推荐处方虚拟父实例编号:协定方sn
     */
    public static final String COMBINATION_PRESCRIPTION_PARAM = "RECOMMEND:COMBINATION_PRESCRIPTION:%s:%s:%s";

    /**
     * 联合处方协定方缓存参数
     * 父实例SN
     */
    public static final String COMBINATION_PRESCRIPTION_AGREEMENT_PARAM = "RECOMMEND:COMBINATION_PRESCRIPTION_AGREEMENT_PARAM:%s";

    /**
     * 联合处方健康用品缓存参数
     * 父实例SN
     */
    public static final String COMBINATION_PRESCRIPTION_HEALTH_PRODUCT_PARAM = "RECOMMEND:COMBINATION_PRESCRIPTION_HEALTH_PRODUCT_PARAM:%s";

    /**
     * 联合处方推荐套餐缓存参数
     * 父实例SN
     */
    public static final String COMBINATION_PRESCRIPTION_RECOM_PRESCRIPTION_PARAM = "RECOMMEND:COMBINATION_RECOM_PRESCRIPTION_PARAM:%s";


    /**
     * 联合处方发送缓存参数
     * 推荐处方sn:推荐处方虚拟父实例编号:协定方sn
     */
    public static final String COMBINATION_PRESCRIPTION_SEND = "RECOMMEND:COMBINATION_PRESCRIPTION_SEND:%s";


    /**
     * 处方暂存信息
     */
    public static final String PRESCRIPTION_TEMP_STORAGE = "PRESCRIPTION:TEMP_STORAGE:%d:%s";

    /**
     * 创建医生-医助私聊群
     */
    public static final String IM_CREATE_DOCTOR_DA_GROUP = "IM:CREATE:DOCTOR:DA:GROUP:%d:%s";

    /**
     * 存储有效扫码
     */
    public static final String SAVE_EFFECTIVE_SCAN_CODE = "SAVE:EFFECTIVE:SCAN:CODE:%d:%d";

    public static final String EFFECTIVE_SCAN_CODE_GENERATE = "CURE:EFFECTIVE:SCAN:CODE:GENERATE:%d:%d";

    /**
     * 复诊提醒患者
     */
    public static final String REMINDER_FOLLOW_UP_VISITS_TO_PATIENT = "REMINDER_FOLLOW_UP_VISITS_TO_PATIENT:%d:%d";

    /**
     * 父子任务处理
     */
    public static final String AD_SUB_TASK_RECORD_HANDLE = "AD_SUB_TASK_RECORD_HANDLE:%d";

    /**
     * 新疗效跟踪卡片发放
     */
    public static final String NEW_FOLLOW_UP_CARD_SEND_LOCK = "NEW_FOLLOW_UP_CARD_SEND_LOCK:%d";

    /**
     * 新疗效跟踪卡片转为发放计划
     */
    public static final String HANDLE_NEW_FOLLOW_UP_CARD_SEND_LOCK = "HANDLE_NEW_FOLLOW_UP_CARD_SEND_LOCK:%d";

    /**
     * 需要核销的预约单，一个医患一天只核销一次
     */
    public static final String CURE_WRITE_OFF_AND_CANCEL_CURRENT = "CURE_WRITE_OFF_AND_CANCEL_CURRENT:%d:%d:%s";

    /**
     * 需要核销的预约单，分布式锁
     */
    public static final String CURE_WRITE_OFF_AND_CANCEL_LOCK = "CURE_WRITE_OFF_AND_CANCEL_LOCK:%d:%d";

    /**
     * 确认保存复诊预约记录，锁住保存数据
     */
    public static final String CURE_CONFIRM_SAVE_RESERVE_LOCK = "CURE_CONFIRM_SAVE_RESERVE_LOCK:%d:%d";

    public static final String CHECK_PATIENT_HASSEND_MSG_PREFIX = "SEND_SINFOR_MSG:%d:%d";

    public static final String MSG_READ_NOTIFY_PREFIX = "MSG_READ_NOTIFY:%d";

    /**
     * 发放疗效跟踪卡片正在处理中，增加分布式锁
     */
    public static final String SEND_NEW_FOLLOW_UP_PLAN_CARD_PARTITION_LOCK = "SEND_NEW_FOLLOW_UP_PLAN_CARD_PARTITION_LOCK:%d";

    /**
     * 复诊提醒工单创建，增加分布式锁
     */
    public static final String SEND_NEW_FOLLOW_UP_REMINDER_TOMORROW_PARTITION_LOCK = "SEND_NEW_FOLLOW_UP_REMINDER_TOMORROW_PARTITION_LOCK:%d";

    public static final String START_DISEASE_COURSE_CYCLE_LOCK = "START_DISEASE_COURSE_CYCLE_LOCK:%s";

    public static final String DISPOSE_DISEASE_COURSE_CYCLE_LOCK = "DISPOSE_DISEASE_COURSE_CYCLE_LOCK:%s";

    /**
     * 门诊复诊公众号挂号提醒
     */
    public static final String CURE_SEND_OFFICIAL_ACCOUNT_KEY = "CURE_SEND_OFFICIAL_ACCOUNT_KEY:%d";

    /**
     * 发起售后-失效疗效跟踪/反馈工单
     */
    public static final String POSTSALE_CURATIVEEFFECT_INVALID_KEY = "POSTSALE:CURATIVEEFFECT:INVALID:%s";

    /**
     * 疗效跟踪工单生成-缓存key
     */
    public static final String EFFECTTRACKING_ORDER_GENERATION_KEY = "EFFECTTRACKING:ORDER:GENERATION:%s";


    public static final String CACHE_SINFOR_SMS_MSG_PREFIX = "CACHE_SINFOR_SMS_MSG:%s";
    /**
     * 需求跟踪预生成创建，增加分布式锁
     */
    public static final String PRE_GENERATED_REQUIRE_FOLLOW_LOCK = "PRE_GENERATED_REQUIRE_FOLLOW_LOCK:%s";

    /**
     * 需求跟踪实际生成创建，增加分布式锁
     */
    public static final String CREATE_GENERATED_REQUIRE_FOLLOW_LOCK = "CREATE_GENERATED_REQUIRE_FOLLOW_LOCK:%s";

    /**
     * 创建需求跟踪消息事件正在处理中，增加分布式锁
     */
    public static final String SEND_REQUIRE_FOLLOW_PARTITION_LOCK = "SEND_REQUIRE_FOLLOW_PARTITION_LOCK:%d";

    /**
     * 预约挂号单状态同步    redis key
     */
    public static final String APPOINT_REGISTER_SYNC_KEY = "APPOINT:REGISTER:SYNC:KEY:appoint_register_sync_key";

    /**
     * 预约挂号单状态同步 幂等 redis key
     */
    public static final String APPOINT_REGISTER_KEY = "APPOINT:REGISTER:SYNC:KEY:appoint_register_key";

    /**
     * 治疗方案数据保存 幂等 redis key
     */
    public static final String SAVE_PRESCRIPTION_INSTANCE_SERVICE_POLICY_LOCK = "SAVE_PRESCRIPTION_INSTANCE_SERVICE_POLICY_LOCK:%s";

    /**
     * 处方sku价格计算 key
     */
    public static final String PRESCRIPTION_SKU_PRICE_CALCULATION = "PRESCRIPTION_SKU_PRICE_CALCULATION:%s";

    /**
     * CMS—推荐方—定时任务保存异常状态
     */
    public static final String COMBINATION_ABNORMAL_STATUS = "CMS:COMBINATION:ABNORMAL_STATUS:%s";

    /**
     * CMS—推荐方—上传Excel文件
     */
    public static final String COMBINATION_IMPORT = "CMS:COMBINATION:IMPORT:%s";


    /**
     * CMS--活动项目-添加医生-分布式锁
     */
    public static final String ACTIVITY_PROJECT_ADD_DOCTOR_LOCK = "ACTIVITY:PROJECT:ADD:DOCTOR:LOCK";


    /**
     * 患者初始化量表分布式锁
     */
    public static final String ACTIVITY_PROJECT_INIT_SCALE_LOCK = "ACTIVITY:PROJECT:INIT:SCALE:LOCK";

    /**
     * 患者绑定项目初始化分布式锁
     */
    public static final String ACTIVITY_PROJECT_BIND_DOCTOR_LOCK = "ACTIVITY:PROJECT:BIND:DOCTOR:LOCK";

    /**
     * USER服务——数字营销三方回调三方回调保存用户状态信息分布式锁
     */
    public static final String DIGITAL_MARKETING_THIRD_PARTY_USER_STATUS = "USER:DIGITAL_MARKETING:THIRD_PARTY:USER_STATUS:%s";

    /**
     * 历史诊断创建，增加分布式锁
     */
    public static final String CREATE_HISTORY_DIAGNOSIS_LOCK = "CREATE_HISTORY_DIAGNOSIS_LOCK:%s";

    /**
     * 医生团队待接诊代办处理，增加分布式锁
     */
    public static final String BACKLOG_DOCTOR_CONSULT_LOCK = "BACKLOG_DOCTOR_CONSULT_LOCK:%d";

    /**
     * 修改预病历关联治疗方案状态锁
     */
    public static final String UPDATE_AMR_RELATION_PRESCRIPTION_STATE_LOCK = "UPDATE_AMR_RELATION_PRESCRIPTION_STATE_LOCK:%s";

    /**
     * 缓存处方参数(审核使用)
     */
    public static final String SAVE_PRESCRIPTION_AUDIT_PARAM_CACHE = "SAVE_PRESCRIPTION_AUDIT_PARAM_CACHE:%s";

    /**
     * 更新患者基础信息缓存
     */
    public static final String UPDATE_PATIENT_BASE_INFO_CACHE = "UPDATE_PATIENT_BASE_INFO_CACHE:%s";

    /**
     * ad-assistant服务 提前保存患者信息
     */
    public static final String AD_ASSISTANT_SAVE_PATIENT_INFO_LOCK = "AD:ASSISTANT:ADVANCE:SAVE:PATIENT:INFO:LOCK";

    /**
     * 合作医院随访任务工单生成创建，增加分布式锁
     */
    public static final String HOSPITAL_FOLLOWUP_WORK_ORDER_CREATE_LOCK = "HOSPITAL_FOLLOWUP_WORK_ORDER_CREATE_LOCK:%s";

    /**
     * 群组信息缓存
     */
    public static final String IM_GROUP_SIMPLE_INFO_CACHE = "IM:GROUP:SIMPLE_INFO_CACHE:%s";

    /**
     * 处方待购智能体开关
     */
    public static final String IM_GROUP_PRE_WAIT_BUY_AI_AGENT_SWITCH = "IM:GROUP:PRE_WAIT_BUY:AI_AGENT:SWITCH:%s";

    /**
     * 最后一条消息缓存
     */
    public static final String IM_GROUP_PATIENT_LAST_MSG_CACHE = "IM:GROUP:PATIENT:LAST_MSG:CACHE:%s";

    /**
     * 写入医患最后一次诊断信息
     */
    public static final String PUT_DIAGNOSIS_BY_DOCTOR_ID_CACHE_KEY = "PUT_DIAGNOSIS_BY_DOCTOR_ID_LOCK:%s";

    /**
     * 保存或者更新医患图文咨询费
     */
    public static final String SET_DOCTOR_PATIENT_CONSULT_FEE_CACHE_KEY = "SET_CONSULT_FEE:%s:%s";

    /**
     * 自动续方库存不足 不足药品信息
     */
    public static final String XUFANG_INVENTORY_NOT_ENOUGH = "XUFANG_INVENTORY_NOT_ENOUGH";

    /**
     * 女性协会-触达项目发放消息，增加分布式锁
     */
    public static final String DEAL_SEND_WOMEN_REACH_MSG = "DEAL_SEND_WOMEN_REACH_MSG:%d";

    /**
     * 意向用药缓存
     */
    public static final String INTENT_MEDICATION_MSG_CACHE = "INTENT_MEDICATION_MSG:%s";

    /**
     * 患者认领流程 - 缓存参数
     */
    public static final String PATIENT_CLAIM_PARAM = "PATIENT_CLAIM_PARAM:%s";

    /**
     * 患者认领流程 - 处理状态
     */
    public static final String PATIENT_CLAIM_STATUS = "PATIENT_CLAIM_STATUS:%s";

    public static String genPatientClaimStatusKey(String prescriptionSn) {
        return String.format(PATIENT_CLAIM_STATUS, prescriptionSn);
    }

    public static String genPatientClaimParamKey(String prescriptionSn) {
        return String.format(PATIENT_CLAIM_PARAM, prescriptionSn);
    }

    public static String getDigitalMarketingThirdPartyUserStatus(String phone) {
        return String.format(DIGITAL_MARKETING_THIRD_PARTY_USER_STATUS, phone);
    }

    public static String getCombinationAbnormalStatusKey(String currentDate) {
        return String.format(COMBINATION_ABNORMAL_STATUS, currentDate);
    }

    public static String getCombinationImportKey(String taskId) {
        return String.format(COMBINATION_IMPORT, taskId);
    }


    // ------------------- 工单配置化redis -------------------
    /**
     * 工单配置化-待接诊BD工单创建
     */
    public static final String PROCESS_BD_WORK_ORDER_TOBE_RECEIVED_CREATE = "PROCESS:BD:WORK:ORDER:TOBE_RECEIVED:CREATE:%d:%d";
    /**
     * 工单配置化-待接诊BD工单完成
     */
    public static final String PROCESS_BD_WORK_ORDER_TOBE_RECEIVED_COMPLETE = "PROCESS:BD:WORK:ORDER:TOBE_RECEIVED:COMPLETE:%d:%d";
    /**
     * 工单配置化-待接诊BD工单失效
     */
    public static final String PROCESS_BD_WORK_ORDER_TOBE_RECEIVED_INVALID = "PROCESS:BD:WORK:ORDER:TOBE_RECEIVED:INVALID:%d:%d";
    /**
     * 工单配置化-待接诊BD工单过期
     */
    public static final String PROCESS_BD_WORK_ORDER_TOBE_RECEIVED_EXPIRE = "PROCESS:BD:WORK:ORDER:TOBE_RECEIVED:EXPIRE:%d:%d";
    /**
     * 工单配置化-编辑加锁
     */
    public static final String WORK_ORDER_PROCESS_EDIT_LOCK = "WORK:ORDER:PROCESS:EDIT_LOCK:%d:%d";


    /**
     * 合作医院随访问卷，同一患者当天缓存
     */
    public static final String HOSPITAL_FOLLOWUP_SCALE_REMINDER = "HOSPITAL_FOLLOWUP_SCALE_REMINDER:%d";

    /**
     * 处方签名重试
     * 父实例SN
     */
    public static final String RECOMMEND_SIGN_RETRY_LOCK = "RECOMMEND:SIGN_RETRY:%s";

    /**
     * 用药建议完善信息后签署文件
     * 用药建议ID
     */
    public static final String MEDICATION_ADVICE_SAVE_SIGN_LINK = "RECOMMEND:MEDICATION_ADVICE_SAVE_SIGN_LINK:%s:%s";

    /**
     * 预病历短信幂等
     */
    public static final String ADVANCE_MEDICAL_RECORD_SMS_PAYMENT_LINK = "RECOMMEND:ADVANCE_MEDICAL_RECORD_SMS_PAYMENT_LINK:%s:%s";

    /**
     * 用药建议—完善信息更新患者、复诊信息幂等
     */
    public static final String UPDATE_REVISITINFO_AND_PATIENTINFO = "CURE:UPDATE:ADVICE_INFO:%s";

    /**
     * 治疗方案关联的唯一推荐方（存关联关系）
     */
    public static final String SAVE_TREATMENT_AND_COMBINATION_SN = "RECOMMEND:TREATMENT_AND_COMBINATION_SN:%s";

    /**
     * 职业女性触达短信发放
     */
    public static final String ACTIVITY_WOMEN_REACH_MSG_SEND_LOCK = "USER:ACTIVITY_WOMEN_REACH_MSG_SEND_LOCK:%s:%s";

    public static String getSaveTreatmentAndCombinationSn(String parentInstanceSn) {
        return String.format(SAVE_TREATMENT_AND_COMBINATION_SN, parentInstanceSn);
    }

    /**
     * 处理患者待办幂等
     */
    public static final String HANDLE_PATIENT_BACKLOG = "PATIENT:HANDLE:BACKLOG:%s:%s";

    public static String getHandlePatientBacklog(Integer backlogType, String backlogBusinessId) {
        return String.format(HANDLE_PATIENT_BACKLOG, backlogType, backlogBusinessId);
    }

    /**
     * 完成电话咨询待办，幂等
     */
    public static final String COMPLETE_PHONE_CONSULT_BACKLOG = "COMPLETE:PHONE:CONSULT:BACKLOG:%s";
    public static String getCompletePhoneConsultBacklog(String consultId) {
        return String.format(COMPLETE_PHONE_CONSULT_BACKLOG, consultId);
    }

    public static String getUpdateRevisitinfoAndPatientinfo(String prescriptionSn) {
        return String.format(UPDATE_REVISITINFO_AND_PATIENTINFO, prescriptionSn);
    }

    public static String getAdvanceMedicalRecordSmsPaymentLink(String phone, String prescriptionSn) {
        return String.format(ADVANCE_MEDICAL_RECORD_SMS_PAYMENT_LINK, phone, prescriptionSn);
    }

    public static String getMedicationAdviceSaveSignLink(Long advanceMedicationId, Long recomId) {
        return String.format(MEDICATION_ADVICE_SAVE_SIGN_LINK, advanceMedicationId, recomId);
    }

    public static String getCheckPatientHassendMsgPrefixKey(Long ucPatientId, Long ucDoctorId) {
        return String.format(CHECK_PATIENT_HASSEND_MSG_PREFIX, ucPatientId, ucDoctorId);
    }

    public static String genMedicationCyclePlanOnline(Long recomId) {
        return String.format(MEDICATION_CYCLE_PLAN_ONLINE, recomId);
    }

    public static String getMsgReadNotifyPrefixKey(Long msgId) {
        return String.format(MSG_READ_NOTIFY_PREFIX, msgId);
    }

    public static String getCacheSinforSmsMsgPrefix(String smsId) {
        return String.format(CACHE_SINFOR_SMS_MSG_PREFIX, smsId);
    }

    /**
     * 父子任务处理设置缓存
     */
    public static String getAdSubTaskRecordHandle(Long id) {
        return String.format(AD_SUB_TASK_RECORD_HANDLE, id);
    }

    /**
     * 问诊服务费设置缓存
     */
    public static String genRecommendCureFreeAdd(Long id) {
        return String.format(RECOMMEND_CURE_FREE_ADD, id);
    }


    /**
     * 患者需方48小时内新增处方
     */
    public static String genWorkOrderPerformanceLockCOMBINATION_PRESCRIPTION_PARAM(Long workId) {
        return String.format(WORK_ORDER_PERFORMANCE_LOCK, workId);
    }


    /**
     * 患者需方48小时内新增处方
     */
    public static String genNewRecommendRequireRecommendWorkOrder(Long ucPatientId, Long ucDoctorId) {
        return String.format(NEW_RECOMMEND_REQUIRE_RECOMMEND_WORK_ORDER, ucPatientId, ucDoctorId);
    }


    /**
     * 工单生成后相关数据缓存，用于各种工大失效判断 (IM消息)
     */
    public static String genIMCommonWorkOrderPool(Long ucPatientId, Long ucDoctorId) {
        return String.format(IM_COMMON_WORK_ORDER_POOL, ucPatientId, ucDoctorId);
    }


    /**
     * 工单生成后相关数据缓存，用于IM消息撤回
     */
    public static String genIMRevocationCommonWorkOrderPool(String assistantPatientGroupId) {
        return String.format(IM_COMMON_REVOCATION_WORK_ORDER_POOL, assistantPatientGroupId);
    }

    /**
     * 工单生成后相关数据缓存，用于各种工大失效判断 (虚拟电话)
     */
    public static String genTcccommonWorkOrderPool(Long ucPatientId) {
        return String.format(TCCC_COMMON_WORK_ORDER_POOL, ucPatientId);
    }

    /**
     * 定时任务补偿处理
     *
     * @return
     */
    public static String genBatchSendMsgJob() {
        return BATCH_SEND_MSG_JOB;
    }

    /**
     * 上传优秀案例锁
     *
     * @param ucUserId
     * @return
     */
    public static String genUploadAndSaveExcellentCase(Long ucUserId) {
        return String.format(SAVE_EXCELLENT_CASE, ucUserId);
    }

    /**
     * 群发锁
     *
     * @param emUserId
     * @return
     */
    public static String genBatchSendMsgBd(String emUserId) {
        return String.format(BATCH_SEND_MSG_BD, emUserId);
    }


    /**
     * 添加群成员redis锁
     *
     * @param groupId
     * @param ucUserId
     * @param identityType
     * @return
     */
    public static String genAddGroupMember(String groupId, Long ucUserId, Integer identityType) {
        return String.format(ADD_GROUP_MEMBER, groupId, ucUserId, identityType);
    }

    /**
     * BD点击复诊提醒日程关联的处方
     */
    public static String genAdAssistantReminderCreate(String businessId) {
        return String.format(AD_ASSISTANT_REMINDER_CREATE, businessId);
    }

    /**
     * 添加群成员redis锁
     *
     * @param groupId
     * @param ucUserId
     * @param identityType
     * @return
     */
    public static String genRemoveGroupMember(String groupId, Long ucUserId, Integer identityType) {
        return String.format(REMOVE_GROUP_MEMBER, groupId, ucUserId, identityType);
    }

    /**
     * 线下预约挂号状态变更
     *
     * @param reverseId
     * @return
     */
    public static String genCureReserveChangeKey(Long reverseId) {
        return String.format(CURE_RESERVE_CHANGE, reverseId);
    }

    /**
     * 获取问诊redis中的key
     *
     * @param doctorId  医生id
     * @param patientId 患者id
     * @return
     */
    public static String genConsultKey(Long doctorId, Long patientId) {
        return String.format(CONSULT_EXIST_PREFIX, doctorId, patientId);
    }

    /**
     * 获取问诊redis中的key
     *
     * @param ucDoctorId  医生uc_id
     * @param ucPatientId 患者uc_id
     * @param consultType 问诊类型
     * @return
     */
    public static String genNewConsultKey(Long ucDoctorId, Long ucPatientId, Integer consultType) {
        return String.format(NEW_CONSULT_EXIST_PREFIX, ucDoctorId, ucPatientId, consultType);
    }

    /**
     * 问诊开始防重复生成锁 key 【患者发起问诊】
     *
     * @param doctorId  医生ucId
     * @param patientId 患者ucId
     * @return
     */
    public static String genConsultPatientStartKey(Long doctorId, Long patientId) {
        return String.format(PATIENT_CONSULT_START, doctorId, patientId);
    }

    /**
     * 问诊开始防重复生成锁 key 【医生发起问诊】
     *
     * @param doctorId  医生ucId
     * @param patientId 患者ucId
     * @return
     */
    public static String genConsultDoctorStartKey(Long doctorId, Long patientId) {
        return String.format(DOCTOR_CONSULT_START, doctorId, patientId);
    }

    /**
     * 问诊开始防重复生成锁 key 【患者发起问诊】
     *
     * @param doctorId  医生ucId
     * @param patientId 患者ucId
     * @return
     */
    public static String genConsultStartKey(Long doctorId, Long patientId) {
        return String.format(CONSULT_START, doctorId, patientId);
    }

    public static String genReduceConsultTimesKey(Long consultId) {
        return String.format(REDUCE_CONSULT_TIMES, consultId);
    }

    public static String genCacheConsultTimesKey(Long consultId) {
        return String.format(CACHE_CONSULT_TIMES, consultId);
    }

    /**
     * 防重复提交 key 【患者发起问诊】
     *
     * @param doctorId  医生ucId
     * @param patientId 患者ucId
     * @return
     */
    public static String genConsultStartKeyDuplicate(Long doctorId, Long patientId) {
        return String.format(CONSULT_START_DUPLICATE, doctorId, patientId);
    }

    /**
     * 获取开启关闭医助redis中的key
     *
     * @param doctorId    医生id
     * @param assistantId 患者id
     * @param on          开启 or 关闭
     * @return
     */
    public static String genAssistantSwitchKey(boolean on, Long doctorId, Long assistantId) {
        return String.format(IM_ASSISTANT_SWITCH_PREFIX, on ? "ON" : "OFF", doctorId, assistantId);
    }

    public static String genAssistantSwitchPrivateGroupKey(boolean on, Long doctorId, Long assistantId) {
        return String.format(IM_ASSISTANT_SWITCH_PRIVATE_GROUP_PREFIX, on ? "ON" : "OFF", doctorId, assistantId);
    }

    /**
     * 获取开启关闭医助redis中的key
     *
     * @param doctorId    医生id
     * @param assistantId 患者id
     * @return
     */
    public static String genAssistantDealingKey(Long doctorId, Long assistantId) {
        return String.format(IM_ASSISTANT_SWITCH_PREFIX, "DEALING", doctorId, assistantId);
    }

    /**
     * 医助私聊患者
     *
     * @param ucPatientId 患者id
     * @return
     */
    public static String genWorkOrderPatientDaKey(Long ucPatientId) {
        return String.format(WORK_ORDER_PATIENT_DA, ucPatientId);
    }

    /**
     * 立即处理
     *
     * @param groupId 群组id
     * @return
     */
    public static String genWorkOrderDoctorPatientKey(String groupId) {
        return String.format(WORK_ORDER_DOCTOR_PATIENT, groupId);
    }

    /**
     * cms 标签定时任务 防重复执行key获取: CMS:JOB:LABEL:表名
     *
     * @param tableName 表名
     * @return
     */
    public static String genCmsJobLabelKey(String tableName) {
        return String.format(CMS_JOB_LABEL_TABLE_NAME, tableName);
    }

    /**
     * recommend 线下处方上传 防重复执行key获取: RECOMMEND:OFFLINE:SUBMIT:医生id:患者id
     *
     * @param ucDoctorId 医生id
     * @param patientId  患者id
     * @return
     */
    public static String genRcomOfflineSubmitKey(Long ucDoctorId, Long patientId) {
        return String.format(RECOM_OFFLINE_SUBMIT_UCDOCTORID_PATIENTID, ucDoctorId, patientId);
    }

    /**
     * 创建私聊群
     *
     * @param ucPatientId
     * @param ucDoctorId
     * @return
     */
    public static String genCreatePrivateGroupKey(Long ucPatientId, Long ucDoctorId) {
        return String.format(IM_CREATE_PRIVATE_GROUP, ucPatientId, ucDoctorId);
    }

    /**
     * 防止bd重复群发信息 key 【销售群发消息】
     * @param businessId 销售id
     * @param num 批次
     * @return
     */
    /*public static String genBatchSendMsgKey(Long businessId, Integer num) {
        return String.format(BATCH_SEND_MSG, businessId, num);
    }*/

    /**
     * 校验bd重复群发信息 key 【销售群发消息】
     * @param businessId 销售id
     * @return
     */
    /*public static String checkBatchSendMsgKey(Long businessId) {
        return String.format(CHECK_BATCH_SEND_MSG, businessId);
    }*/

    /**
     * 校验bd重复群发信息 key 【防止重复请求】
     *
     * @param businessId 销售id
     * @return
     */
    public static String checkNotRepeatBatchSendMsgKey(Long businessId) {
        return String.format(NOT_REPEAT_BATCH_SEND_MSG, businessId);
    }

    /**
     * 校验bd重复群发信息 key 【防止重复消费】
     * @param messageId 消息id
     * @return
     */
    /*public static String checkConsumerBatchSendMsgKey(String messageId) {
        return String.format(CONSUMER_BATCH_SEND_MSG, messageId);
    }*/

    /**
     * 48小时复诊预约时间处理
     *
     * @param ucDoctorId
     * @param ucPatientId
     * @return
     */
    public static String reserveDate48hKey(Long ucDoctorId, Long ucPatientId) {
        return String.format(RESERVE_DATE_48H, ucDoctorId, ucPatientId);
    }

    /**
     * 患者发送私聊信息时，生成群组-时间戳 k-v
     *
     * @param groupId
     * @return
     */
    public static String genPrivateChatPatientSendMsgKey(String groupId) {
        return String.format(PRIVATE_CHAT_PATIENT_SEND_MSG, groupId);
    }

    /**
     * 患者私聊工单今日是否创建
     *
     * @param
     * @return
     */
    public static String genPrivateChatPatientHasCreateMsgKey(Long ucPatientId, Long ucDoctorId) {
        return String.format(PRIVATE_CHAT_PATIENT_HAS_CREATE_MSG, ucPatientId, ucDoctorId);
    }

    /**
     * 患者私聊工单分布式锁
     *
     * @param
     * @return
     */
    public static String genPrivateChatPatientSendMsgLockKey(Long ucPatientId, Long ucDoctorId) {
        return String.format(PRIVATE_CHAT_PATIENT_SEND_MSG_LOCK, ucPatientId, ucDoctorId);
    }

    /**
     * 患者私聊工单bd工单生成分布式锁
     *
     * @param
     * @return
     */
    public static String genPrivateChatPatientDelayRedisLockKey(Long ucPatientId, Long ucDoctorId) {
        return String.format(PRIVATE_CHAT_PATIENT_DELAY_REDIS_LOCK, ucPatientId, ucDoctorId);
    }

    /**
     * 患者私聊工单直接生成健管工单生成分布式锁
     *
     * @param
     * @return
     */
    public static String genPrivateChatPatientRightNowRedisLockKey(Long ucPatientId, Long ucDoctorId) {
        return String.format(PRIVATE_CHAT_PATIENT_RIGHT_NOW_REDIS_LOCK, ucPatientId, ucDoctorId);
    }

    /**
     * 患者私聊工单该患者是否有待分配、待处理、处理中的工单
     *
     * @param
     * @return
     */
    public static String genPrivateChatPatientHasWorkOrderMsgKey(Long ucPatientId, Long ucDoctorId) {
        return String.format(PRIVATE_CHAT_PATIENT_HAS_WORK_ORDER_MSG, ucPatientId, ucDoctorId);
    }

    /**
     * 医生发送私聊信息时，生成群组-时间戳 k-v
     *
     * @param groupId
     * @return
     */
    public static String genPrivateChatDoctorSendMsgKey(String groupId) {
        return String.format(PRIVATE_CHAT_DOCTOR_SEND_MSG, groupId);
    }

    public static String genAdScheduleUnReadCount(Long bdUcUserId) {
        return String.format(AD_SCHEDULE_UN_READ_COUNT, bdUcUserId);
    }

    public static String genAdBookDoctor(String erpId) {
        return String.format(BOOK_DOCTOR_BY, erpId);
    }

    public static String genWorkOrderToBeReceived(Long ucPatientId, Long ucDoctorId) {
        return String.format(WORK_ORDER_TOBE_RECEIVED, ucPatientId, ucDoctorId);
    }

    public static String genWorkOrderReminder(Long ucPatientId, Long ucDoctorId) {
        return String.format(WORK_ORDER_REMINDER, ucPatientId, ucDoctorId);
    }

    public static String genSatisfactionEvaluationGroupKey(String groupId) {
        return String.format(SATISFACTION_EVALUATION_GROUP, groupId);
    }

    public static String genSatisfactionEvaluationRedisLockKey(Long evaluateId) {
        return String.format(SATISFACTION_EVALUATION_REDIS_LOCK, evaluateId);
    }

    public static String genFinishWorkOrderKey(Long workOrderId, Long ucUserId) {
        return String.format(FINISH_WORK_ORDER, workOrderId, ucUserId);
    }

    public static String genPerformanceWorkOrderKey(Long workOrderId) {
        return String.format(PERFORMANCE_WORK_ORDER, workOrderId);
    }

    public static String genDoctorAssistantLogOutKey(Long ucUserId) {
        return String.format(DOCTORASSISTANT_LOG_OUT, ucUserId);
    }

    public static String genDoctorAssistantEffectiveTokenKey(Long ucUserId) {
        return String.format(DOCTORASSISTANT_EFFECTIVE_TOKEN, ucUserId);
    }

    public static String genImTimeSliceSendMsgKey(String dateTimeSliceStr) {
        return String.format(IM_TIME_SLICE_SEND_MSG, dateTimeSliceStr);
    }

    public static String genDoctorActivityJoinGroupKey(Long patientId) {
        return String.format(DOCTOR_ACTIVITY_JOIN_GROUP, patientId);
    }

    public static String genDoctorActivityExitGroupKey(Long patientId) {
        return String.format(DOCTOR_ACTIVITY_EXIT_GROUP, patientId);
    }

    /**
     * 团队医生问诊次数key，格式年月日+团队id+医生用户中心id
     *
     * @param teamId
     * @param ucDoctorId
     * @return
     */
    public static String genTeamDoctorConsultCountKey(Long teamId, Long ucDoctorId) {
        return String.format(TEAM_DOCTOR_CONSULT_COUNT, LocalDate.now().format(DateTimeFormatter.ofPattern(DateUtil.DATE_FORMAT)), teamId, ucDoctorId);
    }

    /**
     * 上传修改预线下病历key
     *
     * @param ucDoctorId
     * @param ucPatientId
     * @return
     */
    public static String genEmrUploadPreOffLineKey(Long ucDoctorId, Long ucPatientId) {
        return String.format(EMR_UPLOAD_PREOFFLINE, ucDoctorId, ucPatientId);
    }

    /**
     * 医生发送医嘱提醒，同一预约单防止多次发送
     *
     * @param cureReserveId
     * @return
     */
    public static String genDoctorSendCureReverseAdviceKey(Long cureReserveId) {
        return String.format(DOCTOR_SEND_CURE_REVERSE_ADVICE, cureReserveId);
    }

    /**
     * 预约单待开方/已完成状态，同一预约单防止多次发送生成工单事件
     *
     * @param cureReserveId
     * @return
     */
    public static String genCureReserveGenerateMedicalrecordWorkorderKey(Long cureReserveId) {
        return String.format(CURE_RESERVE_GENERATE_MEDICALRECORD_WORKORDER, cureReserveId);
    }

    /**
     * 预约单核销或生成有效工单，同一预约单核销防止多次生成工单
     *
     * @param ucDoctorId
     * @param ucPatientId
     * @param sourceBusinessId
     * @return
     */
    public static String genCureReserveCancelKey(Long ucDoctorId, Long ucPatientId, String sourceBusinessId) {
        return String.format(CURE_RESERVE_CANCEL_LOCK, ucDoctorId, ucPatientId, sourceBusinessId);
    }

    /**
     * 用药计划处理key（医患维度）
     *
     * @param ucDoctorId
     * @param ucPatientId
     * @return
     */
    public static String genRecomMedicationScheduleRelation(Long ucDoctorId, Long ucPatientId) {
        return String.format(RECOM_MEDICATION_SCHEDULE_RELATION, ucDoctorId, ucPatientId);
    }

    /**
     * 医生助手连续未处理工单次数处理key
     *
     * @param erpId
     * @return
     */
    public static String genDoctorAssistantUntreatedTimesKey(String erpId) {
        return String.format(DOCTOR_ASSISTANT_UNTREATED_TIMES, erpId);
    }

    /**
     * 医生助手连续未处理工单次数处理key
     *
     * @param ucUserId
     * @param noonFlag 1-上午，2-下午
     * @return
     */
    public static String genDoctorAssistantWarningTipKey(Long ucUserId, Integer noonFlag) {
        return String.format(DOCTOR_ASSISTANT_WARNING_TIP, ucUserId, noonFlag);
    }

    /**
     * 医生助手待分配工单公共列表key
     *
     * @return
     */
    public static String genDoctorAssistantWaitingForAllotPoolKey() {
        return String.format(DOCTOR_ASSISTANT_WAITING_FOR_ALLOT_POOL);
    }


    /**
     * 医生助手待分配工单列表key
     *
     * @param erpId
     * @return
     */
    public static String genDoctorAssistantWaitingForAllotKey(String erpId) {
        return String.format(DOCTOR_ASSISTANT_WAITING_FOR_ALLOT, erpId);
    }

    /**
     * 医生助手待分配缓存池中的一条工单key
     *
     * @param erpId
     * @return
     */
    public static String genDoctorAssistantAllotOneWorkOrderKey(String erpId) {
        return String.format(DOCTOR_ASSISTANT_ALLOT_ONE_WORK_ORDER, erpId);
    }

    /**
     * 预警提醒防重复插入key
     *
     * @param message
     * @return
     */
    public static String genDoctorAssistantWarningMsgKey(String message) {
        return String.format(DOCTOR_ASSISTANT_WARNING_MSG, message);
    }

    /**
     * 工单状态修改key
     *
     * @param workOrderId
     * @return
     */
    public static String genDoctorAssistantWorkOrderStatusChangeKey(Long workOrderId) {
        return String.format(DOCTOR_ASSISTANT_WORK_ORDER_STATUS_CHANGE, workOrderId);
    }


    /**
     * 联合处方参缓存key
     */
    public static String genCombinationPrescriptionParam(String recommendPreSn, String instanceSn, String prescriptionSn) {
        return String.format(COMBINATION_PRESCRIPTION_PARAM, recommendPreSn, instanceSn, prescriptionSn);
    }

    /**
     * 联合处方协定方参缓存key
     */
    public static String genCombinationPrescriptionAgreementParam(String parentInstanceSn) {
        return String.format(COMBINATION_PRESCRIPTION_AGREEMENT_PARAM, parentInstanceSn);
    }


    /**
     * 联合处方健康用品参缓存key
     */
    public static String genCombinationPrescriptionHealthProductParam(String parentInstanceSn) {
        return String.format(COMBINATION_PRESCRIPTION_HEALTH_PRODUCT_PARAM, parentInstanceSn);
    }

    /**
     * 联合处方推荐套餐参缓存key
     */
    public static String genCombinationPrescriptionRecomPrescriptionParam(String parentInstanceSn) {
        return String.format(COMBINATION_PRESCRIPTION_RECOM_PRESCRIPTION_PARAM, parentInstanceSn);
    }


    /**
     * 联合处方发送key
     */
    public static String genCombinationPrescriptionSend(String instanceSn) {
        return String.format(COMBINATION_PRESCRIPTION_SEND, instanceSn);
    }

    public static String genBdPriceChangeRemindKey(String erpId, String prescriptionSn, String objectId) {
        if (StrUtil.isEmpty(objectId)) {
            return String.format(AD_ASSISTANT_PRESCRIPTION_PRICE_CHANGE_REMINDER, erpId, prescriptionSn);
        } else {
            return String.format(AD_ASSISTANT_PRESCRIPTION_PRICE_CHANGE_REMINDER_DETAIL, erpId, prescriptionSn, objectId);
        }
    }

    /**
     * 私聊工单群聊消息标记key
     *
     * @param ucUserIdStr
     * @return
     */
    public static String genDoctorAssistantWorkOrderPrivatechatFlagKey(String ucUserIdStr) {
        return String.format(DOCTOR_ASSISTANT_WORK_ORDER_PRIVATECHAT_FLAG, ucUserIdStr);
    }


    /**
     * 处方暂存数据
     *
     * @param ucUserId
     * @param prescriptionSn
     * @return
     */
    public static String genPrescriptionTempStorageKey(Long ucUserId, String prescriptionSn) {
        return String.format(PRESCRIPTION_TEMP_STORAGE, ucUserId, prescriptionSn);
    }

    /**
     * 有效扫码存储
     */
    public static String genSaveEffectiveScanCodeKey(Long ucDoctorId, Long ucPatientId) {
        return String.format(SAVE_EFFECTIVE_SCAN_CODE, ucDoctorId, ucPatientId);
    }

    public static String genEffectiveScanCodeGenerateKey(Long ucDoctorId, Long ucPatientId) {
        return String.format(EFFECTIVE_SCAN_CODE_GENERATE, ucDoctorId, ucPatientId);
    }

    public static String genCreateDoctorDaGroupKey(Long ucDoctorId, Long daUcUserId, Integer daUserType) {
        String daKey = String.format("%d-%d", Optional.ofNullable(daUcUserId).orElse(0L), Optional.ofNullable(daUserType).orElse(0));
        return String.format(IM_CREATE_DOCTOR_DA_GROUP, ucDoctorId, daKey);
    }

    public static String genReminderFollowUpVisitsToPatient(Long ucPatientId, Long ucDoctorId) {
        return String.format(REMINDER_FOLLOW_UP_VISITS_TO_PATIENT, ucPatientId, ucDoctorId);
    }

    public static String genCheckRepeatBatchSendMsgKey(String requestSerialNum) {
        return String.format(CONSUMER_BATCH_SEND_MSG, requestSerialNum);
    }

    public static String genImMsgReadKey(String msgId) {
        return String.format(IM_MSG_READ, msgId);
    }

    /**
     * date
     *
     * @param ucDoctorId
     * @param yyyyMMddDate
     * @return
     */
    public static String genSubTaskDoctorConfirmSynKey(String ucDoctorId, String yyyyMMddDate) {
        return String.format(SUB_TASK_DOCTOR_CONFIRM_SYN, ucDoctorId, yyyyMMddDate);
    }

    public static String getNewFollowUpCardSendLockKey(Long followUpPlanCardId) {
        return String.format(NEW_FOLLOW_UP_CARD_SEND_LOCK, followUpPlanCardId);
    }

    public static String getHandleNewFollowUpCardSendLockKey(Long followUpPlanCardId) {
        return String.format(HANDLE_NEW_FOLLOW_UP_CARD_SEND_LOCK, followUpPlanCardId);
    }

    public static String getCureWriteOffAndCancelCurrentKey(Long ucPatientId, Long ucDoctorId, String dateNow) {
        return String.format(CURE_WRITE_OFF_AND_CANCEL_CURRENT, ucPatientId, ucDoctorId, dateNow);
    }

    public static String getCureWriteOffAndCancelLockKey(Long ucPatientId, Long ucDoctorId) {
        return String.format(CURE_WRITE_OFF_AND_CANCEL_LOCK, ucPatientId, ucDoctorId);
    }

    public static String getCureConfirmSaveReserveLockKey(Long ucPatientId, Long ucDoctorId) {
        return String.format(CURE_CONFIRM_SAVE_RESERVE_LOCK, ucPatientId, ucDoctorId);
    }

    /**
     * 发放疗效跟踪卡片正在处理中，增加分布式锁key
     */
    public static String getSendNewFollowUpPlanCardPartitionLockKey(Long sendPartitionNum) {
        return String.format(SEND_NEW_FOLLOW_UP_PLAN_CARD_PARTITION_LOCK, sendPartitionNum);
    }

    /**
     * 复诊提醒工单创建，增加分布式锁key
     */
    public static String getSendNewFollowUpReminderTomorrowPartitionLockKey(Long sendPartitionNum) {
        return String.format(SEND_NEW_FOLLOW_UP_REMINDER_TOMORROW_PARTITION_LOCK, sendPartitionNum);
    }

    /**
     * 开启全病程周期,缓存key
     */
    public static String getStartDiseaseCourseCycleKey(String parentInstanceRelationSn) {
        return String.format(START_DISEASE_COURSE_CYCLE_LOCK, parentInstanceRelationSn);
    }

    /**
     * 处理全病程周期,缓存key
     */
    public static String disposeDiseaseCourseCycleLock(String lockKey) {
        return String.format(DISPOSE_DISEASE_COURSE_CYCLE_LOCK, lockKey);
    }

    /**
     * 发起售后-失效疗效跟踪/反馈工单 缓存key
     */
    public static String postSaleOrderCurativeEffectInvalidEventKey(String orderSn) {
        return String.format(POSTSALE_CURATIVEEFFECT_INVALID_KEY, orderSn);
    }

    /**
     * 复诊预约公众号提醒,缓存key
     */
    public static String getCureSendOfficialAccountKey(Long reserveId) {
        return String.format(CURE_SEND_OFFICIAL_ACCOUNT_KEY, reserveId);
    }

    /**
     * 疗效跟踪工单生成-缓存key
     */
    public static String getEffectTrackingOrderGenerationLockKey(Long followUpPlanCardId) {
        return String.format(EFFECTTRACKING_ORDER_GENERATION_KEY, followUpPlanCardId);
    }

    /**
     * 需求跟踪预生成创建，增加分布式锁key
     */
    public static String getPreGeneratedRequireFollowLockKey(String dateTime) {
        return String.format(PRE_GENERATED_REQUIRE_FOLLOW_LOCK, dateTime);
    }

    /**
     * 需求跟踪实际生成创建，增加分布式锁key
     */
    public static String getCreateGeneratedRequireFollowLockKey(String dateTime) {
        return String.format(CREATE_GENERATED_REQUIRE_FOLLOW_LOCK, dateTime);
    }

    /**
     * 创建需求跟踪消息事件正在处理中，增加分布式锁key
     */
    public static String getSendRequireFollowPartitionLockKey(Long sendPartitionNum) {
        return String.format(SEND_REQUIRE_FOLLOW_PARTITION_LOCK, sendPartitionNum);
    }

    public static String genSavePreInstanceServicePolicyLock(String prescriptionSn) {
        return String.format(SAVE_PRESCRIPTION_INSTANCE_SERVICE_POLICY_LOCK, prescriptionSn);
    }

    /**
     * 联合处方sku价格计算sku
     *
     * @param prescriptionSn
     * @return
     */
    public static String genPrescriptionSkuPriceCalculationKey(String prescriptionSn) {
        return String.format(PRESCRIPTION_SKU_PRICE_CALCULATION, prescriptionSn);
    }

    public static String genPatientConsultRecommendDoctorLock(Long ucPatientId) {
        return String.format(PATIENT_CONSULT_RECOMMEND_DOCTOR, ucPatientId);
    }

    public static String genSendGnqScaleResultMsgLock(Integer groupType, Long ucPatientId, Long ucDoctorId) {
        return String.format(SEND_GNQ_SCALE_RESULT_MSG, groupType, ucPatientId, ucDoctorId);
    }

    public static String genInitScaleRecordEntityLock(Long scaleId, Long ucPatientId) {
        return String.format(INIT_SCALE_RECORD_ENTITY, scaleId, ucPatientId);
    }

    public static String genJoinProjectInitScaleRecordEntityLock(Long scaleId, Long ucPatientId) {
        return String.format(JOIN_PROJECT_INIT_SCALE_RECORD_ENTITY, scaleId, ucPatientId);
    }

    public static String genInitSendGnqMsgImCardEntityLock(Long scaleResultId, Long ucPatientId, Long ucDoctorId) {
        return String.format(INIT_SEND_GNQ_MSG_IM_CARD_ENTITY, scaleResultId, ucPatientId, ucDoctorId);
    }

    public static String genCreateUnderConsultationWaitForReplyBacklogRedisLockKey(Long ucPatientId, Long ucDoctorId) {
        return String.format(CREATE_UNDERCONSULTATIONWAITFORREPLY_BACKLOG_REDIS_LOCK, ucPatientId, ucDoctorId);
    }

    public static String genLoopCompleteUnderConsultationWaitForReplyBacklogCountLimitRedisLockKey(Long msgId) {
        return String.format(LOOP_COMPLETE_UNDERCONSULTATIONWAITFORREPLY_BACKLOG_COUNT_LIMIT_REDIS_LOCK, msgId);
    }

    public static String genPushBacklogGeTuiNoticeRedisLockKey(Long ucDoctorId) {
        return String.format(PUSH_BACKLOG_GETUI_NOTICE_REDIS_LOCK, ucDoctorId);
    }

    public static String genCreateUnderConsultationWaitForReplyBacklogRedisCacheKey(Long ucDoctorId, Long msgId) {
        return String.format(CREATE_UNDERCONSULTATIONWAITFORREPLY_BACKLOG_REDIS_CACHE_KEY, ucDoctorId, msgId);
    }


    /**
     * 合作医院随访任务工单生成创建，增加分布式锁
     */
    public static String getHospitalFollowupWorkOrderCreateLockKey(String dateTime) {
        return String.format(HOSPITAL_FOLLOWUP_WORK_ORDER_CREATE_LOCK, dateTime);
    }

    /**
     * 合作医院随访问卷，同一患者当天缓存
     */
    public static String getHospitalFollowupScaleReminderLockKey(Long patientId) {
        return String.format(HOSPITAL_FOLLOWUP_SCALE_REMINDER, patientId);
    }

    /**
     * 女性协会-触达项目发放消息，增加分布式锁
     */
    public static String getDealSendWomenReachMsgLockKey(Long scaleId) {
        return String.format(DEAL_SEND_WOMEN_REACH_MSG, scaleId);
    }


    // ------------------- 工单配置化redis -------------------
    public static String genProcessWorkOrderToBeReceivedCreate(Long ucPatientId, Long ucDoctorId) {
        return String.format(PROCESS_BD_WORK_ORDER_TOBE_RECEIVED_CREATE, ucPatientId, ucDoctorId);
    }

    public static String genProcessWorkOrderToBeReceivedComplete(Long ucPatientId, Long ucDoctorId) {
        return String.format(PROCESS_BD_WORK_ORDER_TOBE_RECEIVED_COMPLETE, ucPatientId, ucDoctorId);
    }

    public static String genProcessWorkOrderToBeReceivedInvalid(Long ucPatientId, Long ucDoctorId) {
        return String.format(PROCESS_BD_WORK_ORDER_TOBE_RECEIVED_INVALID, ucPatientId, ucDoctorId);
    }

    public static String genProcessWorkOrderToBeReceivedExpire(Long ucPatientId, Long ucDoctorId) {
        return String.format(PROCESS_BD_WORK_ORDER_TOBE_RECEIVED_EXPIRE, ucPatientId, ucDoctorId);
    }

    public static String genProcessWorkOrderEditLock(Long ucUserId, Integer businessType) {
        return String.format(WORK_ORDER_PROCESS_EDIT_LOCK, ucUserId, businessType);
    }

    public static String genCreatHistoryDiagnosisLock(String parentSn) {
        return String.format(CREATE_HISTORY_DIAGNOSIS_LOCK, parentSn);
    }

    public static String getBacklogDoctorConsultLock(Long scaleRecordId) {
        return String.format(BACKLOG_DOCTOR_CONSULT_LOCK, scaleRecordId);
    }

    public static String genRecommendSignRetryLockLock(String parentSn) {
        return String.format(RECOMMEND_SIGN_RETRY_LOCK, parentSn);
    }

    public static String genUpdateAmrRelationPrescriptionStateLock(String prescriptionSn) {
        return String.format(UPDATE_AMR_RELATION_PRESCRIPTION_STATE_LOCK, prescriptionSn);
    }

    public static String genSavePrescriptionAuditParamCacheKey(String prescriptionSn) {
        return String.format(SAVE_PRESCRIPTION_AUDIT_PARAM_CACHE, prescriptionSn);
    }

    public static String genImGroupSimpleInfoCacheKey(String groupId) {
        return String.format(IM_GROUP_SIMPLE_INFO_CACHE, groupId);
    }

    public static String genImGroupPreWaitBuyAiAgentSwitchKey(String groupId) {
        return String.format(IM_GROUP_PRE_WAIT_BUY_AI_AGENT_SWITCH, groupId);
    }

    public static String genImGroupLastMsgCacheKey(String groupId) {
        return String.format(IM_GROUP_PATIENT_LAST_MSG_CACHE, groupId);
    }

    public static String updatePatientBaseInfoCacheKey(String prescriptionSn) {
        return String.format(SAVE_PRESCRIPTION_AUDIT_PARAM_CACHE, prescriptionSn);
    }

    public static String putDiagnosisByDoctorIdCacheKey(Long doctorId) {
        return String.format(PUT_DIAGNOSIS_BY_DOCTOR_ID_CACHE_KEY, doctorId);
    }

    public static String genActivityWomenReachMsgSendKey(String scaleId, String phone) {
        return String.format(ACTIVITY_WOMEN_REACH_MSG_SEND_LOCK, scaleId, phone);
    }

    public static String buildConsultFeeConfigCacheKey(Long ucDoctorId, Long ucPatientId) {
        return String.format(SET_DOCTOR_PATIENT_CONSULT_FEE_CACHE_KEY, ucDoctorId, ucPatientId);
    }

    /**
     *医患id场景码业务码存取消息id
     */
    public static String genAiAgentMsgKey(Long ucDoctorId, Long ucPatientId, String sceneCode, String businessId) {
        return String.format(MEDICAL_INFORMATION_SCENARIO_BUSINESS_KEY, ucDoctorId, ucPatientId, sceneCode, businessId);
    }

    /**
     * key msgId
     * value ai场景值
     *
     * @param ucPatientId
     * @param msgId
     * @param sceneCode
     * @return
     */
    public static String genMsgToAiScene(Long ucPatientId, String msgId, String sceneCode) {
        return String.format(MSG_ID_TO_AI_SCENE, ucPatientId, msgId, sceneCode);
    }

    public static String genAiAgentCommonCreateKey(Long ucPatientId, Long ucDoctorId, String sceneCode) {
        return String.format(AI_AGENT_COMMON_CREATE_ENTITY, ucPatientId, ucDoctorId, sceneCode);
    }

    public static String genAiAgentCommonBuyUnConfirmKey(Long ucPatientId, Long ucDoctorId) {
        return String.format(AI_AGENT_COMMON_BUY_UN_CONFIRM_ENTITY, ucPatientId, ucDoctorId);
    }

    public static String genCureRecommendModifyKey(Long cureReserveId) {
        return String.format(CURE_RECOMMEND_MODIFY_RESERVE_ENTITY, cureReserveId);
    }

    public static String genIntentMedicationMsgCache(String msgId) {
        return String.format(INTENT_MEDICATION_MSG_CACHE, msgId);
    }
}
