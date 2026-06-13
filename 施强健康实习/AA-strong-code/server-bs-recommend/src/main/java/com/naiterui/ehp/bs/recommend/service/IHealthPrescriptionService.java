package com.naiterui.ehp.bs.recommend.service;

import com.drstrong.health.common.dto.prescription.HealthPrescirptUnCureDTO;
import com.drstrong.health.order.model.old.prescription.MallPrescriptionDTO;
import com.naiterui.common.repository.page.PageParamVO;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.recommend.bean.DrHealthPrescription;
import com.naiterui.ehp.bs.recommend.bean.DrHealthPrescriptionDetail;
import com.naiterui.ehp.bs.recommend.dto.MallPrescriptionBaseInfoDTO;
import com.naiterui.ehp.bs.recommend.dto.PrescriptionDTO;
import com.naiterui.ehp.bs.recommend.vo.health.*;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 健康辅助方服务
 */
public interface IHealthPrescriptionService {

	/**
	 * 健康辅助方初始化
	 * @param doctorId 医生ID
	 * @param patientId 患者ID
	 */
	HealthPrescriptionDetailVO init(Long doctorId, Long patientId) throws BusinessException;


	/**
	 * 【用户中心】 健康辅助方初始化
	 * @param doctorId
	 * @param patientId
	 * @return
	 * @throws BusinessException
	 */
	HealthPrescriptionDetailVO initByUserCenter(Long doctorId, Long patientId) throws BusinessException;

	/**
	 * 开健康辅助方
	 * @param param 参数对象
	 * @return 健康辅助方
	 */
	DrHealthPrescription save(HealthPrescriptionParam param) throws BusinessException;

	/**
	 * 【用户中心】 开健康辅助方
	 * @param param
	 * @return
	 * @throws BusinessException
	 */
	@Deprecated
	DrHealthPrescription saveByUserCenter(HealthPrescriptionParam param) throws BusinessException;


	/**
	 * 【健康商城】 开健康辅助方
	 * @param param
	 * @return
	 * @throws BusinessException
	 */
	List<HealthPrescriptionResultVO> saveByMall(HealthPrescriptionParam param) throws BusinessException;

	/**
	 * 获取健康辅助方详情
	 * @param prescriptionId 辅助方ID
	 * @return 健康辅助方详情
	 */
	HealthPrescriptionDetailVO getDetail(Long prescriptionId) throws BusinessException;


	/**
	 * 获取 辅助方列表详情
	 *
	 * @param ids
	 * @return
	 */
	List<HealthPrescriptionVO> getHealthPrescriptionList(Set<Long> ids);

	List<HealthPrescriptionVO> getEffectiveHealthPrescriptionList(Set<Long> ids, boolean queryPolicyFlag);


	/**
	 * 健康商城获取辅助方列表
	 * @param ids
	 * @return
	 */
	List<MallPrescriptionDTO> getMallHealthPrescriptionList(Set<Long> ids);


	/**
	 * 获取 辅助方商品详情
	 * @param id
	 * @return
	 */
	List<DrHealthPrescriptionDetail> getHealthPrescriptionDetail(Long id);

	/**
	 * 我的健康辅助方(包含未购买和已购买)
	 * @param patientId 患者id
	 * @param isBought 已购、未购
	 * @param pageNum
	 * @param pageSize
	 * @return
	 */
	PageVO<HealthPrescriptionProductVO> getMyHealthPrescription(Long patientId, Boolean isBought,Integer pageNum, Integer pageSize)throws BusinessException;


	/**
	 * 我的健康辅助方(包含未购买和已购买) 【用户中心】
	 * @param patientId 患者id
	 * @param isBought 已购、未购
	 * @param pageNum
	 * @param pageSize
	 * @return
	 */
	PageVO<HealthPrescriptionProductVO> getMyHealthPrescriptionByUserCenter(Long patientId, Integer isBought,Integer pageNum, Integer pageSize);

	List<HealthPrescriptionProductVO> getMyHealthPrescriptionByUserCenterList(Long ucPatientId, Integer isBought, Long ucDoctorId);


	PageVO<HealthPrescriptionProductVO> getMyHealthPrescription(Long patientId, Integer isBought,Integer pageNum, Integer pageSize);

	/**
	 *
	 * @param ucPatientId
	 * @param isBought
	 * @param pageNum
	 * @param pageSize
	 * @return
	 */
	PageVO<HealthPrescriptionProductVO> getMyHealthPrescriptionByUserCenterV2(Long ucPatientId, Boolean isBought,Integer pageNum, Integer pageSize);
	/**
	 * 删除辅助方
	 * @param recomId
	 */
	void deleteHealthPrescription(Long recomId);

