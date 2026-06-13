package com.naiterui.ehp.bs.patient.vo.parameters;

import java.io.Serializable;

/**
 * 参数
 * @Description 概述
 * @author Amber E-mail:E-mail地址
 * @version 2015年6月24日 下午3:02:19 by Amber
 */
public class ParamVO implements Serializable {

    /**
     * <简短描述>
     */
    private static final long serialVersionUID = -7030953839844655267L;
    private Integer id;
    private String name;

    public Integer getId() {
        return this.id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
    }

}
