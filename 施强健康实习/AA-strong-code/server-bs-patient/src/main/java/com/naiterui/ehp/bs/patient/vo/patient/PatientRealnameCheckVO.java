package com.naiterui.ehp.bs.patient.vo.patient;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @Author: zsy
 * @Date: 2025/3/17 13:51
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PatientRealnameCheckVO implements Serializable {

    /**
     * 直接返回布尔值，前端处理不了，封装对象
     */
    @ApiModelProperty(value = "是否实名认证")
    private Boolean realnameCheck;

}
