package com.drstrong.health.redis.selector;

import org.springframework.context.annotation.ImportSelector;
import org.springframework.core.type.AnnotationMetadata;

public class NoRepeatSubmitSelector implements ImportSelector {
	@Override
	public String[] selectImports(AnnotationMetadata annotationMetadata) {
		return new String[] {"com.drstrong.health.redis.aspect.NoRepeatSubmitAop"};
	}
}
