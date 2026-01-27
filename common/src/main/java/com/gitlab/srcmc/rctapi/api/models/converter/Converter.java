package com.gitlab.srcmc.rctapi.api.models.converter;

import com.gitlab.srcmc.rctapi.api.errors.RCTErrors;
import com.gitlab.srcmc.rctapi.api.errors.RCTException;

/**
 * Functional interface that declares the conversion from a source to a
 * target type.
 */
public interface Converter<TSource, TTarget> {
    /**
     * Converts the given source to a target instance.
     * 
     * @param source Source object to convert.
     * @param errors Error collector.
     * @return New target instance.
     */
    TTarget toTarget(TSource source, RCTErrors<RCTException> errors);
}
