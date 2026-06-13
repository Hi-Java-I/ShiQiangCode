package com.drstrong.health.user.dto.response;

import com.drstrong.health.user.vo.UserJoinProjectInfoVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @Author: lwc
 * @Date: 2025/5/19 14:42
 */
@Data
public class DoctorTeamVestResponse implements Serializable {

    @ApiModelProperty("医生ucId")
    private Long ucDoctorId;

    @ApiModelProperty("患者ucId")
    private Long ucPatientId;

    //聊天组别ID
    @ApiModelProperty("聊天组别id")
    private String groupId;

    //医生团队ID
    @ApiModelProperty("医生团队ID")
    private Long doctorTeamId;

    @ApiModelProperty("项目名称")
    private String projectName;

    //医生团队名称
    @ApiModelProperty("医生团队名称")
    private String doctorTeamName;

    @ApiModelProperty("是否有马甲")
    //避免为空
    private boolean hasVest;

    @ApiModelProperty("医患加入项目标签信息")
    private List<UserJoinProjectInfoVO.ProjectInfoVO> doctorPatientProjectLabelInfoList;

}
