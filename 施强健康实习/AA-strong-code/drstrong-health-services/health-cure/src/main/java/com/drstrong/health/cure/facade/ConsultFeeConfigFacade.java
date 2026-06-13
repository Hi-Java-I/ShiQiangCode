package com.drstrong.health.cure.facade;

import com.drstrong.health.common.request.cure.CureChargeFeeRequest;
import com.drstrong.health.common.response.cure.CureConsultFeeResponse;
import com.drstrong.health.cure.dto.cure.ConsultFeeConfigSaveDTO;
import com.drstrong.health.cure.request.cure.SaveOrUpdatePatientConsultFeeRequest;
import com.drstrong.health.cure.request.cure.UpdateGlobalConsultFeeRequest;
import com.drstrong.health.cure.response.cure.GlobalConsultFeeResponse;

import java.util.List;

/**
 * 医患图文咨询费 facade
 *
 * @author liuqiuyi
 * @date 2025/10/29 14:34
 */
public interface ConsultFeeConfigFacade {

    /**
     * 保存或者更新医患图文咨询费
     *
     * @author liuqiuyi
     * @date 2025/10/29 14:42
     */
    void saveOrUpdateConsultFee(ConsultFeeConfigSaveDTO consultFeeConfigSaveDto);

    /**
     * 批量保存或者更新指定患者的图文咨询费
     *
     * @author liuqiuyi
     * @date 2025/10/29 17:36
     */
    void listSaveOrUpdatePatientConsultFee(SaveOrUpdatePatientConsultFeeRequest saveOrUpdatePatientConsultFeeRequest);

    /**
     * 删除指定患者的图文咨询费
     *
     * @author liuqiuyi
     * @date 2025/11/1 10:25
     */
    void deletePatientConsultFee(SaveOrUpdatePatientConsultFeeRequest saveOrUpdatePatientConsultFeeRequest);

    /**
     * 查询医生全局图文咨询费列表
     *
     * @author liuqiuyi
     * @date 2025/10/29 21:00
     */
    List<GlobalConsultFeeResponse> queryGlobalConsultFee(Long ucDoctorId, Integer configStatus);

    /**
     * 查询医生全局视频咨询费列表
     *
     * @author liuqiuyi
     * @date 2025/10/29 21:00
     */
    List<GlobalConsultFeeResponse> queryGlobalVideoConsultFee(Long ucDoctorId, Integer configStatus);


    /**
     *  查询医生全局全部咨询费列表
     *
     * @param ucDoctorId
     * @param configStatus
     * @return {@link List }<{@link GlobalConsultFeeResponse }>
     */
    List<GlobalConsultFeeResponse> queryAllGlobalConsultFee(Long ucDoctorId, Integer configStatus);


    /**
     *  查询医生全局电话咨询费列表
     *
     * @param ucDoctorId
     * @param configStatus
     * @return {@link List }<{@link GlobalConsultFeeResponse }>
     */
    List<GlobalConsultFeeResponse> queryGlobalPhoneConsultFee(Long ucDoctorId, Integer configStatus);

    /**
     * 更新医生全局图文咨询费的启用状态
     *
     * @author liuqiuyi
     * @date 2025/10/29 21:10
     */
    void updateGlobalConsultFeeStatus(UpdateGlobalConsultFeeRequest updateGlobalConsultFeeRequest);

    /**
     * 删除医生全局图文咨询费
     *
     * @author liuqiuyi
     * @date 2025/10/29 21:28
     */
    void deleteGlobalConsultFee(UpdateGlobalConsultFeeRequest updateGlobalConsultFeeRequest);

    /**
     * 根据医生查询医患图文咨询费列表
     *
     * @author liuqiuyi
     * @date 2025/10/30 14:32
     */
    List<CureConsultFeeResponse> queryConsultFeeConfigByUcDoctorId(CureChargeFeeRequest cureChargeFeeRequest);

