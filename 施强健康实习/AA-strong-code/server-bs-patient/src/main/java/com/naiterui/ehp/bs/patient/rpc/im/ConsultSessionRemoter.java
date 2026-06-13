package com.naiterui.ehp.bs.patient.rpc.im;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.naiterui.ehp.bp.bo.im.UserCommonParams;
import com.naiterui.ehp.bp.bo.im.UserSessionStatusBO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.utils.beans.JacksonMapper;
import com.naiterui.ehp.bp.utils.net.HttpClientUtil;
import com.naiterui.ehp.bp.utils.net.HttpClientUtil.HttpVO;
import com.naiterui.ehp.bs.patient.rpc.BaseRemoter;

/**
 * 会话相关逻辑远程调用
 * @author Amber
 * @since 1.0.0
 */
@Service
public class ConsultSessionRemoter extends BaseRemoter implements IConsultSessionRemoter {
    private static final Logger LOGGER = LoggerFactory.getLogger(ConsultSessionRemoter.class);
    @Override
    public Map<Long, Boolean> aliveMap(Long patientId, Long... doctorIds) throws BusinessException {
        Map<Long, Boolean> aliveMap = new HashMap<Long, Boolean>();
        // 医生或患者id为空，返回false
        if (patientId == null || doctorIds == null) {
            return aliveMap;
        }

        UserCommonParams params = new UserCommonParams();
        params.setPatientId(patientId);
        params.setDoctorIds(Arrays.asList(doctorIds));
        try {
            String body = JacksonMapper.toJson(params);
            // 接口地址
            String url = this.remoterConfig.getAliveConsultSession();
            // 请求结果
            HttpVO resultVO = HttpClientUtil.doPost(url, body);
            List<UserSessionStatusBO> sessionList = this.naiteruiResultTeansfer.transferHttpVO2List(url, params, resultVO, UserSessionStatusBO.class);
            for (UserSessionStatusBO sessionStatusBO : sessionList) {
                aliveMap.put(sessionStatusBO.getDoctorId(), sessionStatusBO.getAlive());
            }
            // 结果解析
            return aliveMap;
        } catch (Exception e) {
            LOGGER.error("获取医生:{}，患者:{}之间是否有进行中会话失败;异常信息:{}", doctorIds, patientId, e);
            return aliveMap;
        }

    }

}
