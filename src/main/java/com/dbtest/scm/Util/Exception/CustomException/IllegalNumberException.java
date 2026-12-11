package com.dbtest.scm.Util.Exception.CustomException;

import com.dbtest.scm.Util.Exception.Model.ErrorCode;
import lombok.Getter;


@Getter
public class IllegalNumberException extends ScmAppException {

    public IllegalNumberException() {
        super(ErrorCode.INVALID_INPUT_VALUE);
    }
}