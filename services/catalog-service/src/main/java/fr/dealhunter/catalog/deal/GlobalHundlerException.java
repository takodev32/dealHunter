package fr.dealhunter.catalog.deal;


import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalHundlerException {

    @ExceptionHandler(DealNotFoundException.class)
    public ProblemDetail handleDealNotFoundException(DealNotFoundException ex){
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        pd.setTitle("Deal introuvable");
        return pd;
    }
}
