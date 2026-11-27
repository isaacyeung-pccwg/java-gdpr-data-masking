package com.pccw.schedule.controller;

import com.pccw.common.model.ApiError;
import com.pccw.schedule.exception.QuartzException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@ControllerAdvice
public class ErrorHandlingAdvice extends ResponseEntityExceptionHandler {

  @ExceptionHandler({QuartzException.class})
  @ResponseStatus(HttpStatus.BAD_REQUEST)
  @ResponseBody
  public ApiError handleQuartzException(final QuartzException ex, WebRequest request) {
    logger.error("Error occurred:" + ex.getLocalizedMessage(), ex);
    return new ApiError(ex.getLocalizedMessage(), request.getDescription(false));
  }

  @ExceptionHandler({Exception.class})
  @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
  @ResponseBody
  public ApiError handleAll(final Exception ex, WebRequest request) {
    logger.error("Error occurred:" + ex.getLocalizedMessage(), ex);
    return new ApiError(ex.getLocalizedMessage(), request.getDescription(false));
  }
}
