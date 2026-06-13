package com.naiterui.ehp.bs.patient.utils.exception;

import com.naiterui.ehp.bp.support.exception.BusinessException;

/**
 * 业务级异常
 * <P>File name : BusinessException.java </P>
 * <P>Author : zhouyanxin </P>
 * <P>Date : 2014-9-29 </P>
 */
public class PatientBusinessException extends BusinessException {

    private static final long serialVersionUID = 651187004270593227L;

    /**
     * 构造函数
     * @param code
     */
    public PatientBusinessException(int code) {
        super(code);
    }

    public PatientBusinessException(int code, Throwable cause) {
        super(code, cause);
    }
}