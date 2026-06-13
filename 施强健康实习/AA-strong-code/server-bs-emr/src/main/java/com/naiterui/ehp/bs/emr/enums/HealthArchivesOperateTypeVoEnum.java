package com.naiterui.ehp.bs.emr.enums;

import com.alibaba.fastjson.annotation.JSONType;
import com.drstrong.health.common.enums.HealthArchivesOperateTypeEnum;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.*;

/**
 * @author zws
 * 销售端日志类型显示
 */

@JSONType(serializeEnumAsJavaBean = true)
@JsonFormat(shape = JsonFormat.Shape.OBJECT)
@Getter
@AllArgsConstructor
@NoArgsConstructor
public enum HealthArchivesOperateTypeVoEnum {
    ONLINE_PRESCRIPTION(1, "线上处方", Arrays.asList(4, 5)),
    //    OFFLINE_PRESCRIPTION(2, "线下处方", Arrays.asList()),
    HEALTH_PRESCRIPTION(3, "健康辅助方", Collections.singletonList(HealthArchivesOperateTypeEnum.HEALTH_PRESCRIPTION.getLogType())),
    WORK_ORDER(4, "工单", Arrays.asList(13, 14, 15, 16, 17, 19, 20, 22, 23, 25, 26, 27, 28)),
    ONLINE_CASE(5, "线上病历", Collections.singletonList(HealthArchivesOperateTypeEnum.ONLINE_CASE.getLogType())),
    OFFLINE_CASE(6, "线下病历", Collections.singletonList(HealthArchivesOperateTypeEnum.OFFLINE_CASE.getLogType())),
    ONLINE_INQUIRY(7, "在线问诊", Collections.singletonList(HealthArchivesOperateTypeEnum.ONLINE_INQUIRY.getLogType())),
    CALL_RECORD(8, "通话", Collections.singletonList(HealthArchivesOperateTypeEnum.CALL_RECORD.getLogType())),
    SURVEY(9, "随访量表", Collections.singletonList(HealthArchivesOperateTypeEnum.SURVEY.getLogType())),
    CHECKLIST(10, "检查表单", Collections.singletonList(HealthArchivesOperateTypeEnum.CHECKLIST.getLogType())),
    COMMUNICATION_SUMMARY(11, "沟通小结", Collections.singletonList(HealthArchivesOperateTypeEnum.COMMUNICATION_SUMMARY.getLogType())),
//    APPOINTMENT_REGISTER(12, "预约挂号", Collections.singletonList(HealthArchivesOperateTypeEnum.APPOINTMENT_REGISTER.getLogType())),
    ;

    private Integer logType;
    private String operation;
    private List<Integer> operateTypeList;

    public static HealthArchivesOperateTypeVoEnum getByValue(Integer value) {
        return Arrays.stream(values()).filter((x) -> {
            return Objects.equals(x.getLogType(), value);
        }).findFirst().orElse(null);
    }

    public static HealthArchivesOperateTypeVoEnum getByDes(String des) {
        return Arrays.stream(values()).filter((x) -> {
            return Objects.equals(x.getOperation(), des);
        }).findFirst().orElse(null);
    }

    public static HealthArchivesOperateTypeVoEnum getByOperateType(Integer code) {
        return Arrays.stream(values()).filter(x -> x.getOperateTypeList().contains(code)).findFirst().orElse(null);
    }
}
