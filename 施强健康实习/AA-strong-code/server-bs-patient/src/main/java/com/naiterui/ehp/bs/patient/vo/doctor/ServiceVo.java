package com.naiterui.ehp.bs.patient.vo.doctor;

import java.io.Serializable;

public class ServiceVo implements Serializable {

    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = 7838881769018745598L;

    public Integer type;

    public String name;

    public Integer getType() {

        return this.type;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Override
    public String toString() {
        return "ServiceVo{" + "type=" + this.type + ", name='" + this.name + '\'' + '}';
    }
}
