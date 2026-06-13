package com.naiterui.ehp.bs.doctor.service.impl;

import com.naiterui.ehp.bp.domain.BusinessDeputy;
import com.naiterui.ehp.bp.domain.InvterLog;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.doctor.dao.IBusinessDeputyDao;
import com.naiterui.ehp.bs.doctor.dao.IInvterLogDao;
import com.naiterui.ehp.bs.doctor.exception.ExceptionCodes;
import com.naiterui.ehp.bs.doctor.service.IInvterLogService;
import com.naiterui.ehp.bs.doctor.utils.PropertyValueConstants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;


/**
 * @version 2015年6月28日 下午10:11:03 by chenlin
 * @Description 医生推广信息
 */
@Service
public class InvterLogServiceImpl implements IInvterLogService {

    private static final Logger LOGGER = LoggerFactory.getLogger(InvterLogServiceImpl.class);

    @Autowired
    private IInvterLogDao invterLogDao;
    @Autowired
    private IBusinessDeputyDao businessDeputyDao;

    @Override
    public void saveInvterLog(Long doctorId, String doctorName, Integer relatType, Long relatId, String commCode) throws BusinessException {

        // 医生推广信息
        InvterLog log = new InvterLog();
        // 邀请人ID--推广医生的父类
        log.setInviterId(relatId);
        // 邀请人推广码--推广医生的父类
        // 邀请人类型--推广医生的父类id
        log.setInviterType(relatType);
        // 被邀人ID
        log.setInviteeId(doctorId);
        // 被邀人推广码
        log.setInvitee(commCode);
        // 推广医生的推广时间
        log.setCreatedAt(new Date());

        invterLogDao.save(log);

        // 商代邀请加分埋点
        if (relatType == PropertyValueConstants.INVTEE_TYPE_BUSINESS) {
            BusinessDeputy business = businessDeputyDao.get(relatId);
            if (business == null) {
                LOGGER.warn("商务代表ID不存在bsId：" + relatId + ",doctorId=" + doctorId);
                throw new BusinessException(ExceptionCodes.PARAM_ERROR);
            }
            //this.drIntegralService.saveBsRegistPoint(new DrBusinessVO(doctorId, business.getId(), business.getRealName(), business.getPhoneNum())
            // ,doctorName);
        }
    }


    /**
     * 根据医生ID获取上级商务代表ID
     * InvterLogServiceImpl.getParentIdByDoctorId()
     *
     * @param doctorId
     *
     * @return
     *
     * @author fangguanhong
     * @Date 2018年4月26日
     * @since 1.0.0
     */
    @Override
    public Long getParentIdByDoctorId(Long doctorId) {
        Long parentId = null;
        InvterLog invterLog = invterLogDao.getInvterLogByInvteeId(doctorId);
        if (null != invterLog && PropertyValueConstants.INVTEE_TYPE_BUSINESS == invterLog.getInviterType()) {
            parentId = invterLog.getInviterId();
        }
        return parentId;
    }


}
