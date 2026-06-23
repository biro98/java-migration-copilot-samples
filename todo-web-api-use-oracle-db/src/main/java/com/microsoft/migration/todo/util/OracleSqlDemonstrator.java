package com.microsoft.migration.todo.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
@Slf4j
public class OracleSqlDemonstrator {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    /**
     * Demonstrates executing raw PostgreSQL SQL queries directly
     * This method shows PostgreSQL-compatible SQL features like:
     * - varchar data type
     * - PostgreSQL date functions
     * - PostgreSQL string functions
     */
    public List<Map<String, Object>> executeRawOracleQuery(String keyword, int minPriority) {
        String sql = """
                SELECT
                    id,
                    title,
                    SUBSTR(description, 1, 50) AS short_desc,
                    CASE WHEN LENGTH(description) > 50 THEN 'Y' ELSE 'N' END AS is_long_desc,
                    priority,
                    TO_CHAR(due_date, 'YYYY-MM-DD HH24:MI:SS') AS formatted_due_date,
                    ROUND(DATE_PART('epoch', NOW() - created_at) / 86400)::INTEGER AS days_since_creation
                FROM
                    todo_items
                WHERE
                    (UPPER(title) LIKE UPPER('%' || ? || '%') OR
                     UPPER(description) LIKE UPPER('%' || ? || '%'))
                    AND priority >= ?
                ORDER BY
                    priority DESC,
                    due_date ASC
                """;

        List<Map<String, Object>> results = new ArrayList<>();

        try (Connection conn = jdbcTemplate.getDataSource().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            // Set parameters
            stmt.setString(1, keyword);
            stmt.setString(2, keyword);
            stmt.setInt(3, minPriority);

            // Execute query
            ResultSet rs = stmt.executeQuery();

            // Process results
            while (rs.next()) {
                Map<String, Object> row = new HashMap<>();
                row.put("id", rs.getLong("ID"));
                row.put("title", rs.getString("TITLE"));
                row.put("shortDescription", rs.getString("SHORT_DESC"));
                row.put("isLongDescription", "Y".equals(rs.getString("IS_LONG_DESC")));
                row.put("priority", rs.getInt("PRIORITY"));
                row.put("formattedDueDate", rs.getString("formatted_due_date"));
                row.put("daysSinceCreation", rs.getInt("days_since_creation"));
                results.add(row);
            }

            log.info("Executed PostgreSQL-compatible SQL query with {} results", results.size());
            return results;

        } catch (SQLException e) {
            log.error("Error executing PostgreSQL SQL", e);
            throw new RuntimeException("Failed to execute PostgreSQL SQL query", e);
        }
    }

    /**
     * Demonstrates PostgreSQL-specific database operations
     * Uses PostgreSQL data types and functions (equivalent to Oracle PL/SQL block)
     */
    public void performOracleSpecificOperations() {
        // PostgreSQL DO block equivalent of Oracle DECLARE...BEGIN...END PL/SQL block
        String createTempTable = """
                DO $$
                DECLARE
                   v_count INTEGER;
                BEGIN
                   SELECT COUNT(*) INTO v_count FROM information_schema.tables
                   WHERE table_schema = current_schema() AND table_name = 'temp_todo_stats';

                   IF v_count > 0 THEN
                      DROP TABLE temp_todo_stats;
                   END IF;

                   CREATE TABLE temp_todo_stats (
                      category varchar(100),
                      count_value integer,
                      last_updated timestamp
                   );

                   INSERT INTO temp_todo_stats VALUES ('TOTAL', (SELECT COUNT(*) FROM todo_items), CURRENT_TIMESTAMP);
                   INSERT INTO temp_todo_stats VALUES ('COMPLETED', (SELECT COUNT(*) FROM todo_items WHERE completed = TRUE), CURRENT_TIMESTAMP);
                   INSERT INTO temp_todo_stats VALUES ('PENDING', (SELECT COUNT(*) FROM todo_items WHERE completed = FALSE), CURRENT_TIMESTAMP);
                   INSERT INTO temp_todo_stats VALUES ('HIGH_PRIORITY', (SELECT COUNT(*) FROM todo_items WHERE priority >= 8), CURRENT_TIMESTAMP);

                END;
                $$;
                """;

        try {
            jdbcTemplate.execute(createTempTable);
            log.info("Successfully executed PostgreSQL DO block to create and populate temporary statistics table");
        } catch (Exception e) {
            log.error("Error executing PostgreSQL DO block", e);
        }
    }
}
