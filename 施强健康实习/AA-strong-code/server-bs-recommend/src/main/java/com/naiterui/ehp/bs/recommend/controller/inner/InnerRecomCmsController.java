package com.naiterui.ehp.bs.recommend.controller.inner;

import com.naiterui.ehp.bp.bo.recommend.param.RecomAuditParamBO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.recommend.bean.RecomAuditLog;
import com.naiterui.ehp.bs.recommend.exception.ExceptionCodes;
import com.naiterui.ehp.bs.recommend.service.DrModifyPrescriptionRecomLogService;
import com.naiterui.ehp.bs.recommend.service.IESignAcSignService;
import com.naiterui.ehp.bs.recommend.service.IRecomAuditService;
import com.naiterui.ehp.bs.recommend.service.IRecomEsignPharmacistService;
import com.naiterui.ehp.bs.recommend.vo.DrModifyPrescriptionRecomLogVO;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.NotNull;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;

/**
 * @author guoyongxiang
 * @date 2019-06-18 19:41
 * @since 1.0.0
 */
@Validated
@RequestMapping("inner/recom/cms")
@RestController
public class InnerRecomCmsController {

    private static final Logger LOGGER = LoggerFactory.getLogger(InnerRecomCmsController.class);

    @Autowired
    private IRecomAuditService recomAuditService;
    @Autowired
    private IRecomEsignPharmacistService recomPharmacistUserService;
    @Autowired
    private IESignAcSignService ieSignAcSignService;
    @Autowired
    private DrModifyPrescriptionRecomLogService drModifyPrescriptionRecomLogService;

    /**
     * 处方审核
     *
     * @param recomId
     * @param status
     * @param remark
     *
     * @return
     *
     * @throws BusinessException
     */
    @PostMapping("audit")
    public ResponseVO<Void> audit(RecomAuditParamBO auditParamBO, @RequestHeader String operator) throws BusinessException,
            UnsupportedEncodingException {

        if (RecomAuditLog.AUDIT_STATUS_REJECT == auditParamBO.getStatus() && StringUtils.isBlank(auditParamBO.getRemark())) {
            LOGGER.warn("审核不通过，原因必填 recomId:{}, status:{}", auditParamBO.getRecomId(), auditParamBO.getStatus());
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        String oper = StringUtils.isEmpty(operator) ? "" : URLDecoder.decode(operator, "UTF-8");
        recomAuditService.audit(auditParamBO, oper);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }

    /**
     * 设置审核开关
     *
     * @param auditType
     * @param remark
     *
     * @return
     *
     * @throws BusinessException
     */
    @PostMapping("audit/config")
    public ResponseVO<Void> auditConfig(Integer auditType, String remark, String operator) throws BusinessException {
        recomAuditService.auditConfig(auditType, remark, operator);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }

    /**
     * 创建药师用户
     *
     * @param pharmacistId
     * @param name
     * @param idCard
     * @param phone
     *
     * @return
     *
     * @throws BusinessException
     */
    @PostMapping("esign/pharmacist/add")
    public ResponseVO<Void> eSignUserAdd(@NotNull(message = "药师ID不能为空") Long pharmacistId, @NotNull(message = "药师姓名不能为空") String name,
                                         @NotNull(message = "身份证号不能为空") String idCard,
                                         @NotNull(message = "手机号不能为空") String phone,
                                         Integer agencyId ) throws BusinessException,
            IOException {
        LOGGER.info("请求创建电子签名用户 pharmacistId:{}, name:{}, anencyId:{}", pharmacistId, name, agencyId);
        recomPharmacistUserService.addUser(pharmacistId, idCard, name, phone,agencyId);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }

    @RequestMapping("esign/pharmacist/setpwd")
    public ResponseVO<Void> setPhSignPwd(Long pharmacistId, String signPwd) throws BusinessException {
        LOGGER.info("设置药师电子签名密码 pharmacistId:{}, signPwd:{}", pharmacistId, signPwd);
        recomPharmacistUserService.setPhPwd(pharmacistId, signPwd);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }

    @PostMapping("esign/seal/ph/add")
    public ResponseVO<Void> eSignSealAdd(Long pharmacistId,Integer agencyId) throws IOException, BusinessException {
        LOGGER.info("请求创建药师签章图片 pharmacistId:{}，agencyId:{}", pharmacistId,agencyId);
        ieSignAcSignService.addPhSeal(pharmacistId,agencyId);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }

    /**
     * 获取医生修改推荐处方模板信息
     * @param recomId
     * @param prescriptionId
     * @return
     */
    @GetMapping("getDrModifyPrescriptionRecomLog")
    public ResponseVO<DrModifyPrescriptionRecomLogVO> getDrModifyPrescriptionRecomLog(Long recomId, Long prescriptionId) {
        return PublicService.returnResponseVO(drModifyPrescriptionRecomLogService.getDrModifyPrescriptionRecomLogByRecomId(recomId,prescriptionId));
    }
}
