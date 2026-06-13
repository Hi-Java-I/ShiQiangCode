package com.naiterui.ehp.bs.cms.common.utils;

import org.apache.commons.collections4.CollectionUtils;

import javax.validation.*;
import java.util.Set;

public class BeanValidatorUtil {

    public static void check(Object chineseCustomGroupAddVO) {
        ValidatorFactory vf = Validation.buildDefaultValidatorFactory();
        Validator validator = vf.getValidator();
        Set<ConstraintViolation<Object>> set = validator.validate(chineseCustomGroupAddVO);
        if(CollectionUtils.isNotEmpty(set)){
            throw new ConstraintViolationException(set);
        }
    }
}
