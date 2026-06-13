package com.naiterui.ehp.bs.cms.modules.city.vo;

import io.swagger.annotations.ApiModel;
import lombok.Data;

import java.io.Serializable;

/**
 * @author huangpeng
 * @description DrHospitalVO
 * @since 2023/10/27
 */
@Data
@ApiModel(description = "医生医院信息")
public class DrHospitalVO implements Serializable {

    private static final long serialVersionUID = 8019178058365923951L;

    private Long id;

    private String name;
}
