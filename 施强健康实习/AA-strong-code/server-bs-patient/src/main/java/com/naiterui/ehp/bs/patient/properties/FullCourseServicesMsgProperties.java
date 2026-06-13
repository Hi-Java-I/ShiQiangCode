package com.naiterui.ehp.bs.patient.properties;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2023/11/6 21:11
 */
@Data
@Component
public class FullCourseServicesMsgProperties {
    @Value("${fullCourseServices.join.toPatient:您已成功加入全病程服务}")
    private String joinToPatient;

    @Value("${fullCourseServices.join.toDoctor:患者已成功加入全病程服务}")
    private String joinToDoctor;

    @Value("${fullCourseServices.join.toBd:患者已成功加入全病程服务}")
    private String joinToBd;

    @Value("${fullCourseServices.join.toDa:患者已成功加入全病程服务}")
    private String joinToDa;

}
