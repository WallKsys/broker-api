package dev.wallksys.broker.domain.exception;

public class NotFoundException extends DomainException {

    public NotFoundException(String detail) {
        super(detail);
    }
}
