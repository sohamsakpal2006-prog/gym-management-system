package gym.model;

public class Trainer extends Person {
    private int id;
    private String speciality;

    public Trainer(int id, String name, String phone, String speciality) {
        super(name, phone);
        this.id = id;
        this.speciality = speciality;
    }

    public int getId() { return id; }
    public String getSpeciality() { return speciality; }

    @Override
    public String getDetails() {
        return id + " - " + getName() + " - " + getPhone() + " - " + speciality;
    }
}
