package com.drstrong.health.imapi.domain.dto;

import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * @desc 创建或加入医助患者群dto
 *
 * @author xushaohua
 * @date 2022-1-4
 */
@Data
@Accessors(chain = true)
public class DaGroupsChangeDTO {

    /**
     * 群组id
     */
    private List<Integer> groupTypeList;

    /**
     * 医生用户中心ID
     */
    private Long ucDoctorId;

    /**
     * 患者用户中心ID
     */
    private List<Long> ucPatientId;

    /**
     * 医生助手用户中心id
     */
    private Long ucUserId;

    /**
     * 医助姓名
     */
    private String username;

    /**
     * 医助头像
     */
    private String headUrl;

    /**
     * 角色类型
     */
    private Integer roleType;
}
