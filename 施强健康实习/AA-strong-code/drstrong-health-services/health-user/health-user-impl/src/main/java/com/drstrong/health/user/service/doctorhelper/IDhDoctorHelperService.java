package com.drstrong.health.user.service.doctorhelper;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.dto.HelperBindDoctorDTO;
import com.drstrong.health.user.dto.HelperBindInfoDTO;
import com.drstrong.health.user.entity.DhDoctorHelperEntity;
import com.drstrong.health.user.entity.UcUserBindRecordEntity;
import com.drstrong.health.user.vo.DoctorHelperInfoVO;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 医生辅助账号信息表 服务类
 * </p>
 *
 * @author zzw
 * @since 2023-07-26
 */
public interface IDhDoctorHelperService extends IService<DhDoctorHelperEntity> {

    DoctorHelperInfoVO loginVerify(String userName, String password);

    /**
     * 通过手机批量查询辅助号信息
     *
     * @param phones
     * @return
     */
    List<DoctorHelperInfoVO> queryByPhones(List<String> phones);

    /**
     * 通过手机批量查询绑定医生
     *
     * @param phones
     * @return
     */
    List<HelperBindInfoDTO> queryIfBindDoctorByPhones(List<String> phones);

    /**
     * 批量绑定医生
     *
     * @param bindDoctorList
     * @return
     */
    Result<Boolean> batchBindDoctor(List<HelperBindDoctorDTO> bindDoctorList);

    /**
     * 查询辅助号-医生绑记录
     * @param helperUcId
     * @param doctorUcId
     * @return
     */
    UcUserBindRecordEntity getHelperBindDoctorRecord(Long helperUcId, Long doctorUcId);

    /**
     * 通过用户中心ID查询辅助号信息
     *
     * @param ucUserId
     * @return
     */
    DoctorHelperInfoVO queryByUcUserId(Long ucUserId);

    /**
     * 通过id查询辅助号信息
     *
     * @param id
     * @return
     */
    DoctorHelperInfoVO queryById(Long id);

    List<DoctorHelperInfoVO> queryByUcUserIdList(List<Long> ucUserIdList);


    /**
     * 辅助账户状态
     * @param phone
     * @param accountStatus
     */
    void updateAccountStatusByPhone(String phone, Integer accountStatus);


    /**
     * 根据医生用户中心id查询辅助号信息
     * @param ucDoctorId
     * @return
     */
    List<DoctorHelperInfoVO> queryHelperInfoByUcDoctorId(Long ucDoctorId);

}
