package com.naiterui.ehp.bs.doctor.bo.cooperation.hospital;

import com.naiterui.ehp.bs.doctor.request.cooperation.hospital.SaveConfigureInfoRequest;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * @author lsx
 * @date 2024/03/21 16:17
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class DepartmentConfigBO implements Serializable {
    private static final long serialVersionUID = 7218476927896473805L;

    /**
     * 科室id
     */
    private Long id;

    /**
     * icon 图标
     */
    private String icon;

    /**
     * 科室名称
     */
    private String name;

    /**
     * 公众号名称
     */
    private String officialAccountName;

    /**
     * 科室概要
     */
    private String outline;

    /**
     * 排序字段
     */
    private Integer sort;

    /**
     * 是否展示合作图标
     */
    private Boolean showCooperationIcon;

    /**
     * 动态配置项
     */
    private List<DynamicConfigurationBO> dynamicConfigurationItems;

    /**
     * 医生基本信息
     */
    private List<SaveConfigureInfoRequest.DoctorBaseInfoRequest> doctorBaseInfoList;

}
