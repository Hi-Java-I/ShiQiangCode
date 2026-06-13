package com.naiterui.ehp.bs.recommend.remote.plus;

import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.api.LeTaoUserFacade;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;


@Component
@Slf4j
public class LeTaoUserFacadePlus {

    @Resource
    private LeTaoUserFacade leTaoUserFacade;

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
