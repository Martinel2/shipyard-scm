package com.dbtest.scm.Util.Exception;

import com.dbtest.scm.Util.Exception.CustomException.*;
import com.dbtest.scm.Util.Exception.Model.ErrorResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.catalina.connector.ClientAbortException;
import org.springframework.dao.DataAccessException;
import org.springframework.http.ResponseEntity;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.async.AsyncRequestNotUsableException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.io.IOException;

import static com.dbtest.scm.Util.Exception.Model.ErrorCode.*;


@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ProjectNotExistException.class)
    protected ResponseEntity<ErrorResponse> handleProjectNotExistException(ProjectNotExistException e) {
        final ErrorResponse response = ErrorResponse.of(PROJECT_NOT_EXIST,e.getMessage());
        return new ResponseEntity<>(response, response.getStatus());
    }

    @ExceptionHandler(SupplierNotExistException.class)
    protected ResponseEntity<ErrorResponse> handleSupplierNotExistException(SupplierNotExistException e) {
        final ErrorResponse response = ErrorResponse.of(SUPPLIER_NOT_EXIST,e.getMessage());
        return new ResponseEntity<>(response, response.getStatus());
    }

    @ExceptionHandler(WarehouseNotExistException.class)
    protected ResponseEntity<ErrorResponse> handleWarehouseNotExistException(WarehouseNotExistException e) {
        final ErrorResponse response = ErrorResponse.of(WAREHOUSE_NOT_EXIST,e.getMessage());
        return new ResponseEntity<>(response, response.getStatus());
    }

    @ExceptionHandler(PartNotExistException.class)
    protected ResponseEntity<ErrorResponse> handlePartNotExistException(PartNotExistException e) {
        final ErrorResponse response = ErrorResponse.of(PART_NOT_EXIST,e.getMessage());
        return new ResponseEntity<>(response, response.getStatus());
    }

    @ExceptionHandler(IllegalNumberException.class)
    protected ResponseEntity<ErrorResponse> handleIllegalNumberException(IllegalNumberException e) {
        final ErrorResponse response = ErrorResponse.of(INVALID_INPUT_VALUE,e.getMessage());
        return new ResponseEntity<>(response, response.getStatus());
    }

    @ExceptionHandler(DataAccessException.class)
    public String handleDbException(DataAccessException e, Model model) {
        log.error(">>> DB ERROR 발생: {}", e.getMessage()); // 개발자용 로그
        model.addAttribute("errorTitle", "데이터베이스 오류");
        model.addAttribute("errorMessage", "시스템 처리 중 문제가 발생했습니다. 관리자에게 문의하세요.");
        return "error"; // error.html 보여줌
    }

    // favicon.ico 등 정적 리소스 없음 예외 무시
    @ExceptionHandler(NoResourceFoundException.class)
    protected ResponseEntity<ErrorResponse> handleNoResourceFoundException(NoResourceFoundException e) {
        // favicon.ico는 브라우저가 자동으로 요청하므로 에러로 처리하지 않음
        if (e.getResourcePath() != null && e.getResourcePath().equals("/favicon.ico")) {
            return null; // 응답하지 않음
        }
        log.warn("Resource not found: {}", e.getResourcePath());
        return null;
    }

    // IOException (Broken pipe 등) 처리
    @ExceptionHandler
    protected ResponseEntity<ErrorResponse> handleIOException(IOException e) {
        if (e.getMessage() != null && e.getMessage().contains("Broken pipe")) {
            log.warn("Client connection was aborted (Broken pipe): {}", e.getMessage());
            return null;
        }
        log.error("IO Exception occurred: ", e);
        final ErrorResponse response = ErrorResponse.of(INTERNAL_SERVER_ERROR);
        return new ResponseEntity<>(response, response.getStatus());
    }

    // 그 밖에 발생하는 모든 예외처리가 이곳으로 모인다.
    @ExceptionHandler(Exception.class)
    protected ResponseEntity<ErrorResponse> handleException(Exception e) {
        // 클라이언트 연결 중단 관련 예외는 로그만 남기고 응답하지 않음
        if (e instanceof AsyncRequestNotUsableException ||
                e instanceof ClientAbortException ||
                e.getCause() instanceof ClientAbortException ||
                (e instanceof IOException && e.getMessage() != null && e.getMessage().contains("Broken pipe")) ||
                (e instanceof NoResourceFoundException && e.getMessage() != null && e.getMessage().contains("favicon.ico"))) {
            log.warn("Client connection was aborted during exception handling: {}", e.getMessage());
            return null;
        }

        log.error("CustomException: ", e);
        final ErrorResponse response = ErrorResponse.of(INTERNAL_SERVER_ERROR);
        return new ResponseEntity<>(response, response.getStatus());
    }

}