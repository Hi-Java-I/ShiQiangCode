package com.naiterui.ehp.bs.cms.modules.recommend.feign.pro;


import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.api.DoctorFacade;
import com.drstrong.health.user.api.LeTaoUserFacade;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;
import java.util.Map;


/**
 * @author zhangzhenwu@cnstrong.cn
 * @data 2024/03/26
 */
@Component
@Slf4j
public class UserRemoteApiPlus {

    @Resource
    private DoctorFacade doctorFacade;

    @Resource
    private LeTaoUserFacade leTaoUserFacade;

    public List<DoctorVO> selectDoctorByUcUserIds(List<Long> ucIds) {
        if (CollUtil.isEmpty(ucIds)) {
            return Collections.EMPTY_LIST;
        }
        try {
            Result<List<DoctorVO>> result = doctorFacade.selectByUcUserIdsPost(ucIds);
            if (result.isSuccess() && result.getData() != null) {
                return result.getData();
            } else {
                log.error("invoke selectDoctorByUcUserIds an error occurred! result:{}", result);
                return Collections.EMPTY_LIST;
            }
        } catch (Exception e) {
            log.error("invoke selectDoctorByUcUserIds an error occurred! e:{}", e);
            return Collections.EMPTY_LIST;
        }
    }

    public Map<String, Long> mapUserIdsByStaffList(List<String> erpIdList) {
        log.info("调用LeTaoUserFacade批量获取乐桃用户ID,param:{}", JSONUtil.toJsonStr(erpIdList));
        try {
            Result<Map<String, Long>> result = leTaoUserFacade.mapUserIdsByStaffList(erpIdList);
            if (result.isSuccess() && ObjectUtil.isNotNull(result.getData())) {
                return result.getData();
            } else {
                log.error("调用LeTaoUserFacade批量获取乐桃用户ID异常,result:{}", JSONUtil.toJsonStr(result));
            }
        } catch (Exception e) {
            log.error("调用LeTaoUserFacade批量获取乐桃用户ID异常", e);
        }
        return MapUtil.empty();
    }
}
