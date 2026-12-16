package org.fr.pinyin.exception;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import org.fr.pinyin.dto.ErrorResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.exc.MismatchedInputException;

@RestControllerAdvice
public class ApiExceptionHandler {

    private static final Logger LOG = LoggerFactory.getLogger(ApiExceptionHandler.class);

    private static final String INVALID_FIELDS = "Há campos inválidos.";
    private static final String UNREADABLE_BODY = "Não foi possível ler o corpo da requisição.";
    private static final String INVALID_VALUE = "Valor inválido.";

    @ExceptionHandler
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse handleInvalidFields(MethodArgumentNotValidException exception) {
        List<ErrorResponse.InvalidField> fields = exception.getBindingResult().getFieldErrors().stream()
                .map(this::toInvalidField)
                .toList();
        return new ErrorResponse(INVALID_FIELDS, fields);
    }

    @ExceptionHandler
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse handleUnreadableBody(HttpMessageNotReadableException exception) {
        if (exception.getCause() instanceof MismatchedInputException mismatch && !mismatch.getPath().isEmpty()) {
            ErrorResponse.InvalidField field =
                    new ErrorResponse.InvalidField(fieldName(mismatch), expectedFormat(mismatch.getTargetType()));
            return new ErrorResponse(INVALID_FIELDS, List.of(field));
        }
        return new ErrorResponse(UNREADABLE_BODY, List.of());
    }

    @ExceptionHandler
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse handleInvalidPathValue(MethodArgumentTypeMismatchException exception) {
        ErrorResponse.InvalidField field = new ErrorResponse.InvalidField(exception.getName(), INVALID_VALUE);
        return new ErrorResponse(INVALID_FIELDS, List.of(field));
    }

    @ExceptionHandler
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse handleBrokenRule(InvalidFieldException exception) {
        ErrorResponse.InvalidField field =
                new ErrorResponse.InvalidField(exception.getField(), exception.getMessage());
        return new ErrorResponse(INVALID_FIELDS, List.of(field));
    }

    @ExceptionHandler
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorResponse handleNotFound(CopyNotFoundException exception) {
        return new ErrorResponse(exception.getMessage(), List.of());
    }

    @ExceptionHandler
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorResponse handleNotFound(CollectionNotFoundException exception) {
        return new ErrorResponse(exception.getMessage(), List.of());
    }

    @ExceptionHandler
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorResponse handleNotFound(ShelfNotFoundException exception) {
        return new ErrorResponse(exception.getMessage(), List.of());
    }

    @ExceptionHandler
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorResponse handleNotFound(CustomToneNotFoundException exception) {
        return new ErrorResponse(exception.getMessage(), List.of());
    }

    @ExceptionHandler
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorResponse handleNotFound(ShelfRowNotFoundException exception) {
        return new ErrorResponse(exception.getMessage(), List.of());
    }

    @ExceptionHandler
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorResponse handleNotFound(WishNotFoundException exception) {
        return new ErrorResponse(exception.getMessage(), List.of());
    }

    @ExceptionHandler
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorResponse handleNotFound(CoverNotFoundException exception) {
        return new ErrorResponse(exception.getMessage(), List.of());
    }

    @ExceptionHandler
    @ResponseStatus(HttpStatus.CONFLICT)
    public ErrorResponse handleWrongState(CopyStateException exception) {
        return new ErrorResponse(exception.getMessage(), List.of());
    }

    @ExceptionHandler
    @ResponseStatus(HttpStatus.CONFLICT)
    public ErrorResponse handleWrongState(WishStateException exception) {
        return new ErrorResponse(exception.getMessage(), List.of());
    }

    @ExceptionHandler
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorResponse handleNotFound(CatalogEditionNotFoundException exception) {
        return new ErrorResponse(exception.getMessage(), List.of());
    }

    @ExceptionHandler
    @ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
    public ErrorResponse handleUnavailable(CatalogUnavailableException exception) {
        LOG.warn("Não foi possível consultar o catálogo", exception);
        return new ErrorResponse(exception.getMessage(), List.of());
    }

    @ExceptionHandler
    @ResponseStatus(HttpStatus.CONFLICT)
    public ErrorResponse handleAiKey(AiKeyMissingException exception) {
        return new ErrorResponse(exception.getMessage(), List.of());
    }

    @ExceptionHandler
    @ResponseStatus(HttpStatus.CONFLICT)
    public ErrorResponse handleAiKey(AiKeyRejectedException exception) {
        return new ErrorResponse(exception.getMessage(), List.of());
    }

    @ExceptionHandler
    @ResponseStatus(HttpStatus.UNPROCESSABLE_CONTENT)
    public ErrorResponse handleNothingRead(ImageNotReadException exception) {
        return new ErrorResponse(exception.getMessage(), List.of());
    }

    @ExceptionHandler
    @ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
    public ErrorResponse handleUnavailable(ImageReadingUnavailableException exception) {
        LOG.warn("Não foi possível ler a foto", exception);
        return new ErrorResponse(exception.getMessage(), List.of());
    }

    private ErrorResponse.InvalidField toInvalidField(FieldError error) {
        String message = error.isBindingFailure() ? INVALID_VALUE : error.getDefaultMessage();
        return new ErrorResponse.InvalidField(error.getField(), message);
    }

    private String fieldName(MismatchedInputException exception) {
        StringBuilder name = new StringBuilder();
        for (JacksonException.Reference reference : exception.getPath()) {
            if (reference.getPropertyName() == null) {
                name.append('[').append(reference.getIndex()).append(']');
            } else {
                name.append(name.isEmpty() ? "" : ".").append(reference.getPropertyName());
            }
        }
        return name.toString();
    }

    private String expectedFormat(Class<?> type) {
        if (type == null) {
            return INVALID_VALUE;
        }
        if (type.isEnum()) {
            return "Use um destes valores: " + Arrays.stream(type.getEnumConstants())
                    .map(Object::toString)
                    .collect(Collectors.joining(", ")) + ".";
        }
        if (type == LocalDate.class) {
            return "Use uma data válida no formato AAAA-MM-DD.";
        }
        if (type == Integer.class) {
            return "Use um número inteiro.";
        }
        return INVALID_VALUE;
    }
}
