package com.naiterui.ehp.bs.doctor.remote.pro;

import com.drstrong.health.assistant.remote.api.backLog.BacklogRemoteApi;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestParam;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author liping
 * @since 2023/5/6
 */
@Component
@Slf4j
public class DoctorAssistantFacadePlus {

    @Resource
    private BacklogRemoteApi backlogRemoteApi;

    public Void closeBacklog(@RequestParam("backlogId") Long backlogId) {
        try {
            Result<Void> result = backlogRemoteApi.closeBacklog(backlogId);
            if (result.isSuccess()) {
                return result.getData();
            }
            log.error("根据backlogId：{}关闭代办失败", backlogId);
            throw new BusinessException(ResultStatus.PARAM_ERROR);
        } catch (Exception e) {
            log.error("[医助服务调用异常:closeBacklog]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

}
