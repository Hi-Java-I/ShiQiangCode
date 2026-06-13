package com.naiterui.ehp.bs.doctor.service;

import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.doctor.vo.record.RecordInfoVO;

/**
 * 监管平台同步业务层
 * @author guoyongxiang
 * @date 2019/12/28 13:57
 * @since 1.0.0
 */
public interface ISupervisePlatformService {

    void syncRecordInfo(String userCode, Integer userType, RecordInfoVO recordInfoVO) throws BusinessException;

    boolean callbackVerify(String hisId, String uname, String pwd);
}
