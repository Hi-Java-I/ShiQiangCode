package com.naiterui.ehp.bs.cms.modules.user.service;

import java.io.IOException;

import org.springframework.web.multipart.MultipartFile;

import com.baomidou.mybatisplus.extension.service.IService;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.user.entity.Pharmacist;
import com.naiterui.ehp.bs.cms.modules.user.vo.PharmacistVO;
import com.naiterui.ehp.bs.cms.modules.user.vo.record.RecordInfoVO;

public interface IPharmacistService extends IService<Pharmacist> {

    PageVO<PharmacistVO> queryPage(PageParamsVO pageParamsVO, PharmacistVO pharmacistVO);

    RecordInfoVO recordInfo(Long userId);

    String uploadFile(Integer type, MultipartFile file) throws IOException;

    void updateRecordInfo(RecordInfoVO recordInfoVO) throws BusinessException;
}
