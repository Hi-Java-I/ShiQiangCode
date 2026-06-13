package com.naiterui.ehp.bs.patient.vo;

import java.io.Serializable;

import com.naiterui.ehp.bs.patient.vo.common.CityVO;
import com.naiterui.ehp.bs.patient.vo.parameters.DepartmentVO;

public class CacheDataVO implements Serializable {

    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = -5450440177736546971L;

    private CacheParamVO<CityVO> cites;

    private CacheParamVO<DepartmentVO> departments;

    public CacheParamVO<CityVO> getCites() {
        return cites;
    }

    public void setCites(CacheParamVO<CityVO> cites) {
        this.cites = cites;
    }

    public CacheParamVO<DepartmentVO> getDepartments() {
        return departments;
    }

    public void setDepartments(CacheParamVO<DepartmentVO> departments) {
        this.departments = departments;
    }

}