    /**
     * 根据医生查询医患咨询费列表
     *
     * @author qzy
     */
    List<CureConsultFeeResponse> queryConsultFeeConfigByUcDoctorIdPublic(CureChargeFeeRequest cureChargeFeeRequest);
    /**
     * 根据医生查询医患图文咨询费列表(每对医患按规则返回一条)
     *
     * @author liuqiuyi
     * @date 2025/10/30 14:32
     */
    List<CureConsultFeeResponse> queryConsultFeeConfigByUcDoctorIdFindOne(CureChargeFeeRequest cureChargeFeeRequest);


    /**
     *  根据医生查询医患电话咨询费列表(每对医患按规则返回一条)
     *
     * @param cureChargeFeeRequest
     * @return {@link List }<{@link CureConsultFeeResponse }>
     */
    List<CureConsultFeeResponse> queryPhoneConsultFeeConfigByUcDoctorIdFindOne(CureChargeFeeRequest cureChargeFeeRequest);

    List<CureConsultFeeResponse> queryVideoConsultFeeConfigByUcDoctorIdFindOne(CureChargeFeeRequest cureChargeFeeRequest);

    /**
     * 根据医生查询医患图文咨询费列表(返回所有满足条件的规则)
     *
     * @author liuqiuyi
     * @date 2025/10/31 15:52
     */
    List<CureConsultFeeResponse> queryConsultFeeConfigByUcIdFindAll(CureChargeFeeRequest cureChargeFeeRequest);

    /**
     * 根据医生id和患者id查询医生图文咨询费(仅返回指定医患的配置,不返回其余全局配置)
     *
     * @author liuqiuyi
     * @date 2025/11/8 16:37
     */
    CureConsultFeeResponse queryConsultFeeConfigByUcIdFindOne(CureChargeFeeRequest cureChargeFeeRequest);

    /**
     * 根据患者查询医患图文咨询费列表
     *
     * @author liuqiuyi
     * @date 2025/10/31 10:19
     */
    List<CureConsultFeeResponse> queryConsultFeeConfigByUcPatientId(CureChargeFeeRequest cureChargeFeeRequest);

    /**
     * 根据患者查询医患图文咨询费列表(每对医患按规则返回一条)
     *
     * @author liuqiuyi
     * @date 2025/10/31 10:19
     */
    List<CureConsultFeeResponse> queryConsultFeeConfigByUcPatientIdFindOne(CureChargeFeeRequest cureChargeFeeRequest);

    /**
     * 初始化医生全局图文咨询费(新医生审核通过后执行该步骤)
     *
     * @author liuqiuyi
     * @date 2025/11/6 12:02
     */
    void initGlobalConsultFee(Long ucDoctorId);


    /**
     *  初始化医生全局电话咨询费(新医生审核通过后执行该步骤)
     *
     * @param ucDoctorId
     */
    void initPhoneGlobalConsultFee(Long ucDoctorId);

    /**
     *  初始化医生全局视频咨询费(新医生审核通过后执行该步骤)
     *
     * @param ucDoctorId
     */
    void initVideoGlobalConsultFee(Long ucDoctorId);

    /**
     *  保存或者更新医患电话咨询费
     *
     * @param consultFeeConfigSaveDTO
     */
    void saveOrUpdatePhoneConsultFee(ConsultFeeConfigSaveDTO consultFeeConfigSaveDTO);/**


     *  保存或者更新医患视频咨询费
     *
     * @param consultFeeConfigSaveDTO
     */
    void saveOrUpdateVideoConsultFee(ConsultFeeConfigSaveDTO consultFeeConfigSaveDTO);

    /**
     * 图文、电话、视频诊费查询接口
     * @param cureChargeFeeRequest
     * @return
     */
    List<CureConsultFeeResponse> queryConsultFeeConfigByConsultTypeFindOne(CureChargeFeeRequest cureChargeFeeRequest);

}
