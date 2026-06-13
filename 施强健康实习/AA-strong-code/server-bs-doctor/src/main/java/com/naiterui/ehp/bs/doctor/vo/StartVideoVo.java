package com.naiterui.ehp.bs.doctor.vo;

import java.io.Serializable;

/**
 * Created by 王泽浩 on 16/7/28.
 */
public class StartVideoVo implements java.io.Serializable {
    private static final long serialVersionUID = 5783970419017205594L;
    private Serializable id;

    public StartVideoVo(Serializable id) {
        this.id = id;
    }

    public Serializable getId() {
        return id;
    }

    public void setId(Serializable id) {
        this.id = id;
    }
}
