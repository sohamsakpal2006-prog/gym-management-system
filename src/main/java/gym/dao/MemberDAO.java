package gym.dao;

import gym.config.Database;
import gym.exception.GymException;
import gym.model.Member;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MemberDAO {
    public void addMember(String name, String phone, String plan) throws SQLException, GymException {
        if (name == null || name.isBlank() || phone == null || phone.isBlank()) {
            throw new GymException("Name and phone are required.");
        }

        String sql = "INSERT INTO members(name, phone, membership_type, join_date) VALUES (?, ?, ?, CURDATE())";
        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, name.trim());
            ps.setString(2, phone.trim());
            ps.setString(3, plan);
            ps.executeUpdate();
        }
    }

    public void addMember(String name, String phone) throws SQLException, GymException {
        addMember(name, phone, "Monthly");
    }

    public List<Member> getAllMembers() throws SQLException {
        List<Member> list = new ArrayList<>();
        String sql = "SELECT member_id, name, phone, membership_type FROM members ORDER BY member_id DESC";

        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Member(rs.getInt("member_id"), rs.getString("name"),
                        rs.getString("phone"), rs.getString("membership_type")));
            }
        }
        return list;
    }

    public void updateMember(int id, String name, String phone, String plan)
            throws SQLException, GymException {
        if (name == null || name.isBlank() || phone == null || phone.isBlank()) {
            throw new GymException("Name and phone are required.");
        }

        String sql = "UPDATE members SET name=?, phone=?, membership_type=? WHERE member_id=?";
        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, name.trim());
            ps.setString(2, phone.trim());
            ps.setString(3, plan);
            ps.setInt(4, id);
            if (ps.executeUpdate() == 0) {
                throw new GymException("Member not found.");
            }
        }
    }

    public void deleteMember(int id) throws SQLException, GymException {
        String sql = "DELETE FROM members WHERE member_id=?";
        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            if (ps.executeUpdate() == 0) {
                throw new GymException("Member not found.");
            }
        }
    }
}
