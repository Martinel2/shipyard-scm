package com.dbtest.scm.Util.Exception.CustomException;

import com.dbtest.scm.Util.Exception.Model.ErrorCode;
import lombok.Getter;


@Getter
public class PartNotExistException extends ScmAppException {

    public PartNotExistException() {
        super(ErrorCode.PART_NOT_EXIST);
    }
}