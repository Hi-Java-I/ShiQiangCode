package com.naiterui.ehp.bs.cms.modules.represent.feign.plus;


import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.json.JSONUtil;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.api.UcUserFacade;
import com.drstrong.health.user.vo.BsUserInfoVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


/**
 * @author zhangzhenwu@cnstrong.cn
 * @data 2023/11/13
 */
@Component
@Slf4j
public class UcUserFacadeApiPlus {

    @Resource
    private UcUserFacade ucUserFacade;


    /**
     * 批量查询BD
     *
     * @param businessIds
     * @return
     */
    public Map<Long, BsUserInfoVO> selectBdByIds(List<Long> businessIds) {
        if (CollUtil.isEmpty(businessIds)) {
            log.warn("批量查询BD参数为空");
            return MapUtil.empty();
        }
        try {
            Result<List<BsUserInfoVO>> result = ucUserFacade.selectByIds(businessIds);
            if (!result.isSuccess() || result.getData() == null) {
                log.error("批量查询BD为空,result:{}, param:{}", JSONUtil.toJsonStr(result), businessIds);
                return MapUtil.empty();
            }
            List<BsUserInfoVO> data = result.getData();
            if (CollUtil.isNotEmpty(data)) {
                return data.stream().collect(Collectors.toMap(BsUserInfoVO::getId, dto -> dto, (v1, v2) -> v1));
            }
        } catch (Exception e) {
            log.error("invoke selectBdByIds an error occurred!", e);
        }
        return MapUtil.empty();
    }
}
