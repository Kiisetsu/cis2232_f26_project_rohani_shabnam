package ca.hccis.adoption.dao;

import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Data access object that reads animals with JDBC. It is used by the report and the home page chart.
 *
 * @author Shabnam Rohani
 */
@Repository
public class AnimalDAO {

    /**
     * One row of the Animal table.
     *
     * @param id      the animal's id
     * @param name    the animal's name
     * @param sex     the animal's sex
     * @param species the animal's species
     * @param colour  the animal's colour
     * @param coat    the animal's coat
     * @param age     the animal's age in years
     */
    public record AnimalRow(int id, String name, String sex, String species,
                            String colour, String coat, double age) {
    }

    private final DataSource dataSource;

    /**
     * Creates the DAO.
     *
     * @param dataSource the source of database connections
     */
    public AnimalDAO(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    /**
     * Finds the animals of one species whose age is in a range.
     *
     * @param species the species to find
     * @param minAge  the youngest age to include
     * @param maxAge  the oldest age to include
     * @return the matching animals ordered by age and then name
     * @throws SQLException if the query fails
     */
    public List<AnimalRow> findBySpeciesAndAge(String species, double minAge, double maxAge)
            throws SQLException {

        String sql = "SELECT id, name, sex, species, colour, coat, age "
                + "FROM Animal WHERE species = ? AND age BETWEEN ? AND ? "
                + "ORDER BY age, name";

        List<AnimalRow> rows = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, species);
            ps.setDouble(2, minAge);
            ps.setDouble(3, maxAge);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(new AnimalRow(rs.getInt("id"), rs.getString("name"),
                            rs.getString("sex"), rs.getString("species"),
                            rs.getString("colour"), rs.getString("coat"),
                            rs.getDouble("age")));
                }
            }
        }
        return rows;
    }

    /**
     * Counts the animals of each species.
     *
     * @return the number of animals for each species, ordered by species
     * @throws SQLException if the query fails
     */
    public Map<String, Integer> countBySpecies() throws SQLException {
        String sql = "SELECT species, COUNT(*) AS total FROM Animal GROUP BY species ORDER BY species";

        Map<String, Integer> counts = new LinkedHashMap<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                counts.put(rs.getString("species"), rs.getInt("total"));
            }
        }
        return counts;
    }
}
