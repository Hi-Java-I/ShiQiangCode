package com.naiterui.ehp.bs.doctor.remote.pro;

import cn.hutool.core.util.BooleanUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import cn.strong.common.base.Result;
import cn.strong.doctor.api.feign.DocDoctorRemoteApi;
import cn.strong.doctor.common.model.doctor.request.DocDoctorUpdateRequest;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.doctor.exception.ExceptionCodes;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @author zhangzhenwu@cnstrong.cn
 * @data 2024/04/22
 */
@Component
@Slf4j
public class DoctorCenterRemoteApiPlus {

    @Resource
    private DocDoctorRemoteApi docDoctorRemoteApi;

    public void updateDoctor(DocDoctorUpdateRequest updateRequest) {
        log.info("调用医生中台更新医生操作时间param:{}", JSONUtil.toJsonStr(updateRequest));
        try {
            Result<Integer> result = docDoctorRemoteApi.updateDoctor(updateRequest);
            if (!BooleanUtil.isTrue(result.getSuccess()) || ObjectUtil.isNull(result.getData())) {
                log.error("远程调用医生中台更新医生操作时间失败,参数param:{}, result:{}", updateRequest, result);
            } else {
                log.info("updateDoctorOperateDate success,result:{}", result);
            }
        } catch (Exception e) {
            log.error("远程调用医生中台更新医生操作时间异常,参数param:{}, e:{}", updateRequest, e);
            throw new BusinessException(ExceptionCodes.FAILED);
        }
    }
}
