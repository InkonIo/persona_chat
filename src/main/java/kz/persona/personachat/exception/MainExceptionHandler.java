package kz.persona.personachat.exception;

import feign.FeignException;
import kz.persona.personachat.model.response.MessageDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
public class MainExceptionHandler {

    @ExceptionHandler(value = PersonaChatException.class)
    @ResponseStatus(code = HttpStatus.BAD_REQUEST)
    public MessageDto handlePersonaChatException(PersonaChatException ex) {
        log.error("Error persona: {}", ex.getMessage(), ex);
        return new MessageDto(ex.getMessage());
    }

    @ExceptionHandler(value = FeignException.class)
    @ResponseStatus(code = HttpStatus.BAD_REQUEST)
    public MessageDto handleFeignException(FeignException ex) {
        log.error("Error feign: {}", ex.getMessage(), ex);
        return new MessageDto(ex.getMessage());
    }

    @ExceptionHandler(value = Exception.class)
    @ResponseStatus(code = HttpStatus.BAD_REQUEST)
    public MessageDto handleException(Exception ex) {
        log.error("Error exception: {}", ex.getMessage(), ex);
        return new MessageDto(ex.getMessage());
    }
}
