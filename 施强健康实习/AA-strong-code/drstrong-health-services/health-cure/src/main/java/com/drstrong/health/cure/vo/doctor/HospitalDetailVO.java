package com.drstrong.health.cure.vo.doctor;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author: wuheng
 * @decription:  医院信息
 * @date: 2024/12/6 15:46
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class HospitalDetailVO implements Serializable {

    private static final long serialVersionUID = -2347720561331820474L;

    @ApiModelProperty("医院id")
    private Long id;
    @ApiModelProperty("医院名称")
    private String hospitalName;
}
