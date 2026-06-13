package com.naiterui.ehp.bs.doctor.bo.cooperation.hospital;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 合作医院配置-历史数据映射（一次性）
 *
 * @author lsx
 * @date 2022/12/15 15:29
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ConfigHospitalMappingBO implements Serializable {
    private static final long serialVersionUID = -2095738198872503394L;

    /**
     * 宣广部门ID
     */
    private String promotionDepartmentId;

    /**
     * 宣广部门名称
     */
    private String promotionDepartmentName;

    /**
     * 真实医院 id
     */
    private Long realHospitalId;
}
