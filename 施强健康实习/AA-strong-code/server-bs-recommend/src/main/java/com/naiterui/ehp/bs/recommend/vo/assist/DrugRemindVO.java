package com.naiterui.ehp.bs.recommend.vo.assist;

import java.util.Date;
import java.util.List;

import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import com.naiterui.ehp.bs.recommend.vo.prescription.PrescriptionItemVO;

import lombok.Builder;
import lombok.Data;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * @author gaoliangliang
 * @date 2019-06-19 14:43
 * @since 1.0.0
 */
@Data
@Builder(toBuilder = true)
@ApiModel(description = "用药提醒信息")
public class DrugRemindVO {

    @ApiModelProperty(value = "id")
    private String id;

    @ApiModelProperty(value = "处方ID")
    private Long recomdId;

    @ApiModelProperty(value = "就诊人详情")
    private PatientProfileCommonVO patientProfileCommonVO;

    @ApiModelProperty(value = "药品信息")
    private List<PrescriptionItemVO> items;
    @ApiModelProperty(value = "药品提醒信息")
    private List<DrugRemindItemVO> reminds;
    @ApiModelProperty(value = "是否开启")
    private Boolean valid;
    @ApiModelProperty(value = "是否失效")
    private Boolean outDate;

    @ApiModelProperty(value = "订单ID")
    private Long orderId;
    @ApiModelProperty(value = "订单项ID")
    private Long orderItemId;
    @ApiModelProperty(value = "商品ID")
    private Long productId;
    @ApiModelProperty(value = "签收时间")
    private Date signAt;
    @ApiModelProperty(value = "是否高亮  true-高亮， false-置灰（没有提醒时间）")
    private Boolean light;
    @ApiModelProperty(value = "药品图片")
    private String imageUrl;

    @ApiModelProperty(value = "展示是否（不显示旧数据）")
    private Boolean showFlag;

}
