package com.github.computer114514.common.config;

import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.github.computer114514.common.enums.interfaces.BaseEnum;
import com.github.computer114514.common.exception.ConverterException;
import org.springframework.core.convert.converter.Converter;
import org.springframework.core.convert.converter.ConverterFactory;
import org.springframework.stereotype.Component;

@Component
public class QueryParamConverterFactory implements ConverterFactory<String, BaseEnum> {
    @Override
    public <T extends BaseEnum> Converter<String, T> getConverter(Class<T> targetType) {
        return source->{
            if(ObjectUtil.isEmpty(source)){
                return null;
            }
            Integer code = Convert.toInt(source);
            for (T enumConstant : targetType.getEnumConstants()) {
                if(ObjectUtil.equal(enumConstant.getCode(),code)){
                    return enumConstant;
                }
            }
            throw new ConverterException(StrUtil.format("参数转化异常,不能将{}转化为{}类型",source,targetType.getName()),100);
        };
    }
}
