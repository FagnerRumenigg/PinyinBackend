package org.fr.pinyin.exception;

import java.util.List;
import org.fr.pinyin.dto.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse handleInvalidFields(MethodArgumentNotValidException exception) {
        List<ErrorResponse.InvalidField> fields = exception.getBindingResult().getFieldErrors().stream()
                .map(error -> new ErrorResponse.InvalidField(error.getField(), error.getDefaultMessage()))
                .toList();
        return new ErrorResponse("Há campos inválidos.", fields);
    }

    @ExceptionHandler
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse handleUnreadableBody(HttpMessageNotReadableException exception) {
        return new ErrorResponse("Não foi possível ler o corpo da requisição.", List.of());
    }
}
