package com.drstrong.health.cure.vo.reserve;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2024/7/5
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ReserveQueryPopWindowVO {

    private Boolean isPop = false;


    @ApiModelProperty("医生姓名")
    private List<ReserveQueryPopWindowInfoVO> reserveQueryPopWindowInfoVOs;

}
