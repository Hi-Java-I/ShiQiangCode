package com.naiterui.ehp.bs.patient.controller.wechat;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.utils.UserUtil;
import com.naiterui.ehp.bp.bo.patient.wechat.PatientCheckAttentionRequest;
import com.naiterui.ehp.bp.bo.patient.wechat.PatientCheckAttentionVO;
import com.naiterui.ehp.bs.patient.service.wechat.PatientOfficialAccountService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * 患者微信公众号相关内容
 *
 * @author liuqiuyi
 * @date 2024/4/18 10:33
 */
@RequestMapping("/official-account")
@RestController
public class PatientOfficialAccountController {

    @Resource
    PatientOfficialAccountService patientOfficialAccountService;

    /**
     * 校验患者是否关注公众号
     *
     * @author liuqiuyi
     * @date 2024/4/18 14:10
     */
    @PostMapping("/check/attention")
    public Result<PatientCheckAttentionVO> checkAttention(@RequestBody PatientCheckAttentionRequest patientCheckAttentionRequest) {
        return Result.success(patientOfficialAccountService.checkAttention(patientCheckAttentionRequest, UserUtil.getUserId()));
    }

    /**
     * 保存患者点击链接事件
     *
     * @author liuqiuyi
     * @date 2024/4/18 14:12
     */
    @PostMapping("/save/get-attention-event")
    public Result<Void> saveGetAttentionEvent(@RequestBody PatientCheckAttentionRequest patientCheckAttentionRequest) {
        patientOfficialAccountService.saveGetAttentionEvent(patientCheckAttentionRequest, UserUtil.getUserId());
        return Result.success();
    }
}
