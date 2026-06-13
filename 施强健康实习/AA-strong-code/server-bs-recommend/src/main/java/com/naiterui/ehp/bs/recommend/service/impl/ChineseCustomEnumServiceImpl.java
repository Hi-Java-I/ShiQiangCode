package com.naiterui.ehp.bs.recommend.service.impl;

import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.recommend.enums.GrainTakeModeEnum;
import com.naiterui.ehp.bs.recommend.enums.TabooEnum;
import com.naiterui.ehp.bs.recommend.enums.TakeTimeEnum;
import com.naiterui.ehp.bs.recommend.exception.ExceptionCodes;
import com.naiterui.ehp.bs.recommend.service.IChineseCustomEnumService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ChineseCustomEnumServiceImpl implements IChineseCustomEnumService {
    @Override
    public ResponseVO<List<String>> list(Integer code) {
        List<String> voList = new ArrayList<>();
        switch (code) {
            case 1:
                for (GrainTakeModeEnum value : GrainTakeModeEnum.values()) {
                    voList.add(value.getValue());
                }
                break;
            case 2:
                for (TakeTimeEnum value : TakeTimeEnum.values()) {
                    voList.add(value.getValue());
                }
                break;
            case 3:
                for (TabooEnum value : TabooEnum.values()) {
                    voList.add(value.getValue());
                }
                break;
            default:
                return PublicService.returnResponseVO(ExceptionCodes.PARAM_ERROR, "参数异常", null);
        }
        return PublicService.returnResponseVO(voList);
    }
}
