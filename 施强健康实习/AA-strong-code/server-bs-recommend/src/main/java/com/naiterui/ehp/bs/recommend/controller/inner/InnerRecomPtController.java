package com.naiterui.ehp.bs.recommend.controller.inner;


import cn.hutool.core.util.NumberUtil;
import com.drstrong.health.common.vo.prescription.UnitePrescriptionDetailVO;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bp.bo.recommend.MedicationRecomPaBO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.recommend.bean.DrHealthPrescription;
import com.naiterui.ehp.bs.recommend.bean.DrHealthPrescriptionDetail;
import com.naiterui.ehp.bs.recommend.bean.MedicationRecom;
import com.naiterui.ehp.bs.recommend.bean.MedicationRecomDetail;
import com.naiterui.ehp.bs.recommend.dao.IDrHealthPrescriptionDao;
import com.naiterui.ehp.bs.recommend.dao.IDrHealthPrescriptionDetailDao;
import com.naiterui.ehp.bs.recommend.dao.IMedicationRecomDao;
import com.naiterui.ehp.bs.recommend.dao.IMedicationRecomDetailDao;
import com.naiterui.ehp.bs.recommend.dto.LatestPrescriptionDoctorDTO;
import com.naiterui.ehp.bs.recommend.enums.RecommendTypeEnum;
import com.naiterui.ehp.bs.recommend.exception.ExceptionCodes;
import com.naiterui.ehp.bs.recommend.service.IDrPtRecomService;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionService;
import com.naiterui.ehp.bs.recommend.util.BigDecimalUtil;
import com.naiterui.ehp.bs.recommend.vo.dto.MedicationRecomDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * @author guoyongxiang
 * @date 2019-06-28 19:53
 * @since 1.0.0
 */
@RequestMapping("inner/pt/recom")
@RestController
public class InnerRecomPtController {

    @Autowired
    private IDrPtRecomService drPtRecomService;

    @Autowired
    private IMedicationRecomDao medicationRecomDao;

    @Autowired
    private IMedicationRecomDetailDao medicationRecomDetailDao;

    @Autowired
    private IDrHealthPrescriptionDao drHealthPrescriptionDao;

    @Autowired
    private IDrHealthPrescriptionDetailDao healthPrescriptionDetailDao;

    @Resource
    private IPrescriptionService prescriptionService;

    @Value("${new.income.version:false}")
    private Boolean newVersion;

    /**
     * 患者端处方列表
     *
     * @param patientId
     * @param doctorId
     * @param consultId
     * @param page
     * @param num
     *
     * @return
     */

    @RequestMapping("drugList")
    public ResponseVO<PageVO<MedicationRecomPaBO>> getRecomDrugList(Long patientId, Long doctorId, Long consultId, int page, int num) {
        PageVO<MedicationRecomPaBO> pageVO = drPtRecomService.getRecomDrugList(patientId, doctorId, consultId, page, num);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, pageVO);
    }

    /**
     * 获取处方信息(类型,价格)
     *
     * @param id
     * @return
     */
    @RequestMapping("getRecomInfo")
    ResponseVO<MedicationRecomDTO> getRecomInfo(@RequestParam("id") Long id, @RequestParam("type") int type) {
        MedicationRecomDTO medicationRecomDTO = new MedicationRecomDTO();
        BigDecimal price = BigDecimal.ZERO;
        if (type == RecommendTypeEnum.RECOM.getValue()) {
            MedicationRecom medicationRecom = medicationRecomDao.getMedicationRecomById(id);
            //西药价格 需明细表计算
            if (medicationRecom.getOrderAmount() == null) {
                List<MedicationRecomDetail> detailsByRecomId = medicationRecomDetailDao.getDetailsByRecomId(id);
                for (MedicationRecomDetail medicationRecomDetail : detailsByRecomId) {
                    price = price.add(new BigDecimal(medicationRecomDetail.getSalePrice() * medicationRecomDetail.getQuantity()).divide(new BigDecimal(100), 2, BigDecimal.ROUND_DOWN));
                }
            } else {
                //中药价格直接取字段
                price = new BigDecimal(medicationRecom.getOrderAmount()).divide(new BigDecimal(100), 2, BigDecimal.ROUND_DOWN);
            }
            medicationRecomDTO.setRecomType(medicationRecom.getRecomType() == 1 ? "西药处方" : "中药处方");
        } else {
            List<DrHealthPrescriptionDetail> healthPrescriptionDetails = healthPrescriptionDetailDao.findByPrescriptionId(id);
            for (DrHealthPrescriptionDetail healthPrescriptionDetail : healthPrescriptionDetails) {
                price = price .add(new BigDecimal(healthPrescriptionDetail.getSalePrice() * healthPrescriptionDetail.getQuantity()).divide(new BigDecimal(100),2,BigDecimal.ROUND_DOWN));
            }
            medicationRecomDTO.setRecomType("健康辅助方");
        }
        medicationRecomDTO.setPrice(String.valueOf(price));

        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS,medicationRecomDTO);
    }

    @RequestMapping("getUnitePrescriptionDetail")
    ResponseVO<MedicationRecomDTO> getUnitePrescriptionDetail(@RequestParam("prescriptionSn") String prescriptionSn) {
        MedicationRecomDTO medicationRecomDTO = new MedicationRecomDTO();
        UnitePrescriptionDetailVO unitePrescriptionDetailVO = prescriptionService.unitePrescriptionDetail(prescriptionSn, null, null);
        medicationRecomDTO.setPrice(NumberUtil.toStr(unitePrescriptionDetailVO.getMedicineAmount()));
        if (newVersion) {
            medicationRecomDTO.setPrice(unitePrescriptionDetailVO.getTreatmentPlanFee().add(unitePrescriptionDetailVO.getCureServiceAmount()).setScale(2, RoundingMode.HALF_UP).toPlainString());
        }
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, medicationRecomDTO);
    }

    @GetMapping("ifExistRecom")
    public ResponseVO<Boolean> getRecomDrugList(@RequestParam("patientId") Long patientId, @RequestParam("doctorId") Long doctorId) {
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, drPtRecomService.getIfExistRecomByPatientId(patientId, doctorId));
    }


    /**
     * 获取患者最新一次处方的医生信息
     * @param ucPatientId
     * @return
     */
    @GetMapping("getLatestPrescriptionDoctor")
    public ResponseVO<LatestPrescriptionDoctorDTO> getLatestPrescriptionDoctor(@RequestParam("ucPatientId") Long ucPatientId) {
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, drPtRecomService.getLatestPrescriptionDoctor(ucPatientId));
    }

    /**
     * 修改药师章
     */
    @PostMapping("esign/seal/dr/modify")
    public ResponseVO<Void> eSignSealModify(@RequestParam("pharmacistId") Long pharmacistId, @RequestParam("pharmacistName") String pharmacistName, @RequestParam("agencyId") Integer agencyId) throws BusinessException, IOException {
        drPtRecomService.modifyDrSeal(pharmacistId, agencyId, pharmacistName);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }
}


