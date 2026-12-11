package com.dbtest.scm.Util.Exception.CustomException;

import com.dbtest.scm.Util.Exception.Model.ErrorCode;
import lombok.Getter;


@Getter
public class ProjectNotExistException extends ScmAppException {

    public ProjectNotExistException() {
        super(ErrorCode.PROJECT_NOT_EXIST);
    }
}