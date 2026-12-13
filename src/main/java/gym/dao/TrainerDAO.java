package gym.dao;

import gym.config.Database;
import gym.exception.GymException;
import gym.model.Trainer;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class TrainerDAO {

    public void addTrainer(String name, String phone, String specialization)
            throws SQLException, GymException {
        validateTrainer(name, phone, specialization);

        String sql = "INSERT INTO trainers (name, phone, specialization) VALUES (?, ?, ?)";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, name.trim());
            statement.setString(2, phone.trim());
            statement.setString(3, specialization.trim());
            statement.executeUpdate();
        }
    }

    public List<Trainer> getAllTrainers() throws SQLException {
        List<Trainer> trainers = new ArrayList<>();
        String sql = "SELECT trainer_id, name, phone, specialization FROM trainers ORDER BY trainer_id DESC";

        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                trainers.add(new Trainer(
                        result.getInt("trainer_id"),
                        result.getString("name"),
                        result.getString("phone"),
                        result.getString("specialization")
                ));
            }
        }
        return trainers;
    }

    public void updateTrainer(int id, String name, String phone, String specialization)
            throws SQLException, GymException {
        validateTrainer(name, phone, specialization);

        String sql = "UPDATE trainers SET name = ?, phone = ?, specialization = ? WHERE trainer_id = ?";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, name.trim());
            statement.setString(2, phone.trim());
            statement.setString(3, specialization.trim());
            statement.setInt(4, id);

            if (statement.executeUpdate() == 0) {
                throw new GymException("Trainer not found.");
            }
        }
    }

    public void deleteTrainer(int id) throws SQLException, GymException {
        String sql = "DELETE FROM trainers WHERE trainer_id = ?";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);

            if (statement.executeUpdate() == 0) {
                throw new GymException("Trainer not found.");
            }
        }
    }

    private void validateTrainer(String name, String phone, String specialization)
            throws GymException {
        if (name == null || name.isBlank()
                || phone == null || phone.isBlank()
                || specialization == null || specialization.isBlank()) {
            throw new GymException("Please fill in all trainer details.");
        }
    }
}
