package com.naiterui.ehp.bs.doctor.fegin.plus;

import cn.strong.common.utils.CollectionUtils;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.log.api.LogFacade;
import com.drstrong.health.log.model.request.NoticeQueryRequest;
import com.drstrong.health.log.request.NoticePageQueryRequest;
import com.drstrong.health.log.vo.HealthLogVO;
import com.drstrong.health.log.vo.NoticePushVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;

/**
 * @Author: zsy
 * @Date: 2025/4/28 14:10
 */
@Slf4j
@Component
public class LogFeignPlus {

    @Resource
    private LogFacade logFacade;

    public List<HealthLogVO> queryLogEntry(String source, String businessId) {
        try {
            Result<List<HealthLogVO>> result = logFacade.queryLogEntry(source, businessId);
            if (result.isSuccess() && result.getData() != null) {
                return result.getData();
            }
            log.warn("LogFeignPlus.queryLogEntry, source={}, businessId={}, result：{}", source, businessId, JSONObject.toJSONString(result));
        } catch (Exception e) {
            log.error("LogFeignPlus.queryLogEntry", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
        throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
    }

    public PageResult<NoticePushVO> queryNotice(NoticePageQueryRequest req) {
        try {
            Result<PageResult<NoticePushVO>> result = logFacade.queryNotice(req);
            if (result.isSuccess() && result.getData() != null) {
                return result.getData();
            }
            log.warn("LogFeignPlus.queryNotice，req：{}，result：{}", JSONObject.toJSONString(req), JSONObject.toJSONString(result));
        } catch (Exception e) {
            log.error("LogFeignPlus.queryNotice", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
        throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
    }

    public void isRead(NoticeQueryRequest req) {
        try {
            Result<Void> result = logFacade.isRead(req);
            if (result.isSuccess()) {
                return;
            }
            log.warn("LogFeignPlus.isRead，req：{}，result：{}", JSONObject.toJSONString(req), JSONObject.toJSONString(result));
        } catch (Exception e) {
            log.error("LogFeignPlus.isRead", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
        throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
    }

}
