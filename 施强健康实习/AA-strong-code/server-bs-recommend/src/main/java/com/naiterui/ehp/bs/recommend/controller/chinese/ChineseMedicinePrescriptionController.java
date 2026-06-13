package com.naiterui.ehp.bs.recommend.controller.chinese;

import com.alibaba.fastjson.JSONObject;
import com.naiterui.ehp.bp.bo.recommend.chinese.MedicineDetailBO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.recommend.exception.BusinessExceptionEnum;
import com.naiterui.ehp.bs.recommend.mapper.PrescriptionBlackListMapper;
import com.naiterui.ehp.bs.recommend.remote.IB2cFeignClient;
import com.naiterui.ehp.bs.recommend.service.IChineseMedicinePrescriptionService;
import com.naiterui.ehp.bs.recommend.swagger.Tags;
import com.naiterui.ehp.bs.recommend.util.BeanValidatorUtil;
import com.naiterui.ehp.bs.recommend.vo.RecomResultVO;
import com.naiterui.ehp.bs.recommend.vo.RecomVO;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.ChineseMedicinePrescriptionAddVO;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.ChineseMedicinePrescriptionConfirmVO;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.Diagnosis;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.MedicineDetail;
import com.naiterui.ehp.bs.recommend.vo.chinese.res.ChineseMedicinePrescriptionDetailVO;
import com.naiterui.ehp.bs.recommend.vo.dto.RecomEsignDTO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.Assert;
import org.springframework.util.CollectionUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Validated
@RestController
@Api(tags = Tags.CHINESE_MEDICINE_PRESCRIPTION)
@RequestMapping("chinese/medicine/prescription")
public class ChineseMedicinePrescriptionController {

    @Autowired
    private IChineseMedicinePrescriptionService chineseMedicinePrescriptionService;
    @Autowired
    private IB2cFeignClient b2cFeignClient;
    @Autowired
    private PrescriptionBlackListMapper prescriptionBlackListMapper;

    @ApiOperation(value = "初始化中医处方详情")
    @GetMapping("/initDetail")
    public ResponseVO<Boolean> initDetail(){
        chineseMedicinePrescriptionService.initDetail();
        return PublicService.returnResponseVO(true);
    }

    @ApiOperation(value = "中医处方开具")
    @PostMapping("/add")
    public ResponseVO<RecomVO> add(@RequestBody @Valid ChineseMedicinePrescriptionAddVO addVO, @RequestHeader String _v) throws BusinessException {
        log.info("中医处方开具参数：{}", JSONObject.toJSONString(addVO));
        int blackCount = prescriptionBlackListMapper.getBlackListByDoctorId(addVO.getDoctorId());
        if (blackCount > 0){
            return PublicService.returnResponseVO(BusinessExceptionEnum.DOCTOR_IS_PRESCRIPTION_BLACK_LIST.getCode(),
                    BusinessExceptionEnum.DOCTOR_IS_PRESCRIPTION_BLACK_LIST.getValue(), null);
        }
        BeanValidatorUtil.check(addVO.getUsage());
        BeanValidatorUtil.check(addVO.getSummation());
        List<Diagnosis> diagnoses = addVO.getDiagnoses();
        for (Diagnosis diagnosis : diagnoses) {
            BeanValidatorUtil.check(diagnosis);
        }
        List<MedicineDetail> medicineDetails = addVO.getMedicineDetails();
        List<Long> ids = new ArrayList<>();
        Map<Long, String> medicineDetailMap = new HashMap<>();
        for (MedicineDetail medicineDetail : medicineDetails) {
            BeanValidatorUtil.check(medicineDetail);
            ids.add(medicineDetail.getId());
            medicineDetailMap.put(medicineDetail.getId(), medicineDetail.getName());
        }
//        List<MedicineDetailBO> medicineDetailBOList = b2cFeignClient.getValidByIds(ids);
        //中药材 调用商城查询
        List<MedicineDetailBO> medicineDetailBOList = b2cFeignClient.getValidByIdsMall(ids, addVO.getDoctorId(), null);
        Map<Long, String> medicineDetailBOMap = new HashMap<>();
        if (!CollectionUtils.isEmpty(medicineDetailBOList)) {
            medicineDetailBOMap = medicineDetailBOList.stream()
                    .collect(Collectors.toMap(MedicineDetailBO::getId, MedicineDetailBO::getName));
        }
        StringBuilder sb = new StringBuilder();
        for (Long id : ids) {
            if (medicineDetailBOMap.get(id) == null) {
                sb.append(medicineDetailMap.get(id) + "、");
            }
        }
        if (sb.length() > 0) {
            return PublicService.returnResponseVO(BusinessExceptionEnum.MEDICINE_IS_OFF.getCode(),
                    sb.substring(0, sb.length() - 1) + "已下架", null);
        }
        RecomEsignDTO recomEsignDTO = new RecomEsignDTO();
        return chineseMedicinePrescriptionService.add(addVO, recomEsignDTO);
    }

    @ApiOperation(value = "中医处方开具确认")
    @PostMapping("/confirm")
    @Deprecated
    public ResponseVO<RecomResultVO> confirm(@RequestBody @Valid ChineseMedicinePrescriptionConfirmVO confirmVO) throws BusinessException {
        log.info("中医处方开具确认参数：{}", JSONObject.toJSONString(confirmVO));
        RecomResultVO vo = this.chineseMedicinePrescriptionService.saveRecomConfirm(confirmVO.getDoctorId(), confirmVO.getRecomId(), confirmVO.getForce());
        return PublicService.returnResponseVO(vo);
    }

    @ApiOperation(value = "线上处方详情-中药")
    @PostMapping("/detail")
    public ResponseVO<ChineseMedicinePrescriptionDetailVO> detail(Long recomId) throws BusinessException {
        Assert.notNull(recomId, "处方ID不能为空");
        ChineseMedicinePrescriptionDetailVO vo = chineseMedicinePrescriptionService.detail(recomId, false);
        return PublicService.returnResponseVO(vo.updateRecommendStatus());
    }

    @ApiOperation(value = "患者中医处方详情")
    @PostMapping("/patient/detail")
    public ResponseVO<ChineseMedicinePrescriptionDetailVO> patientDetail(Long recomId) throws BusinessException {
        Assert.notNull(recomId, "处方ID不能为空");
        ChineseMedicinePrescriptionDetailVO vo = chineseMedicinePrescriptionService.detail(recomId, true);
        return PublicService.returnResponseVO(vo);
    }

}
