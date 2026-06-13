package com.naiterui.ehp.bs.patient.vo.parameters;

import java.io.Serializable;
import java.util.List;

import com.naiterui.ehp.bs.patient.vo.common.CityVO;

/**
 * 参数Vo

 * @version 2015年6月24日 上午10:59:31 by Amber
 */
public class ParametersVO implements Serializable {
    /**
     * <简短描述>
     */
    private static final long serialVersionUID = -7905458598739079359L;

    /**
     * 档案参数
     */
    private DocumentParamVO documParam;

    /**
     * 一级科室（含子科室）
     */
    private List<DepartmentVO> firstDepartments;
    /**
     * 二级科室
     */
    private List<DepartmentVO> departments;

    /**
     * 省列表（含各级城市信息）
     */
    private List<CityVO> cities;

    public DocumentParamVO getDocumParam() {
        return this.documParam;
    }

    public void setDocumParam(DocumentParamVO documParam) {
        this.documParam = documParam;
    }

    public List<DepartmentVO> getDepartments() {
        return this.departments;
    }

    public void setDepartments(List<DepartmentVO> departments) {
        this.departments = departments;
    }

    public List<CityVO> getCities() {
        return this.cities;
    }

    public void setCities(List<CityVO> cities) {
        this.cities = cities;
    }

    public List<DepartmentVO> getFirstDepartments() {
        return this.firstDepartments;
    }

    public void setFirstDepartments(List<DepartmentVO> firstDepartments) {
        this.firstDepartments = firstDepartments;
    }
}
