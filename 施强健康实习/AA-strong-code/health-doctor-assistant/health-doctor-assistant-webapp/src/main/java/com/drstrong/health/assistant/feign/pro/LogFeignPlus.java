package com.drstrong.health.assistant.feign.pro;


import cn.hutool.json.JSONUtil;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.log.api.LogFacade;
import com.drstrong.health.log.vo.HealthLogPageQueryVO;
import com.drstrong.health.log.vo.HealthLogVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @author zhangzhenwu
 * @since 2024/11/02
 */
@Component
@Slf4j
public class LogFeignPlus {

    @Resource
    private LogFacade logFacade;


    public PageResult<HealthLogVO> queryLogListByObjectIdAndPage(HealthLogPageQueryVO healthLogPageQueryVO) {
        try {
            log.info("Log服务调用queryLogListByObjectIdAndPage参数：{}", JSONUtil.toJsonStr(healthLogPageQueryVO));
            Result<PageResult<HealthLogVO>> result = logFacade.queryLogListByObjectIdAndPage(healthLogPageQueryVO);
            log.info("Log服务调用queryLogListByObjectIdAndPage返回结果：{}", result);
            if (result != null && result.isSuccess()) {
                return result.getData();
            } else {
                log.error("[Log服务调用异常:queryLogListByObjectIdAndPage]-param:{},result:{}", JSONUtil.toJsonStr(healthLogPageQueryVO), result);
            }
        } catch (Exception e) {
            log.error("[Log服务调用异常:logFacade-queryLogListByObjectIdAndPage]", e);
        }
        return new PageResult<>();
    }

}