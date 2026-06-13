package com.drstrong.health.user.remote;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.api.UcUserFacade;
import com.drstrong.health.user.vo.BsUserInfoVO;
import com.drstrong.health.user.vo.doctor.DoctotIdInfoVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

/**
 * @ClassName BdRemotePlus
 * @Description
 * @Author xuchenkang
 * @Date 2025/3/20 11:07
 */
@Component
@Slf4j
public class BdRemotePlus {
    @Resource
    private UcUserFacade ucUserFacade;

    public List<DoctotIdInfoVO> selectDoctorByUcBdId(List<Long> ucBdId) {
        try {
            log.info("ucBdId集合参数:{}", StringUtils.join(ucBdId, ","));
            Result<List<DoctotIdInfoVO>> result = ucUserFacade.selectDoctorByUcBdIdList(ucBdId);
            if (result.isSuccess() && result.getData() != null) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("BdRemotePlus调用ucUserFacade.selectDoctorByUcBdId失败", e);
        }
        return new ArrayList<>();
    }

    public BsUserInfoVO selectByUcUserId(Long ucBdId) {
        try {
            log.info("selectByUcUserId.ucBdId集合参数:{}", ucBdId);
            Result<BsUserInfoVO> result = ucUserFacade.selectByUcUserId(ucBdId);
            if (result.isSuccess() && result.getData() != null) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("BdRemotePlus调用ucUserFacade.selectByUcUserId失败", e);
        }
        return null;
    }

    public Long getBdUcUserIdByDoctorId(Long ucDoctorId) {
        if (null == ucDoctorId) {
            return null;
        }
        try {
            Result<Long> result = ucUserFacade.getBdUcUserIdByDoctorId(ucDoctorId);
            if (null != result && result.isSuccess()) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("调用ucUserFacade.getBdUcUserIdByDoctorId失败", e);
        }
        return null;
    }
}
