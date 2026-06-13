package com.drstrong.health.user.vo.doctor;

import lombok.Data;

import java.util.List;

@Data
public class DoctorDepartmentVO{



    private Integer id;
    /**
     * <科室名>
     */
    private String name;
    /**
     * <上级科室id>
     */
    private int parentId;

    /**
     * 子科室：<code>childs</code>
     */
    private List<DoctorDepartmentVO> childs;


}
