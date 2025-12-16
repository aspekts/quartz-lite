package com.aspekts.quartzlite.model;

import java.util.UUID;

/**
 * An abstract base class providing common functionality for Job implementations, including:
 * - Automatic UUID generation for job instances.
 * - Status management with default PENDING state.
 * - Error handling scaffolding.
 * - Retry logic framework.
 * 
 */
public abstract class AbstractJob implements Job {
    protected final String id;
    protected JobStatus status;
    protected int retryCount;
    protected final int maxRetries;

    // Constructor creates a random id for each job
    public AbstractJob(int maxRetries) {
        this.id = UUID.randomUUID().toString();
        this.status = JobStatus.PENDING;
        this.retryCount = 0;
        this.maxRetries = maxRetries;
    }

    /** Template Method
     *  Concrete classes cannot override this to ensure safety and consistent error handling.
     */
    @Override
    public void execute() {
        try {
            this.status = JobStatus.RUNNING;
            System.out.println("[" + Thread.currentThread().getName() + "]: Starting Job for " + this.id);
            
            // Delegate work to Concrete subclass
            performTask();

            // Assuming success

            this.status = JobStatus.SUCCESS;
            System.out.println("[" + Thread.currentThread().getName() + "]: Completed Job for " + this.id);

        }
        catch(Exception e) {
            this.status = JobStatus.FAILED;
            System.err.println("[" + Thread.currentThread().getName() + "]: Job " + this.id + " failed with error: " + e.getMessage());
            
            if (retryCount < maxRetries) {
                retryCount++;
                this.status = JobStatus.RETRYING;
                System.out.println("[" + Thread.currentThread().getName() + "]: Retrying Job " + this.id + " (Attempt " + retryCount + " of " + maxRetries + ")");
                execute(); // Retry
            } else {
                System.err.println("[" + Thread.currentThread().getName() + "]: Job " + this.id + " has reached max retries.");
            }
        }

    }

    /**
     * Concrete subclasses must implement this method to define their specific logic.
     * @throws Exception if the task fails
     */
    protected abstract void performTask() throws Exception;

    // Getters
    @Override
    public String getId() {
        return this.id;
    }   
    @Override
    public JobStatus getStatus() {
        return this.status;
    }
}
