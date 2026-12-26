package com.madar.core;

import java.util.HashSet;
import java.util.Set;
import java.util.StringJoiner;

/** Emits measured runtime counts, not Android UI or test-pass claims. */
public final class SectionToolsInventory {
    public static void main(String[] args) {
        StringJoiner sections = new StringJoiner(",", "{", "}");
        for (Domain.Section section : Domain.Section.values()) {
            sections.add("\"" + section.name() + "\":" + SectionTools.forSection(section).size());
        }
        StringJoiner levels = new StringJoiner(",", "{", "}");
        Set<String> prompts = new HashSet<>();
        int total = 0;
        for (int level = 1; level <= 3; level++) {
            var questions = SectionTools.drill(level);
            levels.add("\"" + level + "\":" + questions.size());
            total += questions.size();
            for (var question : questions) prompts.add(question.prompt);
        }
        System.out.println("{\"tools\":" + SectionTools.Tool.values().length +
            ",\"tools_by_section\":" + sections +
            ",\"drills_by_level\":" + levels +
            ",\"drills_total\":" + total +
            ",\"distinct_drill_prompts\":" + prompts.size() + "}");
    }
}
