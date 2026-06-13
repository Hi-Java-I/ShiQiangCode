package com.naiterui.ehp.bs.recommend.vo.assist;

import java.util.Date;
import java.util.List;

import com.naiterui.ehp.bs.recommend.vo.prescription.PrescriptionItemVO;

import lombok.Builder;
import lombok.Data;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 患者端随访提醒明细VO
 *
 * @author gaoliangliang
 * @date 2019-06-19 10:45
 * @since 1.0.0
 */
@Data
@Builder(toBuilder = true)
@ApiModel(description = "患者端随访提醒明细")
public class PtRevisitDetailVO {

    @ApiModelProperty(value = "推荐单Id")
    private Long recomId;
    @ApiModelProperty(value = "疗效结束时间")
    private Date overdueTime;
    @ApiModelProperty(value = "诊断信息")
    private String diagnosis;
    @ApiModelProperty(value = "推荐药品信息")
    private List<PrescriptionItemVO> items;
}
