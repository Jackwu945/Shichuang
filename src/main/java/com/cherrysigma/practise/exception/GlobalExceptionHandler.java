package com.cherrysigma.practise.exception;

import com.cherrysigma.practise.vo.ResultVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

//    @ExceptionHandler(MethodArgumentNotValidException.class)
//    public ResponseEntity<Map<String, String>> handleValidationExceptions(MethodArgumentNotValidException ex) {
//        Map<String, String> errors = new HashMap<>();
//        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
//            errors.put(error.getField(), error.getDefaultMessage());
//        }
//        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errors);
//    }
//    @ExceptionHandler(BusinessException.class)
//    public ResponseEntity<Map<String, String>> handleBusinessException(BusinessException ex) {
//        Map<String, String> error = new HashMap<>();
//        error.put("message", ex.getMessage());
//        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
//    }
//    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
//    public ResponseEntity<Map<String, Object>> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
//        Map<String, Object> body = new HashMap<>();
//        body.put("code", 400);
//        body.put("message", "参数类型错误：" + ex.getMessage());
//        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
//    }
//
//    // 可选：捕捉所有未处理异常，避免前端收到空响应
//    @ExceptionHandler(Exception.class)
//    public ResponseEntity<Map<String, Object>> handleGeneric(Exception ex) {
//        Map<String, Object> body = new HashMap<>();
//        body.put("code", 500);
//        body.put("message", "服务器内部错误：" + ex.getMessage());
//        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body);
//    }
private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ResultVO<Map<String, String>>> handleValidationExceptions(MethodArgumentNotValidException ex) {
        System.out.println("=== 全局异常处理器：数据验证失败 ===");
        logger.error("=== 数据验证失败 ===");
        logger.error("验证异常: {}", ex.getMessage());

        Map<String, String> errors = new HashMap<>();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            System.out.println("字段验证失败: " + error.getField() + " - " + error.getDefaultMessage());
            logger.error("字段验证失败: {} - {}", error.getField(), error.getDefaultMessage());
            errors.put(error.getField(), error.getDefaultMessage());
        }
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ResultVO.fail("数据验证失败", errors));
    }

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ResultVO<String>> handleBusinessException(BusinessException ex) {
        logger.error("=== 业务异常 ===");
        logger.error("业务异常: {}", ex.getMessage());

        Map<String, String> errors = null;
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ResultVO.fail(ex.getMessage(), errors));
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ResultVO<String>> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        logger.error("=== 参数类型错误 ===");
        logger.error("类型错误: {}", ex.getMessage());

        Map<String, String> errors = null;
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ResultVO.fail("参数类型错误：" + ex.getMessage(), errors));
    }

    // 可选：捕捉所有未处理异常，避免前端收到空响应
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ResultVO<String>> handleGeneric(Exception ex) {
        System.out.println("=== 全局异常处理器：未处理异常 ===");
        System.out.println("异常类型: " + ex.getClass().getName());
        System.out.println("异常信息: " + ex.getMessage());
        ex.printStackTrace();

        logger.error("=== 未处理异常 ===");
        logger.error("异常类型: {}", ex.getClass().getName());
        logger.error("异常信息: {}", ex.getMessage(), ex);

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ResultVO.fail("服务器内部错误：" + ex.getMessage(), errors));
    }

}