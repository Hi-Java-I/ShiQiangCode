package com.drstrong.health.user.dto.request.source.payload;

import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.io.Serializable;
import java.util.Objects;


/**
 * 合作医院入参
 * @author wuheng
 */
@Data
public class CooperationHospitalRequest implements Serializable {

    private static final long serialVersionUID = 9166023353524052314L;

    private Long hospitalId;

    private Long departmentId;

    private Long doctorId;

    private Long ucDoctorId;

    private String cooperationDepartmentPage;

    private String groupCode;

    /**
     * 合作医院模式
     * @return true  false
     */
    public Boolean isCooperationHospital() {
        if (Objects.nonNull(this.hospitalId)) {
            return true;
        }
        return false;
    }

    /**
     * 合作科室模式
     * @return true  false
     */
    public Boolean isCooperationDepartment() {
        if (Objects.nonNull(this.hospitalId) && Objects.nonNull(this.departmentId)) {
            return true;
        }
        return false;
    }

    /**
     * 合作科室模式-历史写死的页面路径
     * @return true  false
     */
    public Boolean isCooperationDepartmentPage() {
        if (StringUtils.isNotEmpty(this.cooperationDepartmentPage)) {
            return true;
        }
        return false;
    }

    /**
     * 医生个人合作模式
     * @return true  false
     */
    public Boolean isCooperationDoctor() {
        if (Objects.nonNull(this.doctorId) || Objects.nonNull(this.ucDoctorId)) {
            return true;
        }
        return false;
    }
}