package com.drstrong.health.cure.vo.consult;

import com.drstrong.health.common.annotation.Fen2Yuan;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * @author liping
 * @since 2022/9/14
 */
@Data
@ApiModel("销售端-问诊订单")
public class InCureConsultVO {

    @ApiModelProperty("问诊id")
    private Long consultId;

    @ApiModelProperty("医生用户中心id")
    private Long ucDoctorId;

    @ApiModelProperty("患者用户中心id")
    private Long ucPatientId;

    @ApiModelProperty("已进入待接诊状态时间（支付完成距今的时间，精确到小时）")
    private String consultStartTimeStr;

    @ApiModelProperty("咨询方式（图文/视频，诊费）")
    private String consultTypeAndPriceStr;

    @ApiModelProperty("咨询时间（进入待接诊状态具体时间）")
    private String consultCreatedAtStr;

}
