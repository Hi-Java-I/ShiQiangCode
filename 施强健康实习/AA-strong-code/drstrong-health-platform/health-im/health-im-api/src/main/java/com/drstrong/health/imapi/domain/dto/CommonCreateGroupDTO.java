package com.drstrong.health.imapi.domain.dto;

import lombok.Data;
import lombok.ToString;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

@Data
@ToString(callSuper = true)
@Accessors(chain = true)
public class CommonCreateGroupDTO extends CreateGroupDTO{


    /**
     * 群类型：0医患群、1医生团队群、2患者和医助群聊、3患者的导诊群 4医生和医助的私聊群
     */
    @NotNull(message = "群类型不能为空")
    private Integer groupType;

    /**
     * 群业务id：医患群为ucPatientId、医生团队群为teamId、2患者和医助群聊为医生ucDoctorId、3患者的导诊群为-1
     */
    @NotEmpty(message = "群业务id不能为空")
    private String groupBusinessId;

}
