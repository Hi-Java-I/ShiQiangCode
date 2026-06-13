package com.naiterui.ehp.bs.doctor.utils.exception;

import com.naiterui.ehp.bp.support.exception.BusinessException;

/**
 * Created by wangzehao on 2017/2/13.
 * 医生签到异常，这个异常主要是为了能在web层回滚积分
 */
public class DoctorSignException extends BusinessException {
    // 回滚医生积分ID
    private Long drPubliceSignId;

    public DoctorSignException(int code) {
        super(code);
    }

    public DoctorSignException(int code, Long drPubliceSignId) {
        super(code);
        this.setDrPubliceSignId(drPubliceSignId);
    }

    public Long getDrPubliceSignId() {
        return drPubliceSignId;
    }

    public void setDrPubliceSignId(Long drPubliceSignId) {
        this.drPubliceSignId = drPubliceSignId;
    }
}
