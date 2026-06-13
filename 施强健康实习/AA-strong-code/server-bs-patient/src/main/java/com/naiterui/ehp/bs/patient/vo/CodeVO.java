package com.naiterui.ehp.bs.patient.vo;

import java.io.Serializable;
import java.util.Date;

/**
 * 验证码信息VO
 * @Description 概述
 * @author Amber E-mail:E-mail地址
 * @version 2015年11月14日 下午3:52:01 by Amber
 */
public class CodeVO implements Serializable {

    /**
     * <简短描述>
     */
    private static final long serialVersionUID = -6982366599568710288L;

    /**
     * <验证码>
     */
    private String code;
    /**
     * <生成时间>
     */
    private Date createdAt;

    /**
     * @return the code
     */
    public String getCode() {
        return this.code;
    }

    /**
     * @param code the code to set
     */
    public void setCode(String code) {
        this.code = code;
    }

    /**
     * @return the createdAt
     */
    public Date getCreatedAt() {
        return this.createdAt;
    }

    /**
     * @param createdAt the createdAt to set
     */
    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

}
