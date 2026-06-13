package com.drstrong.health.common.im;

import com.drstrong.health.common.im.support.ImMessage;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author lx
 * @date 2021/12/22 10:37
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class System50Msg implements ImMessage {
    /**
     * 患者端展示内容
     */
    private String toPatient;
    /**
     * 医生端展示内容
     */
    private String toDoctor;
    /**
     * 销售bd端展示内容
     */
    private String toBd;
    /**
     * 医生助手展示内容
     */
    private String toDa;
    /**
     * 扩展属性
     */
    private String ext;

}
