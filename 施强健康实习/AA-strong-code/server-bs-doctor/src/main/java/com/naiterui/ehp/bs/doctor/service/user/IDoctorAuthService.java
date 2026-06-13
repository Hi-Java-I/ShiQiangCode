package com.naiterui.ehp.bs.doctor.service.user;

import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.doctor.vo.LicenseParam;


/**
 * 医生认证相关接口
 *
 * @author 王泽浩
 * @since 1.0.0
 */
public interface IDoctorAuthService {


    /**
     * 更新医生授权资质
     *
     * @param licenseParam param
     */
    void updateAuth(LicenseParam licenseParam) throws BusinessException;
}
