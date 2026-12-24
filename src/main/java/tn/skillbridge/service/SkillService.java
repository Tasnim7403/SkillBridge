package tn.skillbridge.service;

import tn.skillbridge.dao.SkillDAO;
import tn.skillbridge.model.Skill;

import java.sql.SQLException;
import java.util.List;

public class SkillService {
    private final SkillDAO dao = new SkillDAO();

    public int addSkill(Skill skill) throws SQLException {
        validate(skill);
        if (dao.skillNameExists(skill.getName(), 0))
            throw new IllegalArgumentException("A skill with this name already exists.");
        return dao.addSkill(skill);
    }

    public List<Skill> getAllSkills() throws SQLException { return dao.getAllSkills(); }
    public List<Skill> searchSkills(String keyword) throws SQLException { return dao.searchSkills(keyword); }

    public Skill getSkillById(int id) throws SQLException {
        if (id <= 0) throw new IllegalArgumentException("Invalid skill ID.");
        return dao.getSkillById(id);
    }

    public boolean updateSkill(Skill skill) throws SQLException {
        validate(skill);
        if (skill.getId() <= 0) throw new IllegalArgumentException("Invalid skill ID.");
        if (dao.skillNameExists(skill.getName(), skill.getId()))
            throw new IllegalArgumentException("A skill with this name already exists.");
        return dao.updateSkill(skill);
    }

    public boolean deleteSkill(int id) throws SQLException {
        if (id <= 0) throw new IllegalArgumentException("Invalid skill ID.");
        return dao.deleteSkill(id);
    }

    private void validate(Skill skill) {
        if (skill == null) throw new IllegalArgumentException("Skill information is required.");
        String name = skill.getName() == null ? "" : skill.getName().trim();
        if (name.isEmpty()) throw new IllegalArgumentException("Skill name is required.");
        if (name.length() > 100) throw new IllegalArgumentException("Skill name must not exceed 100 characters.");
        skill.setName(name);
        if (skill.getDescription() != null) skill.setDescription(skill.getDescription().trim());
    }
}
