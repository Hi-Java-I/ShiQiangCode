package com.naiterui.ehp.bs.cms.modules.followup.service;


import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.modules.followup.controller.dto.PictureChecklistSendDTO;
import org.springframework.web.multipart.MultipartFile;

public interface IChecklistService {

    /**
     * 随访计划保存检查单图片
     */
    void savePictureChecklist(PictureChecklistSendDTO pictureChecklistSendDTO) throws BusinessException;
}
