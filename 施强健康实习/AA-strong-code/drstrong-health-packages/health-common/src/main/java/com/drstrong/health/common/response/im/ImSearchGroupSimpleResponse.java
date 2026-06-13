package com.drstrong.health.common.response.im;

import com.drstrong.health.common.response.user.DoctorTeamVestResponse;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ImSearchGroupSimpleResponse {

    @ApiModelProperty("群组ID")
    private String groupId;

    @ApiModelProperty("群类型,0医患群、1医生团队群、2患者和医助群聊、3患者的导诊群、4医生私聊群  com.drstrong.health.common.enums.ImGroupTypeEnum")
    private Integer imGroupType;

    @ApiModelProperty("医生ucId")
    private Long doctorUcId;

    @ApiModelProperty("医生名")
    private String doctorName;

    @ApiModelProperty("医生头像")
    private String doctorHeadUrl;

    @ApiModelProperty("患者ucId")
    private Long patientUcId;

    @ApiModelProperty("患者名")
    private String patientName;

    @ApiModelProperty("患者头像")
    private String patientHeadUrl;

    @ApiModelProperty("患者性别 0女1男")
    private Integer patientGender;

    @ApiModelProperty("患者年龄")
    private Integer patientAge;

    // 手动实现 patientAge 的 setter 方法
    public void setPatientAge(Integer patientAge) {
        if (patientAge != null && patientAge == -1) {
            this.patientAge = null;
        } else {
            this.patientAge = patientAge;
        }
    }

    /**
     * 马甲标签相关信息,包含项目
     */
    @ApiModelProperty("医生合作信息")
    private DoctorTeamVestResponse doctorTeamVestResponse;

    @ApiModelProperty("医生团队ID")
    private Long doctorTeamId;

    @ApiModelProperty("医生团队团长ucId")
    private Long drTeamUcLeaderId;

    @ApiModelProperty("医生团队团长名")
    private String drTeamLeaderName;

    @ApiModelProperty("医生团队头像")
    private String drTeamHeadUrl;

    @ApiModelProperty("BD端群聊名称")
    private String imGroupNameBd;

    @ApiModelProperty("医生端群聊名称")
    private String imGroupNameDoctor;



}


