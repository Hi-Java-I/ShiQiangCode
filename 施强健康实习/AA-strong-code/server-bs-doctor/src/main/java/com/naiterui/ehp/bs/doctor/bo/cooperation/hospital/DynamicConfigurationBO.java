package com.naiterui.ehp.bs.doctor.bo.cooperation.hospital;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 动态配置项
 * @author liuqiuyi
 * @date 2022/12/16 16:33
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class DynamicConfigurationBO implements Serializable {
    private static final long serialVersionUID = -8493858213479579038L;

    /**
     * 配置项名称
     */
    private String paramName;

    /**
     * 配置项值
     */
    private String configureValue;

    /**
     * 排序
     */
    private Integer sort;
}
