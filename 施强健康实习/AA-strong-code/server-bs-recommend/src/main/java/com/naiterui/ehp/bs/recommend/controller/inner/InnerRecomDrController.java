package com.naiterui.ehp.bs.recommend.controller.inner;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.model.CommonResponse;
import com.naiterui.ehp.bp.bo.recommend.MedicationRecomBO;
import com.naiterui.ehp.bp.bo.recommend.MedicationRecomDetailBO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bp.utils.date.DateUtil;
import com.naiterui.ehp.bp.utils.lang.StringUtil;
import com.naiterui.ehp.bs.recommend.exception.ExceptionCodes;
import com.naiterui.ehp.bs.recommend.service.IDrPtRecomService;
import com.naiterui.ehp.bs.recommend.service.IESignAcSignService;
import com.naiterui.ehp.bs.recommend.vo.ModifyDoctorAgencyListSeal;
import com.naiterui.ehp.bs.recommend.vo.ModifyDoctorAgencySeal;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.time.LocalDate;
import java.util.Date;
import java.util.List;
import java.util.Set;

/**
 * 医生端调用推荐服务接口(hessian迁移)
 *
 * @author guoyongxiang
 * @date 2019-06-28 14:54
 * @since 1.0.0
 */
@RequestMapping("inner/dr/recom")
@RestController
public class InnerRecomDrController {

    private static final Logger LOGGER = LoggerFactory.getLogger(InnerRecomDrController.class);

    @Autowired
    private IDrPtRecomService drPtRecomService;
    @Autowired
    private IESignAcSignService eSignAcSignService;


    @RequestMapping("details")
    public ResponseVO<List<MedicationRecomDetailBO>> details(String recommendIds) {
        Set<Long> recomIdSet = StringUtil.convertLongStr2Set(recommendIds, ",");
        List<MedicationRecomDetailBO> detailBOList = drPtRecomService.getRecomDetails(recomIdSet);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, detailBOList);
    }


    @RequestMapping("specifyday")
    public ResponseVO<List<MedicationRecomBO>> specifyday(Integer recomStatus, String start, String end) {
        Date startDate = DateUtil.parseStrToDateTime(start);
        Date endDate = DateUtil.parseStrToDateTime(end);
        List<MedicationRecomBO> list = drPtRecomService.getSpecifydayRecom(recomStatus, startDate, endDate);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, list);
    }

    /**
     * 电子签名-修改登记手机号(与医生客户端手机号变更同步操作)
     *
     * @param doctorId
     * @param phone
     *
     * @return
     *
     * @throws BusinessException
     */

    @RequestMapping("esign/phone/modify")
    public ResponseVO<Void> esignPhoneModify(Long doctorId, String phone) throws BusinessException {
        LOGGER.info("电子签名-修改签名通知手机号 doctorId:{}, phone:{}", doctorId, phone);
        eSignAcSignService.modifyPhoneForDr(doctorId, phone);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }

    /**
     * 注册电子签名用户-医生
     *
     * @param doctorId
     *
     * @return
     *
     * @throws BusinessException
     * @throws IOException
     */

    @PostMapping("esign/user/add")
    public ResponseVO<Void> eSignUserAdd(Long doctorId,Integer agencyId) throws BusinessException, IOException {
        LOGGER.info("请求创建电子签名用户 doctorId:{},agencyId:{}", doctorId,agencyId);
        eSignAcSignService.addSignUser(doctorId,agencyId);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }

    /**
     * 批量注册电子签名用户-医生
     *
     * @param doctorId
     *
     * @return
     *
     * @throws BusinessException
     * @throws IOException
     */
    @PostMapping("esign/user/adds")
    public ResponseVO<Void> eSignUserAdd(@RequestBody ModifyDoctorAgencySeal userAdd) throws BusinessException, IOException {
        List<Long> doctorIdList = userAdd.getDoctorIdList();
        Integer agencyId = userAdd.getAgencyId();
        for (Long doctorId : doctorIdList) {
            eSignAcSignService.addSignUser(doctorId,agencyId);
        }
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }
    /**
     * 创建签章图片
     *
     * @param doctorId
     *
     * @return
     *
     * @throws BusinessException
     * @throws IOException
     */

    @PostMapping("esign/seal/dr/add")
    public ResponseVO<Void> eSignSealAdd(Long doctorId,Integer agencyId) throws BusinessException, IOException {
        LOGGER.info("请求创建签章图片 doctorId:{}", doctorId);
        eSignAcSignService.addDrSeal(doctorId,agencyId);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }

    @PostMapping("esign/seal/dr/modify")
    public ResponseVO<Void> eSignSealModify(@RequestParam("doctorId") Long doctorId, @RequestParam("doctorName") String doctorName, @RequestParam("agencyId") Integer agencyId) throws BusinessException, IOException {
        LOGGER.info("请求修改签章图片 doctorId:{}, doctorName:{}, agencyId:{}", doctorId, doctorName, agencyId);
        eSignAcSignService.modifyDrSeal(doctorId, agencyId, doctorName);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }

    /**
     * 批量更新医生签名章、药师签名章
     */
    @PostMapping("esign/seal/updateDoctorAndRecomDrug")
    public ResponseVO<Void> updateDoctorAndRecomDrug(@RequestBody ModifyDoctorAgencyListSeal modifyDoctorAgencyListSeal){
        LOGGER.info("批量更新医生签名章、药师签名章");
        eSignAcSignService.updateDoctorAndRecomDrug(modifyDoctorAgencyListSeal);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }

    /**
     * 批量创建医生签章图片
     * @param modifyDoctorAgencySeal
     * @return
     * @throws BusinessException
     * @throws IOException
     */
    @PostMapping("modifyDoctorAgencySeal")
    public ResponseVO<Void> modifyDoctorAgencySeal(@RequestBody ModifyDoctorAgencySeal modifyDoctorAgencySeal) throws BusinessException, IOException {
        LOGGER.info("批量请求创建签章图片 modifyDoctorAgencySeal:{}", JSON.toJSONString(modifyDoctorAgencySeal));
        eSignAcSignService.modifyDoctorAgencySeal(modifyDoctorAgencySeal);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }

    /**
     * 根据时间获取已备案医生id集合
     * @param localDate
     * @return
     */
    @PostMapping("getNewDoctorIdListByLocalDate")
    public CommonResponse<List<Long>> getNewDoctorIdListByLocalDate(@RequestParam("localDate") LocalDate localDate) {
        LOGGER.info("根据时间获取已备案医生id集合 getNewDoctorIdListByLocalDate:{}", localDate);
        List<Long> list = eSignAcSignService.getNewDoctorIdListByLocalDate(localDate);
        return CommonResponse.success(list);
    }

}
