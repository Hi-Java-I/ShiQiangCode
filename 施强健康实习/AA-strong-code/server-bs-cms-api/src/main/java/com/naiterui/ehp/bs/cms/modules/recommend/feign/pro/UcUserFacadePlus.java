package com.naiterui.ehp.bs.cms.modules.recommend.feign.pro;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.api.UcUserFacade;
import com.drstrong.health.user.dto.request.UserDoctorSearchRequest;
import com.drstrong.health.user.vo.BsUserDoctorVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;

/**
 * @author zhangzhenwu@cnstrong.cn
 * @data 2024/6/7 10:58
 */
@Component
@Slf4j
public class UcUserFacadePlus {

    @Resource
    private UcUserFacade ucUserFacade;

    public List<BsUserDoctorVO> queryBdInfoByDoctorIdListAndUdStatus(UserDoctorSearchRequest request) {
        log.info("调用ucUserFacade查询医生绑定BD信息,param:{}", JSONUtil.toJsonStr(request));
        try {
            Result<List<BsUserDoctorVO>> result = ucUserFacade.queryBdInfoByDoctorIdListAndUdStatus(request);
            if (result.isSuccess() && ObjectUtil.isNotNull(result.getData())) {
                return result.getData();
            } else {
                log.error("调用ucUserFacade查询医生绑定BD信息异常,result:{}", JSONUtil.toJsonStr(result));
            }
        } catch (Exception e) {
            log.error("调用ucUserFacade查询医生绑定BD信息异常", e);
        }
        return Collections.emptyList();
    }

}
