package edu.rutmiit.demo.creditapicontract.exception;

public class ContractReferenceAlreadyExistsException extends RuntimeException {
    public ContractReferenceAlreadyExistsException(String contractReference) {
        super("Запись с номером договора уже существует: " + contractReference);
    }
}
