package com.naiterui.ehp.bs.cms.modules.represent.feign.plus;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.api.DoctorFacade;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;


/**
 * @author zhangzhenwu@cnstrong.cn
 * @data 2023/11/13
 */
@Component
@Slf4j
public class DoctorFacadeApiPlus {

    @Resource
    private DoctorFacade doctorFacade;

    public DoctorVO selectById(Long doctorId) {
        if (ObjectUtil.isNull(doctorId)) {
            log.warn("查询医生参数不能为空");
            return null;
        }
        try {
            Result<DoctorVO> result = doctorFacade.selectById(doctorId);
            if (result.isSuccess() && result.getData() != null) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("invoke selectById an error occurred!", e);
        }
        return null;
    }

    public DoctorVO selectByUcUserId(Long ucDoctorId) {
        if (ObjectUtil.isNull(ucDoctorId)) {
            log.warn("查询医生参数不能为空");
            return null;
        }
        try {
            Result<DoctorVO> result = doctorFacade.selectByUcUserId(ucDoctorId);
            if (result.isSuccess() && result.getData() != null) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("invoke selectByUcUserId an error occurred!", e);
        }
        return null;
    }

    public List<DoctorVO> selectByDoctorIdList(List<Long> doctorIds) {
        if (CollUtil.isEmpty(doctorIds)) {
            log.warn("批量查询医生参数不能为空");
            return Collections.emptyList();
        }
        try {
            Result<List<DoctorVO>> result = doctorFacade.selectByDoctorIdList(doctorIds);
            if (!result.isSuccess() || result.getData() == null) {
                log.warn("批量查询医生异常result：{}, param:{}", result, doctorIds);
                return Collections.emptyList();
            }
            return result.getData();
        } catch (Exception e) {
            log.error("invoke selectByDoctorIdList an error occurred!", e);
        }
        return Collections.emptyList();
    }
}
