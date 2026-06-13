package com.drstrong.health.common.vo.scale;

import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.vo.DoctorDetailVO;
import com.drstrong.health.common.vo.doctor.RecommendDoctorInfoVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import io.swagger.models.auth.In;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.checkerframework.checker.units.qual.A;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "量表结果VO")
public class ScaleResultVO {

    @ApiModelProperty("患者用户中心ID")
    private Long ucPatientId;

    @ApiModelProperty("量表结果ID")
    private Long scaleResultId;

    @ApiModelProperty("项目ID")
    private Long projectId;

    @ApiModelProperty("机构ID")
    private Long orgId;

    //前面留下的大坑，职业女性、更年期同步开发，互相兼容，导致结构、值处理混乱，避免影响到其他问题，改动不了，但是职业女性后面也用CommonScaleResult
    @ApiModelProperty("职业女性量表结果")
    private ProfessionalWomenScaleResult professionalWomenScaleResult;

    @ApiModelProperty("量表结果")
    private CommonScaleResult commonScaleResult;

    @ApiModelProperty("推荐医生")
    private RecommendDoctorInfoVO recommendDoctor;

    @ApiModelProperty("知乐领取文案")
    private String zhiLeCapsuleReceiveStr;

    @ApiModelProperty("知乐图片url")
    private String zhiLeCapsuleImageUrl;

    @ApiModelProperty("客服二维码")
    private String customerQrCodeUrl;

    @ApiModelProperty("按钮状态展示，1:点击领取，2了解更多")
    private Integer buttonStatus;

    @ApiModelProperty("医生列表")
    private PageResult<DoctorDetailVO> doctorList;

    @ApiModelProperty("绑定状态")
    private Integer bindStatus;

    @ApiModelProperty("群ID")
    private String groupId;

    @ApiModelProperty("项目Code")
    private String projectCode;

    @ApiModelProperty("量表最终结果 0：无异常，1：有异常")
    private Integer scaleFinalResult;

    @ApiModelProperty("职业女性触达，上一个量表结果")
    private ScaleLastResultVO scaleLastResultVO;

}
