package bible.springai.web;

import org.springframework.ai.chat.client.GuardrailRefusalException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import bible.springai.eval.AiUsageLedger;

@RestControllerAdvice
public class AiExceptionHandler {

    @ExceptionHandler(GuardrailRefusalException.class)
    ProblemDetail guardrailRefusal(GuardrailRefusalException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.UNPROCESSABLE_CONTENT,
                "The request or model response was blocked by a guardrail.");
        problem.setTitle("Guardrail refusal");
        problem.setProperty("refusal", ex.getRefusal());
        return problem;
    }

    @ExceptionHandler(AiUsageLedger.BudgetExceededException.class)
    ProblemDetail budgetExceeded(AiUsageLedger.BudgetExceededException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.TOO_MANY_REQUESTS,
                ex.getMessage());
        problem.setTitle("AI budget exceeded");
        return problem;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ProblemDetail validation(MethodArgumentNotValidException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
                "Request validation failed.");
        problem.setTitle("Validation error");
        return problem;
    }
}
