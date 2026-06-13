package com.drstrong.health.user.dto.request.activity;

import com.drstrong.health.common.vo.PageParamsVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

@EqualsAndHashCode(callSuper = true)
@Data
public class ActivityManageQueryRequest extends PageParamsVO {

    @ApiModelProperty(value = "id")
    private Long id;
    @ApiModelProperty(value = "项目id")
    private Long projectId;
    @ApiModelProperty(value = "项目状态")
    private Integer projectStatus;
    @ApiModelProperty(value = "项目名称")
    private String projectName;
    @ApiModelProperty(value = "开始时间")
    private Date startTime;
    @ApiModelProperty(value = "结束时间")
    private Date endTime;
    @ApiModelProperty("开始时间左")
    private Date startTimeLeft;
    @ApiModelProperty("开始时间右")
    private Date startTimeRight;
    @ApiModelProperty("结束时间左")
    private Date endTimeLeft;
    @ApiModelProperty("结束时间右")
    private Date endTimeRight;


    public void setId(Long id) {
        this.id = id;
        this.projectId = id;
    }

    public void setProjectId(Long projectId) {
        this.id = projectId;
        this.projectId = projectId;
    }
}
