package com.naiterui.ehp.bs.cms.modules.supervision.service;

import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import com.naiterui.ehp.bs.cms.modules.supervision.utils.HisResponseTO;

import javax.servlet.http.HttpServletResponse;

/**
 * @Auther: lw
 * @Date: 2020/6/14
 * @Description:
 */
public interface SuperScheduleService {
    /**
     * 在线咨询信息推送接口
     */
    ResponseEntity<HisResponseTO> uploadConsultIndicators();

    /**
     * 在线复诊信息推送接口
     */
    ResponseEntity<HisResponseTO> uploadReferralIndicators();

    /**
     * 在线处方信息推送接口
     */
    ResponseEntity<HisResponseTO> uploadRecipeIndicators();

    /**
     * 在线处方核销（配送、发药、购药）
     */
    ResponseEntity<HisResponseTO> uploadRecipeVerificationIndicators();
    /**
     * 评价信息
     */
    ResponseEntity<HisResponseTO> uploadBusinessInfoAfter() throws Exception;
    /**
     * 发送监管之前自己看数据
     */
    void exportData(HttpServletResponse response) throws Exception;
}