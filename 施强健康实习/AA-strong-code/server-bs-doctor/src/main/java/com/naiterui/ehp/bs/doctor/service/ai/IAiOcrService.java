package com.naiterui.ehp.bs.doctor.service.ai;

import com.drstrong.health.common.vo.ocr.ChineseMedicineOcrVO;
import org.springframework.web.multipart.MultipartFile;

public interface IAiOcrService {
    /**
     * 上传ocr识别图片
     *
     * @param file
     * @param ucUserId
     * @return
     */
    String uploadImg(MultipartFile file, Long ucUserId);

    /**
     * 识别图片
     *
     * @param file
     * @param ucUserId
     * @return
     */
    ChineseMedicineOcrVO execOcr(MultipartFile file, Long ucUserId) throws Exception;
}
