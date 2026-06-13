package com.drstrong.health.common.response.user;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @author huangpeng
 * @description UserJoinProjectInfoVO
 * @since 2025/6/30
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("用户加入项目信息")
public class UserJoinProjectInfoVO implements Serializable {

    private static final long serialVersionUID = -1L;

    @ApiModelProperty("用户类型:AccountTypeEnum")
    private Integer userType;

    @ApiModelProperty("用户UCID")
    private Long ucUserId;

    @ApiModelProperty("加入项目信息")
    private List<ProjectInfoVO> projectInfoVOList;

    @AllArgsConstructor
    @NoArgsConstructor
    @Data
    @Builder
    @JsonIgnoreProperties(ignoreUnknown = true)
    @ApiModel("项目信息")
    public static class ProjectInfoVO implements Serializable {

        private static final long serialVersionUID = -1L;

        @ApiModelProperty("项目编码")
        private String projectCode;

        @ApiModelProperty("项目名称")
        private String projectName;

        @ApiModelProperty("加入时间")
        private Date joinTime;
    }

}
