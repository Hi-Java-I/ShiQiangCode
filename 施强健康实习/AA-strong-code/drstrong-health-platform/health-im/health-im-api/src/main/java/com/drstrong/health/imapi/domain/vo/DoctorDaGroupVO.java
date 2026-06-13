package com.drstrong.health.imapi.domain.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/**
 * 创建群聊返回群聊id
 *
 * @author xushaohua
 */
@Data
@NoArgsConstructor
@Accessors(chain = true)
public class DoctorDaGroupVO implements Serializable {

    /**
     * 类型： 1 创建 2 加入 3 存在
     */
    @ApiModelProperty(value = "类型： 1 创建 2 加入 3 存在", required = false)
    public static Integer TYPE_CREATE = 1;
    public static Integer TYPE_JOIN = 2;
    public static Integer TYPE_EXIST = 3;

    private static final long serialVersionUID = 1L;

    /**
     * 群组id
     */
    @ApiModelProperty(value = "群组id", required = false)
    private String groupId;

    /**
     * 类型： 1 创建 2 加入 3 存在
     */
    @ApiModelProperty(value = "类型： 1 创建 2 加入 3 存在", required = false)
    private Integer voType;

    /**
     * 群类型
     */
    @ApiModelProperty(value = "群类型")
    private Integer groupType;

    /**
     * 患者信息
     */
    @ApiModelProperty(value = "医生信息", required = true)
    private GroupMemberInfoVO doctorInfo;

    /**
     * 医助信息
     */
    @ApiModelProperty(value = "医助信息", required = true)
    private List<GroupMemberInfoVO> daInfos;


    /**
     * BD信息
     */
    @ApiModelProperty(value = "BD信息", required = true)
    private List<GroupMemberInfoVO> bdInfos;
}
