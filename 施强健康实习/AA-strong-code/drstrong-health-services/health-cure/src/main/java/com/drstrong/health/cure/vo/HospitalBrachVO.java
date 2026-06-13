package com.drstrong.health.cure.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author: wuheng
 * @decription:  分院医院
 * @date: 2024/12/6 15:46
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class HospitalBrachVO implements Serializable {

    private static final long serialVersionUID = -2347720561331820474L;

    @ApiModelProperty("分院id")
    private String branchId;
    @ApiModelProperty("分院名称")
    private String branchName;
}
