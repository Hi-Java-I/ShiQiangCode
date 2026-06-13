package com.drstrong.health.imapi.domain.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author lx
 * @date 2021/11/2 15:42
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AgreeGroupMemberJoinVO {

    @ApiModelProperty("环信群组id")
    private String groupId;

    @ApiModelProperty("成员类型：0患者，1医生，6医助")
    private Integer memberType;

    @ApiModelProperty("成员id")
    private Long memberId;

    @ApiModelProperty("用户中心成员id")
    private Long ucMemberId;

    @ApiModelProperty("成员姓名")
    private String memberName;

}
