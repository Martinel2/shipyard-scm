package com.dbtest.scm.Util.Exception.CustomException;

import com.dbtest.scm.Util.Exception.Model.ErrorCode;
import lombok.Getter;


@Getter
public class WarehouseNotExistException extends ScmAppException {

    public WarehouseNotExistException() {
        super(ErrorCode.WAREHOUSE_NOT_EXIST);
    }
}