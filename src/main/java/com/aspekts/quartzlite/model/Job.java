package com.aspekts.quartzlite.model;

/**
 * The core contract for any unit of work in Quartz-Lite.
 * This interface allows the Scheduler to be polymorphic - it can execute
 * any class that implements this interface.
 */
public interface Job {

    /**
     * @return The unique identifier for this specific job instance (UUID).
     */
    String getId();

    /**
     * @return The type or category of the job (e.g., "email", "data-processing").
    */
    String getType();

    /**
     * 
     * Triggers the execution of the job's logic.
     */
    void execute();
    
    /**
     * @return The current status of the job (e.g., PENDING, RUNNING, SUCCESS, FAILED).
     */
    JobStatus getStatus();

}