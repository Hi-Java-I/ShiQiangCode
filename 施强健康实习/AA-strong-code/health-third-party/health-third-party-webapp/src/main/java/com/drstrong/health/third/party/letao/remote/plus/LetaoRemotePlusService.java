package com.drstrong.health.third.party.letao.remote.plus;

import cn.strong.common.base.Page;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.third.party.letao.remote.LetaoRemoteApi;
import com.drstrong.health.third.party.model.letao.response.DoctorServiceResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


@Service
@Slf4j
public class LetaoRemotePlusService {

    @Autowired
    private LetaoRemoteApi letaoRemoteApi;

    public Page<DoctorServiceResponse> doctorLevelAndServiceCnt(String month, Integer curPage, Integer pageSize) {
        log.info("invoke LetaoRemotePlusService.doctorLevelAndServiceCnt() month:{}, curPage:{}, pageSize:{}", month, curPage, pageSize);
        Page<DoctorServiceResponse> result;
        try {
            result = letaoRemoteApi.doctorLevelAndServiceCnt(month, curPage, pageSize).getData();
            log.info("invoke LetaoRemotePlusService.doctorLevelAndServiceCnt() result:{}", result);
        } catch (Exception e) {
            log.error("invoke LetaoRemotePlusService.doctorLevelAndServiceCnt() an error occurred!,month:{},curPage:{},pageSize:{}, e:{}", month, curPage, pageSize, e);
            throw new BusinessException("系统异常");
        }
        return result;
    }
}
