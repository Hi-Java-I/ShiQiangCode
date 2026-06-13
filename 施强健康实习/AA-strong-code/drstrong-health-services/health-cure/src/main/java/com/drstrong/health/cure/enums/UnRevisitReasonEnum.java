package com.drstrong.health.cure.enums;

import cn.hutool.core.util.StrUtil;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.extern.slf4j.Slf4j;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 患者未复诊原因
 *
 * @author xushaohua
 * @date 2024-05-08
 */
@JsonFormat(shape = JsonFormat.Shape.OBJECT)
@Slf4j
public enum UnRevisitReasonEnum {

    /**
     * 患者未复诊原因：1-疾病痊愈 2-已就医等待检查结果中 3-不认可医生医疗水平 4-就医费用高 5-治疗方案效果不显著 10-其他
     */
    BE_CURED(1, "疾病痊愈", 1),
    WAITING_RESULT(2, "已就医等待检查结果中", 1),
    BAD_DOCTOR(3, "不认可医生医疗水平", 1),
    HIGH_FEE(4, "就医费用高", 1),
    BAD_TREATMENT(5, "治疗方案效果不显著", 1),
    TIME_TASK_OVER_TIME(6, "未按时确认复诊日期，定时任务处理失效", 0),
    OTHER(10, "其他", 1),
    ;

    private Integer value;
    private String desc;

    /**
     * 前端是否展示，1-展示，0-不展示
     */
    private Integer pageDisplay;

    /**
     * @param unRevisitReasons    4,5,10
     * @param unRevisitSupplement 补充内容XXX
     * @return 就医费用高、治疗方案效果不显著、补充内容XXX
     */
    public static String getUnRevisitReasonStr(String unRevisitReasons, String unRevisitSupplement) {
        if (StrUtil.isEmpty(unRevisitReasons)) {
            return "";
        }
        try {
            StringBuilder sb = new StringBuilder();
            for (String reason : unRevisitReasons.split(StrUtil.COMMA)) {
                UnRevisitReasonEnum unRevisitReasonEnum = getUnRevisitReasonEnum(Integer.parseInt(reason));
                if (unRevisitReasonEnum != null) {
                    if (unRevisitReasonEnum != OTHER) {
                        sb.append(unRevisitReasonEnum.getDesc()).append("、");
                    } else if (StrUtil.isNotEmpty(unRevisitSupplement)) {
                        sb.append(unRevisitSupplement).append("、");
                    }
                }
            }
            if (sb.length() > 0) {
                return sb.substring(0, sb.length() - 1);
            }
        } catch (Exception e) {
            log.error("解析unRevisitReasons失败, unRevisitReasons={}, unRevisitSupplement={}", unRevisitReasons, unRevisitSupplement);
        }
        return "";
    }

    public static void main(String[] args) {
        String sb = getUnRevisitReasonStr("4,5,10", "补充内容XXX");
        // String sb = getUnRevisitReasonStr("10", "补充内容XXX");
        System.out.println(sb);
    }

    public Integer getValue() {
        return value;
    }

    public void setValue(Integer value) {
        this.value = value;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }

    public Integer getPageDisplay() {
        return pageDisplay;
    }

    UnRevisitReasonEnum() {
    }

    UnRevisitReasonEnum(int value, String desc, int pageDisplay) {
        this.value = value;
        this.desc = desc;
        this.pageDisplay = pageDisplay;
    }

    @JsonCreator
    public static UnRevisitReasonEnum getUnRevisitReasonEnum(Integer value) {
        for (UnRevisitReasonEnum unRevisitReason : UnRevisitReasonEnum.values()) {
            if (unRevisitReason.getValue().equals(value)) {
                return unRevisitReason;
            }
        }
        return null;
    }

    public static List<UnRevisitReasonEnum> getAllUnRevisitReasonEnum() {
        // 使用流(Stream) API遍历枚举值并收集到List中
        return Arrays.stream(UnRevisitReasonEnum.values())
                .collect(Collectors.toList());
    }
}
