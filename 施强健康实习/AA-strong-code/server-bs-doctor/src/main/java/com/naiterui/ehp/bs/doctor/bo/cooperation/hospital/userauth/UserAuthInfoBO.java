package com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.userauth;

import lombok.Data;
import java.io.Serializable;

/**
 * Created by IntelliJ IDEA
 * User: Administrator
 * Date: 2024/7/23
 * Time: 9:32
 * @author Administrator
 */
@Data
public class UserAuthInfoBO implements Serializable {

    /**
     * 合作模式 0-医院合作 1-科室合作 2-个人合作
     */
    private Integer configType;

    /**
     * 合作医院配置表关联主键id
     */
    private Long configId;

    /**
     * 医生id
     */
    private Long hospitalId;

    /**
     * 部门id
     */
    private Long departmentId;

    /**
     * 医生id
     */
    private Long doctorId;

    /**
     * 中台用户中心id
     */
    private Long ucUserId;

    /**
     * 角色名称
     */
    private String roleName;

    /**
     * 创建人id
     */
    private Long createdBy;

    /**
     * 创建人名称
     */
    private String createdUserName;

    /**
     * 创建时间 格式:YYYY-MM-DD HH:MM:SS
     */
    private String createdAt;
}
