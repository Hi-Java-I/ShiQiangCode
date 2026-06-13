package com.naiterui.ehp.bs.recommend.controller.diagnosis;

import java.io.IOException;

import com.naiterui.ehp.bs.recommend.exception.ExceptionCodes;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.recommend.service.IChineseDiagnosisService;

import io.swagger.annotations.ApiOperation;
import springfox.documentation.annotations.ApiIgnore;

@RequestMapping("chinese/diagnosis")
@RestController
public class ChineseDiagnosisController {

    @Autowired
    private IChineseDiagnosisService chineseDiagnosisService;

    /**
     * 标准库索引创建(批量导入时候调用)
     */
    @ApiOperation(value = "标准库索引创建", httpMethod = "POST")
    @RequestMapping("/createDiagnosisIndexData")
    public ResponseVO<Long> createDiagnosisIndexData() throws IOException {
        long count = chineseDiagnosisService.createDiagnosisIndexData();
        return PublicService.returnResponseVO(count);
    }


    /**
     * 删除索引
     * @param sign
     * @return
     * @throws Exception
     */
    @GetMapping("deleteChineseDiagnosisIndex")
    @ApiIgnore
    public ResponseVO<Void> deleteDiagnosisIndex(String sign) throws Exception {
        if (!"12345678qwertpou".equals(sign)) {
            return PublicService.returnResponseVO(ExceptionCodes.PARAM_ERROR);
        }
        chineseDiagnosisService.deleteDiagnosisIndex();
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }

}
