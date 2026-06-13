package com.naiterui.ehp.bs.cms.modules.doctorhelper.service;


import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.user.dto.HelperBindDoctorDTO;
import com.drstrong.health.user.vo.DoctorHelperInfoVO;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.modules.doctorhelper.dto.DoctorHelperDTO;
import com.naiterui.ehp.bs.cms.modules.doctorhelper.request.DoctorHelperRequest;
import com.naiterui.ehp.bs.cms.modules.represent.vo.DoctorHelperBindVO;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

/**
 * @author zzw
 * @since 2023/07/26
 */
public interface IDoctorHelperService {

    /**
     * 注册、编辑辅助号
     *
     * @param dto
     * @return
     * @throws BusinessException
     */
    CommonResponse<Void> saveOrUpdateDoctorHelper(DoctorHelperDTO dto) throws BusinessException;


    /**
     * 医生辅助账号分页
     *
     * @param request
     * @return
     * @throws BusinessException
     */
    CommonResponse<PageResult<DoctorHelperInfoVO>> getDoctorHelperPageList(DoctorHelperRequest request);


    /**
     * 导入文件校验
     *
     * @param file
     * @return
     * @throws IOException
     * @throws BusinessException
     */
    List<DoctorHelperBindVO> checkBindDoctorExcel(MultipartFile file) throws IOException, BusinessException;


    /**
     * 辅助账号绑定医生
     *
     * @param bindDoctorList
     * @throws BusinessException
     */
    void helperBindDoctor(List<HelperBindDoctorDTO> bindDoctorList) throws BusinessException;


    /**
     * 辅助账号启用/禁用
     * @param phone
     * @param accountStatus
     * @return
     */
    CommonResponse<Boolean> disableEnableAccount(String phone, Integer accountStatus);
}
