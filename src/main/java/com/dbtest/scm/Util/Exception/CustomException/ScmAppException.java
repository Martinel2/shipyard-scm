package com.dbtest.scm.Util.Exception.CustomException;

import com.dbtest.scm.Util.Exception.Model.ErrorCode;
import lombok.Getter;

@Getter
public class ScmAppException extends RuntimeException {

    private final ErrorCode errorCode;

    // 생성자에서 ErrorCode를 받아서 메시지와 코드를 세팅
    public ScmAppException(ErrorCode errorCode) {
        super(errorCode.getMessage());
        this.errorCode = errorCode;
    }
}
