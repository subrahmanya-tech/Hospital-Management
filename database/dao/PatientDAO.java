package database.dao;

import database.DBConnection;
import model.Patient;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;

public class PatientDAO {

    public void addPatient(Patient patient) {
        String sql =
                "INSERT INTO patients(name, age, disease) VALUES (?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     sql,
                     Statement.RETURN_GENERATED_KEYS
             )) {

            ps.setString(1, patient.getName());
            ps.setInt(2, patient.getAge());
            ps.setString(3, patient.getDisease());

            int rows = ps.executeUpdate();

            if (rows > 0) {
                try (ResultSet generatedKeys = ps.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        long generatedId = generatedKeys.getLong(1);

                        if (generatedId > 0) {
                            System.out.println(
                                    "Patient inserted successfully! " +
                                    "Generated Patient ID: " + generatedId
                            );
                        } else {
                            System.out.println(
                                    "Patient inserted successfully, but MySQL returned an invalid generated ID."
                            );
                        }
                    } else {
                        System.out.println(
                                "Patient inserted successfully, but the generated ID could not be retrieved."
                        );
                    }
                }
            } else {
                System.out.println("Patient could not be inserted.");
            }

        } catch (SQLIntegrityConstraintViolationException e) {
            System.out.println(
                    "Patient ID already exists. Use a different ID."
            );
        } catch (SQLException e) {
            System.out.println(
                    "Database error while adding patient. " +
                    "Check that MySQL is running and the patients table is available."
            );
        } catch (IllegalStateException e) {
            System.out.println(e.getMessage());
        }
    }

    public void viewPatients() {
        String sql =
                "SELECT id, name, age, disease FROM patients";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            System.out.println("\n===== PATIENT LIST =====");
            boolean found = false;

            while (rs.next()) {
                found = true;
                printPatient(rs);
            }

            if (!found) {
                System.out.println("No patients found.");
            }

        } catch (SQLException e) {
            System.out.println(
                    "Database error while viewing patients. " +
                    "Check that MySQL is running and the patients table is available."
            );
        } catch (IllegalStateException e) {
            System.out.println(e.getMessage());
        }
    }

    public void searchPatient(int id) {
        String sql =
                "SELECT id, name, age, disease FROM patients WHERE id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    printPatient(rs);
                } else {
                    System.out.println("Patient not found.");
                }
            }

        } catch (SQLException e) {
            System.out.println(
                    "Database error while searching for patient. " +
                    "Check that MySQL is running and the patients table is available."
            );
        } catch (IllegalStateException e) {
            System.out.println(e.getMessage());
        }
    }

    public void updatePatient(int id,
                              String name,
                              int age,
                              String disease) {
        String sql =
                "UPDATE patients SET name=?, age=?, disease=? WHERE id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setInt(2, age);
            ps.setString(3, disease);
            ps.setInt(4, id);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                System.out.println("Patient updated successfully!");
            } else {
                System.out.println("Patient not found.");
            }

        } catch (SQLIntegrityConstraintViolationException e) {
            System.out.println(
                    "Patient data violated a database constraint."
            );
        } catch (SQLException e) {
            System.out.println(
                    "Database error while updating patient. " +
                    "Check that MySQL is running and the patients table is available."
            );
        } catch (IllegalStateException e) {
            System.out.println(e.getMessage());
        }
    }

    public void deletePatient(int id) {
        String sql =
                "DELETE FROM patients WHERE id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                System.out.println("Patient deleted successfully!");
            } else {
                System.out.println("Patient not found.");
            }

        } catch (SQLIntegrityConstraintViolationException e) {
            System.out.println(
                    "Patient cannot be deleted because related appointment records exist."
            );
        } catch (SQLException e) {
            System.out.println(
                    "Database error while deleting patient. " +
                    "Check that MySQL is running and the patients table is available."
            );
        } catch (IllegalStateException e) {
            System.out.println(e.getMessage());
        }
    }

    private void printPatient(ResultSet rs) throws SQLException {
        System.out.println(
                "ID: " + rs.getInt("id") +
                " | Name: " + rs.getString("name") +
                " | Age: " + rs.getInt("age") +
                " | Disease: " + rs.getString("disease")
        );
    }
}
