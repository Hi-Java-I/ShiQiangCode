package com.naiterui.ehp.bs.recommend.vo.mall;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author: zkp
 * @date: 2021/12/2
 */

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "MallPrescriptionCartVO", description = "中西药购物车（健康商城使用）")
public class MallPrescriptionCartVO {

    @ApiModelProperty(value = "医生id")
    private Long ucDoctorId;

    @ApiModelProperty(value = "医生姓名")
    private String doctorName;

    @ApiModelProperty(value = "处方信息")
    private List<MallPrescriptionVO> mallPrescriptionVOs;

}
