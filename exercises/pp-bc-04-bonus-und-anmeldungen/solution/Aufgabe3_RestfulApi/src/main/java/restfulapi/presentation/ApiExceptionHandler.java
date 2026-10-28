package restfulapi.presentation;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import restfulapi.service.AgeNotAllowedException;
import restfulapi.service.AlreadyRegisteredException;
import restfulapi.service.CampFullException;
import restfulapi.service.CampNotFoundException;
import restfulapi.service.RegistrationNotFoundException;
import restfulapi.service.TooLateToCancelException;

import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Every error gets a reference that is returned to the client and written to the log.
 * The base class answers Spring's own errors (400, 404, 405, 415) with the right status.
 */
@RestControllerAdvice
public class ApiExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(ApiExceptionHandler.class);

    @ExceptionHandler({CampNotFoundException.class, RegistrationNotFoundException.class})
    ProblemDetail notFound(RuntimeException e) {
        return problem(HttpStatus.NOT_FOUND, e.getMessage(), e);
    }

    @ExceptionHandler({CampFullException.class, AgeNotAllowedException.class, AlreadyRegisteredException.class,
            TooLateToCancelException.class})
    ProblemDetail conflict(RuntimeException e) {
        return problem(HttpStatus.CONFLICT, e.getMessage(), e);
    }

    @ExceptionHandler(Exception.class)
    ProblemDetail unexpected(Exception e) {
        return problem(HttpStatus.INTERNAL_SERVER_ERROR, "unexpected error", e);
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException e,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        String detail = e.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + " " + error.getDefaultMessage())
                .sorted()
                .collect(Collectors.joining(", "));
        return ResponseEntity.badRequest().body(problem(HttpStatus.BAD_REQUEST, detail, e));
    }

    private static ProblemDetail problem(HttpStatus status, String detail, Exception e) {
        String reference = UUID.randomUUID().toString();
        log.warn("error {}: {}", reference, detail, e);
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setProperty("reference", reference);
        return problem;
    }
}
