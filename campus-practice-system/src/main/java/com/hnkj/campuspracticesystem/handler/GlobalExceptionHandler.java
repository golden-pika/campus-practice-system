package com.hnkj.campuspracticesystem.handler;

import com.hnkj.campuspracticesystem.common.ResultVO;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

// @RestControllerAdvice
// public class GlobalExceptionHandler {
//
//     @ExceptionHandler(RuntimeException.class)
//     public ResultVO<Object> handleBusinessException(RuntimeException e) {
//         return ResultVO.fail(400, e.getMessage());
//     }
//
//     @ExceptionHandler(Exception.class)
//     public ResultVO<Object> handleOtherException(Exception e) {
//         return ResultVO.fail(500, "系统内部错误：" + e.getMessage());
//     }
// }