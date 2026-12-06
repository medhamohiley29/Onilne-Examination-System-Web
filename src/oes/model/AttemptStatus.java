package oes.model;

/** Fixed status flow of an exam attempt (see OES design document). */
public enum AttemptStatus {
    NOT_STARTED,
    IN_PROGRESS,
    SUBMITTED,
    AUTO_SUBMITTED,
    GRADED
}
