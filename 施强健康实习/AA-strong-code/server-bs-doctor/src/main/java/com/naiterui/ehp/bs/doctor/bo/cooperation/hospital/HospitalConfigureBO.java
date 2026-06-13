package com.naiterui.ehp.bs.doctor.bo.cooperation.hospital;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;
import java.util.List;

/**
 * 医院配置信息对象
 *
 * @author liuqiuyi
 * @date 2022/12/15 15:29
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class HospitalConfigureBO implements Serializable {
    private static final long serialVersionUID = -2095738198872503394L;

    /**
     * 区域id
     */
    private Long areaId;

    /**
     * 区域名称
     */
    private String areaName;

    /**
     * 公众号名称
     */
    private String officialAccountName;

    /**
     * 医院id
     */
    private Long hospitalId;

    /**
     * 医院名称
     */
    private String hospitalName;

    /**
     * 是否展示合作图标
     */
    private Boolean showCooperationIcon;

    /**
     * 动态配置项
     */
    private List<DynamicConfigurationBO> dynamicConfigurationItems;

    /**
     * 医院图标
     */
    private String hospitalLogo;
}
