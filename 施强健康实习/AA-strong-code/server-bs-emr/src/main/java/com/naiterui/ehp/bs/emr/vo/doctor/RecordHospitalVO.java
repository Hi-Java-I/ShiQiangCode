package com.naiterui.ehp.bs.emr.vo.doctor;

import lombok.Data;

import java.io.Serializable;

/**
 * 备案医院VO
 * @author Amber 
 * @since 1.0.0
 */
@Data
public class RecordHospitalVO implements Serializable{

    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = -3347629714842740902L;

    /**
     * id：<code>id</code>
     */
    private Integer id;
    /**
     * 医院名：<code>name</code>
     */
    private String name;


}
