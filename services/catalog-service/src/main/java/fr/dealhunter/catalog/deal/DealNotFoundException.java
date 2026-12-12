package fr.dealhunter.catalog.deal;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.util.UUID;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class DealNotFoundException extends RuntimeException {
    public DealNotFoundException(UUID id) {
        super("Deal introuvable : " + id);
    }
}
