package com.aspekts.quartzlite.model;

public enum JobStatus {
    /** Job is queued and waiting for a worker thread. */
    PENDING,

    /** Job is currently being executed by a worker thread. */
    RUNNING,

    /** Job has completed successfully. */
    SUCCESS,

    /** Job has failed during execution. */
    FAILED,

    /** Job is being retried after a failure. */
    RETRYING
}
