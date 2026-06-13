package com.drstrong.health.user.dto.request.activity;

import com.drstrong.health.common.vo.PageParamsVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;
import java.util.List;

@Data
public class ActivityManageQueryListRequest {

    @ApiModelProperty(value = "id")
    private Long id;
    @ApiModelProperty(value = "项目id")
    private Long projectId;
    @ApiModelProperty(value = "项目状态")
    private Integer projectStatus;
    @ApiModelProperty(value = "项目名称")
    private String projectName;
    @ApiModelProperty(value = "项目编码")
    private List<String> projectCodeList;


    public void setId(Long id) {
        this.id = id;
        this.projectId = id;
    }

    public void setProjectId(Long projectId) {
        this.id = projectId;
        this.projectId = projectId;
    }
}
