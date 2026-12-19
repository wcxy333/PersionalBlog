package com.hctits.common;

import com.hctits.common.api.Result;
import com.hctits.common.api.ResultCode;
import com.hctits.common.exception.BusinessException;
import com.hctits.common.exception.GlobalExceptionHandler;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import static org.assertj.core.api.Assertions.assertThat;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void businessExceptionReturnsMatchingStatusAndCode() {
        ResponseEntity<Result<Void>> response = handler.handleBusinessException(
                new BusinessException(ResultCode.NOT_FOUND, "文章不存在"));

        assertThat(response.getStatusCodeValue()).isEqualTo(404);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getCode()).isEqualTo(40400);
        assertThat(response.getBody().getMessage()).isEqualTo("文章不存在");
        assertThat(response.getBody().getData()).isNull();
    }

    @Test
    void unexpectedExceptionReturnsGenericMessageWithoutInternalDetails() {
        ResponseEntity<Result<Void>> response = handler.handleException(
                new RuntimeException("SQL syntax error near secret_table"));

        assertThat(response.getStatusCodeValue()).isEqualTo(500);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getCode()).isEqualTo(50000);
        assertThat(response.getBody().getMessage()).isEqualTo(ResultCode.SYSTEM_ERROR.getMessage());
        assertThat(response.getBody().getMessage()).doesNotContain("secret_table");
    }
}
