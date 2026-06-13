package com.naiterui.ehp.bs.recommend.vo.prescription.activity;

import com.naiterui.ehp.bp.bo.recommend.activity.ActivityTemplateBO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * 医生端上传线下处方初始化接口返回VO
 * @author xushaohua
 */
@Data
@Accessors(chain = true)
public class InitUploadOfflinePresVO {

    /**
     * 线下处方id
     */
    @ApiModelProperty(value = "患者ucId",required = true)
    private Long patientId;

    /**
     * 线下处方id
     */
    @ApiModelProperty(value = "患者ucId",required = true)
    private Long ucPatientId;

    /**
     * 线下处方id
     */
    @ApiModelProperty(value = "线下处方id",required = true)
    private String patientName;

    /**
     * 线下处方id
     */
    @ApiModelProperty(value = "线下处方id",required = true)
    private String patientPhone;

    /**
     * 当前可用的活动模板信息列表
     */
    @ApiModelProperty(value = "当前可用的活动模板信息列表",required = true)
    private List<ActivityTemplateBO> activityTemplateInfos;

}
