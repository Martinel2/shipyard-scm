package com.dbtest.scm.Util.Exception.CustomException;

import com.dbtest.scm.Util.Exception.Model.ErrorCode;
import lombok.Getter;


@Getter
public class SupplierNotExistException extends ScmAppException {

    public SupplierNotExistException() {
        super(ErrorCode.SUPPLIER_NOT_EXIST);
    }
}