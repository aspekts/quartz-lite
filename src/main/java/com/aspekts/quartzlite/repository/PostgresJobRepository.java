package com.aspekts.quartzlite.repository;

import com.aspekts.quartzlite.model.Job;
import com.aspekts.quartzlite.model.JobStatus;
import java.util.Optional;
import java.sql.*;


/**
 * A PostgreSQL implementation of the JobRepository interface.
 * This class handles the persistence of Job instances in a PostgreSQL database.
 */
public class PostgresJobRepository implements JobRepository {
    // Database connection details
    private final String url = "jdbc:postgresql://localhost:5432/quartzlite";
    private final String user = "admin";
    private final String password = "password123";

    /**
     * Establishes and returns a connection to the PostgreSQL database.
     * @return
     * @throws SQLException
     */
    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }
    public PostgresJobRepository() {
        initTable();
    }

    /**
     * Initializes the jobs table if it does not exist.
     */
    private void initTable() {
        String createTableSQL = "CREATE TABLE IF NOT EXISTS jobs (" +
                "id VARCHAR(36) PRIMARY KEY," +
                "type VARCHAR(50) NOT NULL," +
                "status VARCHAR(20) NOT NULL" +
                ");";
        try (Connection conn = DriverManager.getConnection(url, user, password);
             Statement stmt = conn.createStatement()) {
            stmt.execute(createTableSQL);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /**
     * Adds a new job to the PostgreSQL database.
     * @param job The job to be added.
     * 
     */
    @Override
    public void add(Job job) {
        // Insert job into the database
        String insertSQL = "INSERT INTO jobs (id, type, status) VALUES (?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(insertSQL)) {
            pstmt.setString(1, job.getId());
            pstmt.setString(2, job.getType());
            pstmt.setString(3, job.getStatus().name());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /**
     * Retrieves the next pending job from the PostgreSQL database.
     * @return An Optional containing the next pending job if available.
     */
    @Override
    public Optional<Job> getNextPendingJob() {

        // Select the next pending job, with concurrency - safe locking
        String selectSQL = "SELECT id, type, status FROM jobs WHERE status = ? ORDER BY id LIMIT 1 FOR UPDATE SKIP LOCKED";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(selectSQL)) {
            pstmt.setString(1, JobStatus.PENDING.name());
            ResultSet rs = pstmt.executeQuery();
            // Process result set if a job is found
            if (rs.next()) {
                String id = rs.getString("id");
                String type = rs.getString("type");
                updateStatus(id, JobStatus.RUNNING); // Mark as RUNNING

                // TODO: Use JobFactory to create the real object. 
                // Returning null for now to let compile.
                return Optional.empty();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return Optional.empty();
    }


    /**
     * Updates the status of a job in the PostgreSQL database.
     * @param jobId The ID of the job to be updated.
     * @param status The new status to set.
     */
    @Override
    public void updateStatus(String jobId, JobStatus status) {
        String sql = "UPDATE jobs SET status = ? WHERE id = ?";
        try (Connection conn = getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, status.name());
            pstmt.setString(2, jobId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}