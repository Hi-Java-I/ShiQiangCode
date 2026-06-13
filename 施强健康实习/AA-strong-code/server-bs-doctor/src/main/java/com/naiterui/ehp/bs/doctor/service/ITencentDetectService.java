package com.naiterui.ehp.bs.doctor.service;

import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.doctor.vo.TencentFaceAuthStatsuVO;
import com.naiterui.ehp.bs.doctor.vo.TencentFaceIdVO;

/**
 * @author guoyongxiang
 * @date 2019/10/18 20:10
 * @since 1.0.0
 */
public interface ITencentDetectService {

    /**
     * SDK-初始化人脸识别参数
     *
     * @param doctorId
     *
     * @return
     */
    TencentFaceIdVO getFaceId(Long doctorId) throws BusinessException;

    /**
     * SDK-查询人脸识别结果
     *
     * @param doctorId
     *
     * @return
     */
    TencentFaceAuthStatsuVO getFaceSync(Long doctorId) throws BusinessException;

    /**
     * 获取人脸识别开关
     *
     * @return
     */
    boolean getSwitch();

    /**
     * 设置开关
     *
     * @param enable 0:关闭(默认)，1:开启
     * @param limit  每日人脸识别次数上限(默认 {@link #DAY_LIMIT_TIMES})
     */
    void setSwitch(Integer enable, Integer limit);

}
