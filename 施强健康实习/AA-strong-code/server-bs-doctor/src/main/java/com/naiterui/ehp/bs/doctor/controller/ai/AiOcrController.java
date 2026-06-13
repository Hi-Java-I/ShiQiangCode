package com.naiterui.ehp.bs.doctor.controller.ai;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.common.vo.ocr.ChineseMedicineOcrVO;
import com.naiterui.ehp.bs.doctor.service.ai.IAiOcrService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;

/**
 * @author liuyi
 */
@RestController
@RequestMapping("/ai/ocr")
public class AiOcrController {

    @Resource
    private IAiOcrService aiOcrService;

    @PostMapping("/execOrc")
    public Result<ChineseMedicineOcrVO> execOrc(@RequestParam("file") MultipartFile file) throws Exception {
        ChineseMedicineOcrVO chineseMedicineOcrVO = aiOcrService.execOcr(file, UserUtil.getUserId());
        return Result.success(chineseMedicineOcrVO);
    }
}
