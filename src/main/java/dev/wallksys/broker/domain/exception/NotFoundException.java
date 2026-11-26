package dev.wallksys.broker.domain.exception;

public non-sealed class NotFoundException extends DomainException {

    public NotFoundException(String detail) {
        super(detail);
    }
}
