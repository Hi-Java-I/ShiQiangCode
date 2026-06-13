package com.naiterui.ehp.bs.recommend.service;

import com.drstrong.health.product.model.response.chinese.ChineseSkuInfoExtendVO;
import com.naiterui.ehp.bp.bo.doctor.RecomUserInfoBO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.recommend.bean.DrMedicationRecomInfo;
import com.naiterui.ehp.bs.recommend.bean.MedicationRecom;
import com.naiterui.ehp.bs.recommend.vo.RecomResultVO;
import com.naiterui.ehp.bs.recommend.vo.RecomVO;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.ChineseMedicinePrescriptionAddVO;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.ChineseMedicinePrescriptionVO;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.ChineseMedicineSaveCheckRequest;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.ChineseMedicineSaveVO;
import com.naiterui.ehp.bs.recommend.vo.chinese.res.ChineseMedicinePrescriptionDetailVO;
import com.naiterui.ehp.bs.recommend.vo.chinese.res.ChineseMedicineSaveCheckResultVO;
import com.naiterui.ehp.bs.recommend.vo.chinese.res.PharmacyRemarkVO;
import com.naiterui.ehp.bs.recommend.vo.dto.RecomEsignDTO;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 中药处方service
 */
public interface IChineseMedicinePrescriptionService {

    /**
     * 开方前的业务检查
     *
     * @param addVO 请求入参
     * @author liuqiuyi
     * @date 2022/12/9 10:56
     */
    void checkAddMedicineParam(ChineseMedicinePrescriptionAddVO addVO, String version);

    /**
     * 中医处方开具
     *
     * @param addVO
     * @return
     */
    ResponseVO<RecomVO> add(ChineseMedicinePrescriptionAddVO addVO, RecomEsignDTO recomEsignDTO) throws BusinessException;

    /**
     * 发送推荐
     *
     * @param doctorId
     * @param recomId
     * @param force
     * @return
     */
    RecomResultVO saveRecomConfirm(Long doctorId, Long recomId, Boolean force) throws BusinessException;

    /**
     * 医生端处方详情
     *
     * @param recomId
     * @return
     */
    ChineseMedicinePrescriptionDetailVO detail(Long recomId, boolean fromPatient) throws BusinessException;

    void initDetail();


    /**
     * 发送中药推荐V2
     *
     * @param confirmVO
     * @param
     * @return
     * @throws BusinessException
     */
    RecomResultVO saveRecomConfirmIm(ChineseMedicinePrescriptionVO confirmVO) throws BusinessException;

    /**
     * 获取签署链接
     *
     * @param recomEsignDTO
     * @return
     */
    String eSignLink(RecomEsignDTO recomEsignDTO);

    String savePrescriptionFile(RecomUserInfoBO userInfo, MedicationRecom recom, DrMedicationRecomInfo info, ChineseMedicinePrescriptionAddVO addVO);

    PharmacyRemarkVO getPharmacyRemark(Long ucDoctorId) throws BusinessException;

    Map<Long, Integer> getMedicineValidByIds(List<Long> medicineIds) throws BusinessException;

    /**
     * 记录医生用药声明
     *
     * @param addVO 参数
     * @author liuqiuyi
     * @date 2022/12/9 15:52
     */
    void sendUseMedicineStatementMsg(ChineseMedicinePrescriptionAddVO addVO, Long recomId);

    /**
     * 中药开方前的数据校验
     *
     * @param medicineSaveCheckRequest 入参
     * @return 校验结果
     * @author liuqiuyi
     * @date 2022/12/19 10:35
     */
    ChineseMedicineSaveCheckResultVO chineseMedicineSaveCheck(ChineseMedicineSaveCheckRequest medicineSaveCheckRequest);

    /**
     * 进行开方前的库存校验
     *
     * @param chineseMedicineSaveVOList 药材id和克数
     * @return 库存不足的药材
     * @author liuqiuyi
     * @date 2022/12/20 16:19
     */
    Set<Long> checkStockIsOk(List<ChineseMedicineSaveVO> chineseMedicineSaveVOList, Long ucDoctorId);

    Set<ChineseSkuInfoExtendVO> checkStockIsOkV2(List<ChineseMedicineSaveVO> chineseMedicineSaveVOList, Long ucDoctorId);


    /**
     * 保存协定方
     *
     * @param vo
     * @return
     * @throws BusinessException
     * @author zhangzhenwu
     */
    RecomVO saveProtocolPrescription(ChineseMedicinePrescriptionAddVO vo) throws BusinessException;

    /**
     * 发送价格计算mq
     * @param parentSn
     */

    void calculationChineseSkuPrice(String parentSn);
}
