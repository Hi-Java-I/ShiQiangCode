package com.drstrong.health.cure.vo.consult;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author lx
 * @date 2022/12/13 11:42
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ApiModel
public class ConsultGroupInfoVO {
    @ApiModelProperty("群类型：0医患群、1医生团队群、2患者和医助群聊、3患者的导诊群")
    private Integer groupType;

    @ApiModelProperty("群id")
    private String groupId;

    @ApiModelProperty("医生用户中心id")
    private Long ucDoctorId;

    @ApiModelProperty("医生姓名")
    private String doctorName;

}
