package tn.skillbridge.model;

public class SkillRequest {
    private int id;
    private Student student;
    private Skill skill;
    private String description;
    private String status;

    public SkillRequest(int id, Student student, Skill skill, String description, String status) {
        this.id = id;
        this.student = student;
        this.skill = skill;
        this.description = description;
        this.status = status;
    }

    public int getId() { return id; }
    public Student getStudent() { return student; }
    public Skill getSkill() { return skill; }
    public String getDescription() { return description; }
    public String getStatus() { return status; }

    public void setId(int id) { this.id = id; }
    public void setStudent(Student student) { this.student = student; }
    public void setSkill(Skill skill) { this.skill = skill; }
    public void setDescription(String description) { this.description = description; }
    public void setStatus(String status) { this.status = status; }
}
