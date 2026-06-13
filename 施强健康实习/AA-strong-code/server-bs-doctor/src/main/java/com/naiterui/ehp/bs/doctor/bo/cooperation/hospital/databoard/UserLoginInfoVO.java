package com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.databoard;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;
import java.util.List;

/**
 * Created by IntelliJ IDEA
 * User: Administrator
 * Date: 2024/7/19
 * Time: 10:23
 * @author Administrator
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserLoginInfoVO implements Serializable {

    /**
     * 角色列表
     */
    private List<UserRoleVO> userRoleList;

    /**
     * 医院id
     */
    private Long hospitalId;

    /**
     * 科室id
     */
    private Long departmentId;

    /**
     * 配置主键id
     */
    private Long configId;

    /**
     * 医生id
     */
    private Long doctorId;

    /**
     * 驾驶舱类型 0:医院驾驶舱 1:科室驾驶舱 2:医生驾驶舱
     */
    private Integer cockpitType;

    /**
     * 合作模式 0-医院合作 1-科室合作 2-个人合作
     */
    private Integer configType;
}
