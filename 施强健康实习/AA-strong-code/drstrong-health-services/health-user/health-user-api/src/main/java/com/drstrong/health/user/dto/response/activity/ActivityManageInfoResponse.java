package com.drstrong.health.user.dto.response.activity;

import com.baomidou.mybatisplus.annotation.TableField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import com.drstrong.health.user.enums.ActivityProjectStatusEnum;

import java.util.Date;
import java.util.List;

@Data
public class ActivityManageInfoResponse {

    @ApiModelProperty("id")
    private Long id;

    @ApiModelProperty("项目id")
    private Long projectId;

    @ApiModelProperty("机构id")
    private Long orgId;

    @ApiModelProperty("机构信息")
    private List<ActivityOrgInfoResponse> orgInfos;

    @ApiModelProperty("项目编码")
    private String projectCode;

    @ApiModelProperty("机构名称")
    private String projectName;

    @ApiModelProperty("量表id列表")
    private List<Long> scaleIds;

    @ApiModelProperty("项目关联的老量表ids")
    private List<Long> surveyIds;

    @ApiModelProperty("项目状态 0未开始 1进行中 2已结束")
    private Integer projectStatus;

    @ApiModelProperty("项目状态str")
    private String projectStatusStr;

    @ApiModelProperty("项目开始时间")
    private Date startTime;

    @ApiModelProperty("项目结束时间")
    private Date endTime;

    @ApiModelProperty("项目图片")
    private String projectImgUrl;

    @ApiModelProperty("量表未填数量")
    private Integer scaleNotFilledNum;

    /**
     * @see com.drstrong.health.user.enums.ActivityProjectTypeEnum
     */
    @ApiModelProperty("项目类型 ActivityProjectTypeEnum")
    private Integer projectType;

    @ApiModelProperty("待办总开关")
    private Integer allBacklogFlag;

    @ApiModelProperty("邀请填写页中,填写名称的类别; 0-填写姓名+性别  1-填写姓氏+性别")
    private Integer patientNameType;

    public void setId(Long id) {
        this.id = id;
        this.projectId = id;
    }

    public void setProjectId(Long projectId) {
        this.id = projectId;
        this.projectId = projectId;
    }

    public void setProjectStatus(Integer projectStatus) {
        this.projectStatus = projectStatus;
        this.projectStatusStr = ActivityProjectStatusEnum.getDescriptionByValue(projectStatus);
    }
}
