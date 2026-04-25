package com.patent.util;

import com.patent.common.ErrorCode;
import com.patent.exception.BusinessException;
import org.springframework.util.StringUtils;

public class ValidationUtils {

    private ValidationUtils() {
    }

    public static void notNull(Object obj, ErrorCode errorCode) {
        if (obj == null) {
            throw new BusinessException(errorCode);
        }
    }

    public static void notNull(Object obj, String message) {
        if (obj == null) {
            throw new BusinessException(ErrorCode.PARAM_ERROR.getCode(), message);
        }
    }

    public static void hasText(String text, ErrorCode errorCode) {
        if (!StringUtils.hasText(text)) {
            throw new BusinessException(errorCode);
        }
    }

    public static void hasText(String text, String message) {
        if (!StringUtils.hasText(text)) {
            throw new BusinessException(ErrorCode.PARAM_ERROR.getCode(), message);
        }
    }

    public static void maxLength(String text, int maxLength, String fieldName) {
        if (text != null && text.length() > maxLength) {
            throw new BusinessException(ErrorCode.PARAM_LENGTH_EXCEED.getCode(),
                    fieldName + "长度不能超过" + maxLength + "个字符");
        }
    }

    public static void minLength(String text, int minLength, String fieldName) {
        if (text != null && text.length() < minLength) {
            throw new BusinessException(ErrorCode.PARAM_ERROR.getCode(),
                    fieldName + "长度不能少于" + minLength + "个字符");
        }
    }

    public static void isTrue(boolean expression, ErrorCode errorCode) {
        if (!expression) {
            throw new BusinessException(errorCode);
        }
    }

    public static void isTrue(boolean expression, String message) {
        if (!expression) {
            throw new BusinessException(ErrorCode.PARAM_ERROR.getCode(), message);
        }
    }

    public static void isFalse(boolean expression, ErrorCode errorCode) {
        if (expression) {
            throw new BusinessException(errorCode);
        }
    }

    public static void positive(Long value, String fieldName) {
        if (value == null || value <= 0) {
            throw new BusinessException(ErrorCode.PARAM_ERROR.getCode(),
                    fieldName + "必须是正整数");
        }
    }

    public static void positive(Integer value, String fieldName) {
        if (value == null || value <= 0) {
            throw new BusinessException(ErrorCode.PARAM_ERROR.getCode(),
                    fieldName + "必须是正整数");
        }
    }
}
