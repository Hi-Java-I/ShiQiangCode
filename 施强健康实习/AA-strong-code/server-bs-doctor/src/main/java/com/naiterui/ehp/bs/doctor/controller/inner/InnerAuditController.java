package com.naiterui.ehp.bs.doctor.controller.inner;

import com.naiterui.ehp.bp.bo.doctor.DoctorAuditParamBO;
import com.naiterui.ehp.bp.bo.doctor.DoctorInfoParamBO;
import com.naiterui.ehp.bp.bo.doctor.RecordParamAuditBO;
import com.naiterui.ehp.bp.support.exception.BaseExceptionCodes;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.doctor.exception.ExceptionCodes;
import com.naiterui.ehp.bs.doctor.service.IAuditService;
import com.naiterui.ehp.bs.doctor.vo.DoctorInfoRequest;
import org.apache.commons.codec.Charsets;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;

@RestController
@RequestMapping("inner/audit")
public class InnerAuditController {

    private static final Logger LOGGER = LoggerFactory.getLogger(InnerAuditController.class);

    @Autowired
    private IAuditService auditService;

    /**
     * 医生暂存
     *
     */
    @PostMapping("auth/store")
    public ResponseVO<Void> authStore(@RequestHeader("operator") String operator, @RequestBody DoctorInfoParamBO paramBO) throws BusinessException {
        try {
            operator = URLDecoder.decode(operator, Charsets.UTF_8.name());
        } catch (UnsupportedEncodingException ignored) {
        }
        LOGGER.info("操作人:{} 医生认证审核状态更新 {}", operator, paramBO);
        auditService.updateAuthStore(operator, paramBO);
        return PublicService.returnResponseVO(BaseExceptionCodes.SUCCESS);
    }

    /**
     * 医生认证审核
     *
     * @param audit param
     *
     * @return
     *
     * @throws BusinessException
     */
    @PostMapping("auth/save")
    public ResponseVO<Void> authAudit(@RequestHeader("operator") String operator, @RequestBody DoctorAuditParamBO audit) throws BusinessException {
        try {
            operator = URLDecoder.decode(operator, Charsets.UTF_8.name());
        } catch (UnsupportedEncodingException ignored) {
        }

        LOGGER.info("操作人:{} 医生认证审核状态更新 {}", operator, audit);

        if (audit.validate()) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }

        auditService.updateAuthAudit(operator, audit);

        return PublicService.returnResponseVO(BaseExceptionCodes.SUCCESS);
    }

    /**
     * 新医生认证审核
     */
    @PostMapping("auth/save/new")
    public ResponseVO<Void> authAuditNew(@RequestHeader("operator") String operator, @RequestBody DoctorInfoRequest audit) throws BusinessException {
        try {
            operator = URLDecoder.decode(operator, Charsets.UTF_8.name());
        } catch (UnsupportedEncodingException ignored) {
        }

        LOGGER.info("操作人:{} 医生认证审核状态更新 {}", operator, audit.getAuditRecord());

        if (audit.getAuditRecord().validate()) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }

        auditService.updateAuthAuditNew(operator, audit);

        return PublicService.returnResponseVO(BaseExceptionCodes.SUCCESS);
    }

    /**
     * 医生备案审核
     *
     * @param audit param
     *
     * @return
     *
     * @throws BusinessException
     */
    @PostMapping("record/save")
    public ResponseVO<Void> recordAudit(@RequestHeader("operator") String operator, @RequestBody RecordParamAuditBO audit) throws BusinessException {
        try {
            operator = URLDecoder.decode(operator, Charsets.UTF_8.name());
        } catch (UnsupportedEncodingException ignored) {
        }
        LOGGER.info("操作人:{} 医生备案审核保存 {}", operator, audit);
        if (audit.validate()) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        auditService.saveRecordInfo(operator, audit,false);

        return PublicService.returnResponseVO(BaseExceptionCodes.SUCCESS);
    }

}
