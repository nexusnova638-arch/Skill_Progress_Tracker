package skilltracker;

import java.util.ArrayList;
import java.util.List;

public class SkillManager {

    private List<Skill> skills = new ArrayList<>();

    public void addSkill(Skill s) {
        if (!s.validate()) {
            throw new IllegalArgumentException("Invalid skill data.");
        }
        skills.add(s);
    }

    public Skill findById(int id) {
        for (Skill s : skills) {
            if (s.getId() == id) return s;
        }
        return null; // not found
    }

    public void deleteSkill(int id) {
        skills.removeIf(s -> s.getId() == id);
    }

    public List<Skill> getAllSkills() {
        return skills;
    }
}