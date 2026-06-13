package com.naiterui.ehp.bs.doctor.service.impl;

import java.util.UUID;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.naiterui.ehp.bs.doctor.mapper.DoctorMapper;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.naiterui.common.redis.RedisUtil;
import com.naiterui.ehp.bp.constants.CommonConstant;
import com.naiterui.ehp.bp.domain.Doctor;
import com.naiterui.ehp.bp.domain.Licence;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.utils.date.DateUtil;
import com.naiterui.ehp.bs.doctor.dao.IDoctorDao;
import com.naiterui.ehp.bs.doctor.exception.ExceptionCodes;
import com.naiterui.ehp.bs.doctor.service.ITencentDetectService;
import com.naiterui.ehp.bs.doctor.service.user.ILicenceService;
import com.naiterui.ehp.bs.doctor.utils.AdTencentCloudSdkUtil;
import com.naiterui.ehp.bs.doctor.utils.PropertyValueConstants;
import com.naiterui.ehp.bs.doctor.vo.TencentFaceAuthStatsuVO;
import com.naiterui.ehp.bs.doctor.vo.TencentFaceIdVO;

/**
 * @author guoyongxiang
 * @date 2019/10/19 10:31
 * @since 1.0.0
 */
@Service
public class AdTencentDetectServiceImpl implements ITencentDetectService {

    private static final Logger LOGGER = LoggerFactory.getLogger(AdTencentDetectServiceImpl.class);

    /**
     * 腾讯云人脸识别orderNo
     */
    private static final String RDS_TENCENT_ORDER_NO = PropertyValueConstants.RDS_DETECT + "orderNo_";

    private static final String USER_ID_PRE = "DR";
    /**
     * 腾讯云人脸识别状态缓存有效期(秒)
     */
    private static final Integer RDS_TENCENT_CACHE_EXPIRE_SECOND = 60 * 5;

    private static final Integer DAY_LIMIT_TIMES = 3;

    private static String LIMIT_FAIL_MSG = "登录失败，您当日重试次数已达上限。";
    private static String AUTH_FAIL_MSG = "登录失败，您当日重试次数剩余%d次。";

    @Autowired
    private IDoctorDao doctorDao;
    @Autowired
    private DoctorMapper doctorMapper;
    @Autowired
    private ILicenceService licenceService;

    @Override
    public TencentFaceIdVO getFaceId(Long doctorId) throws BusinessException {
        Doctor doctor = doctorMapper.selectById(doctorId);
//        Doctor doctor = doctorDao.get(doctorId);
        Licence licence = licenceService.getLicenceByType(doctor.getId(), Licence.DOCTOR_LICENCE_TYPE_IDCARD);
        if (StringUtils.isBlank(licence.getNumber()) || StringUtils.isBlank(doctor.getName())) {
            LOGGER.warn("当前用户实名信息未填写完整 doctorId:{}", doctor.getId());
            throw new BusinessException(ExceptionCodes.INVALID_REQUEST, "当前用户实名信息未填写完整");
        }

        if (Doctor.RECORD_STATUS_SUCCESS != doctor.getRecordStatus()) {
            LOGGER.warn("当前用户未进行到人脸实名认证阶段 doctorId:{}", doctor.getId());
            throw new BusinessException(ExceptionCodes.INVALID_REQUEST, "当前用户未进行到人脸实名认证阶段");
        }

        String orderNo = UUID.randomUUID().toString().replaceAll("-", "");
        RedisUtil.valueOps().set(RDS_TENCENT_ORDER_NO + doctor.getId(), orderNo, RDS_TENCENT_CACHE_EXPIRE_SECOND);
        return AdTencentCloudSdkUtil.getFaceid(orderNo, doctor.getName(), licence.getNumber(), USER_ID_PRE + doctorId);
    }

    @Override
    public TencentFaceAuthStatsuVO getFaceSync(Long doctorId) throws BusinessException {
        String orderNo = RedisUtil.valueOps().getString(RDS_TENCENT_ORDER_NO + doctorId);
        RedisUtil.keyOps().delete(RDS_TENCENT_ORDER_NO + doctorId);
        if (StringUtils.isBlank(orderNo)) {
            return TencentFaceAuthStatsuVO.builder().status(false).build();
        }

        Long maxTimes = RedisUtil.hashOps().hincrby(CommonConstant.REDIS_PRE_DR + "tencent_api_limit_face",
                DateUtil.getCurrentFormatDate() + "_" + doctorId, 1L);
        if (maxTimes >= this.getLimitCount()) {
            throw new BusinessException(ExceptionCodes.LOGIN_AUTH_FAIL, String.format(LIMIT_FAIL_MSG));
        }

        Boolean pass = AdTencentCloudSdkUtil.getFaceidSync(orderNo, USER_ID_PRE + doctorId);
        String msg = null;
        if (pass) {
            LOGGER.info("腾讯云人脸实名认证成功,设置进度状态 doctorId:{}", doctorId);
        } else {
            // 认证失败
            long surplus = this.getLimitCount() - maxTimes;
            msg = String.format(AUTH_FAIL_MSG, surplus);
        }
        return TencentFaceAuthStatsuVO.builder().msg(msg).status(pass).build();
    }

    /**
     * 获取人脸识别开关
     *
     * @return
     */
    @Override
    public boolean getSwitch() {
        Integer enable = (Integer) RedisUtil.valueOps().getObject(PropertyValueConstants.RDS_KEY_LOGIN_FACE_SWITCH);
        if (enable == null || 0 == enable) {
            return false;
        }
        return true;
    }

    public Integer getLimitCount() {
        Integer count = (Integer) RedisUtil.valueOps().getObject(PropertyValueConstants.RDS_KEY_LOGIN_FACE_LIMIT);
        if (count == null) {
            return DAY_LIMIT_TIMES;
        }
        return count;
    }

    /**
     * 设置开关
     *
     * @param enable 0:关闭(默认)，1:开启
     * @param limit  每日人脸识别次数上限(默认 {{@link #DAY_LIMIT_TIMES}})
     */
    @Override
    public void setSwitch(Integer enable, Integer limit) {
        if (enable != null) {
            RedisUtil.valueOps().set(PropertyValueConstants.RDS_KEY_LOGIN_FACE_SWITCH, enable);
        }
        if (limit != null && limit > 0) {
            RedisUtil.valueOps().set(PropertyValueConstants.RDS_KEY_LOGIN_FACE_LIMIT, limit);
        }
    }
}
