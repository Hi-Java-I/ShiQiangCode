package com.naiterui.ehp.bs.emr.vo.healtharchives.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @Author zkp
 * @Date 2022/6/10 19:48
 * 日志操作类型枚举
 **/
@Getter
@AllArgsConstructor
public enum OperationEnum {

    HEALTH_INFO(1, "健康信息"),
    ONLINE_CASE(2, "线上病历"),
    OFFLINE_CASE(3, "线下病历"),
    WEST_PRESCRIPTION(4, "西药处方"),
    CHINESE_PRESCRIPTION(5, "中药处方"),
    HEALTH_PRESCRIPTION(6, "健康辅助方"),
    SURVEY(7, "随访量表"),
    CHECKLIST(8, "检查表单"),
    COMMUNICATION_SUMMARY(9, "沟通小结");

    private Integer type;
    private String operation;
}
