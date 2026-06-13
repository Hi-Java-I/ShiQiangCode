package com.naiterui.ehp.bs.recommend.vo.activity;

import com.drstrong.health.common.enums.YesNoEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.Date;

@Data
@Accessors(chain = true)
public class ClinicalObservationInfoVO {

    @ApiModelProperty("处方id")
    private Long recommendId;

    @ApiModelProperty(value = "临观显示")
    private Integer activityFlag;

    @ApiModelProperty(value = "观察量表 0:未上传,1:已上传")
    private Integer observeScale;

    @ApiModelProperty(value = "观察检查单 0:未上传,1:已上传")
    private Integer observeCheckList;

    @ApiModelProperty(value = "治疗状态0:待判定/1:治疗中/2:治愈/3:失访/4:无效/5:有效")
    private Integer cureStatus;

    @ApiModelProperty(value = "结算状态: 0:待判定/1:待结算/2:不结算/3:线上结算/4:线下结算")
    private Integer accountStatus;

    @ApiModelProperty(value = "结算时间")
    private Date assertAccountTime;

    //设置默认值
    {
        this.activityFlag = 0;
        this.observeScale = 0;
        this.observeCheckList = 0;
    }
}
