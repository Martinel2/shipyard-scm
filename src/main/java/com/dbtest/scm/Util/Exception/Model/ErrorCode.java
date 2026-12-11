package com.dbtest.scm.Util.Exception.Model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
@AllArgsConstructor
public enum ErrorCode {

    // Common
    INTERNAL_SERVER_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "C001", "서버 오류가 발생했습니다."),
    INVALID_INPUT_VALUE(HttpStatus.BAD_REQUEST, "C002", "입력값이 올바르지 않습니다."),
    METHOD_NOT_ALLOWED(HttpStatus.METHOD_NOT_ALLOWED, "C003", "허용되지 않는 요청입니다."),
    INVALID_TYPE_VALUE(HttpStatus.BAD_REQUEST, "C004", "데이터 타입이 올바르지 않습니다."),
    BAD_CREDENTIALS(HttpStatus.BAD_REQUEST, "C005", "로그인 정보가 올바르지 않습니다."),


    PROJECT_NOT_EXIST(HttpStatus.BAD_REQUEST, "P001", "해당 프로젝트가 존재하지 않습니다."),
    SUPPLIER_NOT_EXIST(HttpStatus.BAD_REQUEST, "P002", "해당 공급업체가 존재하지 않습니다."),
    PART_NOT_EXIST(HttpStatus.BAD_REQUEST, "P003", "해당 부품이 존재하지 않습니다."),
    WAREHOUSE_NOT_EXIST(HttpStatus.BAD_REQUEST, "P004", "해당 창고가 존재하지 않습니다.");



    private final HttpStatus status;
    private final String code;
    private final String message;
}