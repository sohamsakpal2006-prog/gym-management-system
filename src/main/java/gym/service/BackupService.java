package gym.service;

import gym.dao.MemberDAO;
import gym.model.Member;

import java.io.BufferedWriter;
import java.io.IOException;
import java.sql.SQLException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;

public class BackupService extends Thread {

    @Override
    public void run() {
        Path backupFile = Path.of("members-backup.csv");

        try {
            List<Member> members = new MemberDAO().getAllMembers();

            try (BufferedWriter writer = Files.newBufferedWriter(
                    backupFile,
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING)) {

                writer.write("ID,Name,Phone,Plan");
                writer.newLine();

                for (Member member : members) {
                    writer.write(member.getId() + ","
                            + csvValue(member.getName()) + ","
                            + csvValue(member.getPhone()) + ","
                            + csvValue(member.getPlan()));
                    writer.newLine();
                }
            }

            System.out.println("Backup created: " + backupFile.toAbsolutePath());
        } catch (SQLException e) {
            System.err.println("Could not read members for backup: " + e.getMessage());
        } catch (IOException e) {
            System.err.println("Could not create backup file: " + e.getMessage());
        }
    }

    private String csvValue(String value) {
        if (value == null) {
            return "";
        }

        String escaped = value.replace("\"", "\"\"");
        return "\"" + escaped + "\"";
    }
}
