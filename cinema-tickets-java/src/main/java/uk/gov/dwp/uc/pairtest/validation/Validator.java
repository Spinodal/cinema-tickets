package uk.gov.dwp.uc.pairtest.validation;

/**
 * Interface for validators
 *
 * @param <T> the type to be validated
 */
public interface Validator<T> {
    void validate(T toValidate);
}
