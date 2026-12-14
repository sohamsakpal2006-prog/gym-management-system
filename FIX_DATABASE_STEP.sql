USE gym_management;

-- Your current attendance table has attendance_id, member_id, attendance_date and check_in.
-- This adds the Status field required by the Attendance page.
ALTER TABLE attendance ADD COLUMN status VARCHAR(20) DEFAULT 'Present';
