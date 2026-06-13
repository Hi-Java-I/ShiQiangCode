package cn.strong.letao.work.order.constants;

import cn.strong.common.enums.BaseCode;
import cn.strong.common.enums.ConfigMappingName;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author <a href="mailto:wf2311@163.com">wf2311</a>
 * @since 2022/7/19 16:35.
 */
@Getter
@AllArgsConstructor
@ConfigMappingName("对接任务中心的业务系统类型")
public enum SystemIdEnum implements BaseCode<Long, String> {
    TASK(1L, "任务"),
    SUBSTITUTE_CLASS(2L, "调代课"),
    LETAO_DUTE_WEEK(3L, "值日值周"),
    PARTY_SCHOOL(4L, "党校"),
    LETAO_MEETING(5L, "乐桃会议"),
    OFFICE_DOCUMENT(6L, "公文"),
    LETAO_CALENDAR(7L, "行事历"),
    CLASS_SCHEDULE(8L, "排课"),
    OA(9L, "乐课OA系统"),
    LETAO_INQUIRY_CENTER(10L, "调查问卷"),
    HOMEWORK(11L, "作业"),
    LETAO_ARCHIVE_CENTER(12L, "档案"),
    OPEN_CLASS(13L, "公开课"),
    LETAO_ARCHIVE_CENTER_JSSZDX(14L, "嘉善党校档案"),
    LETAO_TIMETABLE_ADJUST(15L, "乐桃调代课"),
    LEKE_BEIKE_CHECK(16L, "乐课备课检查"),
    PLAN_SUMMARY(17L, "计划与总结系统"),
    LETAO_DUTY(18L, "值日值周V1.1"),
    STRONG_HEALTH_BD_WORKBENCH(19L, "施强健康BD工作台"),
    LEKE_HONOR(20L, "荣誉填报系统"),
    LETAO_ARCHIVE_CENTER_BASE(21L, "教师信息档案管理"),
    LETAO_ANNOUNCEMENT(22L, "公告系统"),
    LETAO_APPOINTMENT_CENTER(23L, "预约管理系统"),
    LETAO_OA(24L, "乐桃OA系统"),
    LETAO_EDU_CENTER(25L, "教育集成平台"),
    CHECK_CENTER(26L, "检查中心"),
    LETAO_STUDENT_ARCHIVE(27L, "学生信息管理"),
    LETAO_STUDENT_ACTIVITY(28L, "学生活动管理"),
    LETAO_REPAIR_CENTER(29L, "报修管理"),
    ERP(30L, "ERP系统"),
    LETAO_DOCUMENT_PRINTING_CENTER(31L, "文印管理"),
    LEKE_COURSE(32L, "乐课课程服务"),
    LETAO_CUSTOM_CENTER(33L, "运维后台"),
    LEKE_LESSON(34L, "乐课空中课堂"),

    LETAO_VISITOR_APPOINTMENT(99L, "访客预约系统"),
    STRONG_ERP(100L, "施强ERP系统"),

    MAYCUR(101L, "费用管控"),

    /**
     * 以下为外部三方系统
     */
    LANLING_OA(10001L, "蓝凌OA"),
    ;

    private final Long code;
    private final String name;
}
