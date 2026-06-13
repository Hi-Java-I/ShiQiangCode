package com.naiterui.ehp.bs.doctor.utils;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.api.UcUserFacade;
import com.drstrong.health.user.dto.BusinessUserIdDTO;
import com.drstrong.health.user.vo.UcUserIdVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * @author Mars
 * @description 患者用户工具类
 * @createDate 2021/9/9 19:24
 */
@Component
@Slf4j
public class UcDoctorUtil {

    private static UcUserFacade ucUserFacade;

    @Autowired
    public UcDoctorUtil(UcUserFacade ucUserFacade) {
        UcDoctorUtil.ucUserFacade = ucUserFacade;
    }

    /**
     * @description: 通过患者信息列表获取对应的机构id
     * @param: patientList 患者信息列表
     * @author: Mars
     * @date: 2021/9/9 19:24
     */
    public static Long getUcDoctorIdByDoctorId(Long doctorId) {
        if (Objects.isNull(doctorId)) {
            return 0L;
        }
        if (ucUserFacade == null) {
            log.error("注入ucUserFacade失败！");
            return 0L;
        }

        try {
            Result<UcUserIdVO> ucUserResult = ucUserFacade.businessId2ucId(BusinessUserIdDTO.builder().doctorId(doctorId).build());
            Long ucDoctorId = ucUserResult.getData().getUcDoctorId();
            return Objects.isNull(ucDoctorId) ? 0L : ucDoctorId;
        } catch (Exception e) {
            e.printStackTrace();
            log.error("UcDoctorUtil getUcDoctorIdByDoctorId出现异常, msg={}", e.getMessage());
        }

        return 0L;
    }

}
