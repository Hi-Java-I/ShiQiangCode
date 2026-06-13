package com.naiterui.ehp.bs.doctor.service;

import com.drstrong.health.common.vo.doctor.DaContactInformationVO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.doctor.dto.FeedbackDTO;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * 用户反馈相关接口
 * @author chenfeng
 * @date 2021/8/13
 */
public interface IFeedbackService {
    /**
     * 新增用户反馈
     * @param feedbackDTO
     */
    void add(FeedbackDTO feedbackDTO, HttpServletRequest request) throws BusinessException;

    /**
     * 医生反馈多图上传
     * @param doctorId
     * @param file
     * @return
     */
    List<String> uploadFiles(Long doctorId, MultipartFile[] file) throws Exception;

}
