package oes.exception;

/**
 * Unchecked wrapper for any JDBC failure (SQLException) raised in the data tier.
 *
 * It is unchecked on purpose: the DAO interfaces were written in Phase-I without
 * "throws" clauses, and adding checked exceptions now would force changes in every
 * service and screen. Main installs one global handler that shows these to the user.
 */
public class DataAccessException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public DataAccessException(String message) {
        super(message);
    }

    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