	/**
	 * 修改辅助方
	 */
	@Deprecated
	void updateHealthPrescription(List<Long> ids, Integer status);



	void updateHealthPrescriptionPrice(Long skuId, Integer price);

	List<HealthPrescriptionInfoVO> getInfo(Set<Long> prescriptionIds);

	HealthPrescriptionDetailVO getDetailByNote(String serialNumber) throws BusinessException;

	PageVO<HealthPrescriptionProductVO> getHealthPrescriptionListByPatientAndDoctor(PrescriptionDTO prescriptionDTO, PageParamVO pageParamVO);

	/**
	 * 健康辅助方列表
	 */
	List<HealthPrescriptionProductVO> getHealthPrescriptionListByIdList(List<Long> idList);

	/**
	 * 根据医患用户中心id，获最近的一次健康辅助方
	 *
	 * @param doctorId
	 * @param patientId
	 * @param num
	 * @return {@link DrHealthPrescription}
	 */
	List<DrHealthPrescription> getLastHealthPrescriptionByDoctorPatientId(Long doctorId, Long patientId, Integer num);


    /**
     * 根据医患用户中心id，获最近的一次健康辅助方
     *
     * @param doctorId
     * @param patientId
     * @param num
     * @param patientProfileId
     * @return {@link DrHealthPrescription}
     */
    List<DrHealthPrescription> getLastHealthPrescriptionByDoctorPatientIdAndPatientProfileId(Long doctorId, Long patientId, Integer num, Long patientProfileId);

	/**
	 * 根据医患id，获取最近的一次健康辅助方
	 *
	 * @param doctorId
	 * @param patientId
	 * @return {@link DrHealthPrescription}
	 */
	DrHealthPrescription getLastHealthPrescriptionByDoctorPatientId(Long doctorId, Long patientId);

	HealthPrescriptionDetaiNewlVO getNewDetail(Long prescriptionId);

	Map<String, List<DrHealthPrescriptionDetail>> getRecomDetailsByInstanceSn(Set<String> instanceSnList);

	List<DrHealthPrescription> queryBySnOrIds(Set<Long> ids, Set<String> recommendSnList);

	/**
	 * 健康辅助方联合处方数据初始化
	 */
	@Deprecated
	void initHealthPrescriptionData(HealthPrescriptionParam param);

	/**
	 * 根据Id获取健康辅助方
	 * @param idList  Id集合
	 * @return  健康辅助方详情集合
	 */
	List<HealthPrescriptionDetailVO> queryHealthPrescripByIds(List<Long> idList);

	/**
	 * 根据医患、日期查健康辅助方
	 * @param ucPatientId  患者ucUserId
	 * @param ucDoctorId   医生ucUserId
	 * @param dateList     时间集合
	 * @return 健康辅助方集合
	 */
	List<HealthPrescriptionDetailVO> getByDateListUcDoctorIdAndUcPatientId(Long ucPatientId, Long ucDoctorId, List<String> dateList);

	List<HealthPrescriptMaxInfoVO> selectOnlyHealthSetCancelCure(Date startDate, Date endDate);

	/**
	 * 根据日期获取单开健康辅助方无复诊日
	 * @param localDateTime
	 * @return
	 */
	List<HealthPrescirptUnCureDTO> selectOnlyHealthSetCancelCure(LocalDateTime localDateTime);

	/**
	 * 根据医患信息获取最后一次单开健康辅助方且是否有复诊日
	 * @param ucPatientId 患者ucUserId
	 * @param ucDoctorId  医生ucUserId
	 * @return  单开健康辅助方及复诊日存在标识
	 */
	HealthPrescirptUnCureDTO selectHealthRecommendRecently(Long ucPatientId, Long ucDoctorId);

	DrHealthPrescription getLastHealthPrescripByUcDoctIdUcPatientId(Long ucDoctorId, Long ucPatientId);

	/**
	 * 根据健康辅助方编号查列表
	 * @param serialNumbers
	 * @return
	 */
	List<MallPrescriptionBaseInfoDTO> getPrescriptionList(List<String> serialNumbers);

	/**
	 * 根据健康辅助方编号查
	 *
	 * @param strings
	 * @return
	 */
	List<DrHealthPrescription> getBySerialNumbers(Set<String> strings);

	List<DrHealthPrescription> listByIds(Set<Long> healthSerialNumbers);
}
