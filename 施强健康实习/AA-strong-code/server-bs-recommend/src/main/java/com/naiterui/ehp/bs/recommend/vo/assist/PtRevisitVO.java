package com.naiterui.ehp.bs.recommend.vo.assist;

import java.util.List;

import lombok.Builder;
import lombok.Data;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 患者端随访提醒VO
 *
 * @author gaoliangliang
 * @date 2019-06-19 10:26
 * @since 1.0.0
 */
@Data
@Builder(toBuilder = true)
@ApiModel(description = "患者端随访提醒")
public class PtRevisitVO {
    @ApiModelProperty(value = "医生Id")
    private Long doctorId;
    @ApiModelProperty(value = "医生姓名")
    private String doctorName;
    @ApiModelProperty(value = "认证状态：0:未认证,1:已认证,2:未通过,3:再次申请认证,4:未提交资料,5:资料不完善")
    private Integer status;
    @ApiModelProperty(value = "医生头像")
    private String headUrl;
    @ApiModelProperty(value = "科室")
    private String department;
    @ApiModelProperty(value = "医院")
    private String hospital;
    @ApiModelProperty(value = "职称")
    private String title;
    @ApiModelProperty(value = "咨询价格")
    private Integer consultPrice;
    @ApiModelProperty(value = "复诊明细")
    private List<PtRevisitDetailVO> details;
}
