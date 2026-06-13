package com.naiterui.ehp.bs.recommend.vo.chinese.req;

import lombok.Data;

import java.io.Serializable;

@Data
public class CommonPrescriptonQueryVO implements Serializable {
    private static final long serialVersionUID = -2410022044065012383L;

    /**
     * 常用方类型：0 中医  1 西医常用方
     */
    private Integer prescriptonType;

    /**
     * 常用方ID
     */
    private Long id;

    /**
     * 医生ID
     */

    private Long doctorId;

    /**
     * 诊断名
     */
    private String diagnoses;

    /**
     * 当前页码
     */
    private Integer pageNo;

    /**
     * 每页条数
     */
    private Integer pageSize;
}
