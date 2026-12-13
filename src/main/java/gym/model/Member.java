package gym.model;

public class Member extends Person {
    private int id;
    private String plan;

    public Member(int id, String name, String phone, String plan) {
        super(name, phone);
        this.id = id;
        this.plan = plan;
    }

    public int getId() { return id; }
    public String getPlan() { return plan; }

    @Override
    public String getDetails() {
        return id + " - " + getName() + " - " + getPhone() + " - " + plan;
    }
}
