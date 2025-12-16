package com.aspekts.quartzlite.repository;

import com.aspekts.quartzlite.model.Job;
import com.aspekts.quartzlite.model.JobStatus;
import java.util.Optional;

/**
 * The contract for a Job Repository, responsible for persisting and retrieving Job instances.
 */
public interface JobRepository {
    /*  Add and save a new job to the repository */
    void add(Job job);
    /*  Fetch the next pending job for execution */
    Optional<Job> getNextPendingJob();
    /*  Update the status of a job */
    void updateStatus(String id, JobStatus status);
} 