package com.naiterui.ehp.bs.doctor.controller.inner;

import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.doctor.service.survey.SurveyRemoteService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/inner/surveyRemote")
public class InnerSurveyRemoteController {

    @Autowired
    private SurveyRemoteService surveyRemoteService;

    @GetMapping("/getSurveyCount")
    public ResponseVO<Integer> getSurveyCount(@RequestParam("recomId") Long recomId, @RequestParam("onLine") Integer onLine) {
       log.info("查询处方量表是否发送 recomId:{},onLine:{}",recomId,onLine);
        return PublicService.returnResponseVO(surveyRemoteService.getGaugeList(recomId,onLine));
    }
}
