package com.naiterui.ehp.bs.doctor.bo.cooperation.hospital;

import com.naiterui.ehp.bs.doctor.request.cooperation.hospital.SaveConfigureInfoRequest;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;
import java.util.List;

/**
 * @author liuqiuyi
 * @date 2022/12/15 16:17
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class DepartmentConfigureBO implements Serializable {
    private static final long serialVersionUID = 7218476927896473805L;

    private Long hospitalId;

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

}
